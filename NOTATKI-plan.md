 Stock Pulse — plan nauki i budowy aplikacji

## Jak korzystać z tego dokumentu

Ten plik jest **mapą projektu**, a nie gotową implementacją. Będziemy przechodzić przez etapy wspólnie, po jednym kawałku. Przed każdym etapem przygotujemy osobną notatkę do czytania: z potrzebą, ścieżkami plików, kolejnością powstawania kodu, fragmentami, wyjaśnieniem składni, przepływem danych oraz przykładami działania i błędów. Nie musisz rozumieć wszystkiego od razu.

**Proponowana nazwa:** Stock Pulse. Nazwa repozytorium: `stock-pulse` — obecne repozytorium już tak się nazywa, więc niczego nie trzeba zmieniać. Nazwa opisuje obserwowanie wybranych spółek; aplikacja nie jest systemem transakcyjnym ani źródłem porad inwestycyjnych.

**Aktualny stan:** setup backendu i frontendu został wykonany; w repozytorium na `main` są szkielety aplikacji. Używamy JDK 25 i Spring Boot 4.1.2. Notatki i kod kolejnych etapów powstają osobno, bez automatycznych commitów. Wersje i limity zewnętrznego API mogą się zmieniać — sprawdzimy je w dokumentacji przed integracją.

## Spis treści

1. Cel i zakres pierwszej wersji
2. Architektura i przepływ danych
3. Kolejność pracy i kryteria ukończenia
4. Setup: VS Code, Java, Maven, Oracle, backend i frontend
5. Plan szczegółowy kolejnych etapów
6. Projekt API i danych
7. Testowanie, bezpieczeństwo i dobre praktyki
8. Jak będą wyglądały notatki i nasza współpraca
9. Pierwszy krok po przeczytaniu planu

---

## 1. Cel i zakres pierwszej wersji

Budujemy lokalną aplikację, która po uruchomieniu backendu próbuje pobrać aktualne notowania kilku wybranych symboli, zapisuje je w Oracle i udostępnia przez własne API. React wyświetla zapisane dane, pozwala dodać rekord, obejrzeć szczegóły, edytować i usunąć go. Dalej dołożymy paginację, sortowanie i filtrowanie, a na końcu opcjonalną historię.

**MVP:**

- 3 przykładowe symbole: `AAPL`, `MSFT`, `IBM`; to tylko przykłady, nie rekomendacje inwestycyjne.
- Dane pojedynczego rekordu: identyfikator, symbol, nazwa, cena, waluta, czas notowania od dostawcy, czas ostatniego zapisu w aplikacji.
- Java + Spring Boot: synchronizacja przy starcie, CRUD, walidacja, spójne odpowiedzi błędów, testy.
- Oracle: trwały zapis danych i unikalny symbol.
- React: lista, szczegóły, formularz i obsługa ładowania oraz błędów.
- Sekrety poza repozytorium; API wersjonowane w URL.

**Nie w MVP:** logowanie, kupowanie akcji, dane giełdy w czasie rzeczywistym, gwarancje aktualności, harmonogram, zaawansowane wykresy. Dostawca może zwracać opóźnione dane lub mieć inne ograniczenia.

## 2. Architektura i przepływ danych

```text
Dostawca notowań ──HTTP + klucz──> Spring Boot ──JPA/JDBC──> Oracle
                                      ▲                     │
                                      │ REST /api/v1        │
Przeglądarka: React ──/api przez proxy Vite──────────────────┘
```

Strzałka z Reacta do bazy na rysunku oznacza wyłącznie przepływ **przez backend**: przeglądarka nigdy nie łączy się bezpośrednio z Oracle ani z dostawcą. Schemat bardziej dosłowny: `React → backend → Oracle`.

Backend dzielimy na odpowiedzialności:

- **client** rozmawia z zewnętrznym API i tłumaczy jego odpowiedź;
- **service** realizuje reguły aplikacji oraz rozstrzyga konflikty;
- **repository** wykonuje operacje na bazie przez Spring Data JPA;
- **controller** obsługuje HTTP i używa DTO, a nie wystawia encji bezpośrednio;
- **exception/config** obsługują błędy i konfigurację.

