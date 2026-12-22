# ProjektTO – system zarządzania przychodnią

ProjektTO to aplikacja do zarządzania danymi przychodni z interfejsem graficznym (JavaFX) i REST API. W aktualnej wersji (`Milestone2`) udostępnia operacje na czterech zasobach: lekarzach, pacjentach, gabinetach i dyżurach.

Po uruchomieniu otwiera się okno aplikacji desktopowej, a równolegle działa REST API. Z API można korzystać przez Swagger UI, `curl` lub dowolnego klienta HTTP (np. Postman).

## Technologie

- Java 21
- Spring Boot 4
- JavaFX 21 (FXML) – interfejs graficzny
- Spring Web – kontrolery REST
- Spring Data JPA / Hibernate
- SQLite – baza danych zapisywana w pliku `clinic.db`
- Jakarta Validation – walidacja danych wejściowych
- springdoc-openapi – dokumentacja Swagger UI
- JUnit, Mockito i MockMvc – testy

## Uruchomienie

Wymagane jest JDK 21 oraz środowisko graficzne (aplikacja otwiera okno).

### Wariant A – uruchomienie z wrapperem Gradle

W katalogu głównym projektu wykonaj:

```bash
./gradlew bootRun
```

Na Windows:

```bat
gradlew.bat bootRun
```

### Wariant B – lokalnie z zainstalowanym Gradle

```bash
gradle bootRun
```

Po uruchomieniu otworzy się okno „System zarządzania przychodnią”, a API będzie dostępne pod adresem `http://localhost:8080`. Zamknięcie okna kończy działanie aplikacji, w tym API.

## Interfejs graficzny

Okno aplikacji zawiera cztery zakładki:

| Zakładka | Dostępne operacje |
|---|---|
| Dyżury | dodawanie, lista, szczegóły, usuwanie |
| Lekarze | dodawanie, lista, szczegóły wraz z dyżurami, usuwanie |
| Gabinety | dodawanie, lista, szczegóły wraz z dyżurami, usuwanie |
| Pacjenci | dodawanie, lista, szczegóły, usuwanie |

Przy dodawaniu dyżuru wybiera się lekarza i gabinet z list, datę z kalendarza oraz wpisuje godziny w formacie `HH:mm` (domyślnie dzisiejsza data i `08:00`–`16:00`). Usunięcie rekordu wymaga potwierdzenia. Przycisk **Odśwież** pobiera aktualne dane, np. po zmianach wykonanych przez API.

## Dokumentacja API

Po uruchomieniu aplikacji otwórz:

- Swagger UI: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- Specyfikacja OpenAPI: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

Swagger UI pozwala wybrać endpoint, użyć **Try it out**, wpisać parametry lub JSON i wykonać żądanie bezpośrednio z przeglądarki.

## Dostępne przypadki użycia

Każdy z czterech zasobów udostępnia cztery operacje: pobranie listy, pobranie elementu po ID, dodanie elementu i usunięcie elementu. Dla lekarzy i gabinetów można dodatkowo pobrać ich dyżury.

| Zasób | Lista | Szczegóły | Dodawanie | Usuwanie |
|---|---|---|---|---|
| Lekarze | `GET /api/doctors` | `GET /api/doctors/{id}` | `POST /api/doctors` | `DELETE /api/doctors/{id}` |
| Pacjenci | `GET /api/patients` | `GET /api/patients/{id}` | `POST /api/patients` | `DELETE /api/patients/{id}` |
| Gabinety | `GET /api/rooms` | `GET /api/rooms/{id}` | `POST /api/rooms` | `DELETE /api/rooms/{id}` |
| Dyżury | `GET /api/shifts` | `GET /api/shifts/{id}` | `POST /api/shifts` | `DELETE /api/shifts/{id}` |

### 1. Lekarze

**Model danych:** `id`, `firstName`, `lastName`, `pwzNumber`, `specialization`.

Dozwolone wartości `specialization`:

- `CARDIOLOGY`
- `DERMATOLOGY`
- `NEUROLOGY`
- `ORTHOPEDICS`
- `PEDIATRICS`

