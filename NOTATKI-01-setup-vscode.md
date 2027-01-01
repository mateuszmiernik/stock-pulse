# 01. Setup projektu Stock Pulse w VS Code

## Spis punktów

- **1.1. Co tworzymy ręcznie, a co się wygeneruje?**
- **1.2. Otwieramy istniejące repozytorium i sprawdzamy narzędzia**
- **1.3. Tworzymy pliki konfiguracji w katalogu głównym**
- **1.4. Uruchamiamy Oracle i tworzymy użytkownika aplikacji**
- **1.5. Generujemy i uruchamiamy backend Spring Boot**
- **1.6. Generujemy i uruchamiamy frontend React**
- **1.7. Łączymy frontend z backendem przez proxy**
- **1.8. Końcowe sprawdzenie i co dalej**

## Charakter tej części

To instrukcja do wykonania przy komputerze. Zakładam, że masz już zainstalowane programy. Nie będziemy jeszcze implementować akcji, CRUD-a ani pobierania danych finansowych. Celem jest przygotowanie **działającego szkieletu**: bazy, backendu i frontendu, z którego wystartujemy w kolejnych notatkach.

**Na razie niczego z tej instrukcji nie wygenerowałem w repozytorium.** Przykłady poniżej pokazują, co zrobisz samodzielnie w kolejnych krokach. Nie musisz znać całego kodu na pamięć — przy każdym pliku wyjaśniam jego rolę.

---

## 1.1. Co tworzymy ręcznie, a co się wygeneruje?

To najważniejsza odpowiedź na Twoje pytanie: **nie tworzymy ręcznie całej struktury projektu**.

| Element | Jak powstaje? | Po co? |
|---|---|---|
| Katalog `stock-pulse` | Już istnieje — otwierasz go w VS Code | Główny katalog repozytorium |
| `backend/` wraz z `pom.xml`, `src/`, `mvnw` | Generuje Spring Initializr; Ty rozpakowujesz wynik do `backend/` | Szkielet aplikacji Java |
| `frontend/` wraz z `package.json` i `src/` | Generuje polecenie `npm create vite` | Szkielet aplikacji React |
| `.gitignore`, `.env.example`, `.env`, `compose.yaml` | Tworzymy ręcznie w głównym katalogu | Ignorowanie sekretów, konfiguracja i baza |
| `application.properties` | Zwykle generuje Initializr; zmieniamy jego zawartość | Konfiguracja Springa |
| `vite.config.ts` | Generuje Vite; później go edytujemy | Konfiguracja serwera frontendowego |
| Tabele i pliki `Stock.java` itd. | **Jeszcze ich nie tworzymy** | Powstaną w kolejnych etapach |

Docelowo po tym setupie zobaczysz mniej więcej:

```text
stock-pulse/                    ← ten katalog otwierasz w VS Code
├── backend/                    ← wygenerowany przez Spring Initializr
│   ├── .mvn/
│   ├── mvnw
│   ├── mvnw.cmd
│   ├── pom.xml
│   └── src/
├── frontend/                   ← wygenerowany przez Vite
│   ├── package.json
│   ├── package-lock.json
│   ├── vite.config.ts
│   └── src/
├── .env                        ← ręcznie, tylko na Twoim komputerze
├── .env.example                ← ręcznie, bez prawdziwych haseł
├── .gitignore                  ← ręcznie
├── compose.yaml                ← ręcznie
├── plan.md
└── 01-setup-vscode.md
```

Foldery `.git`, `node_modules` i pozostałe pliki wygenerowane przez narzędzia też mogą być widoczne. To normalne. **Nie usuwaj ani nie twórz ponownie folderu `.git`.**

## 1.2. Otwieramy repozytorium i sprawdzamy narzędzia

1. W VS Code wybierz **File → Open Folder** i otwórz istniejący folder `stock-pulse`. Nie zakładaj kolejnego repozytorium wewnątrz niego.
2. Otwórz terminal przez **Terminal → New Terminal**. Każdy nowy terminal domyślnie powinien wskazywać główny folder projektu.
3. Sprawdź instalacje:

