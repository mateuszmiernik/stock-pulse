# 03a. Jak to wszystko się łączy? Java, Spring, baza i repozytorium

## Charakter tej notatki

To **teoretyczna powtórka do czytania i wydrukowania** po częściach 02 i 03. Nie jest instrukcją dokładania kolejnych plików ani poleceniem ponownego uruchamiania aplikacji. Przykładowe dane i fragmenty kodu mają pokazać sens rozwiązania. Celem jest zbudowanie obrazu całości: **co dzieje się najpierw, kto za co odpowiada i którędy przechodzą dane**.

Odwołuję się do rozwiązania z notatek: endpointu `GET /api/v1/status`, migracji `V1__create_stocks.sql`, encji `Stock`, repozytorium `StockRepository` i testu repozytorium. Potwierdziłeś, że wykonałeś etap 03 z pomocą, ale nie zakładam, że Twoje lokalne pliki są znak po znaku identyczne z przykładami. Jeżeli u Ciebie coś wygląda inaczej, możemy to wspólnie porównać — bez przesyłania haseł i `.env`.

## Spis punktów

1. Zanim zaczniemy — jaki problem rozwiązujemy?
2. Mapa całości: co już mamy, a czego jeszcze nie ma?
3. Java, JDK, JVM i Maven — co uruchamia nasz kod?
4. Co dzieje się przy starcie aplikacji?
5. Oracle i Flyway — gdzie dane żyją i skąd bierze się tabela?
6. JPA, Hibernate i JDBC — jak obiekt trafia do bazy?
7. Encja `Stock` — klasa, obiekt, wiersz i ID
8. Repozytorium — interfejs, metody i `Optional`
9. Kontroler i serwis — jak żądanie dochodzi do logiki?
10. Test: zapis, odczyt, transakcja i rollback
11. Co już sprawdziliśmy, a czego jeszcze nie?
12. Słowniczek, pytania i mapa do zapamiętania

---

## 1. Zanim zaczniemy — jaki problem rozwiązujemy?

Wyobraź sobie, że użytkownik chce zobaczyć wybrane akcje po ponownym uruchomieniu aplikacji. React wyśle kiedyś żądanie do backendu, ale dane nie mogą istnieć wyłącznie jako zmienna w Javie — po zatrzymaniu procesu ta zmienna znika. Potrzebujemy więc zarówno **programu, który reaguje na żądania**, jak i **trwałej bazy, w której przechowuje dane**.

W naszym projekcie te obowiązki dzielą różne elementy. Spring Boot uruchamia aplikację i pomaga połączyć jej części. Kontroler obsługuje HTTP, serwis organizuje logikę, a repozytorium daje dostęp do danych. Hibernate wraz ze sterownikiem JDBC współpracuje z Oracle. Zanim coś zapiszemy, Flyway pomaga przygotować strukturę bazy.

**Czego potrzebujemy, żeby zrozumieć całość?** Rozróżnienia między kodem, obiektem w pamięci, tabelą w bazie i odpowiedzią HTTP. Przydatne jest też odróżnienie **startu aplikacji** od **późniejszej obsługi żądania**. To nie dzieje się wszystko naraz.

**Jak ułożona jest powtórka?** Najpierw zobaczymy, co uruchamia Javę. Następnie prześledzimy start: konfigurację, Flyway i przygotowanie JPA. Potem przejdziemy przez zapis i odczyt rekordu oraz przez różnicę między kontrolerem, serwisem i repozytorium. Na koniec wrócimy do testu i zobaczymy, co faktycznie potwierdza.

**Co ma stać się zrozumiałe?** Że `Stock` w kodzie, wiersz w tabeli i JSON z API są różnymi reprezentacjami danych; że Flyway nie wykonuje za nas operacji CRUD; oraz że Spring Data, Hibernate, JDBC i Oracle współpracują, zamiast robić dokładnie to samo.

## 2. Mapa całości: co już mamy, a czego jeszcze nie ma?

### Rozwiązanie z części 02

