# ProjektTO – system zarządzania przychodnią

ProjektTO to aplikacja backendowa typu REST API do zarządzania danymi przychodni. W aktualnej wersji (`Milestone1`) udostępnia operacje na trzech zasobach: lekarzach, pacjentach i gabinetach.

Aplikacja nie zawiera interfejsu graficznego dla użytkownika końcowego. Z API można korzystać przez Swagger UI, `curl` lub dowolnego klienta HTTP (np. Postman).

## Technologie

- Java 21
- Spring Boot
- Spring Web – kontrolery REST
- Spring Data JPA / Hibernate
- SQLite – baza danych zapisywana w pliku `clinic.db`
- Jakarta Validation – walidacja danych wejściowych
- springdoc-openapi – dokumentacja Swagger UI
- JUnit 5 i Mockito – testy jednostkowe

## Uruchomienie

### Wariant A – lokalnie z zainstalowanym Gradle

W katalogu głównym projektu wykonaj:

```bash
gradle bootRun
```

Po uruchomieniu API będzie dostępne pod adresem `http://localhost:8080`.

### Wariant B – uruchomienie z wrapperem Gradle

Aby uruchamiać projekt bez wcześniejszej instalacji Gradle, w repozytorium należy dodać standardowe pliki Gradle Wrapper (`gradle/wrapper/gradle-wrapper.jar` i `gradle/wrapper/gradle-wrapper.properties`) oraz zachować skrypt `gradlew`. Wtedy uruchomienie sprowadza się do:

```bash
./gradlew bootRun
```

Na Windows:

```bat
gradlew.bat bootRun
```

## Dokumentacja API

Po uruchomieniu aplikacji otwórz:

- Swagger UI: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- Specyfikacja OpenAPI: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

Swagger UI pozwala wybrać endpoint, użyć **Try it out**, wpisać parametry lub JSON i wykonać żądanie bezpośrednio z przeglądarki.

## Dostępne przypadki użycia

Każdy z trzech zasobów udostępnia cztery operacje: pobranie listy, pobranie elementu po ID, dodanie elementu i usunięcie elementu. 

| Zasób | Lista | Szczegóły | Dodawanie | Usuwanie |
|---|---|---|---|---|
| Lekarze | `GET /api/doctors` | `GET /api/doctors/{id}` | `POST /api/doctors` | `DELETE /api/doctors/{id}` |
| Pacjenci | `GET /api/patients` | `GET /api/patients/{id}` | `POST /api/patients` | `DELETE /api/patients/{id}` |
| Gabinety | `GET /api/rooms` | `GET /api/rooms/{id}` | `POST /api/rooms` | `DELETE /api/rooms/{id}` |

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

#### UC-L2 – wyświetlenie lekarza o wskazanym ID

```bash
curl http://localhost:8080/api/doctors/1
```

Zwraca dane lekarza o ID `1`. Jeśli rekord nie istnieje, API zwraca `404 Not Found`.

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

#### UC-L4 – usunięcie lekarza

```bash
curl -i -X DELETE http://localhost:8080/api/doctors/1
```

Pomyślne usunięcie zwraca `204 No Content`. Dla nieistniejącego ID zwracane jest `404 Not Found`.

### 2. Pacjenci

**Model danych:** `id`, `firstName`, `lastName`, `pesel`.

#### UC-P1 – wyświetlenie wszystkich pacjentów

```bash
curl http://localhost:8080/api/patients
```

Zwraca listę pacjentów lub pustą listę `[]`.

#### UC-P2 – wyświetlenie pacjenta o wskazanym ID

```bash
curl http://localhost:8080/api/patients/1
```

Zwraca pacjenta o podanym ID. Jeśli pacjent nie istnieje, API zwraca `404 Not Found`.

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

Prawidłowe dodanie zwraca `201 Created` i zapisany obiekt. PESEL jest przycinany z białych znaków, musi zawierać dokładnie 11 cyfr i mieć poprawną cyfrę kontrolną. PESEL musi być unikalny.

#### UC-P4 – usunięcie pacjenta

```bash
curl -i -X DELETE http://localhost:8080/api/patients/1
```

Pomyślne usunięcie zwraca `204 No Content`. Jeśli pacjent o takim ID nie istnieje, zwracane jest `404 Not Found`.

### 3. Gabinety

**Model danych:** `id`, `roomNumber`.

#### UC-G1 – wyświetlenie wszystkich gabinetów

```bash
curl http://localhost:8080/api/rooms
```

Zwraca listę gabinetów lub pustą listę `[]`.

#### UC-G2 – wyświetlenie gabinetu o wskazanym ID

```bash
curl http://localhost:8080/api/rooms/1
```

Zwraca gabinet o podanym ID. Jeśli rekord nie istnieje, API zwraca `404 Not Found`.

#### UC-G3 – dodanie gabinetu

```bash
curl -i -X POST http://localhost:8080/api/rooms \
  -H "Content-Type: application/json" \
  -d '{
    "roomNumber": "A-12"
  }'
```

Prawidłowe dodanie zwraca `201 Created` i zapisany obiekt. Numer gabinetu jest przycinany z białych znaków, jest wymagany i musi być unikalny.

#### UC-G4 – usunięcie gabinetu

```bash
curl -i -X DELETE http://localhost:8080/api/rooms/1
```

Pomyślne usunięcie zwraca `204 No Content`. Jeśli gabinet o takim ID nie istnieje, zwracane jest `404 Not Found`.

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
| `400 Bad Request` | Niepoprawne dane | Błędny PESEL/PWZ, brak wymaganych pól lub niepoprawny JSON |
| `404 Not Found` | Nie znaleziono rekordu | Odczyt lub usunięcie nieistniejącego ID |
| `409 Conflict` | Konflikt unikalności | Powtórzony PESEL, PWZ lub numer gabinetu |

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

Uruchomienie testów jednostkowych:

```bash
gradle test
```

Testy serwisów lekarzy, pacjentów i gabinetów wykorzystują JUnit 5 oraz Mockito. Obejmują m.in. pobieranie danych, dodawanie poprawnych rekordów, walidację numerów PESEL/PWZ, duplikaty oraz usuwanie istniejących i nieistniejących rekordów.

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
│   │   ├── exception/    # globalna obsługa błędów REST
│   │   └── Application.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/pl/project/ # testy jednostkowe serwisów
```
