# Dokumentacja projektu

Temat: Poczekalnia

Autorzy: Oskar Chybowski, Kacper Goch

## 1. Spis Treści

2. Wprowadzenie
    1. Cel dokumentacji
    2. Przeznaczenie dokumentacji
    3. Opis organizacji
    4. Analiza SWOT

3. Specyfikacja wymagań
    1. Charakterystyka ogólna
    2. Wymagania funkcjonalne
    3. Wymagania niefunkcjonalne
    4. Diagramy przypadków użycia

4. Ryzyko
    1. Lista czynników ryzyka
    2. Ocena ryzyka

5. Projekt Techniczny
    1. Opis architektury systemu
    2. Technologie implementacji systemu
    3. Endpointy API
    4. Diagramy UML
    5. Projekt interfejsu użytkownika

## 2. Wprowadzenie

### 2.1 Cel dokumentacji
Nadanie kontekstu biznesowego i technicznego oraz zawarcie kontraktu, który definiuje jasny podział ról, czas realizacji i złożoność projektu.

### 2.2 Przeznaczenie dokumentacji

Powstaje ona dla:
- zespołu tworzącego projektu
- interesariuszy

Ma ona pomóc w zrozumieniu postępów i celu pracy członków zespołu.

### 2.3 Opis organizacji
Jest to projekt skierowany dla placówek medycznych zlokalizowanych w Polsce.
Taka organizacja oferuje dostęp do zbioru specjalistów zajmujących się problemami zgłoszonymi przez pacjentów. Cały proces takiego wsparcia składa się z:
- zgłoszenia chęci rezerwacji wizyty
- rezerwacji wizyty
- odbycia wizyty we wskazanym terminie
- ewentualna następna rezerwacja terminu

### 2.4 Analiza SWOT

**Mocne strony:**
- Prosty interfejs użytkownika
- Dedykowane rozwiązanie dla polskich placówek medycznych
- Bezpieczna autoryzacja JWT
- Architektura warstwowa ułatwiająca rozwój

**Słabe strony:**
- Ograniczona funkcjonalność w porównaniu do zaawansowanych systemów medycznych
- Brak integracji z systemami elektronicznej dokumentacji medycznej
- Brak systemu powiadomień (SMS, Push)

**Możliwości:**
- Rosnący popyt na cyfryzację służby zdrowia w Polsce
- Możliwość rozszerzenia o dodatkowe funkcjonalności w przyszłości (powiadomienia, historia wizyt)
- Potencjał współpracy z większymi placówkami medycznymi

**Zagrożenia:**
- Konkurencja ze strony istniejących rozwiązań na rynku
- Zmiany w przepisach dotyczących ochrony danych medycznych
- Problemy techniczne mogące wpłynąć na dostępność systemu

## 3. Specyfikacja wymagań

### 3.1 Charakterystyka ogólna

Poczekalnia to gotowy system rezerwacji wizyt pacjentów z danymi specjalistami.

### 3.2 Wymagania funkcjonalne

#### 3.2.1 - Rejestracja i autoryzacja użytkownika
- System umożliwia rejestrację nowego konta pacjenta i lekarza
- Wymagane dane dla pacjenta: imię, nazwisko, PESEL, numer telefonu, adres e-mail, hasło i role
- Wymagane dane dla lekarza: imię, nazwisko, PESEL, numer telefonu, adres e-mail, hasło, role i specjalizacja
- System weryfikuje poprawność wprowadzonych danych (walidacja email, PESEL, numeru telefonu)
- System zabezpiecza hasła poprzez bcrypt hashing
- System generuje tokeny JWT do autoryzacji użytkowników

#### 3.2.2 - Logowanie i zarządzanie sesją
- System umożliwia logowanie zarejestrowanych użytkowników
- Logowanie za pomocą nazwy użytkownika i hasła
- System generuje JWT token z czasem wygaśnięcia
- System zabezpiecza przed nieautoryzowanym dostępem poprzez Spring Security
- Endpointy zabezpieczone przez @PreAuthorize z weryfikacją ról (PATIENT, DOCTOR)

#### 3.2.3 - Zarządzanie profilem użytkownika
- System umożliwia pobranie szczegółów profilu użytkownika
- Użytkownik może aktualizować swoje dane kontaktowe (email, telefon)
- Użytkownik może zmienić hasło (wymagana weryfikacja obecnego hasła)

#### 3.2.4 - Zarządzanie wizytami
- System wyświetla listę dostępnych lekarzy z ich specjalizacjami
- System pokazuje dostępne terminy dla wybranego specjalisty
- Pacjent może zarezerwować wybrany termin
- System potwierdza rezerwację wizyty
- Pacjent może anulować zarezerwowaną wizytę
- System usuwa anulowaną wizytę z bazy danych
- Pacjent może przeglądać swoje zaplanowane wizyty
- Lekarz może przeglądać swoje zaplanowane wizyty
- System umożliwia przeglądanie wizyt dla konkretnego dnia