Wybór danych na start: używamy **Alpha Vantage**, endpointu `GLOBAL_QUOTE`, po jednym żądaniu na symbol. Dokumentacja: https://www.alphavantage.co/documentation/ . Klucz zakładamy na stronie dostawcy; przed implementacją weryfikujemy aktualny darmowy limit, dostępność wybranych symboli, pola i warunki korzystania. Odpowiedź limitu może mieć HTTP 200 i komunikat zamiast notowania — trzeba sprawdzić również treść. Testy nie będą korzystać z prawdziwej sieci. Jeżeli darmowy plan przestanie pasować, zamienimy tylko klienta/mapowanie, zachowując resztę aplikacji.

## 3. Kolejność pracy i kryteria ukończenia

| Etap | Temat | Co potwierdza ukończenie |
|---|---|---|
| 0 | Narzędzia i szkielet | VS Code widzi Javę, Oracle działa, backend i frontend uruchamiają się oddzielnie |
| 1 | Podstawy Javy i HTTP w projekcie | Rozumiesz klasy, metody, typy, JSON oraz żądanie i odpowiedź |
| 2 | Konfiguracja i model Oracle | Aplikacja łączy się z bazą, migracja tworzy tabelę |
| 3 | Odczyt i tworzenie | Testowane `GET` i `POST`, walidacja danych |
| 4 | Szczegóły, zmiana i usuwanie | Działa pełny CRUD oraz błędy 404/400/409 |
| 5 | Integracja z dostawcą | Start pobiera wybrane symbole; ponowienie nie mnoży rekordów; błędy są kontrolowane |
| 6 | Frontend: komponenty i odczyt | Konfigurujemy Tailwind CSS i shadcn/ui; lista i szczegóły działają przez proxy Vite |
| 7 | Frontend: zapis | Formularze tworzą, edytują i usuwają; błędy są widoczne |
| 8 | Paginacja, filtry i sortowanie | API i UI obsługują duże listy, przetestowane parametry |
| 9 | Opcjonalna historia | Oddzielne obserwacje z czasem, zapytanie zakresowe i testy |
| 10 | Porządki i dokumentacja | Powtarzalne uruchomienie, testy, opis API i ograniczeń |

Kolejność może się zmienić, jeśli zechcesz najpierw przećwiczyć podstawy. Etapy 8–9 nie blokują MVP. Każdy etap kończymy uruchomieniem i krótkim podsumowaniem, a nie samym wklejeniem kodu.

---

## 4. Setup krok po kroku — VS Code

### 4.1. Co instalujemy i dlaczego

1. **JDK 25** — wybraliśmy tę wersję świadomie, ponieważ jest używana w pracy. W wygenerowanym projekcie korzystamy ze Spring Boot **4.1.2** zamiast pierwotnie planowanego 3.x; przykłady będziemy dopasowywać do tej wersji.
2. **VS Code** oraz rozszerzenia: Extension Pack for Java i Spring Boot Extension Pack. Opcjonalnie: ESLint, Prettier i Docker.
3. **Node.js 22 LTS** i npm — uruchamianie Vite i testów frontendu. Sprawdzimy wymagania wybranej wersji Vite; jeśli się zmienią, dopasujemy Node. React pozostaje w głównej wersji 18, zgodnie z założeniem.
4. **Git** i **Docker Desktop** albo działający Docker Engine z Compose — lokalne repozytorium i baza. Docker nie jest konieczny do pisania Javy, ale upraszcza uruchomienie Oracle. Na Windows w razie potrzeby skonfiguruj WSL 2 według dokumentacji Dockera.
5. **Maven**: użyjemy Maven Wrapper (`mvnw`), wygenerowanego razem z projektem. Globalna instalacja Mavena nie jest konieczna.

Oracle Database Free wymaga odpowiednich zasobów i zgodności architektury. Przed pobraniem sprawdź wymagania i warunki użycia oficjalnego obrazu Oracle: https://github.com/oracle/docker-images/tree/main/OracleDatabase/SingleInstance . Jeśli Twój system lub architektura go nie obsługują, wybierzemy odpowiedni sposób instalacji lub zdalną instancję Oracle; nie zakładamy, że kontener zadziała na każdym komputerze.

