# Stock Pulse — mapa aplikacji i połączeń między plikami

**Moment nauki:** notatka 06, tuż przed napisaniem `StockSynchronizationService`.

**Po co ta osobna notatka?** Nie jest kolejną instrukcją przepisywania kodu. To mapa do wydrukowania i aktualizowania: pokazuje, jakie klocki już istnieją, po co są i jak nowy klocek wpasuje się w całość. Szczegółowe instrukcje pisania nadal znajdują się w `06-dostawca-notowan-synchronizacja.md`, punkt 7.

---

## 1. Najpierw ważna informacja: skąd wiem, co już masz?

- Napisałeś, że zakończyłeś etap 05 i teraz będziesz pisał `StockSynchronizationService`.
- Aby mapa nie była zgadywaniem, sprawdziłem drzewo zdalnej gałęzi `origin/main` w stanie **`de7ed59`**. W tym stanie widać m.in. pliki CRUD, `QuoteException`, `StockQuoteClient` i `AlphaVantageQuoteClient`. Nie widać jeszcze `StockSynchronizationService` ani `StockSyncRunner`.
- Twój **lokalny komputer może zawierać nowsze lub niezapisane zmiany**, których nie widzę. Dlatego poniższe „mam” oznacza: „widziałem w sprawdzonym stanie repozytorium”, a nie „sprawdziłem Twój VS Code i uruchomioną aplikację”. Jeśli coś się różni, porównaj nazwy plików ze swoim projektem.
- Ten dokument opisuje **stan kodu**, a nie gwarancję, że wszystko jest uruchomione, połączone z Oracle lub przetestowane. Nie wykonywałem testów ani prawdziwych zapytań do dostawcy.

### Legenda mapy

- ✅ **Jest w sprawdzonym stanie** — plik istnieje w `origin/main` we wskazanym wyżej stanie.
- 🟨 **Teraz budujemy** — następny krok z notatki 06.
- ⬜ **Jeszcze planujemy** — opisane w notatce 06, ale niewidoczne w sprawdzonym stanie.
- 🔧 **Narzędzie lub element spoza kodu** — np. Oracle, klient API lub konfiguracja.

---

## 2. Mapa całej aplikacji — dwa różne przepływy

W aplikacji występują **dwie drogi pracy z akcjami**. Łączą się w repozytorium i w tej samej tabeli, ale mają inne początki i inne zadania.

```text
DROGA A — UŻYTKOWNIK RĘCZNIE KORZYSTA Z CRUD

🔧 Klient HTTP / w przyszłości frontend
      │  HTTP: GET, POST, PUT lub DELETE
      ▼
✅ StockController          odbiera żądanie i oddaje odpowiedź HTTP
      │
      ▼
✅ StockService             wykonuje logikę CRUD
      │
      ▼
✅ StockRepository          wyszukuje i zapisuje encje Stock
      │
      ▼
🔧 Spring Data JPA → Hibernate → JDBC → Oracle / tabela STOCKS


DROGA B — SYNCHRONIZACJA CEN PRZY STARCIE: DO ZBUDOWANIA

⬜ StockSyncRunner           decyduje kiedy i dla których symboli
      │
      ▼
🟨 StockSynchronizationService   koordynuje JEDEN symbol
      │                         │
      │ poproś o cenę           │ znajdź / zapisz akcję
      ▼                         ▼
✅ StockQuoteClient          ✅ StockRepository
   interfejs — umowa                │
      ▲                             ▼
      │ implements           🔧 JPA → Hibernate → JDBC → Oracle
✅ AlphaVantageQuoteClient          tabela STOCKS
      │ HTTP GET
      ▼
🔧 Alpha Vantage
```

**Uwaga o strzałkach:** pionowe strzałki w drodze A opisują uproszczony kierunek wywołań. Strzałka `implements` w drodze B opisuje związek typów, a nie osobny etap przetwarzania. Przy prawdziwym wywołaniu serwis użyje obiektu `AlphaVantageQuoteClient` przez typ `StockQuoteClient`. W przypadku odczytu dane wracają tą drogą w przeciwnym kierunku.

