# Instrukcja wdrożeniowa — Poczekalnia

Data: 2026-01-25

Niniejszy dokument opisuje uruchomienie (wdrożenie) rozwiązania **Poczekalnia** w wersji z:
- backendem (Spring Boot)
- frontendem (statyczna strona w `Web/`)
- bazą danych **H2 (in-memory)**

> Uwaga: ponieważ H2 jest uruchomione jako baza **in-memory**, po restarcie aplikacji dane zostaną utracone (dotyczy środowiska dev/demo).

---

## 1. Wymagania

### 1.1 Wariant lokalny (bez Dockera)
- Java 21
- Gradle Wrapper (w repo jest `gradlew` / `gradlew.bat`)
- przeglądarka (Chrome/Firefox)

> Uwaga: w przypadku wariantu bez dockera, trzeba skorzystać z brancha projektu `feature/windows`. Nanosi on poprawki do konfiguracji serwera http pod Windowsa

### 1.2 Wariant Docker
- Docker

---

## 2. Konfiguracja środowiska

### 2.1 Sekret JWT
Backend oczekuje ustawienia zmiennej środowiskowej `JWT_SECRET`.

Ważne:
- sekret musi być poprawnym kluczem zakodowanym w Base64 (wymaganie biblioteki JJWT),
- w przeciwnym razie mogą pojawić się błędy dekodowania (np. `Illegal base64 character: '_'`).

Przykładowy sekret (należy wygenerować własny):

```powershell
# Przykład wygenerowania 32 bajtów i zakodowania ich do Base64
[Convert]::ToBase64String((1..32 | ForEach-Object {Get-Random -Maximum 256}))
```

Ustawienie zmiennej środowiskowej:

```powershell
$env:JWT_SECRET = "<WPROWADŹ_TUTAJ_SEKRET_BASE64>"
```

---

## 3. Uruchomienie backendu

### 3.1 Lokalnie (Windows / PowerShell)

W katalogu projektu:

```powershell
cd C:\Users\Kacper\IdeaProjects\poczekalnia
$env:JWT_SECRET = "<WPROWADŹ_TUTAJ_SEKRET_BASE64>"
.\gradlew.bat bootRun
```

Backend uruchamia się domyślnie na:
- `http://localhost:8080`

### 3.2 Konsola H2
Jeżeli jest włączona (konfiguracja w `application.yml`), dostępna jest pod:
- `http://localhost:8080/h2-console`

Parametry połączenia (z `application.yml`):
- JDBC URL: `jdbc:h2:mem:poczekalnia`
- User: `user`
- Password: `user`

---

## 4. Uruchomienie frontendu (Web)

Frontend jest statyczny i znajduje się w `Web/public`, ale jest uruchamiany jako **osobny serwer HTTP** przez **Caddy** (konfiguracja w `Web/Caddyfile`). Domyślnie komunikuje się z backendem pod:
- `http://localhost:8080/api` (stała `API_URL` w `Web/public/script.js`).

### 4.1 Wariant Docker (zalecany)

```powershell
cd C:\Users\Kacper\IdeaProjects\poczekalnia\Web
docker build -t poczekalnia-web .
docker run --rm -p 8081:80 poczekalnia-web
```

Frontend będzie dostępny pod:
- `http://localhost:8081`

### 4.2 Wariant lokalny (bez Dockera)
Wariant lokalny wymaga uruchomienia serwera HTTP dla plików statycznych (np. Caddy lub inny serwer statyczny).

W repozytorium zastosowano Caddy w obrazie Dockera; poza Dockerem Caddy może zostać uruchomiony analogicznie z plikiem `Web/Caddyfile` (konfiguracja serwuje zasoby z `Web/public`).

Uwaga: uruchamianie frontendu przez bezpośrednie otwarcie pliku HTML (`file://`) może być ograniczone przez polityki bezpieczeństwa przeglądarki (zapytania do API), dlatego preferowany jest serwer HTTP.

---

## 5. Weryfikacja działania (smoke test)

1. Uruchomienie backendu (rozdz. 3).
2. Uruchomienie frontendu (rozdz. 4).
3. Weryfikacja w UI (frontend):
   - rejestracja pacjenta,
   - logowanie,
   - przejście do zakładki „Nowa wizyta”, wybór lekarza i rezerwacja terminu,
   - sprawdzenie zakładki „Moje wizyty”,
   - anulowanie wizyty.

---

## 6. Najczęstsze problemy

### 6.1 Błąd JWT: `Illegal base64 character`
Oznacza, że `JWT_SECRET` nie jest poprawnym Base64.
Rozwiązanie: wygenerowanie sekretu Base64 i ustawienie go jako `JWT_SECRET` (rozdz. 2.1).

### 6.2 Konflikt portów
- Backend używa `8080`.
- Frontend w Dockerze jest uruchamiany z mapowaniem `8081:80`.

Jeśli port jest zajęty, należy zmienić mapowanie portów Dockera.

### 6.3 Dane znikają po restarcie
To oczekiwane przy H2 in-memory. Jeśli wymagana jest trwałość danych, należy przełączyć H2 na tryb plikowy lub użyć zewnętrznej bazy (poza zakresem tej instrukcji).