#### 3.2.5 - Panel lekarza
- Lekarz może przeglądać listę swoich wizyt
- System wyświetla szczegóły pacjenta dla zaplanowanych wizyt
- Lekarz ma dostęp do informacji kontaktowych pacjentów

#### 3.2.6 - Panel pacjenta
- Pacjent może przeglądać listę swoich wizyt
- System wyświetla szczegóły lekarza i terminu wizyty
- Pacjent może zarządzać swoimi danymi osobowymi


### 3.3 Wymagania niefunkcjonalne

#### 3.3.1 Wydajność
- System obsługuje jednoczesne połączenia wielu użytkowników
- Czas odpowiedzi API nie przekracza 3 sekund dla standardowych operacji
- Baza danych PostgreSQL zoptymalizowana pod kątem szybkich zapytań

#### 3.3.2 Bezpieczeństwo
- Hasła użytkowników przechowywane w formie zaszyfrowanej (bcrypt)
- Wszystkie wrażliwe endpointy zabezpieczone JWT tokenami
- Autoryzacja oparta na rolach (ROLE_PATIENT, ROLE_DOCTOR)
- Spring Security z konfiguracją OAuth2 Resource Server
- CORS skonfigurowany dla bezpiecznej komunikacji z frontendem
- Walidacja danych wejściowych przez Jakarta Validation

#### 3.3.3 Dostępność
- System uruchamiany w kontenerach Docker dla łatwego wdrożenia
- PostgreSQL jako stabilna baza danych relacyjna
- Docker Compose do orkiestracji środowiska developerskiego
- System dostępny przez REST API

#### 3.3.4 Użyteczność
- REST API zgodne z standardami RESTful
- Jasna struktura endpointów (/api/auth, /api/user, /api/visit, etc.)
- Komunikaty błędów w jednolitym formacie JSON
- Obsługa wyjątków przez GlobalExceptionHandler

#### 3.3.5 Niezawodność
- Logowanie błędów przez SLF4J/Logback
- Transakcje bazodanowe dla zapewnienia spójności danych
- Obsługa wyjątków przez GlobalExceptionHandler

#### 3.3.6 Skalowalność
- Architektura wielowarstwowa (Controller -> Service -> Repository)
- Separation of concerns między komponentami
- Możliwość łatwego dodawania nowych funkcjonalności
- Dependency Injection przez Spring Framework

#### 3.3.7 Testowalność
- Kompletne testy jednostkowe dla serwisów
- Testy integracyjne dla kontrolerów
- Mockito do izolacji zależności w testach
- JUnit 5 jako framework testowy
- Pokrycie testami kluczowych funkcjonalności (auth, visits, user management)

### 3.4 Diagramy przypadków użycia

## 4. Ryzyko

### 4.1 Lista czynników ryzyka

#### 4.1.1 Problemy z bezpieczeństwem danych
- Prawdopodobieństwo: Niskie
- Wpływ: Bardzo wysoki
- Opis: Naruszenie bezpieczeństwa może prowadzić do wycieku danych pacjentów

#### 4.1.2 Niedostępność systemu
- Prawdopodobieństwo: Średnie
- Wpływ: Wysoki
- Opis: Awarie serwera mogą uniemożliwić korzystanie z systemu

#### 4.1.3 Błędy w funkcjonalności rezerwacji
- Prawdopodobieństwo: Niskie
- Wpływ: Średni
- Opis: Błędy mogą prowadzić do podwójnych rezerwacji lub utraconych terminów

### 4.2 Ocena ryzyka

Ogólny poziom ryzyka projektu oceniany jest jako **niski do średniego**. Kluczowe jest regularne testowanie bezpieczeństwa systemu i zapewnienie stabilności środowiska produkcyjnego.

## 5. Projekt techniczny

### 5.1 Opis architektury systemu

System oparty jest na architekturze warstwowej (layered architecture) z wyraźnym podziałem odpowiedzialności:

#### Warstwa API (Controllers)
- `AuthController` - rejestracja, logowanie, zarządzanie tokenami JWT
- `UserController` - zarządzanie profilem użytkownika (aktualizacja danych, zmiana hasła)
- `PatientController` - operacje specyficzne dla pacjentów
- `DoctorController` - operacje specyficzne dla lekarzy
- `VisitController` - zarządzanie wizytami (rezerwacja, przegląd, anulowanie)
- `GlobalExceptionHandler` - centralna obsługa błędów

