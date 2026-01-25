# Poczekalnia

**Dokumenty:**
- [SRS (Specyfikacja wymagań)](srs.md)
- [Instrukcja wdrożeniowa](deployment_instruction.md)

## Spis treści

- [O projekcie](#o-projekcie)
- [Zespół](#zespół)
- [Funkcjonalności](#funkcjonalności)
- [Technologie](#technologie)
- [Architektura](#architektura)
- [API](#api)
- [Testy](#testy)

## O projekcie

**Poczekalnia** to system do zarządzania wizytami medycznymi, umożliwiający:
- Sprawną rezerwację terminów u lekarzy
- Zarządzanie profilem pacjenta i lekarza
- Przeglądanie dostępnych terminów
- Rezerwację i anulowanie wizyt

### Cel projektu
Usprawnienie kolejek do wizyt u lekarza poprzez cyfryzację procesu rezerwacji.

## Zespół

| Rola | Osoba |
|------|-------|
| Frontend | Oskar Chybowski |
| Backend | Kacper Goch |
| Dokumentacja | Kacper Goch, Oskar Chybowski |


## Funkcjonalności

### Autoryzacja i bezpieczeństwo
- Rejestracja pacjentów i lekarzy
- Logowanie z JWT tokenami
- Bezpieczne hashowanie haseł (bcrypt)
- Autoryzacja oparta na rolach (PATIENT, DOCTOR)
- Spring Security + OAuth2

### Zarządzanie profilem
- Aktualizacja danych kontaktowych (email, telefon)
- Zmiana hasła z weryfikacją
- Pobieranie szczegółów użytkownika

### Wizyty
- Przeglądanie listy lekarzy i specjalizacji
- Rezerwacja wizyt
- Anulowanie wizyt
- Przeglądanie zaplanowanych wizyt (pacjent/lekarz)
- Filtrowanie wizyt po dniu

## Technologie

### Backend
- Java 21
- Spring Boot 3.4.3
- Spring Data JPA
- Spring Security
- H2
- Docker
- JWT (jjwt 0.12.6)
- ModelMapper 3.2.0
- Jakarta Validation
- Lombok 1.18.32

### Narzędzia
- JUnit 5 - testy jednostkowe
- Mockito - mockowanie
- Gradle - build tool
- Docker Compose - orkiestracja

### Frontend
- Statyczna aplikacja Web (HTML/CSS/JavaScript) w folderze `Web/`
- Frontend jest uruchamiany jako osobny serwer HTTP przez **Caddy**
- Może być skonteneryzowany przez **Docker** (obraz w `Web/Dockerfile`)

## Architektura

System oparty na architekturze warstwowej:

### Warstwa API
- AuthController - rejestracja, logowanie
- UserController - zarządzanie profilem
- VisitController - rezerwacje wizyt
- PatientController - operacje pacjenta
- DoctorController - operacje lekarza

### Warstwa Serwisów
- UserService - logika użytkowników
- VisitService - rezerwacje
- PatientService - zarządzanie pacjentami
- DoctorService - zarządzanie lekarzami

### Warstwa Repozytoriów
- UserRepository
- PatientRepository
- DoctorRepository
- VisitRepository
- RoleRepository


## API


### Endpointy

#### Autoryzacja `/api/auth`
```http
POST /api/auth/login
POST /api/auth/register/patient
POST /api/auth/register/doctor
GET  /api/auth/me
```

#### Użytkownik `/api/user`
```http
GET    /api/user/list/{id}
PATCH  /api/user/update/account-details
PATCH  /api/user/update/password
```

#### Pacjent `/api/patients`
```http
GET  /api/patients/{id}
POST /api/patients/list
```

#### Lekarz `/api/doctors`
```http
GET  /api/doctors/{id}
POST /api/doctors/list
```

#### Wizyty `/api/visits`
```http
POST   /api/visits/reservation
DELETE /api/visits/cancel/{id}
POST   /api/visits/list
GET    /api/visits/list/patient/{id}
GET    /api/visits/list/doctor/{id}
```


## Testy

### Pokrycie testami

**Serwisy:**
- UserService - zarządzanie użytkownikami (aktualizacja danych, zmiana hasła)
- PatientService - zarządzanie pacjentami (lista, pobieranie)
- DoctorService - zarządzanie lekarzami (lista, pobieranie)
- VisitService - zarządzanie wizytami (rezerwacja, anulowanie, lista wizyt)

**Kontrolery:**
- AuthController - rejestracja i logowanie
- UserController - zarządzanie profilem
- PatientController - operacje pacjenta
- DoctorController - operacje lekarza
- VisitController - zarządzanie wizytami (rezerwacja, anulowanie)

## Struktura projektu

```
poczekalnia/
├── src/
│   ├── main/
│   │   ├── java/org/qms/
│   │   │   ├── api/              # Kontrolery REST
│   │   │   ├── config/           # Konfiguracja Spring
│   │   │   ├── exception/        # Obsługa wyjątków
│   │   │   ├── model/            # Encje JPA
│   │   │   ├── pojo/             # DTO (Request/Response)
│   │   │   ├── repositories/     # Repozytoria JPA
│   │   │   ├── security/         # JWT, Spring Security
│   │   │   └── services/         # Logika biznesowa
│   │   └── resources/
│   │       ├── application.yml   # Konfiguracja aplikacji
│   │       └── data.sql          # Dane inicjalizacyjne
│   └── test/
│       └── java/org/qms/
│           ├── api/              # Testy kontrolerów
│           └── services/         # Testy serwisów
├── docker-compose.yml           # Orkiestracja Docker
├── build.gradle                 # Konfiguracja Gradle
└── README.md
```

## Bezpieczeństwo

- Hasła hashowane przez bcrypt
- Autoryzacja przez JWT tokeny
- Spring Security z OAuth2
- Walidacja danych wejściowych (Jakarta Validation)
- CORS skonfigurowany
- Role-based access control (PATIENT, DOCTOR)
- Global exception handling