**Sedno:** stary `StockService` i przyszły `StockSynchronizationService` są różnymi serwisami o różnych zadaniach. Mogą korzystać z **tego samego** repozytorium i tej samej tabeli. Nie oznacza to, że wywołują się nawzajem.

---

## 3. Co już mamy — pliki i ich odpowiedzialności

Ścieżki kodu poniżej są względem katalogu projektu `stock-pulse`. `✅` oznacza wyłącznie obecność pliku w sprawdzonym `origin/main`.

### 3.1. Uruchomienie i konfiguracja

| Status | Plik / element | Odpowiedzialność | Nie robi |
|---|---|---|---|
| ✅ | `backend/src/main/java/pl/stockpulse/BackendApplication.java` | Klasa startowa aplikacji Spring Boot; od niej Spring rozpoczyna wykrywanie komponentów w pakiecie aplikacji | Nie zawiera całej logiki akcji ani sam nie wykonuje synchronizacji |
| ✅ | `backend/pom.xml` | Projekt Maven: zależności i konfiguracja budowania | Nie jest kodem metody obsługującej żądanie |
| ✅ | `backend/src/main/resources/application.properties` | Konfiguracja Springa, m.in. import lokalnego `.env`, JPA i właściwość `stock.sync.enabled` | Sama obecność przełącznika nie synchronizuje danych |
| 🔧 | lokalny `.env` | Lokalne wartości konfiguracji, np. dostęp do bazy i ewentualnie klucz API | Nie jest plikiem Java; nie powinien być udostępniany ani commitowany |
| 🔧 | Oracle Database | Przechowuje dane po stronie bazy | Nie jest klasą `Stock` ani repozytorium |

**Na czas budowania kodu** zgodnie z notatką 06 ustaw i sprawdź `STOCK_SYNC_ENABLED=false` w lokalnej konfiguracji. `application.properties` w sprawdzonym kodzie ma domyślną wartość `true`, więc samo pominięcie ustawienia nie jest tym samym co wyłączenie. Po zmianie ustawień uruchamiany proces musi je ponownie wczytać. Prawdziwego klucza nie wpisuj do notatek, kodu ani logów.

### 3.2. Dane i baza

| Status | Plik / element | Rola | Co jest ważne teraz? |
|---|---|---|---|
| ✅ | `backend/src/main/resources/db/migration/V1__create_stocks.sql` | Migracja Flyway opisująca utworzenie tabeli i potrzebnych elementów bazy | To opis zmian schematu; nie jest encją ani repozytorium |
| ✅ | `backend/src/main/java/pl/stockpulse/stock/Stock.java` | Encja JPA opisująca akcję jako obiekt Java | Ma m.in. `symbol`, `name`, `price`, `currency`, konstruktor oraz `updateDetails(...)` |
| ✅ | `backend/src/main/java/pl/stockpulse/stock/StockRepository.java` | Interfejs Spring Data JPA do pracy z encjami `Stock` | Udostępnia `findBySymbol(...)`; inne operacje, np. `saveAndFlush(...)`, dziedziczy z `JpaRepository` |
| 🔧 | tabela Oracle `STOCKS` | Miejsce trwałego przechowywania rekordów | Ta sama tabela służy CRUD-owi i planowanej synchronizacji |

### 3.3. Istniejąca obsługa CRUD

Wszystkie niżej wymienione pliki znajdują się w `backend/src/main/java/pl/stockpulse/stock/`.

| Status | Plik | Rola |
|---|---|---|
| ✅ | `StockController.java` | Przyjmuje żądania do `/api/v1/stocks`, przekazuje zadanie serwisowi i przygotowuje odpowiedź HTTP |
| ✅ | `StockService.java` | Obsługuje zasady tworzenia, odczytu, edycji i usuwania akcji |
| ✅ | `StockCreateRequest.java` | DTO z danymi wejściowymi dla tworzenia i aktualizacji |
| ✅ | `StockResponse.java` | DTO danych akcji zwracanych w odpowiedzi |
| ✅ | `StockAlreadyExistsException.java` | Nazywa sytuację konfliktu symbolu |
| ✅ | `StockNotFoundException.java` | Nazywa sytuację braku szukanej akcji |
| ✅ | `StockExceptionHandler.java` | Przekłada obsługiwane wyjątki dotyczące żądań na odpowiedzi HTTP |
| ✅ | `ApiError.java` | Model danych błędu zwracanego w odpowiedzi |