#### Warstwa Serwisów (Services)
- `UserService` - logika biznesowa użytkowników
- `PatientService` - obsługa pacjentów
- `DoctorService` - obsługa lekarzy
- `VisitService` - logika rezerwacji i zarządzania wizytami
- `UserDetailsServiceImpl` - integracja z Spring Security
- `PatientSecurityService` - bezpieczeństwo pacjentów

#### Warstwa Dostępu do Danych (Repositories)
- `UserRepository` - operacje CRUD dla użytkowników
- `PatientRepository` - operacje CRUD dla pacjentów
- `DoctorRepository` - operacje CRUD dla lekarzy
- `VisitRepository` - operacje CRUD dla wizyt
- `RoleRepository` - zarządzanie rolami użytkowników

#### Warstwa Modelu Danych (Entities)
- `QmsUser` - encja użytkownika
- `Patient` - encja pacjenta (relacja z User)
- `Doctor` - encja lekarza (relacja z User)
- `Visit` - encja wizyty (relacje Patient-Doctor)
- `Role` - role w systemie (PATIENT, DOCTOR)

#### Bezpieczeństwo
- Spring Security z JWT authentication
- `JwtUtils` - generowanie i walidacja tokenów
- `UserDetailsServiceImpl` - integracja z Spring Security
- `AuthEntryPointJwt` - obsługa błędów autoryzacji
- `AuthTokenFilter` - filtr do walidacji JWT w każdym requeście
- `WebSecurityConfig` - konfiguracja Spring Security

#### Konfiguracja
- `BeanConfig` - konfiguracja podstawowych beanów
- `WebConfig` - konfiguracja Web (CORS, etc.)
- `ModelMapperConfig` - mapowanie między DTO a encjami

#### Obsługa Wyjątków
- `GlobalExceptionHandler` - centralna obsługa błędów
- Dedykowane wyjątki: `NotFoundException`, `ExistsException`, `ValidationException`, `NoEntriesException`, `ConversionErrorException`, `QmsException`

### 5.2 Technologie implementacji systemu

#### Backend
- **Java 21** - język programowania
- **Spring Boot 3.4.3** - framework aplikacyjny
- **Spring Data JPA** - warstwa persystencji
- **Spring Security** - bezpieczeństwo i autoryzacja
- **PostgreSQL** - relacyjna baza danych
- **Docker & Docker Compose** - konteneryzacja
- **JWT (jjwt 0.12.6)** - tokeny autoryzacyjne
- **ModelMapper 3.2.0** - mapowanie obiektów
- **Jakarta Validation** - walidacja danych
- **Lombok 1.18.32** - redukcja boilerplate code

#### Dokumentacja i Testy
- **JUnit 5** - framework testowy
- **Mockito** - mockowanie w testach
- **Spring Test** - testy integracyjne

#### Frontend
TODO

### 5.3 Endpointy API

#### Autoryzacja (`/api/auth`)
- `POST /api/auth/login` - logowanie
- `POST /api/auth/register/patient` - rejestracja pacjenta
- `POST /api/auth/register/doctor` - rejestracja lekarza
- `GET /api/auth/me` - pobranie danych zalogowanego użytkownika

#### Użytkownik (`/api/user`)
- `GET /api/user/list/{id}` - pobranie użytkownika po ID
- `PATCH /api/user/update/account-details` - aktualizacja danych (email, telefon)
- `PATCH /api/user/update/password` - zmiana hasła

#### Pacjent (`/api/patients`)
- `POST /api/patients/list` - lista wszystkich pacjentów
- `GET /api/patients/{id}` - pobranie danych pacjenta

#### Lekarz (`/api/doctors`)
- `GET /api/doctors/{id}` - pobranie danych lekarza
- `POST /api/doctors/list` - lista wszystkich lekarzy

#### Wizyty (`/api/visits`)
- `POST /api/visits/reservation` - rezerwacja wizyty
- `DELETE /api/visits/cancel/{id}` - anulowanie wizyty
- `POST /api/visits/list` - wizyty dla konkretnego dnia
- `GET /api/visits/list/patient/{id}` - wizyty pacjenta
- `GET /api/visits/list/doctor/{id}` - wizyty lekarza



### 5.4 Diagramy UML

#### Diagram bazy danych
![database diagram](Resources/database_diagram.png)

**Główne tabele:**
- `qms_user` - użytkownicy systemu
- `patient` - dane pacjentów (relacja 1:1 z user)
- `doctor` - dane lekarzy (relacja 1:1 z user)
- `visit` - wizyty (relacje N:1 z patient i doctor)
- `role` - role użytkowników
- `user_roles` - tabela asocjacyjna (M:N)

#### Diagramy klas
TODO

### 5.5 Projekt interfejsu użytkownika
TODO