#### UC-L1 – wyświetlenie wszystkich lekarzy

```bash
curl http://localhost:8080/api/doctors
```

Zwraca listę lekarzy w formacie JSON. Jeśli baza nie zawiera lekarzy, zwracana jest pusta lista `[]`.

![Lista lekarzy](readme-screens/show-doctors.png)

#### UC-L2 – wyświetlenie lekarza o wskazanym ID

```bash
curl http://localhost:8080/api/doctors/1
```

Zwraca dane lekarza o ID `1` wraz z listą jego dyżurów (`shifts`). Jeśli rekord nie istnieje, API zwraca `404 Not Found`.

![Szczegóły lekarza](readme-screens/show-specific-doctor.png)

#### UC-L3 – dodanie lekarza

```bash
curl -i -X POST http://localhost:8080/api/doctors \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Jan",
    "lastName": "Kowalski",
    "pwzNumber": "5425740",
    "specialization": "CARDIOLOGY"
  }'
```

Prawidłowe dodanie zwraca `201 Created` oraz utworzony obiekt JSON. Numer PWZ jest przycinany z białych znaków i walidowany: musi składać się z siedmiu cyfr, nie może zaczynać się od zera i musi przejść kontrolę cyfry kontrolnej. Numer PWZ nie może się powtarzać.

![Dodawanie lekarza](readme-screens/add-doctor.png)

#### UC-L4 – usunięcie lekarza

```bash
curl -i -X DELETE http://localhost:8080/api/doctors/1
```

Pomyślne usunięcie zwraca `204 No Content`. Dla nieistniejącego ID zwracane jest `404 Not Found`. Lekarza z przypisanymi dyżurami nie można usunąć (`409 Conflict`).

![Usuwanie lekarza](readme-screens/delete-doctor.png)

#### UC-L5 – wyświetlenie dyżurów lekarza

```bash
curl http://localhost:8080/api/doctors/1/shifts
```

Zwraca dyżury lekarza posortowane po dacie i godzinie rozpoczęcia. Dla nieistniejącego lekarza zwracane jest `404 Not Found`.
![Szczegóły lekarza](readme-screens/show-specific-doctor.png)

### 2. Pacjenci

**Model danych:** `id`, `firstName`, `lastName`, `pesel`.

#### UC-P1 – wyświetlenie wszystkich pacjentów

```bash
curl http://localhost:8080/api/patients
```

Zwraca listę pacjentów lub pustą listę `[]`.

![Lista pacjentów](readme-screens/show-patients.png)

#### UC-P2 – wyświetlenie pacjenta o wskazanym ID

```bash
curl http://localhost:8080/api/patients/1
```

Zwraca pacjenta o podanym ID. Jeśli pacjent nie istnieje, API zwraca `404 Not Found`.

![Szczegóły pacjenta](readme-screens/show-specific-patient.png)

#### UC-P3 – dodanie pacjenta

```bash
curl -i -X POST http://localhost:8080/api/patients \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Anna",
    "lastName": "Nowak",
    "pesel": "44051401458"
  }'
```

Prawidłowe dodanie zwraca `201 Created` i zapisany obiekt. PESEL jest przycinany z białych znaków, musi zawierać dokładnie 11 cyfr, mieć poprawną cyfrę kontrolną oraz kodować istniejącą datę urodzenia, która nie jest z przyszłości. PESEL musi być unikalny.

![Dodawanie pacjenta](readme-screens/add-patient.png)

#### UC-P4 – usunięcie pacjenta

```bash
curl -i -X DELETE http://localhost:8080/api/patients/1
```

Pomyślne usunięcie zwraca `204 No Content`. Jeśli pacjent o takim ID nie istnieje, zwracane jest `404 Not Found`.

![Usuwanie pacjenta](readme-screens/delete-patient.png)

### 3. Gabinety

**Model danych:** `id`, `roomNumber`.

#### UC-G1 – wyświetlenie wszystkich gabinetów

```bash
curl http://localhost:8080/api/rooms
```

Zwraca listę gabinetów lub pustą listę `[]`.

![Lista gabinetów](readme-screens/show-rooms.png)