```text
PowerShell / przeglądarka
  → GET /api/v1/status
  → StatusController
  → StatusService
  → StatusResponse w pamięci Javy
  → JSON + HTTP 200
```

`StatusService` zwraca stały tekst `UP`. Nie pyta o akcje i nie sprawdza stanu bazy przy obsłudze tego żądania.

### Rozwiązanie z części 03

```text
START:
konfiguracja połączenia → Oracle
Flyway → migracja V1 → tabela STOCKS + sekwencja STOCK_SEQ
Hibernate → odczyt mapowania encji Stock i walidacja schematu

TEST:
StockRepositoryTest → StockRepository → Hibernate → JDBC → Oracle
                    ← wynik zapytania ←
na koniec testu: rollback transakcji testowej
```

### Przyszły CRUD — jeszcze go nie napisaliśmy

```text
React → GET/POST /api/v1/stocks → przyszły StockController
      → przyszły StockService → istniejący StockRepository → Oracle
      ← DTO / JSON ←
```

Ten trzeci schemat to **plan**, nie opis działających endpointów. W części 03 używaliśmy repozytorium w teście; nie stworzyliśmy jeszcze kontrolera ani serwisu CRUD dla akcji. Dzięki temu nie mylimy ćwiczeniowego statusu z docelowym API.

## 3. Java, JDK, JVM i Maven — co uruchamia nasz kod?

### Potrzeba: tekst w pliku nie jest jeszcze działającą aplikacją

Gdy piszemy `StatusService.java` albo `Stock.java`, zapisujemy kod źródłowy. Komputer musi go sprawdzić, przygotować do wykonania, a następnie uruchomić. Do tego wykorzystujemy narzędzia Javy i Maven.

```text
.java → kompilator javac → pliki .class (bytecode) → JVM wykonuje program
                     Maven organizuje budowanie i zależności
```

- **JDK** to zestaw narzędzi do tworzenia aplikacji w Javie, w tym kompilator `javac`. W projekcie wybraliśmy JDK 25.
- **JVM** to maszyna wirtualna wykonująca bytecode Javy. Działający backend to proces, w którym JVM uruchamia naszą aplikację.
- **Maven** zarządza budowaniem projektu i bibliotekami. Odczytuje reguły i zależności z `backend/pom.xml`.
- **Maven Wrapper** (`mvnw.cmd` w Windows) uruchamia wersję Mavena przewidzianą przez projekt. Maven nadal potrzebuje właściwego JDK.

Wcześniejszy błąd `release version 25 not supported` pokazał różnicę: projekt prosił o kompilację dla Javy 25, ale Maven korzystał z JDK 21. To nie był błąd Oracle ani endpointu. `java -version` mówi, co uruchomi polecenie `java`, a `mvnw.cmd -version` pokazuje, jakiego JDK używa Maven.

### Co oznaczają zależności w `pom.xml`?

Nie piszemy całego Springa, Hibernate ani sterownika Oracle samodzielnie. Maven pobiera biblioteki zadeklarowane w `pom.xml` oraz potrzebne im zależności. Np. starter JPA daje projektowi funkcje integracji ze Spring Data JPA, a Oracle JDBC pozwala rozmawiać z bazą.

Zależność testowa jest przeznaczona do testów. Dlatego gdy `StatusServiceTest.java` trafił do `src/main/java`, kompilator nie widział JUnit w tym miejscu. Po przeniesieniu do `src/test/java` Maven potraktował plik jako kod testowy. **Folder źródłowy** (`main` lub `test`) i **pakiet Javy** (`pl.stockpulse.status`) to różne rzeczy.

## 4. Co dzieje się przy starcie aplikacji?

### Najpierw uruchomienie, potem żądania

Główna klasa z części 02 zawiera:

```java
@SpringBootApplication
public class BackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }
}
```

`main` jest punktem startowym programu Java. Wywołanie `SpringApplication.run(...)` uruchamia Spring Boot, który przygotowuje środowisko aplikacji. **`main` nie jest wykonywany od nowa dla każdego żądania HTTP.**

