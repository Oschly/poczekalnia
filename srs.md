# Specyfikacja wymagań (SRS) — Poczekalnia

**Produkt:** Poczekalnia (system rezerwacji wizyt medycznych)  
**Wersja dokumentu:** 1.0  
**Data:** 2026-01-25  
**Autorzy:** Oskar Chybowski, Kacper Goch  

---

## Spis treści

1. [Wprowadzenie](#1-wprowadzenie)
   1. [Cel](#11-cel)
   2. [Przyjęte konwencje](#12-przyjęte-konwencje)
   3. [Zakres projektu](#13-zakres-projektu)
   4. [Odwołania](#14-odwołania)
2. [Opis ogólny](#2-opis-ogólny)
   1. [Perspektywa produktu](#21-perspektywa-produktu)
   2. [Klasy i charakterystyki użytkowników](#22-klasy-i-charakterystyki-użytkowników)
   3. [Środowisko działania](#23-środowisko-działania)
   4. [Ograniczenia projektowe i wykonawcze](#24-ograniczenia-projektowe-i-wykonawcze)
   5. [Założenia i zależności](#25-założenia-i-zależności)
3. [Funkcjonalności systemu](#3-funkcjonalności-systemu)
   1. [Uwierzytelnianie i autoryzacja](#31-uwierzytelnianie-i-autoryzacja)
   2. [Zarządzanie profilem użytkownika](#32-zarządzanie-profilem-użytkownika)
   3. [Zarządzanie lekarzami](#33-zarządzanie-lekarzami)
   4. [Zarządzanie pacjentami](#34-zarządzanie-pacjentami)
   5. [Zarządzanie wizytami](#35-zarządzanie-wizytami)
   6. [Frontend (Web)](#36-frontend-web)
4. [Wymagania dotyczące danych](#4-wymagania-dotyczące-danych)
   1. [Logiczny model danych](#41-logiczny-model-danych)
   2. [Raporty](#42-raporty)
   3. [Pozyskiwanie, integralność, przechowywanie i usuwanie danych](#43-pozyskiwanie-integralność-przechowywanie-i-usuwanie-danych)
5. [Wymagania dotyczące interfejsu zewnętrznego](#5-wymagania-dotyczące-interfejsu-zewnętrznego)
   1. [Interfejsy użytkownika](#51-interfejsy-użytkownika)
   2. [Interfejsy programowe](#52-interfejsy-programowe)
   3. [Interfejsy sprzętowe](#53-interfejsy-sprzętowe)
   4. [Interfejsy komunikacyjne](#54-interfejsy-komunikacyjne)
6. [Cechy jakości (wymagania niefunkcjonalne)](#6-cechy-jakości-wymagania-niefunkcjonalne)
   1. [Użyteczność](#61-użyteczność)
   2. [Wydajność](#62-wydajność)
   3. [Zabezpieczenia](#63-zabezpieczenia)
   4. [Bezpieczeństwo użytkowania](#64-bezpieczeństwo-użytkowania)
7. [Wymagania internacjonalizacji i lokalizacji](#7-wymagania-internacjonalizacji-i-lokalizacji)
8. [Inne wymagania](#8-inne-wymagania)
9. [Suplement A: Słownictwo](#9-suplement-a-słownictwo)
10. [Suplement B: Modele analityczne](#10-suplement-b-modele-analityczne)

---

## 1. Wprowadzenie

### 1.1 Cel
Dokument SRS opisuje wymagania systemu **Poczekalnia**. Dokument ma służyć jako:
- baza do rozwoju funkcjonalności,
- punkt odniesienia przy testowaniu,
- opis zachowania systemu dla interesariuszy.

System składa się z:
- **Backendu** (REST API w Spring Boot),
- **Frontendu** w folderze `Web/` (statyczne pliki HTML/CSS/JS uruchamiane jako **osobny serwer HTTP**).

### 1.2 Przyjęte konwencje
- Wymagania funkcjonalne są oznaczane jako `FR-<OBSZAR>-NN`.
- Wymagania niefunkcjonalne są oznaczane jako `NFR-<OBSZAR>-NN`.
- Endpointy API zapisano w formacie `METODA /ścieżka`.

### 1.3 Zakres projektu
System umożliwia obsługę procesu rezerwacji wizyt medycznych:
- rejestrację kont pacjentów i lekarzy,
- logowanie i autoryzację przy użyciu JWT,
- zarządzanie profilem użytkownika,
- przegląd lekarzy,
- rezerwację, przegląd oraz anulowanie wizyt.

Frontend (Web) dostarcza prosty panel pacjenta umożliwiający realizację kluczowych czynności z poziomu przeglądarki.

### 1.4 Odwołania
- `readme.md` — opis projektu, lista endpointów.
- `dokumentacja.md` — dokumentacja techniczna i opis frontendu.
- `source.txt` — szablon struktury SRS.
- `src/main/resources/application.yml` — konfiguracja (H2/JPA/JWT).
- `Web/` — katalog frontendu (statyczna aplikacja Web uruchamiana przez Caddy; opcjonalnie skonteneryzowana w Docker).

---

## 2. Opis ogólny

### 2.1 Perspektywa produktu
**Poczekalnia** to aplikacja typu client-server.
- Backend udostępnia REST API do obsługi domeny (użytkownicy, lekarze, pacjenci, wizyty).
- Frontend (Web) jest statyczną aplikacją uruchamianą jako **osobny serwer HTTP** (Caddy), która wywołuje backend przez HTTP.

Architektura backendu jest warstwowa:
- Kontrolery (API) → Serwisy → Repozytoria → Baza danych.

### 2.2 Klasy i charakterystyki użytkowników
- **Pacjent**: rejestruje konto, loguje się, rezerwuje/anuluje wizyty, przegląda swoje wizyty.
- **Lekarz**: loguje się, przegląda swoje wizyty.
- **Administrator techniczny** (utrzymanie): uruchamia aplikację i środowisko (np. Docker), nadzoruje konfigurację.

### 2.3 Środowisko działania
**Backend**:
- Java 21
- Spring Boot 3.4.3
- Spring Data JPA
- Spring Security
- Baza danych: **H2** (in-memory) — `jdbc:h2:mem:poczekalnia`

**Frontend (Web)**:
- HTML/CSS/JavaScript
- Serwer statyczny: **Caddy**
- Frontend działa jako **oddzielny serwer HTTP**; może być uruchomiony lokalnie lub skonteneryzowany przez Docker

### 2.4 Ograniczenia projektowe i wykonawcze
- Brak rozbudowanego panelu administracyjnego (poza zakresem).
- Frontend jest statyczny (bez frameworków SPA) i nie posiada procesu build; jest serwowany jako osobny serwer HTTP.
- JWT secret jest pobierany z `JWT_SECRET` (zmienna środowiskowa) w konfiguracji backendu.

### 2.5 Założenia i zależności
- Klient (Frontend Web jako osobny serwer HTTP lub Postman) wysyła żądania do API po HTTP.
- Endpointy chronione wymagają tokenu JWT w nagłówku `Authorization: Bearer <token>`.
- Backend może inicjalizować dane startowe poprzez `data.sql`.

---

## 3. Funkcjonalności systemu

### 3.1 Uwierzytelnianie i autoryzacja

**FR-AUTH-01 Rejestracja pacjenta**  
System musi umożliwiać rejestrację pacjenta.

**FR-AUTH-02 Rejestracja lekarza**  
System musi umożliwiać rejestrację lekarza (w tym specjalizacji).

**FR-AUTH-03 Logowanie użytkownika**  
System musi umożliwiać logowanie użytkownika na podstawie loginu i hasła.

**FR-AUTH-04 Token JWT**  
Po poprawnym logowaniu system musi zwrócić token JWT umożliwiający autoryzację kolejnych żądań.

**FR-AUTH-05 Dane zalogowanego użytkownika**  
System musi umożliwiać pobranie danych aktualnie zalogowanego użytkownika.

**FR-AUTH-06 Autoryzacja oparta o role**  
System musi ograniczać dostęp do zasobów na podstawie roli (co najmniej: PACJENT, LEKARZ).

### 3.2 Zarządzanie profilem użytkownika

**FR-USER-01 Pobranie użytkownika po ID**  
System musi umożliwiać pobranie danych użytkownika po identyfikatorze.

**FR-USER-02 Aktualizacja danych konta**  
System musi umożliwiać aktualizację danych konta (np. email, telefon) zgodnie z kontraktami API.

**FR-USER-03 Zmiana hasła**  
System musi umożliwiać zmianę hasła po weryfikacji obecnego hasła.

### 3.3 Zarządzanie lekarzami

**FR-DOC-01 Lista lekarzy**  
System musi umożliwiać pobranie listy lekarzy.

**FR-DOC-02 Pobranie lekarza po ID**  
System musi umożliwiać pobranie danych lekarza po identyfikatorze.

### 3.4 Zarządzanie pacjentami

**FR-PAT-01 Lista pacjentów**  
System musi umożliwiać pobranie listy pacjentów.

**FR-PAT-02 Pobranie pacjenta po ID**  
System musi umożliwiać pobranie danych pacjenta po identyfikatorze.

### 3.5 Zarządzanie wizytami

**FR-VIS-01 Rezerwacja wizyty**  
System musi umożliwiać pacjentowi rezerwację wizyty u lekarza na wybrany termin.

**FR-VIS-02 Anulowanie wizyty**  
System musi umożliwiać anulowanie wizyty.

**FR-VIS-03 Przegląd wizyt pacjenta**  
System musi umożliwiać pobranie listy wizyt pacjenta.

**FR-VIS-04 Przegląd wizyt lekarza**  
System musi umożliwiać pobranie listy wizyt lekarza.

**FR-VIS-05 Wizyty dla dnia**  
System musi umożliwiać pobranie listy wizyt dla wskazanego dnia.

### 3.6 Frontend (Web)

**FR-WEB-01 Logowanie w panelu pacjenta**  
Frontend musi umożliwiać pacjentowi logowanie z użyciem loginu i hasła.

**FR-WEB-02 Rejestracja pacjenta w panelu**  
Frontend musi umożliwiać rejestrację pacjenta przez formularz.

**FR-WEB-03 Obsługa JWT po stronie klienta**  
Frontend musi przechowywać token JWT w pamięci aplikacji i dołączać go do żądań wymagających autoryzacji.

**FR-WEB-04 Podgląd danych pacjenta**  
Frontend musi wyświetlać podstawowe dane pacjenta po zalogowaniu.

**FR-WEB-05 Lista wizyt pacjenta**  
Frontend musi wyświetlać listę wizyt pacjenta.

**FR-WEB-06 Rezerwacja wizyty**  
Frontend musi umożliwiać rezerwację wizyty przez formularz (wybór lekarza oraz data/godziny).

**FR-WEB-07 Anulowanie wizyty**  
Frontend musi umożliwiać anulowanie wizyty.

---

## 4. Wymagania dotyczące danych

### 4.1 Logiczny model danych
System operuje na encjach domenowych (na poziomie pojęciowym):
- **Użytkownik** (konto: username, hasło, email, telefon, dane osobowe)
- **Rola** (np. PATIENT, DOCTOR) oraz relacja M:N użytkownik–role
- **Pacjent** (powiązany z użytkownikiem)
- **Lekarz** (powiązany z użytkownikiem; zawiera m.in. specjalizację / identyfikator pracy)
- **Wizyta** (powiązanie pacjent–lekarz z terminem)

### 4.2 Raporty
Na ten moment system nie definiuje dedykowanych raportów generowanych cyklicznie. Dane są udostępniane przez endpointy API.

### 4.3 Pozyskiwanie, integralność, przechowywanie i usuwanie danych
- Dane pozyskiwane są z żądań HTTP (JSON) oraz opcjonalnie z `data.sql`.
- Hasła muszą być przechowywane w postaci zahashowanej (bcrypt).
- W środowisku developerskim dane mogą być nietrwałe (H2 in-memory, `ddl-auto: create-drop`).
- System powinien zapewniać integralność relacji (np. wizyta bez lekarza/pacjenta nie jest dopuszczalna).

---

## 5. Wymagania dotyczące interfejsu zewnętrznego

### 5.1 Interfejsy użytkownika
Frontend (Web) udostępnia:
- ekran logowania,
- ekran rejestracji pacjenta,
- panel pacjenta z zakładkami: moje dane / moje wizyty / nowa wizyta.

### 5.2 Interfejsy programowe
Backend udostępnia REST API. Minimalny zestaw endpointów:

**Autoryzacja** (`/api/auth`):
- `POST /api/auth/login`
- `POST /api/auth/register/patient`
- `POST /api/auth/register/doctor`
- `GET /api/auth/me`

**Użytkownik** (`/api/user`):
- `GET /api/user/list/{id}`
- `PATCH /api/user/update/account-details`
- `PATCH /api/user/update/password`

**Pacjent** (`/api/patients`):
- `GET /api/patients/{id}`
- `POST /api/patients/list`

**Lekarz** (`/api/doctors`):
- `GET /api/doctors/{id}`
- `POST /api/doctors/list`

**Wizyty** (`/api/visits`):
- `POST /api/visits/reservation`
- `DELETE /api/visits/cancel/{id}`
- `POST /api/visits/list`
- `GET /api/visits/list/patient/{id}`
- `GET /api/visits/list/doctor/{id}`

Frontend komunikuje się z backendem przez `fetch()` i oczekuje JSON.

### 5.3 Interfejsy sprzętowe
Brak specjalnych wymagań sprzętowych (system działa na standardowym komputerze/serwerze uruchamiającym JVM i przeglądarkę).

### 5.4 Interfejsy komunikacyjne
- HTTP/HTTPS (lokalnie HTTP).
- JSON jako format wymiany danych.

---

## 6. Cechy jakości (wymagania niefunkcjonalne)

### 6.1 Użyteczność
**NFR-USA-01 Prostota UI**  
Frontend powinien umożliwiać wykonanie podstawowych operacji (logowanie, rezerwacja wizyty) w sposób czytelny i zrozumiały.

### 6.2 Wydajność
**NFR-PERF-01 Czas odpowiedzi API**  
Czas odpowiedzi API nie powinien przekraczać 3 sekund dla standardowych operacji w środowisku developerskim.

### 6.3 Zabezpieczenia
**NFR-SEC-01 JWT dla zasobów chronionych**  
Zasoby wymagające autoryzacji muszą być zabezpieczone tokenem JWT.

**NFR-SEC-02 Hashowanie haseł**  
Hasła użytkowników muszą być hashowane (bcrypt).

**NFR-SEC-03 Walidacja danych**  
Dane wejściowe powinny podlegać walidacji (np. email, PESEL, telefon) zgodnie z regułami systemu.

### 6.4 Bezpieczeństwo użytkowania
**NFR-SAFE-01 Spójne komunikaty błędów**  
System powinien zwracać spójne błędy w formacie JSON oraz nie ujawniać wrażliwych danych.

---

## 7. Wymagania internacjonalizacji i lokalizacji
System jest przygotowany pod język polski (UI i komunikaty). Internacjonalizacja nie jest wymaganiem w tej wersji.

---

## 8. Inne wymagania
- Konfiguracja sekretu JWT jest realizowana przez zmienną środowiskową `JWT_SECRET`.
- Umożliwienie uruchomienia frontendu przez Docker (Caddy) jest wymaganiem ułatwiającym instalację.

---

## 9. Suplement A: Słownictwo
- **Pacjent** — użytkownik rezerwujący wizyty.
- **Lekarz** — użytkownik realizujący wizyty.
- **Wizyta** — termin spotkania pacjenta z lekarzem.
- **JWT** — token autoryzacyjny.
- **RBAC** — autoryzacja oparta o role.
- **H2** — wbudowana baza danych (in-memory) dla środowiska dev/test.

---

## 10. Suplement B: Modele analityczne
- Diagramy przypadków użycia — TODO.
- Diagram bazy danych — TODO (może zostać uzupełniony na podstawie encji JPA).

### Diagramy przepływów (Resources)

#### Logowanie
![Diagram logowania](Resources/login_flow.png)

#### Rejestracja użytkownika
![Diagram rejestracji użytkownika](Resources/user_registration_flow.png)

#### Rezerwacja wizyty
![Diagram rezerwacji wizyty](Resources/visit_reservation_flow.png)
