# 03. Oracle, migracje i JPA — od pustej bazy do modelu akcji

## Charakter tej części

To notatka do czytania i druku, a jednocześnie przewodnik po **kolejnym etapie do samodzielnego wykonania**. Najpierw wyjaśniamy potrzebę, potem przygotowujemy pliki w logicznej kolejności, a na końcu sprawdzamy działanie. Nie musisz pisać kodu podczas pierwszego czytania. Pełne pliki omawiane w tym etapie są również na końcu, w punkcie 3.10; służą do porównania, nie do podwójnego wklejania.

W poprzedniej części powstał endpoint statusu i test. Teraz zaczniemy **etap 2 planu: baza, migracje i model**. Numer `03` oznacza numer notatki, nie etap 3 z planu. Zakładamy Windows, PowerShell, JDK 25, Spring Boot 4.1.2, Maven Wrapper i lokalny Oracle z setupu. Kod w tej notatce będziesz pisać samodzielnie — samo utworzenie notatki nie zmienia aplikacji.

> **Bezpieczeństwo danych:** polecenia w tej części zakładają lokalną, rozwojową bazę `stock_pulse`. Nie uruchamiaj migracji ani testu zapisu na produkcyjnej lub współdzielonej bazie. Nie przesyłaj hasła ani zawartości `.env`. Ten etap nie kasuje wolumenu i nie wymaga `docker compose down -v`.

## Spis punktów

- **3.1. Od obiektu do trwałych danych — pojęcia i decyzje**
- **3.2. Przygotowujemy Maven i Flyway**
- **3.3. Pierwsza migracja: tabela i sekwencja**
- **3.4. Encja JPA: jak Java opisuje wiersz**
- **3.5. Repozytorium: jak rozmawiamy z bazą**
- **3.6. Uruchomienie i sprawdzenie migracji**
- **3.7. Test zapisu i odczytu na Oracle**
- **3.8. Typowe błędy i diagnostyka**
- **3.9. Podsumowanie, pytania i następny etap**
- **3.10. Pełne pliki do porównania**

## Zanim zaczniemy etap — jaka potrzeba prowadzi do kodu?

Nasz endpoint statusu tworzy odpowiedź w pamięci i wysyła ją klientowi. Jeśli jednak chcemy obserwować akcje, nie wystarczy za każdym razem tworzyć obiektu w Javie: po restarcie procesu taka wartość znika. Potrzebujemy miejsca, w którym zapis przetrwa zatrzymanie i ponowne uruchomienie aplikacji. Takim miejscem będzie Oracle.

**Czego potrzebujemy?** Działającej bazy i osobnego użytkownika z setupu, sterownika Oracle JDBC dodanego już w `pom.xml`, danych połączenia z lokalnego `.env` oraz sposobu stworzenia tabeli. Po stronie Javy potrzebujemy klasy reprezentującej wiersz i obiektu, przez który będziemy go zapisywać i odczytywać.

**Jak złożymy etap?** Najpierw dodamy Flyway, by baza miała wersjonowany przepis na swój schemat. Potem opiszemy tabelę `stocks` i sekwencję w migracji SQL. Następnie stworzymy encję `Stock`, repozytorium `StockRepository` i uruchomimy aplikację. Na końcu test na lokalnym Oracle zapisze rekord, odczyta go i wycofa transakcję. Dopiero następny etap udostępni te operacje przez HTTP.

**Co ma stać się zrozumiałe?** Migracja tworzy strukturę w bazie; encja opisuje mapowanie między obiektem Javy a wierszem; repozytorium udostępnia operacje na danych; sterownik JDBC przenosi polecenia do Oracle. Żaden z tych elementów nie jest zamiennikiem pozostałych. `@Entity` samo w sobie nie jest migracją, a repozytorium nie tworzy endpointu API.

## Mapa całej części — aplikacja i baza

```text
START APLIKACJI
.env → Spring DataSource → sterownik Oracle JDBC → lokalny Oracle
       ↓
Flyway → odczyt pliku V1 → tabela STOCKS + sekwencja + historia migracji
       ↓
Hibernate → sprawdzenie mapowania encji względem schematu

ZAPIS / ODCZYT W TEŚCIE
JUnit → StockRepository → Spring Data JPA → Hibernate → JDBC → Oracle
                                                      ← wynik ←
TRANSAKCJA TESTU → wycofanie zmian po zakończeniu
```

Frontend i endpoint statusu **nie uczestniczą** w zapisie akcji w tym etapie. Nie pobieramy danych finansowych ani nie tworzymy jeszcze endpointów CRUD. `status: UP` z poprzedniej notatki nadal nie sprawdza bieżącej kondycji Oracle.