### Kolejność w naszym projekcie — uproszczony, praktyczny obraz

1. **Maven uruchamia aplikację.** JVM rozpoczyna wykonywanie `main`.
2. **Spring Boot odczytuje konfigurację.** W `application.properties` mamy m.in. import `../.env` oraz ustawienia źródła danych. Ścieżka jest względna względem katalogu roboczego — w naszych komendach jest nim `backend`.
3. **Przygotowywane jest połączenie z Oracle.** Spring używa adresu, nazwy użytkownika i hasła oraz sterownika JDBC. Sam plik `.env` nie jest bazą ani serwerem.
4. **Flyway sprawdza historię migracji.** Jeżeli `V1` nie została jeszcze zastosowana i baza spełnia warunki, wykonuje SQL tworzący obiekty. W kolejnym starcie rozpoznaje wykonaną wersję.
5. **Hibernate przygotowuje mapowanie JPA.** Przy `spring.jpa.hibernate.ddl-auto=validate` sprawdza odpowiednie elementy schematu zamiast tworzyć go za nas.
6. **Spring przygotowuje komponenty i serwer HTTP.** Odkrywa m.in. kontroler i serwis statusu, a Spring Data przygotowuje repozytorium. Gdy start się powiedzie, serwer może obsługiwać żądania.

To schemat pomagający zrozumieć zależności, a nie pełna lista wewnętrznych zdarzeń Springa. W szczególności Flyway musi przygotować potrzebny schemat przed walidacją JPA. Przy błędzie któregoś z tych kroków aplikacja może nie wystartować.

### Co to jest bean i kontekst?

**Bean** to obiekt zarządzany przez kontener Springa. **Kontekst aplikacji** przechowuje konfigurację i zarządzane obiekty oraz pomaga połączyć ich zależności. Nasz `StatusService` jest beanem dzięki `@Service`; `StatusController` jest wykrywany dzięki `@RestController`. Spring Data przygotowuje także bean implementujący `StockRepository`.

Domyślny zakres wielu beanów to singleton **w danym kontekście Springa**: zwykle jeden obiekt beana jest współdzielony, a nie tworzony na każde żądanie. Nie oznacza to, że istnieje tylko jeden taki obiekt w całym świecie ani że każdy obiekt utworzony przez `new` jest beanem.

### Co się stanie, jeśli baza nie działa?

Przy obecnej konfiguracji start Flyway lub JPA może się nie powieść, bo potrzebuje Oracle. Komunikat Hibernate o braku dialektu bywa późniejszym skutkiem niedostępnego połączenia; właściwa przyczyna może być wcześniej, np. `ORA-01017` lub problem z siecią. Dlatego najpierw szukamy wcześniejszego błędu JDBC, a nie dopisujemy na ślepo dialektu.

## 5. Oracle i Flyway — gdzie dane żyją i skąd bierze się tabela?

### Potrzeba: obiekt w pamięci zniknie po zakończeniu procesu

Oracle Database przechowuje dane niezależnie od procesu backendu. W naszym setupie baza działa w kontenerze Dockera, a dane przechowywane są w wolumenie. Kontener to sposób uruchomienia bazy; **Docker nie zastępuje Oracle, a wolumen nie jest plikiem `.env`**. Usunięcie wolumenu może oznaczać utratę danych.

W bazie `STOCKS` jest tabelą. **Schemat** zawiera m.in. obiekty takie jak tabele i sekwencje. Kolumna `SYMBOL` opisuje jedną właściwość, a wiersz to jeden zapisany rekord. Przy wielu wierszach możemy znaleźć wybrany po ID lub symbolu.

### Po co migracja?

Kod Javy i baza muszą się zgadzać: jeśli encja oczekuje kolumny `PRICE`, a tabela jej nie ma, sama encja nie dopisze jej do bazy przy `ddl-auto=validate`. Plik migracji jest wersjonowanym przepisem na utworzenie lub zmianę struktury.

Fragment z części 03:

```sql
CREATE SEQUENCE stock_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE stocks (
    id     NUMBER(19)    NOT NULL,
    symbol VARCHAR2(20 CHAR) NOT NULL,
    -- pozostałe kolumny pominięte w tym fragmencie
    CONSTRAINT pk_stocks PRIMARY KEY (id),
    CONSTRAINT uk_stocks_symbol UNIQUE (symbol)
);
```

To **uproszczony fragment do czytania**, nie pełny plik do wykonania; pełna migracja jest w części 03. `CREATE TABLE` opisuje strukturę, nie pobiera notowań. `PRIMARY KEY` identyfikuje wiersz, `UNIQUE` chroni przed takim samym symbolem, a sekwencja dostarcza wartości ID. W rzeczywistym pliku są także nazwa, cena, waluta i ograniczenie nieujemnej ceny.

### Co robi Flyway, a czego nie robi?

Flyway odczytuje pliki według ich nazw i zapisuje informacje o migracjach w historii schematu. `V1__create_stocks.sql` oznacza pierwszą wersję; dwa podkreślenia oddzielają numer od opisu. Przy ponownym starcie wykonana migracja nie powinna być wykonywana od nowa.

Po zastosowaniu `V1` nie zmieniamy jej treści jak zwykłej notatki: następna zmiana schematu powinna mieć kolejny plik, np. `V2__...`. Flyway porównuje informacje o migracji, w tym sumę kontrolną. Migracja **nie jest** metodą `save`, nie obsługuje klienta HTTP i nie oznacza, że tabela ma już jakieś akcje.

`ddl-auto=validate` to inna odpowiedzialność: Hibernate sprawdza zgodność mapowania z bazą, zamiast tworzyć tabele. Ta kontrola nie dowodzi poprawności wszystkich ograniczeń biznesowych.

## 6. JPA, Hibernate i JDBC — jak obiekt trafia do bazy?

### Potrzeba: Java i Oracle mówią różnymi językami

W Javie operujemy na obiektach i metodach. Oracle przechowuje wiersze i obsługuje SQL. Potrzebujemy warstwy tłumaczącej sposób pracy programu na operacje bazy oraz sterownika, który wyśle je do właściwego serwera.

```text
StockRepository.save(...)
  → Spring Data JPA korzysta z JPA
  → Hibernate zarządza encją i przygotowuje SQL
  → JDBC + sterownik Oracle przekazuje operację
  → Oracle wykonuje ją w bazie i zwraca wynik
```

| Pojęcie | Co robi w naszym projekcie? | Czego nie należy z nim utożsamiać? |
|---|---|---|
| **JPA** | Specyfikacja mapowania obiektów i operacji na danych; definiuje m.in. adnotacje encji | Nie jest serwerem bazy i sama nie jest implementacją Oracle |
| **Hibernate** | Implementuje JPA; mapuje encje, zarządza ich stanem i generuje/wykonuje operacje przez JDBC | Nie jest zamiennikiem Flyway |
| **Spring Data JPA** | Daje interfejs repozytorium i implementacje typowych operacji, wykorzystując JPA | Nie jest automatycznie API HTTP |
| **JDBC** | Standard interfejsów Javy do komunikacji z relacyjnymi bazami | Nie jest samą bazą Oracle |
| **Oracle JDBC Driver** | Konkretna implementacja sterownika, która umożliwia komunikację z Oracle | Nazwa artefaktu `ojdbc17` nie oznacza, że projekt używa JDK 17 |
| **Oracle Database** | Przechowuje dane, wykonuje SQL i egzekwuje ograniczenia bazy | Nie zna bezpośrednio naszych kontrolerów i DTO |

### Co znaczy ORM?

**ORM** (*object-relational mapping*) to mapowanie między światem obiektów a światem relacyjnych tabel. Przykładowo pole `Stock.symbol` odpowiada kolumnie `STOCKS.SYMBOL`. Hibernate obsługuje to mapowanie na podstawie encji i adnotacji. ORM nie usuwa potrzeby rozumienia SQL, transakcji czy ograniczeń bazy — tylko pomaga zintegrować te światy.