#### UC-G2 – wyświetlenie gabinetu o wskazanym ID

```bash
curl http://localhost:8080/api/rooms/1
```

Zwraca gabinet o podanym ID wraz z listą dyżurów w nim (`shifts`). Jeśli rekord nie istnieje, API zwraca `404 Not Found`.

![Szczegóły gabinetu](readme-screens/show-specific-room.png)

#### UC-G3 – dodanie gabinetu

```bash
curl -i -X POST http://localhost:8080/api/rooms \
  -H "Content-Type: application/json" \
  -d '{
    "roomNumber": "A-12"
  }'
```

Prawidłowe dodanie zwraca `201 Created` i zapisany obiekt. Numer gabinetu jest przycinany z białych znaków, jest wymagany i musi być unikalny.

![Dodawanie gabinetu](readme-screens/add-room.png)

#### UC-G4 – usunięcie gabinetu

```bash
curl -i -X DELETE http://localhost:8080/api/rooms/1
```

Pomyślne usunięcie zwraca `204 No Content`. Jeśli gabinet o takim ID nie istnieje, zwracane jest `404 Not Found`. Gabinetu z przypisanymi dyżurami nie można usunąć (`409 Conflict`).

![Usuwanie gabinetu](readme-screens/delete-room.png)

#### UC-G5 – wyświetlenie dyżurów w gabinecie

```bash
curl http://localhost:8080/api/rooms/1/shifts
```

Zwraca dyżury w gabinecie posortowane po dacie i godzinie rozpoczęcia. Dla nieistniejącego gabinetu zwracane jest `404 Not Found`.
![Szczegóły gabinetu](readme-screens/show-specific-room.png)

### 4. Dyżury

**Model danych:** `id`, `doctor`, `room`, `date`, `startTime`, `endTime`. Przy dodawaniu zamiast obiektów `doctor` i `room` podaje się `doctorId` i `roomId`.

#### UC-D1 – wyświetlenie wszystkich dyżurów

```bash
curl http://localhost:8080/api/shifts
```

Zwraca listę dyżurów posortowaną po dacie i godzinie rozpoczęcia lub pustą listę `[]`.
![Wyświetlanie_dyżurów](readme-screens/show-shifts.png)

#### UC-D2 – wyświetlenie dyżuru o wskazanym ID

```bash
curl http://localhost:8080/api/shifts/1
```

Zwraca dyżur wraz z danymi lekarza i gabinetu. Jeśli rekord nie istnieje, API zwraca `404 Not Found`.

![Szczegóły dyżuru](readme-screens/show-specific-shift.png)

#### UC-D3 – dodanie dyżuru

```bash
curl -i -X POST http://localhost:8080/api/shifts \
  -H "Content-Type: application/json" \
  -d '{
    "doctorId": 1,
    "roomId": 1,
    "date": "2027-01-15",
    "startTime": "08:00",
    "endTime": "16:00"
  }'
```

Prawidłowe dodanie zwraca `201 Created` i zapisany obiekt. Obowiązują następujące reguły:

- wszystkie pola są wymagane,
- lekarz i gabinet muszą istnieć (inaczej `404 Not Found`),
- godzina rozpoczęcia musi być wcześniejsza niż godzina zakończenia (inaczej `400 Bad Request`), więc dyżur nie może przechodzić przez północ,
- lekarz ani gabinet nie mogą mieć w tym dniu dyżuru nakładającego się czasowo (inaczej `409 Conflict`); dyżury stykające się, np. `08:00`–`12:00` i `12:00`–`16:00`, są dozwolone.

![Dodawanie dyżuru](readme-screens/add-shift.png)

#### UC-D4 – usunięcie dyżuru

```bash
curl -i -X DELETE http://localhost:8080/api/shifts/1
```

Pomyślne usunięcie zwraca `204 No Content`. Jeśli dyżur o takim ID nie istnieje, zwracane jest `404 Not Found`.

![Usuwanie dyżuru](readme-screens/delete-shift.png)

## Przykładowy przebieg – pełne zarządzanie rekordem