Jest też osobny pakiet `status` z `StatusController`, `StatusService` i `StatusResponse`. Służy on przykładowemu endpointowi statusu; nie jest częścią planowanej synchronizacji cen.

### 3.4. Przygotowany dostęp do ceny zewnętrznej

| Status | Plik w `backend/src/main/java/pl/stockpulse/stock/` | Rola |
|---|---|---|
| ✅ | `QuoteException.java` | Własny typ wyjątku dla wybranych problemów z uzyskaniem poprawnej ceny |
| ✅ | `StockQuoteClient.java` | Interfejs: określa operację `fetchPrice(String symbol)` zwracającą `BigDecimal` przy sukcesie |
| ✅ | `AlphaVantageQuoteClient.java` | Konkretna implementacja interfejsu: konfiguracja klienta HTTP, zapytanie i sprawdzanie odpowiedzi |

To, że plik klienta istnieje, **nie oznacza**, że już pobrano cenę albo zapisano ją w Oracle. W sprawdzonym stanie nie ma jeszcze serwisu synchronizacji ani runnera, które łączą go z bazą i startem.

---

## 4. Co teraz brakuje — do domknięcia etapu 06

| Kolejność | Status | Plik / czynność | Dlaczego potrzebne? |
|---|---|---|---|
| 1 | 🟨 **teraz** | `StockSynchronizationService.java` | Połączy wynik klienta cen z wyszukaniem i zapisem akcji w repozytorium |
| 2 | ⬜ | `StockSyncRunner.java` | Uruchomi synchronizację wybranych symboli podczas startu, gdy konfiguracja na to pozwoli |
| 3 | ⬜ | `AlphaVantageQuoteClientTest.java` | Przykładowe testy parsera bez prawdziwej sieci |
| 4 | ⬜ | `StockSynchronizationServiceTest.java` | Testy decyzji serwisu z atrapami klienta i repozytorium |
| 5 | ⬜ | `StockSyncRunnerTest.java` | Testy wybranych zachowań runnera z atrapą serwisu |
| 6 | ⬜ | Świadomy test ręczny | Po wyłączeniu/wykonaniu testów i sprawdzeniu limitu weryfikacja z rzeczywistym dostawcą według punktu 11 notatki 06 |

Te pozycje są **propozycją z notatki 06**, a nie stwierdzeniem, że brakuje ich na Twoim lokalnym komputerze. Jeśli wcześniej utworzyłeś któryś plik, zaznacz to po sprawdzeniu.

---

## 5. Teraz dokładnie: gdzie wchodzi `StockSynchronizationService`?

Wyobraź sobie, że posiadamy już dwa niezależne narzędzia:

1. **Klient cen** potrafi spróbować otrzymać cenę dla symbolu. Nie zapisuje jej w bazie.
2. **Repozytorium** potrafi szukać i zapisywać obiekty `Stock`. Nie pyta dostawcy o cenę.

Brakuje osoby koordynującej oba kroki: „najpierw zdobądź cenę, potem na jej podstawie przygotuj i zapisz akcję”. Tę rolę pełni **nowy serwis**.

```text
                       ┌────────────────────────────┐
 symbol, nazwa, waluta │ StockSynchronizationService│
 ─────────────────────>│ synchronize(...)           │
                       └───────┬───────────┬────────┘
                               │           │
          fetchPrice(symbol)   │           │ findBySymbol / saveAndFlush
                               ▼           ▼
                      StockQuoteClient    StockRepository
                               │           │
                    implementuje go        │ JPA / Hibernate / JDBC
                               ▼           ▼
                   AlphaVantage...      Oracle / STOCKS
                               │
                               ▼
                        Alpha Vantage
```