Wartości przechodzą przez kilka warstw, ale nie trzeba w każdej ręcznie przekazywać hasła. Spring przygotowuje połączenie na podstawie konfiguracji; warstwy aplikacji korzystają z dostarczonego mechanizmu dostępu do bazy. Hasła nie powinny pojawić się w kodzie Reacta ani logach.

## 7. Encja `Stock` — klasa, obiekt, wiersz i ID

### Dlaczego sama tabela nie wystarcza w kodzie Java?

Gdy pracujemy w Javie, chcemy wyrażać dane jako typ i pola: `Stock` ma symbol, cenę i walutę. Tabela jest strukturą po stronie bazy; encja opisuje, jak JPA ma powiązać obiekt Javy z tą strukturą.

Fragment encji z części 03:

```java
@Entity
@Table(name = "stocks")
public class Stock {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "stock_generator")
    @SequenceGenerator(name = "stock_generator", sequenceName = "stock_seq", allocationSize = 1)
    private Long id;

    @Column(name = "symbol", nullable = false, length = 20)
    private String symbol;
    // pozostałe pola i konstruktory pominięte
}
```

To fragment do analizy. `@Entity` oznacza typ jako encję JPA, `@Table` określa powiązanie z tabelą, `@Id` wskazuje identyfikator, a `@Column` opisuje mapowanie pola. Adnotacja dostarcza informacji narzędziu — sama nie jest poleceniem HTTP i w naszej konfiguracji nie jest migracją tabeli.

### Co dzieje się z konkretnym obiektem?

```java
Stock stock = new Stock("AAPL", "Apple Inc.", new BigDecimal("180.2500"), "USD");
```

To przykładowe dane do czytania, nie aktualna cena. `new Stock(...)` tworzy obiekt w pamięci Javy. Przed zapisem jego `id` jest początkowo `null`: nie nadaliśmy jeszcze wartości. To **nie jest jeszcze wiersz w Oracle**.

Po przekazaniu encji do repozytorium Hibernate może użyć sekwencji do nadania ID i wykonać odpowiednie SQL. `allocationSize = 1` w przykładzie odpowiada `INCREMENT BY 1` sekwencji. ID to identyfikator techniczny, a nie cena czy symbol. Pobranie wartości sekwencji może pozostawić luki, również po wycofaniu transakcji; nie należy zakładać ciągłej numeracji.

### Jaki jest sens konstruktorów i getterów?

Konstruktor `Stock(...)` jest sposobem utworzenia obiektu z potrzebnymi wartościami. `this.symbol = symbol` przypisuje parametr do pola tego obiektu. Konstruktor bezargumentowy `protected Stock()` jest potrzebny JPA do tworzenia encji, m.in. podczas odczytu. Getter `getSymbol()` pozwala odczytać pole bez bezpośredniego dostępu do `private` pola klasy.

W części 03 nie dodawaliśmy setterów ani pełnej walidacji. `@Column(nullable = false)` opisuje mapowanie; baza ma osobne ograniczenie `NOT NULL`. To nie jest jeszcze kompletna walidacja żądania HTTP, np. odrzucanie samej spacji czy nieznanego kodu waluty.

### `BigDecimal` i `NUMBER`

`BigDecimal` reprezentuje liczbę dziesiętną w Javie, a `NUMBER(19,4)` to przyjęta definicja ceny w Oracle: łącznie do 19 cyfr, z czego 4 po przecinku. Tworzenie wartości z tekstu, np. `new BigDecimal("180.2500")`, pozwala uniknąć wcześniejszej niedokładności z `double`. Nadal trzeba świadomie ustalić skalę i zasady zaokrąglania. Cen różnych walut nie porównujemy bezrefleksyjnie jako jednej miary.

## 8. Repozytorium — interfejs, metody i `Optional`

### Potrzeba: ktoś musi poprosić o zapis i odczyt

Encja mówi, jak dane są mapowane; nie oznacza jednak, że sam fakt jej stworzenia w pamięci wykonał `INSERT`. Potrzebujemy operacji, którą wywoła kod aplikacji. W Spring Data JPA taką granicą jest repozytorium.