---

## 3.1. Od obiektu do trwałych danych — pojęcia i decyzje

### Co mamy i czego jeszcze brakuje?

Z setupu mamy działającą bazę, ale użytkownik `stock_pulse` nie ma jeszcze naszej tabeli z akcjami. Program Java potrafi stworzyć obiekt, ale Oracle nie zapisze go tylko dlatego, że obiekt istnieje. Najpierw trzeba zaprojektować miejsce na dane, a potem nauczyć aplikację, jak je tam przekładać.

### Tabela, wiersz, kolumna i schemat

Tabela przypomina uporządkowany zbiór rekordów. Kolumny opisują rodzaj danych, a pojedynczy wiersz opisuje jeden rekord. **Schemat bazy** to m.in. definicje tabel, typów, ograniczeń i innych obiektów; w Oracle jest też związany z właścicielem obiektów. Naszą tabelę stworzymy w schemacie użytkownika aplikacji.

```text
STOCKS — uproszczony przykład wiersza, nie wynik z prawdziwej giełdy
ID | SYMBOL | NAME       | PRICE    | CURRENCY
1  | AAPL   | Apple Inc. | 180.2500 | USD
```

`ID` identyfikuje rekord wewnątrz aplikacji. `SYMBOL` identyfikuje wybrany papier w naszym uproszczonym modelu. `PRICE` i `CURRENCY` tworzą parę — sama liczba nie mówi, w jakiej walucie podano cenę. W tej części wiersz jest tylko przykładem, a nie aktualnym notowaniem.

### Decyzje dotyczące danych w tym etapie

| Pole | Decyzja na teraz | Dlaczego? |
|---|---|---|
| `id` | liczba całkowita generowana z sekwencji | stały klucz rekordu niezależny od symbolu |
| `symbol` | wymagany tekst, maks. 20 znaków, unikalny | nie chcemy dwóch rekordów o identycznym symbolu |
| `name` | wymagany tekst, maks. 255 znaków | czytelna nazwa spółki |
| `price` | wymagana liczba `NUMBER(19,4)`, nieujemna | `BigDecimal` i precyzja dziesiętna zamiast `double` |
| `currency` | wymagany kod do 3 znaków | cena musi mieć walutę |

**Świadome ograniczenie:** pola czasu `quotedAt` i `updatedAt`, opisane w planie jako część pełniejszego modelu, dodamy **w kolejnej migracji**, gdy będziemy projektować synchronizację i źródło czasu. Nie udajemy, że już je zapisujemy. To mniejszy pierwszy krok w nauce. Dostępność nazwy i waluty u dostawcy sprawdzimy przed integracją; nie będziemy dopisywać ich na podstawie zgadywania.

`NUMBER(19,4)` dopuszcza łącznie do 19 cyfr, w tym 4 po przecinku. To znaczy, że maksymalnie 15 cyfr może być przed przecinkiem. W tym etapie nie obliczamy wartości portfela ani nie ustalamy kursów walut. `SYMBOL` jest unikalny w bazie, ale **normalizację wielkości liter i pełną walidację pól** dopiszemy przy CRUD. Oracle może traktować `AAPL` i `aapl` jako różne teksty w zależności od ustawień; nie twierdzimy, że obecna migracja rozwiązuje tę kwestię.

### JPA, Hibernate, JDBC i Flyway — kto za co odpowiada?

- **JDBC** to standard dostępu Javy do baz; sterownik Oracle zna protokół konkretnej bazy.
- **JPA** to specyfikacja mapowania i pracy z danymi, np. znaczenia `@Entity` i `@Id`.
- **Hibernate** jest implementacją JPA: mapuje encje i przygotowuje operacje SQL.
- **Spring Data JPA** daje nam repozytorium i implementacje standardowych operacji, korzystając z JPA/Hibernate.
- **Flyway** zarządza zmianami schematu według wersjonowanych plików SQL. Nie jest repozytorium i nie zastępuje JDBC.

To nie pięć niezależnych baz. To różne warstwy jednego przepływu: Java → Spring Data JPA → Hibernate/JPA → JDBC → Oracle. Flyway oddzielnie przygotowuje schemat przed użyciem go przez aplikację.

## 3.2. Przygotowujemy Maven i Flyway

### Co teraz robimy i dlaczego właśnie to?