### 4.2. Otwieramy repozytorium i sprawdzamy narzędzia

1. W VS Code wybierz **File → Open Folder** i otwórz katalog `stock-pulse`.
2. Otwórz terminal: **Terminal → New Terminal**. Wykonaj:

```bash
java -version
node --version
npm --version
git --version
docker --version
docker compose version
```

`java -version` i wynik `./mvnw -version` w backendzie powinny wskazać JDK 25; jeśli nie, ustaw `JAVA_HOME` na katalog JDK i dodaj jego `bin` do `PATH`, po czym uruchom terminal ponownie. W VS Code można też wybrać JDK przez **Java: Configure Java Runtime**. Sprawdź `docker info`: sama instalacja klienta nie oznacza działającego silnika. W Windows PowerShell komendy powyżej są takie same. W kolejnych przykładach `./mvnw` zastąp w PowerShell przez `.\mvnw.cmd`.

### 4.3. Docelowy układ katalogów

```text
stock-pulse/
├── backend/
│   ├── mvnw, mvnw.cmd, .mvn/   # Maven Wrapper
│   ├── pom.xml
│   └── src/main/ oraz src/test/
├── frontend/
│   ├── package.json
│   └── src/
├── compose.yaml
├── .env                         # lokalny, NIGDY do Git
├── .env.example                 # same nazwy i przykładowe wartości
├── .gitignore
├── README.md
└── plan.md
```

To planowany układ, nie istniejące jeszcze pliki. Dla Javy proponuję pakiet `pl.stockpulse` i katalog `backend/src/main/java/pl/stockpulse`. Nazwy pakietów są małymi literami; nie wymagają posiadania domeny.

### 4.4. Sekrety i zmienne środowiskowe

Najpierw utworzymy `.gitignore`, zanim zapiszemy jakiekolwiek hasła. Minimalny fragment:

```gitignore
.env
.env.*
!.env.example
backend/target/
frontend/node_modules/
frontend/dist/
```

Przykładowy **`.env.example`** nie zawiera prawdziwych sekretów:

```dotenv
ORACLE_PASSWORD=replace_with_local_password
DB_URL=jdbc:oracle:thin:@localhost:1521/FREEPDB1
DB_USERNAME=stock_pulse
DB_PASSWORD=replace_with_app_password
ALPHA_VANTAGE_API_KEY=replace_with_api_key
```

Tworzymy lokalne `.env` na podstawie przykładu i wpisujemy własne wartości; nigdy go nie commitujemy. `.gitignore` nie usuwa pliku już śledzonego przez Git — przed commitem zawsze sprawdzimy `git status`. Wyciekły klucz trzeba unieważnić i wymienić, a nie tylko usunąć plik.

**Ważne:** `.env` nie jest automatycznie czytany przez zwykły Spring Boot. W naszym układzie backend będzie uruchamiany z katalogu `backend`, a Spring dostanie jawny import z katalogu nadrzędnego:

```properties
# backend/src/main/resources/application.properties
spring.config.import=optional:file:../.env[.properties]
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

Ten import traktuje plik jak properties: używamy prostych wpisów `KLUCZ=wartość` i bezpiecznych haseł bez znaków wymagających escapowania w tym formacie. Zmienne środowiskowe systemu też można przekazać zamiast pliku. Import jest opcjonalny, ale brak wymaganych wartości połączenia uniemożliwi uruchomienie funkcji wymagających bazy. Jeśli uruchamiasz aplikację z innego katalogu roboczego, ścieżkę importu trzeba dopasować; skonfigurujemy VS Code z `backend` jako working directory. Docker Compose natomiast czyta główny `.env` do podstawiania wartości we własnej konfiguracji — to osobny mechanizm. Nie umieszczamy klucza w `VITE_*`: takie wartości trafiają do kodu dostępnego w przeglądarce.

### 4.5. Lokalny Oracle

1. Sprawdzimy oficjalny obraz Oracle Database Free, jego licencję, obsługę Twojej platformy oraz sposób dostępu do registry. Przygotujemy `compose.yaml` z oficjalnym obrazem, wolumenem danych, portem `1521` i hasłem z `.env`. Dokładny tag ustalimy po sprawdzeniu dostępności obrazu, zamiast zakładać go w ciemno.
2. Z katalogu głównego uruchomimy `docker compose up -d` i sprawdzimy `docker compose logs` oraz stan kontenera. Pierwsze przygotowanie bazy może potrwać kilka minut; sam status „running” nie oznacza jeszcze gotowości bazy.
3. Utworzymy osobnego użytkownika aplikacji `stock_pulse` w PDB `FREEPDB1` z prawami niezbędnymi do tworzenia i używania jej obiektów. Administrator nie będzie użytkownikiem aplikacji. Konkretne polecenia SQL i uprawnienia dopasujemy do wybranego obrazu w notatce tego etapu.
4. Ustawimy `DB_URL`, `DB_USERNAME` i `DB_PASSWORD`; przetestujemy połączenie. Zatrzymanie kontenera nie powinno usuwać wolumenu. `docker compose down -v` usuwa również dane — nie stosuj go, jeśli chcesz je zachować.

### 4.6. Tworzymy backend ze Spring Initializr

1. Otwórz https://start.spring.io/ lub użyj polecenia VS Code **Spring Initializr: Create a Maven Project**.
2. Wybierz **Maven**, **Java**, stabilną wersję **Spring Boot 4.1.2**, Java **25**, Group `pl.stockpulse`, Artifact `backend`, Packaging `Jar`.
3. Wybierz **Spring Web**, **Spring Data JPA**, **Validation**, **Oracle Driver** i **Flyway Migration**. Starter testowy JUnit/Spring Boot jest zwykle dodawany automatycznie; sprawdzimy `pom.xml`. Dla Oracle Flyway może wymagać osobnego modułu `flyway-database-oracle` zgodnego z wersją Flyway zarządzaną przez Spring Boot — sprawdzimy dokumentację i zależności.
4. Rozpakuj wygenerowany projekt do `backend/`, tak by `backend/pom.xml` był bezpośrednio w tym katalogu. Nie umieszczaj w nim kolejnego katalogu `backend/backend`.
5. W terminalu z katalogu `backend` uruchom `./mvnw -version` (Windows: `.\mvnw.cmd -version`), a następnie `./mvnw test`. Test kontekstu może potrzebować działającej bazy i konfiguracji — jeśli ich jeszcze nie mamy, przygotujemy osobny profil testowy lub wykonamy ten test po kroku 4.5. Nie obchodzimy błędu przez trwałe wyłączanie testów.
6. Po skonfigurowaniu połączenia i migracji uruchom `./mvnw spring-boot:run`; domyślny port to `8080`. Na tym etapie brak endpointów CRUD, więc odpowiedź 404 na `/` nie musi oznaczać awarii. Zatrzymaj program przez Ctrl+C.

W Mavenie `pom.xml` opisuje zależności i sposób budowania. Wrapper zapewnia użycie odpowiedniej wersji Mavena w projekcie. Oracle JDBC pośredniczy w komunikacji z bazą, Hibernate implementuje JPA, a Spring Data JPA upraszcza pracę z repozytoriami.

### 4.7. Tworzymy frontend React 18 + TypeScript

Z katalogu głównego repozytorium:

```bash
npm create vite@latest frontend -- --template react-ts
cd frontend
npm install
npm install react@18 react-dom@18 lodash
npm install -D @types/react@18 @types/react-dom@18 @types/lodash vitest @testing-library/react @testing-library/jest-dom @testing-library/user-event jsdom
npm run dev
```

Szablon Vite może domyślnie wybrać nowszy React, dlatego jawnie ustawiamy React i jego typy na 18. Zapisany lockfile pozwoli powtarzać instalację (`npm ci`). Jeśli instalator zgłosi konflikt wersji, dobierzemy zgodne wersje Vite/Vitest/Node po sprawdzeniu komunikatów; nie ignorujemy konfliktu na ślepo. Lodash wykorzystamy tylko tam, gdzie rzeczywiście upraszcza kod. Vitest i Testing Library wymagają dodatkowej konfiguracji — samo zainstalowanie pakietów nie uruchamia testów.

Frontend uruchomi się pod adresem pokazanym w terminalu Vite, zwykle `http://localhost:5173`. W przeglądarce powinna pojawić się strona startowa. W razie używania zdalnego podglądu konfiguracja hosta może wymagać dostosowania. Nie konfigurujemy przeglądarki do łączenia z backendem przez jej własny `localhost`: korzystamy ze ścieżek względnych.