```java
public interface StockRepository extends JpaRepository<Stock, Long> {
    Optional<Stock> findBySymbol(String symbol);
}
```

### Jak czytać ten zapis?

- `interface` opisuje kontrakt, czyli jakie operacje są dostępne. Nie widzimy tutaj ciała metody ani ręcznej implementacji SQL.
- `extends JpaRepository<Stock, Long>` rozszerza gotowy interfejs. `Stock` określa typ encji, a `Long` — typ jej ID. Zapisy w `<...>` to **parametry typów**, czyli generyki Javy.
- Dzięki dziedziczonym operacjom możemy m.in. używać `save`, `findById`, `findAll`, `deleteById` i `saveAndFlush`. Mają one różne zachowanie; ich dostępność nie sprawia, że powstały ścieżki HTTP.
- Spring Data na podstawie interfejsu przygotowuje implementację repozytorium jako bean. To on wykonuje pracę po wywołaniu metody.
- `findBySymbol` jest metodą zapytania wyprowadzoną z nazwy. Spring Data rozpoznaje pole `symbol` encji. Nazwa nie jest dowolnym opisem: gdy zmienimy pole lub napiszemy ją błędnie, konfiguracja może nie działać.

### Co zwraca `Optional<Stock>`?

Nie każde wyszukiwanie coś znajdzie. `Optional<Stock>` może **zawierać** `Stock` albo być pusty. W teście użyliśmy:

```java
Stock found = stockRepository.findBySymbol(symbol).orElseThrow();
```

`findBySymbol(symbol)` wykonuje wyszukiwanie; `orElseThrow()` zwraca obiekt, jeśli jest obecny, a przy braku zgłasza wyjątek i test się nie powiedzie. W docelowym serwisie CRUD brak rekordu może być sytuacją oczekiwaną — wtedy przełożymy go świadomie na odpowiedź `404`. Sam `Optional` **nie wysyła 404**.

### Repozytorium a serwis

Repozytorium zajmuje się operacjami dostępu do danych. Serwis będzie organizował to, co aplikacja ma zrobić: np. przygotować dane, zastosować reguły i zdecydować, co zrobić, gdy rekord nie istnieje. Repozytorium nie powinno samo decydować o komunikacie HTTP wyświetlanym użytkownikowi.

## 9. Kontroler i serwis — jak żądanie dochodzi do logiki?

### Co już działa w części 02?

Status ma kontroler i serwis. Ich role można zobaczyć na przykładzie fragmentu kontrolera:

```java
@RestController
@RequestMapping("/api/v1/status")
public class StatusController {
    private final StatusService statusService;

    public StatusController(StatusService statusService) {
        this.statusService = statusService;
    }

    @GetMapping
    public StatusResponse getStatus() {
        return statusService.getStatus();
    }
}
```

`@RequestMapping` wskazuje adres, `@GetMapping` kojarzy metodę z `GET`, a `@RestController` sprawia, że zwrócona wartość jest obsługiwana jako odpowiedź HTTP. Kontroler nie wysyła ręcznie znaków JSON: Spring korzysta z odpowiedniego mechanizmu serializacji.

### Skąd kontroler ma serwis?

`StatusController` potrzebuje `StatusService`. Deklaruje tę potrzebę w konstruktorze. Spring odnajduje bean serwisu i przekazuje go, tworząc kontroler. `this.statusService = statusService` zapamiętuje go w polu. To **wstrzykiwanie zależności przez konstruktor**: kontroler korzysta z zależności, ale nie musi sam wiedzieć, jak Spring ją tworzy.

Przy żądaniu `GET /api/v1/status` Spring wywołuje metodę kontrolera; ta wywołuje metodę serwisu. Serwis tworzy `StatusResponse`, kontroler go zwraca, a Spring zapisuje odpowiedź jako JSON. W tym konkretnym przepływie nie używamy `StockRepository`.

### Jak to będzie wyglądać dla akcji?