Poniższy przykład pokazuje typowy scenariusz dla gabinetu: dodanie, odczyt, pobranie listy i usunięcie. ID nowego rekordu jest generowane przez bazę danych – należy użyć `id` zwróconego w odpowiedzi `POST`.

```bash
# 1. Dodanie gabinetu
curl -i -X POST http://localhost:8080/api/rooms \
  -H "Content-Type: application/json" \
  -d '{"roomNumber":"A-12"}'

# 2. Odczyt konkretnego gabinetu (przykładowe ID = 1)
curl http://localhost:8080/api/rooms/1

# 3. Lista gabinetów
curl http://localhost:8080/api/rooms

# 4. Usunięcie gabinetu
curl -i -X DELETE http://localhost:8080/api/rooms/1
```

## Walidacja i obsługa błędów

Aplikacja zwraca odpowiednie kody HTTP:

| Kod | Znaczenie | Przykładowa sytuacja |
|---|---|---|
| `200 OK` | Żądanie wykonane poprawnie | Pobranie listy lub rekordu |
| `201 Created` | Utworzono rekord | Poprawne żądanie `POST` |
| `204 No Content` | Usunięto rekord | Poprawne żądanie `DELETE` |
| `400 Bad Request` | Niepoprawne dane | Błędny PESEL/PWZ, błędne godziny dyżuru, brak wymaganych pól lub niepoprawny JSON |
| `404 Not Found` | Nie znaleziono rekordu | Odczyt lub usunięcie nieistniejącego ID, dyżur dla nieistniejącego lekarza lub gabinetu |
| `409 Conflict` | Konflikt unikalności | Powtórzony PESEL, PWZ lub numer gabinetu, nakładające się dyżury, usunięcie lekarza lub gabinetu z dyżurami |

Błędy są zwracane jako JSON z polami `timestamp`, `status`, `error`, `message`, `path`, a w przypadku błędów walidacji również `errors` z opisami problemów dla poszczególnych pól (pole `errors` może nie występować, gdy nie ma błędów walidacji pól).

Przykładowa struktura odpowiedzi błędu walidacji:

```json
{
  "timestamp": "2025-01-01T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Błąd walidacji danych",
  "path": "/api/patients",
  "errors": {
    "firstName": "Imie jest wymagane"
  }
}
```

## Testy

Uruchomienie testów:

```bash
./gradlew test
```

Testy wykorzystują JUnit oraz Mockito i obejmują serwisy i kontrolery (MockMvc) lekarzy, pacjentów, gabinetów i dyżurów oraz walidator numeru PESEL.

## Baza danych

Konfiguracja znajduje się w `src/main/resources/application.properties`:

- plik bazy: `clinic.db` (ścieżka względna względem katalogu roboczego procesu),
- sterownik: SQLite JDBC,
- automatyczna aktualizacja schematu: `spring.jpa.hibernate.ddl-auto=update`.

Plik `clinic.db` jest dołączony do repozytorium. Operacje wykonane podczas testowania mogą zmieniać jego zawartość. Aby rozpocząć pracę na czystej bazie, zatrzymaj aplikację i wykonaj kopię lub usuń `clinic.db`; przy następnym uruchomieniu Hibernate utworzy strukturę tabel ponownie.

## Diagram (Domenowy) UML

<img width="1168" height="560" alt="image" src="https://github.com/user-attachments/assets/67a023e5-7268-4299-ac21-32550e13c786" />

## Struktura projektu

```text
src/
├── main/
│   ├── java/pl/project/
│   │   ├── doctor/       # encja, repozytorium, serwis i kontroler lekarzy
│   │   ├── patient/      # encja, repozytorium, serwis i kontroler pacjentów
│   │   ├── room/         # encja, repozytorium, serwis i kontroler gabinetów
│   │   ├── shift/        # encja, repozytorium, serwis i kontroler dyżurów
│   │   ├── ui/           # aplikacja JavaFX i kontroler widoku
│   │   ├── exception/    # globalna obsługa błędów REST
│   │   └── Application.java
│   └── resources/
│       ├── fxml/         # widok interfejsu graficznego
│       └── application.properties
└── test/
    └── java/pl/project/ # testy serwisów, kontrolerów i walidatora PESEL
```