const API_URL = "http://localhost:8080/api";
let authToken = null;
let currentUser = null;

function showAlert(elementId, message, type = "error") {
  const alertEl = document.getElementById(elementId);
  alertEl.innerHTML = `<div class="alert alert-${type}">${message}</div>`;
  setTimeout(() => (alertEl.innerHTML = ""), 5000);
}

function showScreen(screenId) {
  ["loginScreen", "registerScreen", "patientPanel"].forEach((id) => {
    document.getElementById(id).classList.add("hidden");
  });
  document.getElementById(screenId).classList.remove("hidden");
}

function formatDateTime(dateString) {
  const date = new Date(dateString);
  return date.toLocaleString("pl-PL", {
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
  });
}

async function apiCall(endpoint, method = "GET", body = null, useAuth = false) {
  const headers = {
    "Content-Type": "application/json",
    Accept: "*/*",
  };

  if (useAuth && authToken) {
    headers["Authorization"] = `Bearer ${authToken}`;
  }

  const options = {
    method,
    headers: headers,
  };

  if (body) {
    options.body = JSON.stringify(body);
  }

  const response = await fetch(`${API_URL}${endpoint}`, options);

  if (!response.ok) {
    const errorText = await response.text();
    try {
      const errorJson = JSON.parse(errorText);
      throw new Error(errorJson.message || errorJson.error || errorText);
    } catch (e) {
      throw new Error(errorText || "Błąd");
    }
  }

  const contentType = response.headers.get("content-type");

  if (contentType && contentType.includes("application/json")) {
    return await response.json();
  }

  return await response.text();
}

document.getElementById("loginForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  const username = document.getElementById("loginUsername").value;
  const password = document.getElementById("loginPassword").value;

  try {
    const token = await apiCall("/auth/login", "POST", {
      username,
      password,
    });
    authToken = token;

    currentUser = await apiCall("/auth/me", "GET", null, true);

    if (!currentUser.patient) {
      throw new Error("To konto nie jest kontem pacjenta");
    }

    await loadPatientData();
    showScreen("patientPanel");
  } catch (error) {
    showAlert("loginAlert", error.message, "error");
  }
});

document
  .getElementById("registerForm")
  .addEventListener("submit", async (e) => {
    e.preventDefault();

    const data = {
      username: document.getElementById("regUsername").value,
      email: document.getElementById("regEmail").value,
      phone: document.getElementById("regPhone").value,
      password: document.getElementById("regPassword").value,
      name: document.getElementById("regName").value,
      surname: document.getElementById("regSurname").value,
      pesel: document.getElementById("regPesel").value,
      roles: ["patient"],
    };

    try {
      await apiCall("/auth/register/patient", "POST", data);
      showAlert(
        "registerAlert",
        "Rejestracja zakończona sukcesem! Możesz się teraz zalogować.",
        "success",
      );
      setTimeout(() => {
        showScreen("loginScreen");
      }, 2000);
    } catch (error) {
      showAlert("registerAlert", error.message, "error");
    }
  });

document.getElementById("showRegister").addEventListener("click", (e) => {
  e.preventDefault();
  showScreen("registerScreen");
});

document.getElementById("showLogin").addEventListener("click", (e) => {
  e.preventDefault();
  showScreen("loginScreen");
});

document.getElementById("logoutBtn").addEventListener("click", () => {
  authToken = null;
  currentUser = null;
  showScreen("loginScreen");
});

document.querySelectorAll(".tab").forEach((tab) => {
  tab.addEventListener("click", () => {
    document
      .querySelectorAll(".tab")
      .forEach((t) => t.classList.remove("active"));
    tab.classList.add("active");

    document.querySelectorAll(".tab-content").forEach((content) => {
      content.classList.add("hidden");
    });

    const tabName = tab.getAttribute("data-tab");
    document
      .getElementById(
        `tab${tabName.charAt(0).toUpperCase() + tabName.slice(1)}`,
      )
      .classList.remove("hidden");

    if (tabName === "visits") {
      loadVisits();
    } else if (tabName === "newVisit") {
      loadDoctors();
    }
  });
});

async function loadPatientData() {
  try {
    document.getElementById("userName").textContent =
      `${currentUser.name} ${currentUser.surname}`;
    document.getElementById("userEmail").textContent = currentUser.email;

    const patient = currentUser.patient;
    document.getElementById("patientId").textContent = patient.id;
    document.getElementById("patientPesel").textContent = patient.pesel;
    document.getElementById("patientPhone").textContent = currentUser.phone;
    document.getElementById("patientSms").textContent =
      patient.smsNotificationsEnabled ? "Włączone" : "Wyłączone";
    document.getElementById("patientPush").textContent =
      patient.pushNotificationsEnabled ? "Włączone" : "Wyłączone";
  } catch (error) {
    console.error("Błąd ładowania danych pacjenta:", error);
  }
}