Docelowa konfiguracja proxy w **`frontend/vite.config.ts`**, po połączeniu jej z konfiguracją React i testów:

```ts
server: {
  proxy: {
    '/api': 'http://localhost:8080',
  },
},
```

To adres używany przez **serwer Vite**, nie przez przeglądarkę. W kodzie React wywołujemy np. `/api/v1/stocks`. Przy osobnym kontenerze lub zdalnym backendzie adres proxy trzeba odpowiednio zmienić. Proxy dotyczy serwera deweloperskiego; produkcyjne wdrożenie wymaga własnego routingu.

### 4.8. Kontrola po setupie

- [ ] VS Code i Maven rozpoznają JDK 25 oraz katalog projektu.
- [ ] Oracle jest gotowy, istnieje osobny użytkownik aplikacji i działający wolumen.
- [ ] Backend uruchamia się z poprawną konfiguracją i potrafi połączyć się z bazą.
- [ ] Frontend wyświetla stronę startową, a `package.json` wskazuje React 18.
- [ ] `.env` jest ignorowany, `.env.example` nie zawiera sekretów.
- [ ] Wiemy, jak zatrzymać procesy i jak uruchomić je ponownie.

---

## 5. Szczegółowy plan nauki i implementacji

### Etap 1 — podstawy Javy, Springa i HTTP

**Cel:** zrozumieć kod, który będziemy pisać. Omówimy klasy, obiekty, konstruktory, pola, metody, `public`/`private`, typy, `BigDecimal`, `Optional`, kolekcje, wyjątki i testy. Następnie HTTP: metoda, URL, nagłówki, JSON i status. W Springu: komponenty, wstrzykiwanie zależności przez konstruktor, kontroler i serwis. Pokażemy mały przykład, a potem usuniemy lub zastąpimy go właściwym kodem. **Gotowe:** potrafisz wyjaśnić drogę żądania od klienta do metody i odpowiedzi.

### Etap 2 — baza, migracje i model

**Co i dlaczego:** przygotujemy wersjonowaną migrację Flyway `backend/src/main/resources/db/migration/V1__create_stocks.sql`, encję `Stock` i repozytorium. Migracja definiuje kolumny, klucz główny, ograniczenie unikalności symbolu i precyzję ceny. Ustalimy sposób generowania ID zgodny z Oracle. Nie używamy `ddl-auto=create` do kasowania schematu przy starcie; ustawimy `validate` po zastosowaniu migracji. `BigDecimal` i `NUMBER`, nie `double`, chronią przed typowymi błędami reprezentacji pieniędzy. Czas zapisujemy jako `Instant`/UTC; dopasujemy mapowanie i typ Oracle w testach.

**Pliki:** migracja, `stock/Stock.java`, `stock/StockRepository.java`, konfiguracja. **Gotowe:** migracja działa również przy kolejnym uruchomieniu, encja odpowiada schematowi, duplikat symbolu blokuje baza. Omówimy różnicę pomiędzy klasą Javy, encją i wierszem tabeli.

### Etap 3 — tworzenie i lista

**Co i dlaczego:** oddzielimy kontrakt HTTP od encji: `StockCreateRequest`, `StockResponse`, `StockService`, `StockController`. Walidacja `@Valid`, `@NotBlank`, `@PositiveOrZero` i ograniczenia długości chronią wejście; normalizujemy symbol do wielkich liter i przycinamy tekst. `POST` zwraca 201 oraz `Location`, `GET` zwraca listę DTO. Konflikt symbolu kończy się 409, również przy równoległych zapisach dzięki ograniczeniu w bazie. **Gotowe:** testy poprawnego zapisu, niepoprawnych danych i duplikatu; dane są widoczne po restarcie.

### Etap 4 — szczegóły, aktualizacja i usuwanie