```bash
java -version
node --version
npm --version
git --version
docker --version
docker compose version
docker info
```

**Jak odczytać wynik?** `java -version` powinno pokazać Javę 21. `docker info` sprawdza kontakt z działającym silnikiem Dockera, nie tylko obecność programu. Przyjmujemy Node 22 LTS lub nowszą wersję wspieraną przez aktualnie generowany Vite; jeśli Vite wyświetli inne konkretne wymagania, zastosuj je. W Windows Docker Desktop musi być uruchomiony, a w razie potrzeby korzystać z WSL 2.

W VS Code przydadzą się rozszerzenia **Extension Pack for Java** i **Spring Boot Extension Pack**. Jeśli terminal pokazuje inne JDK niż VS Code, użyj polecenia **Java: Configure Java Runtime** z palety poleceń (`Ctrl+Shift+P`, na macOS `Cmd+Shift+P`).

> Przykłady niżej używają `cd` działającego w PowerShell, bash i zsh. Tam, gdzie skrypt Mavena różni się w Windows, pokazuję obie wersje. Jeśli korzystasz z innej konfiguracji lub czegoś nie da się uruchomić, podaj mi system operacyjny oraz dokładny komunikat — dopasujemy instrukcję.

## 1.3. Tworzymy pliki konfiguracji w katalogu głównym

### Najpierw `.gitignore`

W panelu **Explorer** kliknij prawym przyciskiem folder `stock-pulse` → **New File** → wpisz `.gitignore`. Jeśli plik już istnieje, dopisz brakujące linie zamiast usuwać jego dotychczasową zawartość.

```gitignore
.env
.env.*
!.env.example
backend/target/
frontend/node_modules/
frontend/dist/
```

**Co oznacza każda linia?**

- `.env` — Git ma ignorować główny plik z lokalnymi hasłami i kluczami.
- `.env.*` — ignoruje też pliki o nazwach takich jak `.env.local`.
- `!.env.example` — znak `!` robi wyjątek od poprzedniej reguły: przykład bez sekretów można śledzić w Git. Kolejność ma tu znaczenie.
- `backend/target/` — ignoruje wyniki kompilowania backendu, które Maven potrafi odtworzyć.
- `frontend/node_modules/` — ignoruje zainstalowane pakiety npm; lista zależności i lockfile zostają w projekcie.
- `frontend/dist/` — ignoruje wygenerowaną produkcyjną paczkę frontendu.

`.gitignore` nie usuwa plików i nie przestaje śledzić pliku, który już był dodany do Git — sprawdzimy to w 1.8.

### Następnie `.env.example`

Utwórz w tym samym katalogu `.env.example`:

```dotenv
ORACLE_PASSWORD=replace_with_oracle_admin_password
DB_URL=jdbc:oracle:thin:@localhost:1521/FREEPDB1
DB_USERNAME=stock_pulse
DB_PASSWORD=replace_with_app_password
ALPHA_VANTAGE_API_KEY=replace_with_api_key
```

To **wzór**, który będzie można przechowywać w repozytorium. Każda linia ma postać `NAZWA=wartość`:

- `ORACLE_PASSWORD` — hasło administratora ustawiane przy pierwszym tworzeniu bazy w kontenerze. Korzysta z niego Compose przy konfiguracji Oracle; backend nie powinien logować się jako administrator.
- `DB_URL` — adres bazy dla sterownika JDBC. `jdbc:oracle:thin:` wybiera sterownik Oracle, `localhost:1521` wskazuje serwer i port dostępny z Twojego komputera, a `FREEPDB1` to nazwa usługi w przykładowej instalacji.
- `DB_USERNAME` — nazwa osobnego użytkownika aplikacji, którego utworzymy w bazie.
- `DB_PASSWORD` — hasło tego użytkownika; to nie musi być to samo hasło co `ORACLE_PASSWORD`.
- `ALPHA_VANTAGE_API_KEY` — przyszły klucz do zewnętrznego API, potrzebny dopiero podczas integracji. Na tym etapie może pozostać przykładowy.