Docelowy, **jeszcze niezaimplementowany** `StockService` będzie mógł otrzymać `StockRepository` w konstruktorze. Przyszły kontroler wywoła serwis, a serwis poprosi repozytorium o dane. Później przekształcimy dane do DTO i wybierzemy odpowiedni status HTTP. To planowana droga, nie obecna funkcjonalność.

**Dlaczego rozdział ma sens?** Zmiana adresu HTTP nie musi oznaczać przepisywania zapytań do bazy. Zmiana reguły biznesowej nie musi wymagać umieszczania jej wewnątrz interfejsu repozytorium. Te granice pomagają czytać i testować kod, choć nie musimy tworzyć osobnej warstwy dla każdej linijki.

### Encja, DTO i JSON — trzy różne rzeczy

```text
Stock (encja, Java / JPA) → przyszłe StockResponse (DTO, Java) → JSON (tekst HTTP)
```

`Stock` reprezentuje dane zarządzane przez JPA. `StockResponse` byłby obiektem opisującym to, co chcemy ujawnić klientowi. JSON jest reprezentacją wysłaną po sieci. W obecnym ćwiczeniu statusu mamy `StatusResponse` i JSON, ale **nie ma jeszcze `StockResponse`**. Rozdzielenie encji od DTO pomoże później zmieniać model bazy bez automatycznego zmieniania całej umowy API.

## 10. Test: zapis, odczyt, transakcja i rollback

### Dlaczego testujemy i co obejmuje nasz test?

Test jednostkowy `StatusServiceTest` tworzy serwis bez Springa i sprawdza zwracane wartości. Test `StockRepositoryTest` z części 03 jest inny: uruchamia kontekst Springa i używa skonfigurowanego **lokalnego Oracle**. Sprawdza współpracę większej liczby elementów, więc jest testem integracyjnym.

Uproszczony fragment:

```java
Stock saved = stockRepository.saveAndFlush(stock);
assertNotNull(saved.getId());
Stock found = stockRepository.findBySymbol(symbol).orElseThrow();
assertEquals(saved.getId(), found.getId());
```

`saveAndFlush` wykonuje zapis i wymusza przesłanie zmian do bazy w bieżącej transakcji. Potem wyszukujemy symbol i porównujemy wynik. Sam `new Stock(...)` przed tym krokiem nie zapisał wiersza.

### Transakcja, flush, commit i rollback

Transakcja grupuje operacje w jednostkę pracy:

- **flush** — Hibernate synchronizuje oczekujące zmiany z bazą. Baza może już sprawdzić ograniczenia, ale sama operacja flush **nie oznacza zatwierdzenia**.
- **commit** — zatwierdza transakcję. Zatwierdzone zmiany mają przetrwać jako wynik pracy z bazą.
- **rollback** — wycofuje zmiany transakcji zamiast ich zatwierdzać.

W naszym teście `@Transactional` powoduje uruchomienie metody testowej w transakcji zarządzanej przez Spring Test, która domyślnie jest wycofywana po zakończeniu testu. **Migracje wykonane przy starcie kontekstu i wartości pobrane z sekwencji nie są w ten sposób cofane.** Dlatego mimo rollbacku potrzebujemy lokalnej bazy, a w przyszłości osobnej bazy lub schematu testowego.

### Co potwierdza wynik, a czego nie?

Test sprawdza, że w tym kontekście można zapisać przykładową encję, uzyskać ID i znaleźć ją po symbolu. `findBySymbol` wykonuje zapytanie, ale Hibernate może skorzystać z encji już obecnej w kontekście trwałości. To nie dowód na niezależny odczyt po commicie i restarcie aplikacji.

Test **nie sprawdza** jeszcze endpointów CRUD, synchronizacji z API finansowym, zachowania różnych walut ani wszystkich ograniczeń. Zielony test znaczy: przeszły zawarte w nim sprawdzenia; nie znaczy: cała aplikacja została w pełni przetestowana.

## 11. Co już sprawdziliśmy, a czego jeszcze nie?