async function loadVisits() {
  try {
    const response = await apiCall(
      `/visits/list/patient/${currentUser.patient.id}`,
      "GET",
      null,
      true,
    );
    const visitsList = document.getElementById("visitsList");

    if (!response.visits || response.visits.length === 0) {
      visitsList.innerHTML = `
                <div class="empty-state">
                    <svg fill="currentColor" viewBox="0 0 20 20">
                        <path d="M9 2a1 1 0 000 2h2a1 1 0 100-2H9z"/>
                        <path fill-rule="evenodd" d="M4 5a2 2 0 012-2 3 3 0 003 3h2a3 3 0 003-3 2 2 0 012 2v11a2 2 0 01-2 2H6a2 2 0 01-2-2V5zm3 4a1 1 0 000 2h.01a1 1 0 100-2H7zm3 0a1 1 0 000 2h3a1 1 0 100-2h-3zm-3 4a1 1 0 100 2h.01a1 1 0 100-2H7zm3 0a1 1 0 100 2h3a1 1 0 100-2h-3z" clip-rule="evenodd"/>
                    </svg>
                    <h3>Brak zaplanowanych wizyt</h3>
                    <p>Nie masz jeszcze żadnych wizyt. Przejdź do zakładki "Nowa wizyta", aby zarezerwować.</p>
                </div>
            `;
      return;
    }

    visitsList.innerHTML = response.visits
      .map(
        (visit) => `
            <div class="visit-card">
                <div class="visit-header">
                    <div class="visit-date">${formatDateTime(visit.dateStart)}</div>
                    <button class="btn-danger btn-small" onclick="cancelVisit(${visit.visitId})">Anuluj</button>
                </div>
                <div class="visit-info">
                    <strong>ID Wizyty:</strong> ${visit.visitId}
                </div>
                <div class="visit-info">
                    <strong>Lekarz ID:</strong> ${visit.doctorId}
                </div>
                <div class="visit-info">
                    <strong>Zakończenie:</strong> ${formatDateTime(visit.dateEnd)}
                </div>
            </div>
        `,
      )
      .join("");
  } catch (error) {
    const visitsList = document.getElementById("visitsList");
    if (error.message && error.message.includes("no.entries")) {
      visitsList.innerHTML = `
                <div class="empty-state">
                    <h3>Brak zaplanowanych wizyt</h3>
                    <p>Nie masz jeszcze żadnych wizyt. Przejdź do zakładki "Nowa wizyta", aby zarezerwować.</p>
                </div>
             `;
    } else {
      visitsList.innerHTML = `
                <div class="alert alert-error">Błąd ładowania wizyt: ${error.message}</div>
            `;
    }
  }
}

async function cancelVisit(visitId) {
  if (!confirm("Czy na pewno chcesz anulować tę wizytę?")) return;

  try {
    await apiCall(`/visits/cancel/${visitId}`, "DELETE", null, true);
    loadVisits();
  } catch (error) {
    alert("Błąd anulowania wizyty: " + error.message);
  }
}

async function loadDoctors() {
  try {
    const response = await apiCall("/doctors/list", "POST", null, true);
    const select = document.getElementById("visitDoctor");

    select.innerHTML = '<option value="">-- Wybierz lekarza --</option>';
    response.doctors.forEach((doctor) => {
      select.innerHTML += `
                <option value="${doctor.id}">
                    ${doctor.id} - ${doctor.specialization} (Nr: ${doctor.jobIdNumber})
                </option>
            `;
    });
  } catch (error) {
    showAlert(
      "newVisitAlert",
      "Błąd ładowania lekarzy: " + error.message,
      "error",
    );
  }
}

document
  .getElementById("newVisitForm")
  .addEventListener("submit", async (e) => {
    e.preventDefault();

    const date = document.getElementById("visitDate").value;
    const timeStart = document.getElementById("visitTimeStart").value;
    const timeEnd = document.getElementById("visitTimeEnd").value;

    const data = {
      patientId: currentUser.patient.id,
      doctorId: parseInt(document.getElementById("visitDoctor").value),
      dateStart: `${date} ${timeStart}:00`,
      dateEnd: `${date} ${timeEnd}:00`,
    };

    try {
      await apiCall("/visits/reservation", "POST", data, true);
      showAlert(
        "newVisitAlert",
        "Wizyta została zarezerwowana pomyślnie",
        "success",
      );
      document.getElementById("newVisitForm").reset();
      setTimeout(() => {
        document.querySelector('[data-tab="visits"]').click();
      }, 1500);
    } catch (error) {
      showAlert("newVisitAlert", "Błąd rezerwacji: " + error.message, "error");
    }
  });

document.getElementById("visitDate").min = new Date()
  .toISOString()
  .split("T")[0];