Nie wstawiaj do `.env.example` prawdziwych haseł. Sam przykład niczego nie uruchamia — stanowi instrukcję dla osoby konfigurującej projekt.

### Teraz lokalny `.env`

Utwórz osobny plik `.env` obok `.env.example`, skopiuj do niego te same linie i zmień:

- `ORACLE_PASSWORD` na własne hasło administratora bazy;
- `DB_PASSWORD` na inne hasło przyszłego użytkownika aplikacji.

Na potrzeby pierwszego uruchomienia użyj silnych haseł zgodnych z wymaganiami Oracle, składających się tylko z liter i cyfr, zaczynających się od litery. Dzięki temu unikamy różnic w interpretacji znaków specjalnych przez Compose, Java properties i SQL. Nie używaj cudzysłowów ani spacji wokół `=`. Zachowaj hasła prywatnie. `DB_URL` i `DB_USERNAME` na razie pozostają jak w przykładzie. Wartość klucza API może pozostać przykładowa.

**Dlaczego dwa pliki?** `.env.example` pokazuje, jakie ustawienia są potrzebne, a ignorowany `.env` zawiera Twoje lokalne wartości. Spring Boot nie wczytuje tego pliku sam z siebie — w 1.5 dodamy jawny import. Docker Compose korzysta z `.env` do podstawiania zmiennych w swoim pliku: to osobny mechanizm.

## 1.4. Uruchamiamy Oracle i tworzymy użytkownika aplikacji

### Co robimy i dlaczego?

Docker uruchomi osobny kontener z bazą Oracle Database Free. Dane bazy znajdą się w nazwanym wolumenie, a nie w repozytorium. Potem w bazie utworzymy konto aplikacji, aby nie łączyć backendu jako administrator.