**Co i dlaczego:** dodamy `GET /{id}`, `PUT /{id}` i `DELETE /{id}`. `PUT` zastępuje komplet edytowalnych pól; identyfikator pochodzi z URL, nie z body. Nieistniejący ID daje 404. Usunięcie zwraca 204 bez body. Centralny `@RestControllerAdvice` mapuje błędy na przewidywalny JSON; walidacja daje 400. **Gotowe:** scenariusze sukcesu i odmowy przetestowane, encja nie wycieka jako kontrakt API.

### Etap 5 — dostawca i synchronizacja przy starcie

**Co i dlaczego:** wydzielimy klienta dostawcy, konfigurację URL/klucza, modele jego odpowiedzi i serwis synchronizacji. Po gotowości aplikacji uruchomimy zadanie startowe dla trzech symboli. Każdy symbol obsługujemy niezależnie: błąd jednego nie usuwa wcześniej zapisanych danych i nie blokuje pozostałych. Ustawimy timeouty; odróżnimy brak danych, limit dostawcy i błąd sieci. Nie logujemy klucza ani pełnego URL z kluczem.

**Jawna reguła konfliktów:** synchronizacja jest upsertowana po znormalizowanym symbolu; nowy rekord jest dodawany, a istniejącemu aktualizujemy pola rynkowe, kiedy otrzymamy poprawny wynik. Ręczna edycja tych pól może więc zostać nadpisana po ponownym starcie — pokażemy to w UI i dokumentacji. Usunięty symbol z listy startowej może zostać ponownie dodany przy następnym starcie. To świadomy kompromis MVP, nie trwałe wykluczenie symbolu. Źródło czasu notowania i waluty zależy od pól dostawcy; nie będziemy ich zgadywać, a brakujące wartości zaprojektujemy po sprawdzeniu faktycznej odpowiedzi.

Brak klucza lub awaria dostawcy: logujemy bezpieczne ostrzeżenie, backend nadal działa z istniejącymi danymi; nie tworzymy fałszywych notowań. **Gotowe:** testy mockują HTTP, obejmują poprawną odpowiedź, ponowny start, częściową awarię, limit i brak klucza. Test manualny uwzględnia aktualny limit darmowego konta.

### Etap 6 — frontend: lista i szczegóły

Zorganizujemy `frontend/src` według odpowiedzialności: klient API, typy, komponenty i widoki. `fetch` używa ścieżki względnej. Komponent rozróżnia ładowanie, pustą listę, dane i błąd; kwota i czas mają czytelny format, z zaznaczeniem że dane mogą być opóźnione. Nauczymy się `useState`, `useEffect`, propsów i obsługi odpowiedzi HTTP. **Gotowe:** lista i szczegóły działają dla danych w bazie, testy komponentów symulują odpowiedzi bez prawdziwego API.

### Etap 7 — frontend: formularze i CRUD

Dodamy formularz tworzenia i edycji, potwierdzenie usuwania, stan zapisu i komunikaty o błędach. Walidacja w przeglądarce pomaga użytkownikowi, ale nie zastępuje walidacji backendu. Po zapisie odświeżymy dane bez ukrywania błędów. Omówimy kontrolowane pola, zdarzenia i przepływ stanu. **Gotowe:** pełna ścieżka dodaj → zobacz → edytuj → usuń jest przetestowana; UI informuje o regule synchronizacji.

Style: zdecydowaliśmy się na **Tailwind CSS + shadcn/ui**. W etapie frontendu skonfigurujemy je według aktualnej dokumentacji dla Vite i React 18, sprawdzając zgodność wersji. Dodamy tylko potrzebne komponenty, np. Button, Input i Table. shadcn/ui kopiuje kod komponentów do projektu, więc odpowiadamy za jego aktualizację i dostępność; nadal stosujemy semantyczne HTML i testujemy obsługę klawiatury. Nie musimy pisać całego wyglądu w czystym CSS, choć plik globalnych stylów nadal może być potrzebny do konfiguracji Tailwinda.

### Etap 8 — paginacja, sortowanie, filtrowanie