Zanim dodamy plik migracji, aplikacja musi mieć bibliotekę, która rozumie pliki migracyjne i potrafi uruchomić je na Oracle. W naszym Spring Boot **4.1.2** użyjemy startera Flyway oraz modułu obsługi Oracle. Sterownik `ojdbc17` w wygenerowanym projekcie pozostaje; mimo nazwy jest to sterownik JDBC, nie wybór wersji naszego JDK.

**Miejsce kroku:** `backend/pom.xml` → zależności pobrane przez Maven → Flyway uruchomi migrację przy starcie. Nie usuwamy istniejących zależności Web, JPA, Oracle ani testowych.

### Kod — fragment `backend/pom.xml`

Znajdź istniejącą sekcję `<dependencies>` i **wewnątrz niej** dodaj dwa elementy `<dependency>`, np. przed istniejącymi zależnościami testowymi:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-flyway</artifactId>
</dependency>

<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-database-oracle</artifactId>
</dependency>
```

To fragment istniejącego pliku, **nie cały `pom.xml`**. Nie dodawaj drugiej sekcji `<dependencies>` ani tych samych zależności dwukrotnie. Nie dopisujemy tu ręcznie wersji: zakładamy wersje zarządzane przez parent Spring Boot. Jeśli Maven zgłosi brak wersji lub artefaktu dla Twojego faktycznego parenta, zatrzymaj się i pokaż komunikat — dobierzemy zgodne wersje, zamiast zgadywać.

### Czytamy XML i przepływ

`<dependency>` opisuje jedną bibliotekę; `groupId` to organizacja/obszar nazwy, a `artifactId` określa konkretny artefakt. Starter Springa dostarcza integrację Flyway z Bootem; moduł `flyway-database-oracle` zawiera obsługę specyfiki Oracle. Parent `spring-boot-starter-parent` może zarządzać kompatybilnymi wersjami, dzięki czemu nie wymyślamy ich sami. Zmiana pliku nie tworzy jeszcze tabeli — najpierw musimy dodać migrację i uruchomić aplikację.

Możesz sprawdzić pobieranie zależności, będąc w `backend/`:

```powershell
.\mvnw.cmd dependency:tree '-Dincludes=org.flywaydb,org.springframework.boot:spring-boot-starter-flyway'
```

Maven może pobierać pliki z internetu. W drzewie szukaj Flyway i modułu Oracle. Jeśli otrzymasz błąd pobierania, sprawdź komunikat sieciowy i zgodność wersji; nie omijaj go usuwaniem testów.

## 3.3. Pierwsza migracja: tabela i sekwencja

### Co piszemy i dlaczego przed encją?

Zależności są przygotowane, ale baza nadal nie wie, jakie kolumny chcemy mieć. Tworzymy **wersjonowaną migrację**: plik SQL, który Flyway odczyta i wykona w schemacie użytkownika aplikacji. Potem JPA będzie mogło sprawdzić, czy encja pasuje do rzeczywistej tabeli.

**Kolejność powstawania:** tworzymy katalog `db/migration` → dodajemy migrację `V1` → definiujemy sekwencję → definiujemy tabelę i ograniczenia → przy uruchomieniu Flyway zapisuje informację o wykonanej wersji. Nie uruchamiamy kodu SQL przez wklejanie go do SQL*Plus, bo wykonanie ma kontrolować Flyway.

### Co to jest migracja i po co historia?

Migracja to nazwany krok zmiany struktury bazy. Flyway przechowuje historię zastosowanych migracji, dzięki czemu przy kolejnym starcie rozpoznaje, że `V1` już została wykonana. Nie tworzy tabeli od nowa przy każdym uruchomieniu. Historia pozwala również wykrywać zmienioną zawartość już zastosowanej migracji przez sumę kontrolną.

**Zasada:** po pomyślnym zastosowaniu `V1` nie zmieniamy jej treści. Jeśli chcemy zmienić schemat, tworzymy nową migrację, np. `V2__add_timestamps.sql`. To szczególnie ważne, gdy z bazy korzysta więcej niż jedna osoba. Jeśli pierwsza migracja się nie powiedzie, nie poprawiaj historii w ciemno ani nie używaj `repair` bez zrozumienia błędu — Oracle może pozostawić część zmian DDL; najpierw sprawdzimy stan.

### Plik `backend/src/main/resources/db/migration/V1__create_stocks.sql`

W VS Code utwórz katalogi `db/migration` wewnątrz `backend/src/main/resources/`, a w nich plik o **dokładnej** nazwie poniżej. Po `V1` są **dwa podkreślenia**.

```sql
CREATE SEQUENCE stock_seq
    START WITH 1
    INCREMENT BY 1;