Przy powodzeniu cena wraca od klienta **do serwisu**, a serwis używa jej razem z nazwą i walutą do przygotowania `Stock`. Sama nazwa i waluta w tej lekcji pochodzą z naszej konfiguracji w przyszłym runnerze, a **nie** z odpowiedzi `GLOBAL_QUOTE`.

### 5.1. Kto kogo zna?

| Klasa | Co musi znać? | Czego nie musi znać? |
|---|---|---|
| Przyszły `StockSyncRunner` | `StockSynchronizationService` i listę symboli/metadanych | Struktury JSON-a dostawcy i szczegółów repozytorium |
| Przyszły `StockSynchronizationService` | Interfejs `StockQuoteClient`, `StockRepository`, encję `Stock` | Adresu Alpha Vantage i nazw pól z JSON-a |
| `AlphaVantageQuoteClient` | Konfigurację dostawcy, HTTP, sposób odczytu odpowiedzi | Tabeli `STOCKS` i zasad CRUD w `StockService` |
| `StockRepository` | Encję `Stock` i operacje dostępu do danych | Nazw pól zewnętrznego API |

Nie musimy tutaj pisać w serwisie `new AlphaVantageQuoteClient(...)`. Spring utworzy i połączy obiekty jako **beany**, o ile konfiguracja i dostępne implementacje na to pozwalają. Serwis otrzymuje klienta i repozytorium jako parametry konstruktora; nazywamy to **wstrzykiwaniem zależności przez konstruktor**.

Uproszczony obraz tworzenia obiektów:

```text
Spring przygotowuje obiekt AlphaVantageQuoteClient
Spring przygotowuje implementację StockRepository
             │                    │
             └─────────┬──────────┘
                       ▼
        wywołuje konstruktor StockSynchronizationService
        i przekazuje mu obu współpracowników
```

`AlphaVantageQuoteClient implements StockQuoteClient`, więc jego obiekt można przekazać tam, gdzie wymagany jest typ `StockQuoteClient`. W tym układzie zakładamy jedną pasującą implementację-bean. Gdy pojawi się ich więcej, może być potrzebne jawne wskazanie wyboru.

### 5.2. Jedno przykładowe przejście przez metodę

Załóżmy, że późniejszy runner wywołuje:

```java
synchronizationService.synchronize("AAPL", "Apple Inc.", "USD");
```

To przykład dla zrozumienia przepływu, **nie instrukcja, by wykonać prawdziwe żądanie teraz**.

1. **Wejście:** serwis dostaje `symbol`, `name` i `currency`.
2. **Cena:** wywołuje `quoteClient.fetchPrice(symbol)`. Jeśli klient zgłosi wyjątek, serwis nie przechodzi do poniższego wyszukiwania ani zapisu.
3. **Wyszukanie:** wywołuje `stockRepository.findBySymbol(symbol)` i otrzymuje `Optional<Stock>` — wynik może być obecny albo pusty.
4. **Wybór obiektu:** jeśli akcja istnieje, serwis jej używa; jeśli nie, tworzy `new Stock(...)` **w pamięci**. Samo `new` nie jest zapisem w bazie.
5. **Przygotowanie:** `stock.updateDetails(...)` ustawia dane obiektu. Nazwa i waluta pochodzą z wejścia, cena od klienta.
6. **Zapis:** `stockRepository.saveAndFlush(stock)` zleca zapis i synchronizację zmian z bazą. Flush nie jest ogólnie tym samym co commit. Wyszukanie i zapis nie stanowią w tym przykładzie jednego atomowego upsertu.

```text
symbol + nazwa + waluta
      ↓
zdobądź cenę ── błąd → koniec tej próby, bez pracy na repozytorium
      ↓
znajdź akcję ── istnieje → użyj jej
      │
      └──────── brak → utwórz Stock w pamięci
                           ↓
                  ustaw szczegóły → zapisz
```

Gdy później runner wykonuje próbę dla kolejnych symboli, może przechwycić `RuntimeException` jednej próby i kontynuować. Nie znaczy to, że każda próba na pewno się powiedzie.