`GET /api/v1/stocks` przyjmuje `page` (od 0), `size`, `sort` oraz opcjonalne `minPrice` i `maxPrice`. Spring Data `Pageable` i jawna lista dozwolonych pól sortowania ograniczają przypadkowe zapytania. `price,asc` i `price,desc` to sortowanie, nie filtrowanie. Cena bez waluty może porównywać różne waluty — UI wyjaśni to ograniczenie lub dodamy filtr waluty. Ustalimy limit `size`, domyślny porządek i stabilny dodatkowy klucz ID. Frontend pokaże sterowanie stronami oraz filtr. **Gotowe:** przetestowane granice stron, niepoprawne parametry, sortowanie i filtry.

### Etap 9 — historia, opcjonalnie

Nie udajemy, że dostawca udostępnia darmową historię. Jeśli jej nie ma, zachowujemy własne obserwacje w osobnej tabeli `stock_quotes`: ID, powiązanie z papierem, cena, waluta, czas notowania i czas pobrania. Synchronizacja zapisuje obserwację tylko dla poprawnej odpowiedzi; ustalimy zasadę deduplikacji i zachowanie usuwania papieru przed implementacją. `GET /api/v1/stocks/{id}/history?from=...&to=...` zwróci obserwacje z zakresu UTC, np. ostatnich 7 dni. Pierwszego dnia widoczny będzie tylko zebrany fragment, a nie pełny tydzień; uruchamianie aplikacji przez kilka dni lub późniejszy harmonogram zwiększy zbiór. **Gotowe:** testy zakresów, duplikatów i pustej historii; ewentualny wykres opisuje luki w danych.

### Etap 10 — dopracowanie

README opisze wymagania, konfigurację, uruchomienie obu części, API, testy oraz ograniczenia dostawcy i dane opóźnione. Sprawdzimy formatowanie, stan Git, komunikaty błędów i logi, a także czy `.env` nie jest śledzony. Rozważymy CI uruchamiające testy bez prawdziwego klucza. Wersję API zmieniamy przy niekompatybilnej zmianie kontraktu, nie przy każdym commicie. Nie wdrażamy publicznie CRUD bez wcześniejszego zaprojektowania uwierzytelniania i autoryzacji.

---

## 6. Kontrakt API i model danych

### 6.1. Rekord w MVP

| Pole | Znaczenie | Reguła |
|---|---|---|
| `id` | identyfikator w naszej bazie | generowany przez backend/bazę |
| `symbol` | symbol papieru | wymagany, normalizowany, unikalny |
| `name` | czytelna nazwa | wymagana; szczegóły dostępności u dostawcy sprawdzimy |
| `price` | ostatnia zapisana cena | nieujemna, precyzja dziesiętna |
| `currency` | waluta ceny | kod waluty, np. `USD`; nie zakładamy dla wszystkich symboli |
| `quotedAt` | czas notowania od dostawcy | UTC, może być nieznany, jeśli dostawca nie przekazuje wiarygodnego czasu |
| `updatedAt` | czas zapisu w aplikacji | UTC, ustalany przez backend |

Przy integracji mogą być potrzebne pola opcjonalne lub konfiguracja metadanych — ich zasady ustalimy przed tworzeniem migracji i dopasujemy implementację. JSON nie zachowuje typu `BigDecimal`; backend waliduje precyzję, a frontend powinien unikać niepotrzebnych obliczeń finansowych na `number`.

### 6.2. Ścieżki

| Metoda i ścieżka | Działanie | Sukces | Typowe błędy |
|---|---|---|---|
| `GET /api/v1/stocks` | lista; później parametry paginacji | 200 | 400 dla błędnych parametrów |
| `GET /api/v1/stocks/{id}` | szczegóły | 200 | 404 |
| `POST /api/v1/stocks` | dodanie | 201 + `Location` | 400, 409 |
| `PUT /api/v1/stocks/{id}` | pełna zmiana edytowalnych pól | 200 | 400, 404, 409 |
| `DELETE /api/v1/stocks/{id}` | usunięcie | 204 | 404 |
| `GET /api/v1/stocks/{id}/history` | opcjonalna historia z zakresu | 200 | 400, 404 |

Przykładowe ręczne tworzenie — `quotedAt` jest opcjonalne, `id` i `updatedAt` nadaje serwer:

```http
POST /api/v1/stocks HTTP/1.1
Content-Type: application/json

{"symbol":"AAPL","name":"Apple Inc.","price":180.25,"currency":"USD","quotedAt":null}
```