CREATE TABLE stocks (
    id       NUMBER(19)        NOT NULL,
    symbol   VARCHAR2(20 CHAR) NOT NULL,
    name     VARCHAR2(255 CHAR) NOT NULL,
    price    NUMBER(19, 4)     NOT NULL,
    currency VARCHAR2(3 CHAR)  NOT NULL,
    CONSTRAINT pk_stocks PRIMARY KEY (id),
    CONSTRAINT uk_stocks_symbol UNIQUE (symbol),
    CONSTRAINT ck_stocks_price CHECK (price >= 0)
);
```

### Czytamy SQL, zamiast tylko go wkleić

**Sekwencja:** `CREATE SEQUENCE stock_seq` tworzy w bazie mechanizm wydawania kolejnych wartości. `START WITH 1` ustala początek, `INCREMENT BY 1` krok. Nie jest ona tabelą akcji. Z jej wartości skorzysta Hibernate przy przypisywaniu `id`. Numeracja nie musi być ciągła: np. wycofanie transakcji nie cofa już pobranej wartości sekwencji.

**Tabela:** `CREATE TABLE stocks (...)` tworzy strukturę, a nie dane. Każdy wiersz musi mieć `id`, `symbol`, `name`, `price` i `currency`, bo kolumny mają `NOT NULL`. `VARCHAR2(20 CHAR)` ogranicza długość tekstu w znakach; `NUMBER(19,4)` jest typem dziesiętnym.

**Ograniczenia:** `PRIMARY KEY (id)` wymaga unikalnego klucza wiersza. `UNIQUE (symbol)` blokuje identyczne symbole również wtedy, gdy dwa zapisy nastąpią równocześnie — samo sprawdzenie w Javie nie zapewniałoby tego przy wyścigu. `CHECK (price >= 0)` nie pozwala zapisać ujemnej ceny. Nazwy `pk_...`, `uk_...`, `ck_...` pomagają rozpoznać ograniczenie w diagnostyce. Nie sprawdzamy jeszcze np. czy waluta jest prawdziwym kodem ISO, czy nazwa zawiera same spacje albo czy symbol jest wielkimi literami.

**Nazwa pliku:** `V1` to wersja, `__` jest separatorem, a `create_stocks` opisem. Flyway domyślnie szuka plików w `classpath:db/migration`. Kolejne wersje wykonuje w ustalonej kolejności. Przed pierwszym uruchomieniem sprawdź, czy w schemacie nie istnieją już ręcznie utworzone `STOCKS` i `STOCK_SEQ`: ten przepis zakłada ich brak.

## 3.4. Encja JPA: jak Java opisuje wiersz

### Co teraz piszemy i dlaczego po migracji?

Migracja definiuje strukturę **po stronie Oracle**. Kod Javy wciąż nie ma typu reprezentującego wiersz. Tworzymy encję `Stock`: klasę, której pola mapujemy na kolumny tabeli. To nie DTO z poprzedniej części: encja reprezentuje stan przechowywany przez JPA; później oddzielimy ją od danych udostępnianych przez HTTP.

**Kolejność:** określamy tabelę → oznaczamy klucz i sposób generowania ID → mapujemy pozostałe kolumny → dodajemy wymagany dla JPA konstruktor bezargumentowy i sposób utworzenia obiektu. Następnie repozytorium wykorzysta encję jako typ danych.

### Plik `backend/src/main/java/pl/stockpulse/stock/Stock.java`

Utwórz folder `stock` pod `pl/stockpulse`, a w nim plik:

```java
package pl.stockpulse.stock;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "stocks")
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "stock_generator")
    @SequenceGenerator(name = "stock_generator", sequenceName = "stock_seq", allocationSize = 1)
    private Long id;

    @Column(name = "symbol", nullable = false, length = 20)
    private String symbol;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "price", nullable = false, precision = 19, scale = 4)
    private BigDecimal price;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    protected Stock() {
    }

    public Stock(String symbol, String name, BigDecimal price, String currency) {
        this.symbol = symbol;
        this.name = name;
        this.price = price;
        this.currency = currency;
    }

    public Long getId() {
        return id;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getCurrency() {
        return currency;
    }
}
```

### Czytamy kod: od klasy do kolumn

`package` odpowiada katalogowi. Importy z `jakarta.persistence` to adnotacje JPA; `BigDecimal` służy do reprezentacji wartości dziesiętnej. `@Entity` oznacza klasę jako encję zarządzaną przez JPA, a `@Table(name = "stocks")` łączy ją z tabelą z migracji. Oracle zapisuje niecytowane identyfikatory standardowo wielkimi literami, dlatego w narzędziach możesz zobaczyć nazwę `STOCKS`.

`@Id` wskazuje klucz encji. `Long`, w przeciwieństwie do prostego `long`, może mieć wartość `null`: nowy, jeszcze niezapisany obiekt nie musi mieć nadanego identyfikatora. `@GeneratedValue` wskazuje strategię używającą sekwencji, a `@SequenceGenerator` wiąże lokalną nazwę generatora `stock_generator` z sekwencją Oracle `stock_seq`. `allocationSize = 1` dopasowuje pobieranie wartości do `INCREMENT BY 1` w migracji.

`@Column` opisuje mapowanie i oczekiwania: `nullable = false`, długość tekstu albo `precision` i `scale`. Przyjęliśmy te same wartości w SQL i Javie. **To nie jest pełna walidacja wejścia od użytkownika**; baza i późniejsze reguły walidacji mają odrębne zadania.

### Dlaczego dwa konstruktory i gettery?

`protected Stock()` to konstruktor bez argumentów wymagany przez JPA do tworzenia encji przy odczycie. `protected` pozwala korzystać z niego JPA i kodowi w odpowiednim zakresie, bez wystawiania go jako zwykłej drogi tworzenia obiektu z zewnątrz.

`public Stock(...)` pozwala nam utworzyć nowy papier z wymaganymi polami. `this.symbol = symbol` przypisuje parametr do pola obiektu. Nie przekazujemy ID, bo zajmie się nim generator. Gettery udostępniają wartości do odczytu: np. `getPrice()` zwraca `BigDecimal`. **Nie dodajemy jeszcze setterów ani logiki edycji** — zaprojektujemy je przy aktualizacji CRUD i walidacji.

### Przykład drogi danych

```text
new Stock("AAPL", "Apple Inc.", new BigDecimal("180.2500"), "USD")
  → obiekt Javy z id początkowo null
  → zapis przez repozytorium
  → Hibernate pobiera ID z sekwencji i wykonuje INSERT
  → wiersz w STOCKS