### 5.3. Dlaczego `StockService` i `StockSynchronizationService` to nie to samo?

| Pytanie | `StockService` | `StockSynchronizationService` |
|---|---|---|
| Kto typowo wywołuje? | `StockController` po żądaniu HTTP | Planowany `StockSyncRunner` przy starcie |
| Zadanie | CRUD z danymi przekazanymi przez użytkownika | Pobranie ceny i przygotowanie akcji dla jednego symbolu |
| Czy korzysta z `StockRepository`? | Tak | Tak, w planowanym kodzie |
| Czy wywołuje klienta ceny? | Nie w sprawdzonym kodzie | Tak, przez `StockQuoteClient` |
| Co zapisuje? | Dane wynikające z operacji CRUD | Cenę dostawcy oraz nazwę i walutę z naszej listy |

**Konsekwencja:** oba serwisy mogą zmieniać te same rekordy. Udana późniejsza synchronizacja może nadpisać ręcznie edytowaną nazwę, walutę lub cenę, a usunięty symbol może zostać dodany ponownie. To świadome ograniczenie proponowanej lekcji, nie niezależna historia notowań.

---

## 6. Co nie jest jeszcze połączone w tym momencie?

```text
JUŻ JEST                              JESZCZE BRAKUJE

StockQuoteClient                      StockSynchronizationService
AlphaVantageQuoteClient  ─ ─ ─ ─ ─ >  który je wywoła
StockRepository          ─ ─ ─ ─ ─ >  i połączy z zapisem
                                           │
                                           ▼
                                      StockSyncRunner
                                      który zdecyduje kiedy wywołać
```

Przerywane strzałki oznaczają **planowane**, a nie istniejące w sprawdzonym stanie połączenia. Gdy skończysz pisać serwis, dodasz pierwszą część połączenia w kodzie. Nadal nie będzie automatycznego wywołania przy starcie — do tego potrzebny będzie runner.

Sama obecność runnera w przyszłości nie oznacza też gwarancji pracy: musi zostać utworzony zgodnie z konfiguracją, aplikacja musi wystartować, a dostawca i baza muszą prawidłowo odpowiedzieć. API ma zmienne limity; kontroluj je przed rzeczywistymi wywołaniami. Dostawca niekoniecznie zapewnia dane czasu rzeczywistego.

---

## 7. Słownik: od obiektu Java do rekordu w Oracle

| Nazwa | Czym jest? | W naszej aplikacji |
|---|---|---|
| **Klasa** | Przepis na obiekty i/lub zachowanie | `StockSynchronizationService` |
| **Interfejs** | Opis kontraktu, jaki implementacja ma spełnić | `StockQuoteClient` |
| **Obiekt** | Konkretna instancja utworzona na podstawie klasy | Przykładowy `Stock` dla AAPL |
| **Bean** | Obiekt zarządzany przez Spring | Przykładowo obiekt `AlphaVantageQuoteClient` utworzony jako `@Component` |
| **Encja** | Klasa odwzorowana przez JPA na dane w bazie | `Stock` |
| **Repozytorium** | Warstwa udostępniająca operacje dostępu do encji | `StockRepository` |
| **DTO** | Obiekt przenoszący dane przez granicę, np. HTTP | `StockCreateRequest`, `StockResponse` |
| **Tabela** | Struktura danych w bazie, składająca się z wierszy i kolumn | `STOCKS` w Oracle |
| **JPA / Hibernate / JDBC** | JPA opisuje standard mapowania; Hibernate realizuje JPA; sterownik JDBC komunikuje się z bazą | Warstwy między repozytorium/encją a Oracle |
| **Wyjątek** | Sygnał przerwania normalnej drogi wykonania z powodu problemu | `QuoteException` |

**Nie utożsamiaj tych par:** `Stock` to obiekt/encja w Javie, a `STOCKS` to tabela; `StockQuoteClient` to interfejs, a `AlphaVantageQuoteClient` to jego implementacja; `StockResponse` to DTO odpowiedzi, a nie encja bazy.

---