`GET` początkowo zwróci tablicę. Etap paginacji zmienia kształt odpowiedzi na obiekt z `items`, `page`, `size`, `totalElements` i `totalPages`; w ramach nauki lokalnej równocześnie zmienimy frontend. Gdyby API miało już zewnętrznych użytkowników, taka niekompatybilna zmiana wymagałaby nowej wersji lub wcześniejszego ustalenia tego kształtu od początku. Błędy planujemy jako np. `{"code":"STOCK_NOT_FOUND","message":"Stock not found"}`; szczegóły walidacji i format dopracujemy w notatce etapu 3–4.

## 7. Testowanie i bezpieczeństwo

- **Backend:** JUnit 5 i Mockito dla logiki; testy kontrolerów z MockMvc i testy integracyjne migracji/repozytorium na Oracle. H2 nie potwierdza zgodności SQL z Oracle. Możemy użyć osobnego schematu testowego lub Testcontainers z kompatybilnym obrazem, po sprawdzeniu wymagań i licencji. Nigdy nie wskazujemy testów czyszczących na bazę z cennymi danymi.
- **Frontend:** Vitest + JSDOM + React Testing Library, `user-event` do interakcji, mockowanie `fetch`. Sprawdzamy zachowanie widoczne dla użytkownika: ładowanie, pusty stan, błędy, formularze i usuwanie.
- **Bezpieczeństwo:** żadnych prawdziwych kluczy w Git, logach, URL pokazywanych użytkownikowi ani kodzie React. Dostawca może wymagać klucza w query string — ukrywamy go przed klientem i nie logujemy pełnego URL. Ograniczamy walidację wejścia, timeouty i uprawnienia bazy. Lokalny brak logowania jest świadomym ograniczeniem.
- **Przykładowa kontrola:** `git status --short`, `./mvnw test` w `backend`, `npm test` w `frontend` po dodaniu skryptu. Konkretne komendy integracyjne określimy po wybraniu sposobu uruchomienia testowej bazy.

## 8. Jak będą wyglądały notatki i nasza współpraca

Dla każdego etapu poprosisz mnie o notatkę i będziemy implementować go wspólnie, w tempie dopasowanym do Ciebie. Możemy dzielić większy etap na podpunkty. Na początku ustalimy, czy chcesz samodzielnie pisać kod z moimi wskazówkami, czy chcesz, żebym przygotował fragment do omówienia. Nie przechodzimy automatycznie do następnego etapu.

Szablon nawiązujący do Twojego przykładu:

1. **Spis punktów i charakter części** — co jest do czytania, co jest zadaniem przy komputerze.
2. **Co teraz piszemy i dlaczego właśnie to?** — miejsce w projekcie i związek z poprzednim krokiem.
3. **Potrzeba, odpowiedzialność i decyzje** — pojęcia Javy/Springa, granice zaufania oraz alternatywy.
4. **Kolejność powstawania** — ścieżki plików i małe czynności w VS Code.
5. **Kod i droga danych** — krótki, spójny fragment; przed nim cel i kontekst, po nim składnia linia po linii i efekt.
6. **Sukcesy, odmowy i typowe błędy** — przykłady żądań, odpowiedzi i diagnostyka.
7. **Sprawdzenie i testy** — polecenia, oczekiwane wyniki i kryterium ukończenia.
8. **Podsumowanie i ćwiczenie** — co już działa, czego jeszcze nie ma i pytania do samodzielnego wyjaśnienia.

Notatki będą objaśniać *dlaczego*, nie tylko podawać gotowy kod. Przykłady będą dopasowane do faktycznego stanu repozytorium; jeśli decyzja zmieni się podczas nauki, zaktualizujemy plan i kontrakt.

## 9. Od czego zaczynamy?

Pierwsza wspólna część to **etap 0: setup**, podzielony w razie potrzeby na instalację narzędzi, Oracle, backend i frontend. Napisz, jakiego systemu operacyjnego używasz (Windows, macOS czy Linux), a dopasuję instrukcję i polecenia do Twojego komputera. Na koniec każdej części sprawdzimy wynik, zanim przejdziemy dalej.