```

To ceny demonstracyjne, nie rzeczywiste notowania. `new BigDecimal("180.2500")` zachowuje wartość dziesiętną z tekstu. `price` nie jest `double`, ponieważ zapis binarny `double` może powodować nieoczekiwane wyniki dla liczb dziesiętnych.

## 3.5. Repozytorium: jak rozmawiamy z bazą

### Co teraz piszemy i dlaczego?

Mamy tabelę i encję, ale potrzebujemy wygodnego sposobu zapisu i odczytu. Nie będziemy w kontrolerze ręcznie tworzyć połączenia JDBC i sklejać SQL. Utworzymy interfejs repozytorium Spring Data JPA. W kolejnym etapie serwis CRUD będzie z niego korzystać; teraz sprawdzimy je w teście.

### Plik `backend/src/main/java/pl/stockpulse/stock/StockRepository.java`

```java
package pl.stockpulse.stock;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockRepository extends JpaRepository<Stock, Long> {

    Optional<Stock> findBySymbol(String symbol);
}
```

### Co tu się dzieje?

`interface` opisuje kontrakt metod, a nie zwykłą klasę z ręcznie napisanymi ciałami. `extends JpaRepository<Stock, Long>` mówi: pracujemy na encji `Stock`, której ID ma typ `Long`. Spring Data przygotuje implementację interfejsu jako bean. Dostajemy m.in. operacje `save`, `findById` i `findAll`, ale to nie jest automatycznie publiczne API HTTP.

`findBySymbol` to metoda zapytania wyprowadzona z nazwy: `findBy` oznacza wyszukiwanie, a `Symbol` odnosi się do pola `symbol` encji. `String symbol` jest parametrem wyszukiwania, nie fragmentem SQL do sklejania. `Optional<Stock>` wyraźnie sygnalizuje dwa możliwe przypadki: znaleziony obiekt albo brak wyniku. Nie oznacza, że baza gwarantuje normalizację wielkości liter.

**Przykład:** po zapisaniu `AAPL` wywołanie `findBySymbol("AAPL")` może zwrócić `Optional` zawierający encję. `findBySymbol("UNKNOWN")` zwróci pusty `Optional`, jeżeli takiego symbolu nie ma. Samo zdefiniowanie interfejsu nie dodaje żadnego wiersza.

## 3.6. Uruchomienie i sprawdzenie migracji

### Po co ten krok teraz?

Mamy plik SQL i mapowanie, więc możemy sprawdzić ich zgodność z **prawdziwym Oracle**. Najpierw aplikacja musi zastosować migrację, a następnie Hibernate może sprawdzić mapowanie. Uruchomienie z bazą zastąpi założenia rzeczywistym sprawdzeniem.

### Konfiguracja — zmieniamy jedną linię

W `backend/src/main/resources/application.properties` zachowaj istniejącą konfigurację połączenia i zmień tylko:

```properties
spring.jpa.hibernate.ddl-auto=validate
```

Wcześniej było `none`. `validate` poleca Hibernate sprawdzić zgodność mapowania z istniejącym schematem, zamiast samemu tworzyć czy usuwać tabele. Flyway pozostaje odpowiedzialny za tworzenie/zmiany schematu. Walidacja Hibernate nie jest jednak kompletnym sprawdzeniem wszystkich reguł biznesowych ani pełnym dowodem na zachowanie każdego ograniczenia bazy.

**Kolejność przy starcie:** Spring wczytuje konfigurację → Flyway stosuje niewykonaną migrację → Hibernate inicjalizuje JPA i sprawdza mapowanie → aplikacja startuje. Oracle i użytkownik aplikacji muszą być gotowi. Jeśli baza zawiera ręcznie utworzone tabele lub istniejącą niezgodną historię Flyway, zatrzymaj się przed zmianami i omówmy stan; nie włączaj automatycznie `baseline` ani `repair`.

### Uruchomienie w Windows

Z głównego katalogu projektu:

```powershell
docker compose up -d
docker compose ps
docker compose logs --tail 40 oracle
```

Poczekaj, aż Oracle będzie gotowy. Kontener w stanie `running` nie zawsze oznacza gotową bazę. Następnie w terminalu:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Jeśli już jesteś w `backend`, pomiń `cd backend`. W logach pierwszego uruchomienia szukaj informacji Flyway o migracji wersji 1 oraz komunikatu, że aplikacja wystartowała. Przy **drugim** uruchomieniu Flyway powinien rozpoznać aktualny schemat i nie wykonywać `V1` ponownie. Dokładne sformułowania logu mogą się różnić między wersjami.

### Sprawdzenie obiektów bazy

Opcjonalnie sprawdź z innego terminala, z głównego folderu, logując się jako użytkownik aplikacji:

```powershell
docker compose exec oracle sqlplus -L 'stock_pulse@//localhost:1521/FREEPDB1'
```

SQL*Plus zapyta o hasło — wpisz je lokalnie, nie wklejaj do komendy ani rozmowy. Znaki specjalne mogą wymagać odpowiedniego ujęcia w cudzysłowy w SQL*Plus; stosuj sposób, który już zadziałał u Ciebie. Przy `SQL>` wykonaj:

```sql
SELECT table_name FROM user_tables WHERE table_name = 'STOCKS';
SELECT sequence_name FROM user_sequences WHERE sequence_name = 'STOCK_SEQ';
SELECT COUNT(*) AS stock_count FROM stocks;
EXIT;
```

Pierwsze dwa zapytania sprawdzają obiekty w schemacie zalogowanego użytkownika. `COUNT(*)` liczy obecne wiersze; dla nowej bazy bez wpisów wynik to 0, ale może być inny, jeśli wcześniej coś zapisałeś. Samo istnienie tabeli nie oznacza, że mamy już pobrane dane z giełdy.

## 3.7. Test zapisu i odczytu na Oracle

### Co testujemy i dlaczego?

Uruchomienie aplikacji i walidacja mapowania nie pokazują całej drogi zapisu i odczytu konkretnej akcji. Przygotowujemy test integracyjny, który używa prawdziwego repozytorium i **lokalnego Oracle skonfigurowanego przez aktualny `.env`**. W odróżnieniu od testu serwisu statusu uruchomi on kontekst Springa, Flyway i JPA — potrzebuje działającej bazy.

**Ważne ograniczenie:** to nie jest jeszcze odizolowana testowa baza. Przy starcie testu Flyway może zastosować migracje do bazy wskazanej w `.env`. Używaj go wyłącznie z lokalną bazą rozwojową. W przyszłości przygotujemy osobny schemat testowy lub Testcontainers. Nie zakładamy, że rollback testu cofa migracje albo pobrane wartości sekwencji.

### Plik `backend/src/test/java/pl/stockpulse/stock/StockRepositoryTest.java`

Utwórz folder `stock` w `backend/src/test/java/pl/stockpulse`, a w nim:

```java
package pl.stockpulse.stock;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class StockRepositoryTest {

    @Autowired
    private StockRepository stockRepository;

    @Test
    void savesAndFindsStockBySymbol() {
        String symbol = "TEST" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Stock stock = new Stock(symbol, "Test company", new BigDecimal("180.2500"), "USD");

        Stock saved = stockRepository.saveAndFlush(stock);

        assertNotNull(saved.getId());
        Stock found = stockRepository.findBySymbol(symbol).orElseThrow();
        assertEquals(saved.getId(), found.getId());
        assertEquals(symbol, found.getSymbol());
        assertTrue(found.getPrice().compareTo(new BigDecimal("180.2500")) == 0);
    }
}
```

### Czytamy test — przygotowanie, wykonanie, sprawdzenie

1. `@SpringBootTest` uruchamia kontekst Springa, więc repozytorium może być rzeczywistym beanem. To więcej niż test jednostkowy z części 02.
2. `@Transactional` uruchamia test w transakcji zarządzanej przez Spring Test. Domyślnie zmiany tej transakcji są **wycofywane po teście**, również gdy asercja się nie powiedzie. Nie dotyczy to migracji Flyway ani cofnięcia wartości sekwencji Oracle.
3. `@Autowired` wstrzykuje repozytorium do pola testu. W kodzie aplikacji nadal preferujemy wstrzykiwanie przez konstruktor. Nie tworzymy implementacji repozytorium przez `new`.
4. `UUID.randomUUID()` tworzy losowy identyfikator; bierzemy 8 znaków i poprzedzamy je `TEST`. Dzięki temu zmniejszamy ryzyko kolizji z istniejącym symbolem. To przykład danych testowych, nie symbol rzeczywistej spółki. `substring(0, 8)` wybiera pierwsze 8 znaków; `toUpperCase()` zapisuje litery wielkimi znakami.
5. `new Stock(...)` tworzy encję w pamięci. `saveAndFlush` zapisuje ją przez repozytorium i wymusza przesłanie zmian do bazy w obrębie bieżącej transakcji. **Flush to nie commit**: dane nadal są objęte transakcją testu i zostaną wycofane.
6. `assertNotNull(saved.getId())` sprawdza, czy przypisano identyfikator. `findBySymbol` wykonuje wyszukiwanie; `orElseThrow()` sprawia, że brak wyniku oznacza niepowodzenie testu. Porównujemy ID i symbol.
7. `BigDecimal.compareTo(...) == 0` sprawdza równość wartości liczbowej. `BigDecimal.equals` bierze pod uwagę również skalę, więc np. `180.25` i `180.2500` mogą nie być równe przez `equals`, mimo tej samej wartości liczbowej.

**Granica tego testu:** zapytanie trafia do bazy, ale Hibernate może zwrócić istniejącą instancję z kontekstu trwałości; test nie dowodzi niezależnego odczytu po zatwierdzeniu i restarcie. Nie sprawdza też jeszcze odmowy duplikatu, ujemnej ceny, HTTP ani dostawcy. Te przypadki dołożymy w kolejnych etapach. Jeśli proces zostanie awaryjnie przerwany, stan bazy trzeba ocenić osobno.

### Uruchomienie

W terminalu, w katalogu `backend`, przy gotowym Oracle:

```powershell
.\mvnw.cmd '-Dtest=StockRepositoryTest' test
```

Oczekujemy `BUILD SUCCESS`. Potem można uruchomić komplet:

```powershell
.\mvnw.cmd test
```

Pełny zestaw obejmuje także poprzednie testy. Jeśli test nie przejdzie, szukamy **pierwszego rzeczywistego błędu** w logu, np. kodu `ORA-...` albo informacji o migracji; bez podawania haseł. Nie ustawiamy ręcznie dialektu Hibernate jako pierwszego sposobu na problemy z połączeniem.

## 3.8. Typowe błędy i diagnostyka

| Objaw | Co może oznaczać i co sprawdzić? |
|---|---|
| `Unable to determine Dialect without JDBC metadata` | To często skutek problemu z JDBC. Czy Oracle jest gotowy? Czy `.env` jest w katalogu nadrzędnym i czy hasło jest poprawne? Znajdź wcześniejsze `ORA-...`; nie wysyłaj sekretów. |
| `ORA-01031: insufficient privileges` | Użytkownik może nie mieć prawa utworzenia obiektów lub użycia przestrzeni. Sprawdź konfigurację użytkownika z setupu; nie loguj aplikacji jako administrator. |
| Błąd, że tabela lub sekwencja już istnieje | Schemat może mieć obiekty utworzone ręcznie lub przez wcześniejszą nieudaną próbę. Sprawdź stan i historię Flyway; nie kasuj niczego w ciemno. |
| Flyway nie widzi migracji | Sprawdź `src/main/resources/db/migration/V1__create_stocks.sql`, wielkość liter i **dwa** podkreślenia po `V1`. |
| Flyway zgłasza zmianę checksum | Zastosowana migracja mogła zostać zmieniona. Nie używaj od razu `repair`; porównaj plik i historię, a dalsze zmiany planuj w następnej migracji. |
| Hibernate zgłasza `Schema-validation` | Porównaj tabelę, typy, nazwę sekwencji i `allocationSize` z SQL. Pokaż konkretny komunikat — nie wyłączaj walidacji tylko po to, by aplikacja wystartowała. |
| `package org.junit.jupiter.api does not exist` | Test musi znajdować się w `src/test/java`, nie w `src/main/java`. Zależności testowe nie służą do kompilowania kodu produkcyjnego. |
| Test pojedynczy działa, pełny zestaw nie | Sprawdź inny test, jego błąd i gotowość bazy. Pojedynczy zielony test nie oznacza, że cały projekt przeszedł. |

## 3.9. Podsumowanie, pytania i następny etap

### Co mamy po tej części?

- Flyway zna przepis `V1` na tabelę i sekwencję.
- Encja `Stock` mapuje pięć pól na schemat Oracle, a repozytorium udostępnia zapis i odczyt.
- Hibernate sprawdza mapowanie przy uruchomieniu; test integracyjny sprawdza przykładowy zapis i wyszukiwanie w lokalnej transakcji.
- **Nadal nie mamy** endpointów CRUD, odczytu od dostawcy, automatycznej synchronizacji, historii notowań ani pól czasu.

### Pytania do powtórki

1. Co zostaje w bazie po restarcie aplikacji: definicja tabeli czy obiekt w pamięci Javy?
2. Dlaczego po wykonaniu `V1` dodajemy `V2`, zamiast poprawiać `V1`?
3. Czym różni się encja `Stock` od wiersza `STOCKS` i od JSON-a odpowiedzi?
4. Co robi sekwencja i dlaczego numery ID nie muszą być ciągłe?
5. Czy `saveAndFlush` oznacza commit? Co wycofuje testowa transakcja, a czego nie?
6. Dlaczego unikalność symbolu trzeba zapewnić również w bazie?
7. Czy `@Column(nullable = false)` zastępuje kompletną walidację wejścia HTTP?

### Kryteria ukończenia

- [ ] Flyway wykonał `V1`, a powtórny start nie wykonuje jej ponownie.
- [ ] Tabela i sekwencja są widoczne w lokalnym schemacie; aplikacja startuje z `ddl-auto=validate`.
- [ ] Test repozytorium na lokalnym Oracle oraz pełne `mvnw.cmd test` przechodzą.
- [ ] Rozumiem, dlaczego rollback testu nie cofa migracji i wartości sekwencji.
- [ ] Nie udostępniłem `.env` ani nie uruchomiłem testu na produkcyjnej bazie.

**Dalej:** w kolejnym etapie przygotujemy DTO, serwis, kontroler i walidację do tworzenia oraz odczytu akcji. Ustalimy też odpowiedzi HTTP i testy odmowy. Tam połączymy repozytorium z endpointami zamiast wystawiać encję bezpośrednio.

---

## 3.10. Pełne pliki do porównania

Pełna migracja, encja, repozytorium i test znajdują się odpowiednio w punktach **3.3, 3.4, 3.5 i 3.7** — każdy z tych bloków jest kompletnym plikiem z podaną ścieżką. Wklejamy go tylko raz. W punkcie 3.2 znajduje się natomiast jedynie fragment `pom.xml`, bo jego pozostałe istniejące zależności trzeba zachować. Punkt 3.6 zmienia wyłącznie wskazaną linię `application.properties`.

**Końcowy schemat plików tej części:**

```text
backend/
├── pom.xml                                     ← dopisane zależności Flyway
├── src/main/resources/
│   ├── application.properties                  ← ddl-auto=validate
│   └── db/migration/V1__create_stocks.sql      ← pełny plik: 3.3
├── src/main/java/pl/stockpulse/stock/
│   ├── Stock.java                              ← pełny plik: 3.4
│   └── StockRepository.java                    ← pełny plik: 3.5
└── src/test/java/pl/stockpulse/stock/
    └── StockRepositoryTest.java                ← pełny plik: 3.7
```

Oprócz tego pozostają pliki i testy statusu z poprzedniej części. Migracja jest częścią projektu, ale `.env` i dane bazy nie należą do kodu źródłowego.