**Zanim zaczniesz:** oficjalny obraz Oracle wymaga kompatybilnego systemu i architektury oraz akceptacji warunków użycia. Sprawdź dokumentację obrazu i jego dostępność: [Oracle Database Free w Oracle Container Registry](https://container-registry.oracle.com/) oraz [repozytorium Oracle Docker Images](https://github.com/oracle/docker-images/tree/main/OracleDatabase/SingleInstance). Poniższy przykład zakłada dostępny obraz `container-registry.oracle.com/database/free:latest`, usługę `FREEPDB1` i port 1521. Jeśli Twój komputer, konto registry lub wersja obrazu wymagają innej konfiguracji, zatrzymaj się i daj mi znać — nie zmieniaj losowo nazwy obrazu.

### Krok A: plik Compose

Utwórz w głównym katalogu `compose.yaml`:

```yaml
services:
  oracle:
    image: container-registry.oracle.com/database/free:latest
    ports:
      - "1521:1521"
    environment:
      ORACLE_PWD: ${ORACLE_PASSWORD}
    volumes:
      - oracle_data:/opt/oracle/oradata

volumes:
  oracle_data:
```

### Rozbieramy `compose.yaml` na części

YAML zapisuje dane przez pary `klucz: wartość` i **wcięcia spacjami**. Wcięcia pokazują, co należy do czego; nie zastępuj ich tabulatorami. Myślnik oznacza element listy. Ten plik jest przepisem dla Docker Compose, a nie kodem Java:

- `services:` rozpoczyna listę usług, które Compose ma uruchamiać.
- `oracle:` to wybrana przez nas nazwa usługi. Używamy jej później w `docker compose logs oracle` i `docker compose exec oracle ...`; nie musi być nazwą bazy ani użytkownika.
- `image: container-registry.oracle.com/database/free:latest` wskazuje obraz: gotowy pakiet, na którego podstawie Docker tworzy kontener. `latest` oznacza wskazywany przez dostawcę aktualny tag, **nie niezmienną wersję**. Po sprawdzeniu dostępności warto przypiąć konkretny tag, aby kolejne instalacje były bardziej powtarzalne.
- `ports:` definiuje mapowanie portów, a `- "1521:1521"` jest jednym elementem tej listy. Pierwsze `1521` to port komputera, drugie — port wewnątrz kontenera. Cudzysłowy zapewniają traktowanie zapisu jako tekstu YAML. W tym przykładzie port może być dostępny również poza komputerem, zależnie od sieci i firewalla; do lokalnej pracy można ograniczyć go do `"127.0.0.1:1521:1521"`.
- `environment:` ustawia zmienne **wewnątrz kontenera**. `ORACLE_PWD` to nazwa oczekiwana przez obraz Oracle; `${ORACLE_PASSWORD}` Compose zastępuje wartością z głównego `.env`. To dwie różne nazwy po dwóch stronach podstawienia.
- `volumes:` pod usługą podłącza `oracle_data` do `/opt/oracle/oradata`, czyli miejsca przechowywania danych w kontenerze. Dwukropek rozdziela nazwę wolumenu i ścieżkę wewnątrz kontenera.
- Końcowe `volumes:` na poziomie głównym deklaruje nazwany wolumen `oracle_data`. Docker zarządza nim poza katalogiem kodu, więc odtworzenie kontenera nie musi oznaczać utraty danych.

Droga ustawienia: `.env: ORACLE_PASSWORD` → podstawienie Compose → `ORACLE_PWD` w kontenerze → inicjalizacja Oracle. Nie wpisujemy hasła bezpośrednio do `compose.yaml` i nie publikujemy go w logach.

> Jeśli na Twoim komputerze port 1521 jest zajęty, ustalimy inny port hosta i zmienimy zarówno lewą stronę mapowania, jak i `DB_URL`. Hasło administratora jest ustawiane podczas pierwszej inicjalizacji danych; sama późniejsza zmiana `.env` nie zmienia hasła już utworzonej bazy.

### Krok B: uruchomienie bazy

W terminalu **z głównego katalogu `stock-pulse`**:

```bash
docker compose up -d
docker compose ps
docker compose logs oracle
```

`docker compose up -d` pobiera brakujący obraz, tworzy potrzebne zasoby i uruchamia usługę w tle (`-d`). `docker compose ps` pokazuje stan usług, a `docker compose logs oracle` wyświetla logi usługi o nazwie `oracle`. Plik `compose.yaml` i `.env` Compose znajduje w katalogu projektu, dlatego uruchamiamy komendy stąd.

Pierwsze pobranie obrazu i utworzenie bazy może potrwać kilka minut. W logach poczekaj na komunikat o gotowości bazy, np. `DATABASE IS READY TO USE!`. Kontener w stanie `running` nie gwarantuje, że baza jest już gotowa. W razie błędu pobrania sprawdź dostęp do registry, platformę i warunki obrazu. Jeśli logi zawierają dane wrażliwe, usuń je przed przesłaniem komukolwiek.

### Krok C: osobne konto aplikacji

Kiedy baza jest gotowa, uruchom SQL*Plus wewnątrz kontenera:

```bash
docker compose exec oracle sqlplus / as sysdba
```

Po znaku zachęty `SQL>` wpisz poniższe polecenia. Zastąp `TU_WPISZ_DB_PASSWORD` **dokładnie** hasłem `DB_PASSWORD` z lokalnego `.env`. To polecenie wykonujesz lokalnie w SQL*Plus, a nie w pliku repozytorium.

```sql
ALTER SESSION SET CONTAINER = FREEPDB1;
CREATE USER stock_pulse IDENTIFIED BY TOSTER@2026!
GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE TO stock_pulse;
ALTER USER stock_pulse QUOTA UNLIMITED ON USERS;
EXIT;
```

**Co właśnie wpisaliśmy?** `docker compose exec oracle ...` uruchamia polecenie w już działającym kontenerze usługi `oracle`. `sqlplus / as sysdba` otwiera konsolę SQL z uprawnieniami administratora wewnątrz kontenera; te uprawnienia są tylko do przygotowania bazy, nie dla aplikacji.

- `ALTER SESSION SET CONTAINER = FREEPDB1;` wybiera bazę PDB, w której ma powstać konto. Średnik kończy polecenie SQL.
- `CREATE USER stock_pulse IDENTIFIED BY ...;` tworzy użytkownika i ustawia jego hasło. Hasło wstawiasz tylko lokalnie; tekst `TU_WPISZ_DB_PASSWORD` nie jest zmienną, którą SQL*Plus sam zastąpi.
- `GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE TO stock_pulse;` daje odpowiednio prawo do logowania, tworzenia tabel oraz sekwencji. Sekwencja może posłużyć do generowania identyfikatorów.
- `ALTER USER ... QUOTA UNLIMITED ON USERS;` pozwala użytkownikowi zajmować miejsce w przestrzeni danych `USERS`; to wygodny wybór dla lokalnej nauki, nie uniwersalna polityka produkcyjna.
- `EXIT;` zamyka SQL*Plus i wraca do terminala. Konto pozostaje w bazie. Przy innej konfiguracji obrazu nazwa PDB lub tablespace może się różnić — wtedy sprawdzimy ją przed wykonaniem poleceń. Jeśli użytkownik już istnieje, nie wykonuj ich ponownie na ślepo: sprawdźmy jego stan i hasło.

Ta baza nie ma jeszcze tabel aplikacji. Utworzymy je później w migracji, zamiast klikać je ręcznie. Aby zatrzymać kontener bez usuwania danych: `docker compose stop`. Ponowne uruchomienie: `docker compose up -d`. **Nie używaj `docker compose down -v`**, jeżeli chcesz zachować wolumen i jego dane.

## 1.5. Generujemy i uruchamiamy backend Spring Boot

### Krok A: generowanie projektu

1. Otwórz [Spring Initializr](https://start.spring.io/).
2. Ustaw:
   - **Project:** Maven;
   - **Language:** Java;
   - **Spring Boot:** stabilna dostępna wersja **3.x**;
   - **Group:** `pl.stockpulse`;
   - **Artifact:** `backend`;
   - **Packaging:** Jar;
   - **Java:** 25.
3. Dodaj zależności: **Spring Web**, **Spring Data JPA**, **Validation** i **Oracle Driver**. Testowy starter powinien znaleźć się w wygenerowanym `pom.xml` — sprawdzimy go po pobraniu.
4. Kliknij **Generate** i pobierz ZIP. Jeśli Initializr nie oferuje już Spring Boot 3.x albo którejś zależności, zatrzymaj się: wspólnie dobierzemy zgodny, wspierany sposób generowania. Nie wybieraj bez konsultacji nowszej głównej wersji tylko dlatego, że jest domyślna.
5. Rozpakuj ZIP tak, żeby plik `pom.xml` znajdował się dokładnie pod `stock-pulse/backend/pom.xml`. Jeśli archiwum zawiera katalog nadrzędny, przenieś **jego zawartość** do `backend/`. Nie twórz zagnieżdżenia `backend/backend/`. Nie uruchamiaj `git init` wewnątrz `backend`.
6. W VS Code rozwiń `backend` i sprawdź, czy są tam `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/` i `src/`. Pierwszy import projektu może chwilę potrwać.

**Co zostało wygenerowane?** `pom.xml` opisuje zależności Mavena, `src/main` zawiera aplikację, `src/test` testy, a `mvnw`/`mvnw.cmd` z katalogiem `.mvn` to Maven Wrapper. Dzięki niemu nie trzeba osobno instalować Mavena. Przy pierwszym użyciu pobiera on potrzebne pliki i wymaga dostępu do internetu.

Flyway i migracje dodamy świadomie w następnym etapie bazy, kiedy napiszemy pierwszy schemat. Na tym etapie nie tworzymy tabel ani encji.

### Krok B: konfiguracja Springa

Otwórz wygenerowany plik `backend/src/main/resources/application.properties`. Zastąp jego zawartość poniższą konfiguracją (jeżeli Initializr dodał nazwę aplikacji, możesz ją zachować):

```properties
spring.application.name=stock-pulse
spring.config.import=optional:file:../.env[.properties]
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=none
```

**Znaczenie poszczególnych ustawień:**

- `spring.application.name=stock-pulse` nadaje nazwę aplikacji wykorzystywaną m.in. w jej konfiguracji i logach; nie tworzy repozytorium ani bazy.
- `spring.config.import=optional:file:../.env[.properties]` włącza dodatkowe źródło konfiguracji. `file:` oznacza plik na dysku, `../` przejście o katalog wyżej względem katalogu roboczego `backend/`, a `[.properties]` mówi Springowi, w jakim formacie odczytać plik bez rozszerzenia. `optional:` pozwala pominąć brakujący plik, ale nie dostarcza brakujących haseł.
- `spring.datasource.url=${DB_URL}` ustawia adres połączenia. `${DB_URL}` to odwołanie do wartości konfiguracji, nie dosłowny adres. Analogicznie `username` i `password` pobierają `DB_USERNAME` oraz `DB_PASSWORD`. Wartości mogą pochodzić z importowanego pliku albo zmiennych środowiskowych.
- `spring.jpa.hibernate.ddl-auto=none` wyłącza automatyczne tworzenie lub zmianę schematu przez Hibernate. Dzięki temu baza nie zostanie po cichu zmodyfikowana przy starcie. Tabele utworzymy później migracją.

Droga danych: Spring czyta `.env` → podstawia wartości do ustawień `datasource` → sterownik Oracle JDBC używa ich przy łączeniu. JPA i Hibernate użyją tego połączenia do pracy z danymi.

Ścieżka jest względna wobec **katalogu roboczego procesu**, nie pliku `application.properties`. Dlatego niżej zawsze uruchamiamy Maven z `backend/`. Jeżeli w przyszłości użyjesz przycisku uruchamiania VS Code, sprawdź `cwd` w konfiguracji uruchomienia albo uruchamiaj z terminala.

### Krok C: uruchomienie i test

Otwórz terminal i przejdź do backendu:

```bash
cd backend
```

Na macOS/Linux:

```bash
./mvnw -version
./mvnw test
./mvnw spring-boot:run
```

W Windows PowerShell zamiast tego:

```powershell
.\mvnw.cmd -version
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

`./mvnw` to uruchomienie wrappera znajdującego się w bieżącym katalogu (`./`); na Windows odpowiednikiem jest `mvnw.cmd`. `-version` pokazuje wersję Mavena i używanej Javy. `test` kompiluje projekt i uruchamia testy, a `spring-boot:run` uruchamia aplikację. Ostatnie polecenie działa do zatrzymania przez `Ctrl+C`, dlatego uruchamiamy je na końcu.

Wykonuj polecenia po kolei. Test kontekstu może wymagać działającej bazy. Jeśli uruchamiasz testy, gdy Oracle nie jest gotowy, najpierw uruchom bazę i sprawdź dane w `.env`. Na macOS/Linux, jeśli pojawi się błąd uprawnień do `mvnw`, wykonaj `chmod +x mvnw` i spróbuj ponownie.

**Oczekiwany wynik:** testy kończą się sukcesem, a aplikacja loguje, że została uruchomiona, zwykle na porcie `8080`. Wejście na `http://localhost:8080/` może pokazać 404 — nie stworzyliśmy jeszcze żadnej ścieżki. To nie dowód awarii. Połączenie z bazą zostanie dokładniej sprawdzone przy pierwszej migracji i teście repozytorium; samo uruchomienie aplikacji nie zawsze dowodzi, że wykonano rzeczywiste zapytanie.

Zostaw backend uruchomiony w tym terminalu. Zatrzymasz go przez `Ctrl+C`. Jeżeli port 8080 jest zajęty, sprawdź jaki program go używa; gdy wybierzemy inny port, trzeba też zmienić adres proxy w 1.7.

## 1.6. Generujemy i uruchamiamy frontend React

### Krok A: generowanie

Otwórz **drugi terminal** w VS Code. Upewnij się, że jesteś w głównym folderze `stock-pulse`, a nie w `backend/`. Jeżeli terminal jest w `backend/`, wpisz `cd ..`.

```bash
npm create vite@latest frontend -- --template react-ts
```

Rozłóżmy polecenie: `npm create vite@latest` uruchamia generator Vite, `frontend` to nazwa katalogu projektu, a `--` oddziela argumenty npm od argumentów generatora. `--template react-ts` wybiera gotowy szablon React z TypeScript. `latest` wybiera aktualną wersję generatora, dlatego jego szczegółowe pytania mogą się z czasem zmienić.

To polecenie **samo utworzy folder `frontend/`** wraz z plikami startowymi. Jeśli npm zapyta o zgodę na pobranie narzędzia, przeczytaj komunikat i potwierdź. Gdy folder `frontend` już istnieje, generator może zapytać o jego zawartość — nie wybieraj nadpisania bez sprawdzenia, co jest w środku.

### Krok B: pakiety i React 18

```bash
cd frontend
npm install
npm install react@18 react-dom@18 lodash
npm install -D @types/react@18 @types/react-dom@18 @types/lodash
```

Pierwsze `npm install` instaluje zależności wymienione w wygenerowanym `package.json`. Drugie dodaje lub zmienia pakiety aplikacji: `react` jest biblioteką React, `react-dom` łączy ją z przeglądarkowym DOM, a `lodash` to biblioteka funkcji pomocniczych. `@18` wybiera główną wersję 18. Trzecie polecenie dodaje pakiety typów TypeScript; `-D` zapisuje je jako zależności deweloperskie (`devDependencies`), potrzebne podczas pracy i budowania, a nie jako kod funkcjonalny aplikacji.

Szablon może domyślnie generować nowszego Reacta, dlatego jawnie wybieramy wersję 18 oraz pasujące typy TypeScript. `npm install` tworzy `node_modules/` oraz `package-lock.json`. `node_modules/` ignorujemy w Git, natomiast lockfile warto zachować w projekcie, aby inni mogli odtworzyć zależności. Lodash jest częścią planowanego stacku; nie musimy używać go bez potrzeby.

Vitest, React Testing Library i JSDOM doinstalujemy i skonfigurujemy w etapie testów frontendu. Sama instalacja pakietów nie jest jeszcze konfiguracją testów. Jeśli npm zgłosi konflikt zależności, nie używaj w ciemno `--force`: pokaż mi komunikat, a dobierzemy zgodne wersje.

Sprawdź w `frontend/package.json`, że `react` i `react-dom` mają wersje zaczynające się od `18`. Następnie:

```bash
npm run dev
```

Vite wypisze adres, zwykle `http://localhost:5173/`. Otwórz go w przeglądarce: powinna pojawić się startowa strona Vite/React. Jeśli port jest zajęty, Vite może wybrać kolejny i wypisać właściwy adres. Serwer zatrzymujesz przez `Ctrl+C`.

## 1.7. Łączymy frontend z backendem przez proxy

### Co piszemy i dlaczego?

Przeglądarka będzie wysyłała żądania do `/api/...` pod adresem frontendu. Serwer Vite w trybie developerskim przekaże je do backendu na porcie 8080. Dzięki temu kod React nie musi znać adresu lokalnego backendu ani klucza do zewnętrznego API.

Otwórz wygenerowany `frontend/vite.config.ts`. Zachowaj istniejący import i konfigurację wtyczki React; dodaj pole `server` wewnątrz `defineConfig`. Dla standardowego szablonu całość będzie wyglądać tak:

```ts
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
```

**Co oznacza ten kod?**

- `import { defineConfig } from 'vite'` pobiera funkcję pomocniczą Vite, dzięki której edytor rozumie strukturę konfiguracji.
- `import react from '@vitejs/plugin-react'` pobiera wtyczkę obsługującą projekt React. Szablon może zamiast niej użyć np. innej wtyczki; zachowujemy wtedy tę wygenerowaną.
- `export default defineConfig({ ... })` udostępnia Vite obiekt konfiguracji. Nawiasy klamrowe zawierają jego ustawienia, a przecinki rozdzielają pola.
- `plugins: [react()]` uruchamia wtyczkę React; nawiasy kwadratowe tworzą listę wtyczek.
- `server` konfiguruje serwer deweloperski, a `proxy` opisuje reguły przekazywania żądań. Klucz `'/api'` oznacza ścieżki zaczynające się od tego prefiksu.
- `'http://localhost:8080'` to cel, do którego **Vite** przekazuje takie żądania. Ścieżka pozostaje zachowana: `/api/v1/stocks` trafi do backendu jako `/api/v1/stocks`.

Jeśli generator użył innej wtyczki React, **nie zmieniaj jej importu ani nazwy** — dopisz tylko sekcję `server`. Po zapisaniu Vite powinien przeładować konfigurację; jeśli nie, uruchom `npm run dev` ponownie.

```text
Przeglądarka → /api/v1/stocks → serwer Vite → backend → Oracle
```

Na tym etapie ścieżka `/api/v1/stocks` jeszcze nie istnieje, więc odpowiedź 404 jest spodziewana. W kolejnym etapie dodamy endpoint i wtedy sprawdzimy cały przepływ. `localhost:8080` w konfiguracji jest adresem używanym przez **proces Vite**, a nie adresem wpisanym na sztywno w kodzie przeglądarki. Proxy działa tylko w trybie deweloperskim; produkcja wymaga osobnej konfiguracji.

## 1.8. Końcowe sprawdzenie i co dalej

### Checklista

- [ ] Otwarty jest istniejący katalog `stock-pulse`, bez dodatkowego repozytorium w środku.
- [ ] `backend/pom.xml` i `frontend/package.json` znajdują się we właściwych miejscach.
- [ ] Oracle jest gotowy, a użytkownik `stock_pulse` został utworzony w `FREEPDB1`.
- [ ] `./mvnw test` lub `.\mvnw.cmd test` kończy się sukcesem; backend uruchamia się na 8080.
- [ ] `npm run dev` pokazuje stronę startową, a React w `package.json` ma wersję 18.
- [ ] `.env` zawiera lokalne wartości, `.env.example` nie zawiera prawdziwych haseł.
- [ ] Wiemy, że tabele, CRUD i integracja finansowa **jeszcze nie istnieją**.

### Sprawdzenie Git

W nowym terminalu z głównego katalogu projektu:

```bash
git status --short
git check-ignore .env
```

Druga komenda powinna wypisać `.env`. Jeśli nic nie wypisuje lub `git status` pokazuje `.env` jako śledzony, zatrzymaj się przed commitem i sprawdźmy sytuację. Nigdy nie wysyłaj mi zawartości `.env`. Na tym etapie **nie musisz nic commitować**.

### Jak uruchomić projekt następnym razem?

1. Z głównego katalogu: `docker compose up -d`; poczekaj na gotowość Oracle.
2. W pierwszym terminalu: `cd backend`, a potem `./mvnw spring-boot:run` albo w PowerShell `.\mvnw.cmd spring-boot:run`.
3. W drugim terminalu: `cd frontend`, a potem `npm run dev`.
4. Otwórz adres podany przez Vite.

**Następny krok:** omówimy podstawy przepływu Springa i przygotujemy pierwszą migrację Oracle. Tam dopiero stworzymy tabelę, encję i repozytorium oraz sprawdzimy rzeczywiste połączenie z bazą. Jeśli w którymkolwiek punkcie setupu pojawi się problem, podaj system operacyjny, numer kroku i komunikat bez haseł — przejdziemy przez niego razem.