## 8. Aktualizowanie mapy po każdym etapie

Ta mapa nie aktualizuje się sama. Po ukończeniu kroku możesz otworzyć ten plik w VS Code i zmienić statusy oraz dopisać krótką notatkę. Najpierw sprawdź **plik w swoim projekcie**, potem wynik testów, a dopiero potem zaznacz odpowiednie pole.

### 8.1. Lista na najbliższy czas — uzupełniaj samodzielnie

- [ ] Sprawdziłem lokalnie `QuoteException.java`, `StockQuoteClient.java` i `AlphaVantageQuoteClient.java`.
- [ ] Sprawdziłem, że synchronizacja jest wyłączona na czas pracy (`STOCK_SYNC_ENABLED=false`) i proces wczyta tę wartość.
- [ ] Utworzyłem `StockSynchronizationService.java` zgodnie z punktem 7 notatki 06.
- [ ] Rozumiem drogę: cena → wyszukanie/utworzenie obiektu → aktualizacja → zlecenie zapisu.
- [ ] Sprawdziłem kompilację; zapisałem ewentualne błędy **bez sekretów**.
- [ ] Utworzyłem `StockSyncRunner.java` według punktu 8.
- [ ] Dodałem i uruchomiłem testy według punktu 10; wiem, które używają atrap, a które potrzebują Oracle.
- [ ] Przed prawdziwym uruchomieniem przeczytałem punkt 11 i sprawdziłem limit oraz ryzyko nadpisania danych.
- [ ] Wykonałem świadomy test ręczny i zanotowałem wynik bez klucza ani pełnego URL.

**Nie zaznaczaj „działa” wyłącznie dlatego, że plik istnieje.** Kompilacja, test jednostkowy, działający serwer i prawdziwa integracja to różne poziomy sprawdzenia.

### 8.2. Szablon wpisu po kolejnym etapie

Skopiuj tę sekcję i uzupełnij własnymi słowami:

```text
DATA / ETAP:

CO JUŻ MIAŁEM:
- 

CO DOSZŁO LUB ZMIENIŁEM — PLIKI:
- plik:
  rola:
  kto go wywołuje lub używa:
  z czym współpracuje:
  czego NIE robi:

MAPA NOWEGO PRZEPŁYWU:
[początek] → [plik / metoda] → [kolejny plik] → [wynik]

CO SPRAWDZIŁEM:
- kompilacja:
- testy jednostkowe:
- test integracyjny / ręczny:
- co nie zostało jeszcze sprawdzone:

CO JESZCZE BRAKUJE / NASTĘPNY KROK:
- 

NA CO UWAŻAĆ:
- np. konfiguracja, baza, limit API, sekrety, ryzyko nadpisania danych
```

### 8.3. Pytania kontrolne przed dopisaniem kolejnego pliku

1. Jaką konkretną potrzebę rozwiązuje ten plik?
2. Kto go utworzy albo wywoła: Spring, kontroler, inny serwis czy test?
3. Jakich danych potrzebuje na wejściu i co zwraca albo zmienia?
4. Jakich współpracowników potrzebuje i skąd je dostaje?
5. Gdzie kończy się jego odpowiedzialność — czego **nie** powinien robić?
6. Jaki jest scenariusz sukcesu, a co się dzieje przy błędzie?
7. Co mogę sprawdzić bez sieci i bazy, a do czego potrzebuję integracji?
8. Czy nowa operacja może zmienić lub nadpisać istniejące dane?

---

## 9. Twoje najbliższe działanie

1. Otwórz w VS Code lokalne `backend/src/main/java/pl/stockpulse/stock/` i porównaj pliki z tą mapą.
2. Upewnij się, że `STOCK_SYNC_ENABLED=false` jest wczytywane podczas pracy; nie pokazuj nikomu klucza.
3. Wróć do **punktu 7.0** w `06-dostawca-notowan-synchronizacja.md` i napisz `StockSynchronizationService` etapami.
4. Wróć tutaj i zaznacz tylko to, co faktycznie zrobiłeś i sprawdziłeś. Potem dopiero przejdź do runnera.