| Obserwacja | Co rzeczywiście oznacza? | Czego nie oznacza? |
|---|---|---|
| `GET /api/v1/status` zwraca `UP` | Kontroler zwrócił stałą odpowiedź przez HTTP | Baza i dostawca są obecnie sprawni |
| Flyway zastosował `V1` | Określona migracja została zapisana jako wykonana | Dane akcji zostały pobrane z giełdy |
| Hibernate wystartował z `validate` | Sprawdzane elementy mapowania nie zgłosiły niezgodności | Każda reguła biznesowa i zapytanie są poprawne |
| Test repozytorium jest zielony | Wykonane asercje dla tego scenariusza przeszły | CRUD, sieć i frontend są w pełni przetestowane |
| Konto Oracle ma status `OPEN` | Konto nie jest zablokowane | Hasło w aplikacji na pewno pasuje lub sieć działa |
| `UNIQUE (symbol)` istnieje | Baza ogranicza duplikaty według swoich zasad porównywania | Wielkość liter została już znormalizowana przez aplikację |

## 12. Słowniczek, pytania i mapa do zapamiętania

### Krótki słowniczek

- **Klasa** — definicja typu; **obiekt** — konkretny egzemplarz utworzony na jej podstawie.
- **Metoda** — operacja, którą można wywołać; **konstruktor** — specjalny element służący do utworzenia obiektu.
- **Bean** — obiekt zarządzany przez Springa; **wstrzykiwanie zależności** — przekazanie obiektowi potrzebnej współpracy przez kontener.
- **Endpoint** — miejsce obsługi określonego żądania HTTP, np. metoda `GET` i ścieżka.
- **Encja** — obiekt mapowany przez JPA na dane relacyjne; **DTO** — obiekt przenoszący dane między częściami aplikacji lub przez API.
- **Repozytorium** — granica dostępu do danych; **serwis** — miejsce organizacji logiki aplikacji; **kontroler** — granica HTTP.
- **Migracja** — wersjonowany krok zmiany schematu; **schemat** — m.in. struktury bazy, takie jak tabele i sekwencje.
- **Transakcja** — jednostka pracy z bazą; **commit** zatwierdza, **rollback** wycofuje, a **flush** wysyła oczekujące zmiany bez koniecznego zatwierdzenia.

### Pytania do samodzielnego prześledzenia

1. Dlaczego `new Stock(...)` nie musi oznaczać, że w Oracle pojawił się nowy wiersz?
2. Jeśli Flyway już utworzył tabelę, jaka jest rola `@Entity` i `@Table`?
3. Który element wie o adresie `/api/v1/status`, a który zwraca dane statusu?
4. Dlaczego repozytorium może zwrócić pusty `Optional` i kto w przyszłości zdecyduje o odpowiedzi `404`?
5. Czym różni się `saveAndFlush` od commitu? Co stałoby się bez rollbacku w teście zapisującym dane?
6. Jaką różnicę widzisz między testem jednostkowym statusu a testem repozytorium na Oracle?
7. Co zrobimy, gdy później potrzebne będą kolumny czasu: zmienimy wykonaną `V1` czy dodamy następną migrację?
8. Dlaczego `UP` zwracane przez obecny serwis statusu nie dowodzi, że Oracle działa teraz?

### Jedno zdanie na każdą warstwę

```text
Spring Boot uruchamia i łączy aplikację.
Controller odbiera i zwraca HTTP.
Service organizuje logikę aplikacji.
Repository udostępnia operacje na danych.
JPA/Hibernate mapuje obiekty i operacje na pracę z bazą.
JDBC i sterownik Oracle przekazują operacje do Oracle.
Oracle przechowuje dane i egzekwuje ograniczenia.
Flyway przygotowuje i wersjonuje zmiany schematu.
```

Nie musisz uczyć się tej listy na pamięć od razu. Najważniejsze jest prześledzenie jednej drogi: **skąd dane przyszły, kto je przekształcił, gdzie są teraz i co jeszcze nie zostało zrobione**. W następnym etapie zastosujemy tę mapę do prawdziwych ścieżek tworzenia i odczytu akcji.