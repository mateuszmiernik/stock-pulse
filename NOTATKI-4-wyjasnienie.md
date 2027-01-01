# 04c. Etap 04 od podstaw — jak działa nasze pierwsze API akcji

## Charakter tej notatki

To **samodzielny podręcznik do czytania i drukowania** po przepisaniu etapu 04. Ponieważ napisałeś już ten etap, nie musisz niczego ponownie tworzyć ani uruchamiać podczas czytania. Odwijamy jednak cały proces do początku i pokazujemy **w jakiej kolejności pisać pliki, co wpisujemy w każdym z nich, dlaczego dopiero teraz i czego użyje następny krok**. Każde „utwórz” w opisie jest drogą do zrozumienia, nie poleceniem nadpisania Twojej pracy.

Fragmenty w rozdziałach służą analizie. Pełny kod każdego omawianego pliku pokazujemy najpierw przy jego kroku, a następnie zbieramy na końcu, żeby można go było porównać z własnym projektem. Nie wklejaj fragmentów ponownie do już napisanych klas. Jeśli nazwy lub kod u Ciebie różnią się od notatki, to nie musi oznaczać błędu — opiszmy konkretną różnicę.

> **Z czym porównujemy?** Z propozycją z `04-pierwsze-api-stock.md` oraz modelu z części 03: Java 25, Spring Boot 4.1.2, Oracle, encja `Stock` i `StockRepository`. Potwierdziłeś, że przepisałeś etap 04, ale nie widzę wszystkich Twoich lokalnych plików w tym kontekście. Nie twierdzę więc, że każda linia w Twoim projekcie jest identyczna z przykładem. Przykładowe ceny nie są prawdziwymi notowaniami.

## Jak uczyć się z tego podręcznika?

1. **Pierwsza lektura:** przeczytaj wstęp, mapę i rozdziały 1–3. Skup się na tym, co aplikacja dostaje i co ma oddać, nie na składni.
2. **Druga lektura:** rozdziały 4–6. Śledź jedną akcję i pytaj: „czy to JSON, obiekt w Javie, czy wiersz w bazie?”.
3. **Trzecia lektura:** rozdziały 7–9. Przejdź przez serwis, błędy i kontroler. Jeśli `try/catch` jest zbyt trudny, na chwilę go pomiń i wróć później.
4. **Na koniec:** rozdziały o testach i powtórka. Nie musisz umieć całego kodu z pamięci — ważniejsze jest wiedzieć, czego szukasz i dlaczego.

Nieznajomość tych pojęć na tym etapie jest normalna. W jednym zadaniu spotykają się HTTP, Java, Spring, walidacja i baza. Będziemy je rozdzielać na małe fragmenty.

## Spis punktów

- **1. Zanim zaczniemy — potrzeba oraz dokładne przypomnienie tabeli, encji i repozytorium**
- **2. Mapa całego etapu: co już mamy, a co dokładamy?**
- **3. HTTP i kontrakt: co klient wysyła, co otrzymuje?**
- **4. `StockCreateRequest`: wejście i walidacja**
- **5. `StockResponse`: jak przygotowujemy odpowiedź**
- **6. Encja i repozytorium: co było gotowe wcześniej**
- **7. Błędy: wyjątek, `ApiError` i handler**
- **8. `StockService`: skąd bierze repozytorium i jak działa**
- **9. `StockController`: składamy drogę HTTP**
- **10. Dwa żądania od początku do końca**
- **11. Testy: co sprawdzają i czego nie sprawdzają**
- **12. Samodzielne myślenie, ćwiczenia i odpowiedzi**
- **13. Pełne pliki etapu 04 do porównania**

---

## 1. Zanim zaczniemy — jaka potrzeba prowadzi do tego kodu?

### Co już mamy po wcześniejszych etapach?

W części 02 aplikacja nauczyła się odpowiadać na prosty adres statusu. W części 03 przygotowaliśmy bazę Oracle: migracja utworzyła tabelę `STOCKS`, a w Javie pojawiła się encja `Stock` i repozytorium `StockRepository`.

Repozytorium pozwala **kodowi backendu** zapisywać i odczytywać dane. Nie daje jednak automatycznie użytkownikowi adresu HTTP. Przeglądarka nie potrafi powiedzieć repozytorium „wykonaj `findAll()`”; musi wysłać żądanie do serwera.

### 1A. Zanim powiemy „mamy tabelę, encję i repozytorium”

Ten skrót ukrywa bardzo dużo pracy, dlatego rozbijmy go na mniejsze kroki. Etap 03 został już wykonany — poniżej **odtwarzamy jego powstawanie i sens**, nie tworzymy tabeli drugi raz i nie nadpisujemy istniejących plików. Pokazany kod jest wersją odniesienia z notatki 03. Jeśli Twoja lokalna wersja się różni, porównajmy różnicę osobno.

Zaczynamy od potrzeby: chcemy pamiętać akcję po zamknięciu programu. Zmienna Javy żyje w pamięci działającego procesu, ale dane akcji mają przetrwać restart. Dlatego zapisujemy je w Oracle. Żeby to było możliwe, potrzebujemy kolejno:

1. **Połączenia:** aplikacja musi wiedzieć, gdzie znajduje się Oracle i jakim użytkownikiem się połączyć.
2. **Struktury:** baza musi mieć miejsce na ID, symbol, nazwę, cenę i walutę — czyli tabelę.
3. **Modelu w Javie:** kod powinien wiedzieć, jak reprezentować jeden rekord jako obiekt `Stock`.
4. **Operacji dostępu:** serwis musi mieć sposób, aby poprosić o zapis lub odczyt — czyli `StockRepository`.

```text
ORACLE:     tabela STOCKS        ← przechowuje wiersze
JAVA/JPA:   encja Stock         ← obiekt opisujący jeden rekord
JAVA:       StockRepository     ← operacje zapisu i odczytu encji
```

Nie są to trzy nazwy tego samego. **Tabela jest w bazie**, encja i repozytorium są w kodzie aplikacji. Za chwilę zobaczymy każde z nich od początku.

### 1B. Najpierw połączenie — w jaki sposób Java znajduje Oracle?

Oracle działa lokalnie w kontenerze Dockera. Docker pomaga uruchomić bazę; nie jest tabelą ani mechanizmem obsługi REST. Aplikacja potrzebuje adresu bazy oraz danych użytkownika.

W naszym `backend/src/main/resources/application.properties` połączenie opisują między innymi:

```properties
spring.config.import=optional:file:../.env[.properties]
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

**Co oznacza każda linia?**

- `spring.config.import` mówi Springowi, aby spróbował odczytać dodatkowy plik konfiguracji. `optional:` oznacza, że sam brak tego pliku nie przerywa importu; nadal jednak potrzeba wymaganych wartości połączenia.
- `file:../.env` to ścieżka względem katalogu roboczego. Gdy uruchamiamy Maven z `backend`, `..` prowadzi do głównego folderu `stock-pulse`, gdzie znajduje się lokalny `.env`.
- `[.properties]` wskazuje format, w jakim Spring ma odczytać ten plik bez typowego rozszerzenia.
- `spring.datasource.url` ustawia adres JDBC. `${DB_URL}` oznacza „podstaw wartość konfiguracji o tej nazwie”, a nie dosłownie tekst `${DB_URL}` jako adres.
- `spring.datasource.username` i `spring.datasource.password` ustawiają nazwę użytkownika i hasło, korzystając odpowiednio z `DB_USERNAME` i `DB_PASSWORD`.

**Co się dzieje dalej?** Spring przygotowuje źródło połączeń, nazywane `DataSource`. Sterownik Oracle JDBC — zależność z `pom.xml` — umie użyć takiego połączenia do komunikacji z Oracle. Hibernate i Flyway korzystają z mechanizmu dostępu do bazy, ale zajmują się innymi zadaniami: Hibernate mapowaniem obiektów, a Flyway zmianami schematu.

```text
lokalny .env → konfiguracja Springa → DataSource + sterownik JDBC → Oracle
```

Nie umieszczamy prawdziwych haseł w notatce, Git ani odpowiedziach HTTP. To, że plik `.env` istnieje, nie dowodzi jeszcze, że baza jest gotowa albo hasło poprawne. Wcześniejszy błąd o braku dialektu Hibernate mógł wynikać z problemu połączenia — dlatego szukaliśmy również wcześniejszego komunikatu Oracle.

### 1C. Drugi krok: tabela, czyli miejsce na dane

**Potrzeba:** nawet gdy potrafimy połączyć się z bazą, Oracle nie wie jeszcze, jakie dane chcemy przechowywać. W części 03 opisaliśmy strukturę w migracji Flyway.

**Gdzie jest przepis?** `backend/src/main/resources/db/migration/V1__create_stocks.sql`. To plik w projekcie. **Gdzie jest tabela po wykonaniu?** W schemacie użytkownika aplikacji w Oracle. Plik SQL i tabela nie są tym samym obiektem.

Poniżej pełna migracja z notatki 03, pokazana do czytania — **nie wykonuj jej ponownie ręcznie**, jeśli Flyway już ją zastosował:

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

#### Co oznacza `CREATE TABLE`?

`CREATE TABLE stocks (...)` mówi Oracle: utwórz strukturę o nazwie `stocks`. Nawiasy zawierają definicje kolumn i ograniczeń, a przecinki je rozdzielają. Średnik `;` kończy instrukcję SQL. Samo utworzenie tabeli **nie dodaje** akcji.

Wyobraźmy sobie, że później w tabeli pojawia się jeden wiersz (dane demonstracyjne):

```text
ID  | SYMBOL | NAME       | PRICE    | CURRENCY
42  | AAPL   | Apple Inc. | 180.2500 | USD
```

- `id` — liczba identyfikująca jeden wiersz w naszej aplikacji.
- `symbol` — tekst identyfikujący papier, np. `AAPL`.
- `name` — czytelna nazwa.
- `price` — liczba dziesiętna, a nie tekst z doklejanym znakiem waluty.
- `currency` — kod waluty, dzięki któremu wiemy, w jakiej jednostce podana jest cena.

`NUMBER(19)` oznacza typ liczbowy przyjęty dla ID. `NUMBER(19,4)` przeznaczamy na cenę: łącznie do 19 cyfr, z czego 4 przypadają na część ułamkową. `VARCHAR2(20 CHAR)` to tekst do 20 znaków, a podobnie `VARCHAR2(255 CHAR)` i `VARCHAR2(3 CHAR)` określają długości innych pól. `NOT NULL` oznacza, że baza nie przyjmie braku wartości w danej kolumnie.

#### Co oznaczają ograniczenia?

| Kod SQL | Dlaczego jest potrzebny? | Przykład |
|---|---|---|
| `PRIMARY KEY (id)` | Każdy wiersz ma unikalny, niepusty identyfikator | Dwa wiersze nie mogą mieć tego samego ID |
| `UNIQUE (symbol)` | Baza pilnuje unikalności symbolu według swoich zasad porównywania | Dwa identyczne symbole nie mogą zostać zapisane niezależnie od sprawdzenia w serwisie |
| `CHECK (price >= 0)` | Baza odrzuca cenę mniejszą od zera | Nie można poprawnie zapisać `-1` |

Nazwy `pk_stocks`, `uk_stocks_symbol` i `ck_stocks_price` to nadane przez nas nazwy ograniczeń. Nazwa `uk_stocks_symbol` wróci w etapie 04: serwis próbuje ją rozpoznać w określonym błędzie Oracle. **Nie zakładamy**, że ta tabela sama weryfikuje istnienie kodu waluty, przycina nazwę albo normalizuje wielkość liter symbolu.

#### Co to jest sekwencja i dlaczego ją tworzymy?

```sql
CREATE SEQUENCE stock_seq
    START WITH 1
    INCREMENT BY 1;
```

Sekwencja jest obiektem bazy, który dostarcza kolejne wartości liczbowe. Przyjmujemy ją jako źródło identyfikatorów `id`: gdy zapisujemy nową encję, Hibernate może poprosić Oracle o wartość z `stock_seq`. `START WITH 1` ustawia początek, a `INCREMENT BY 1` krok.

Sekwencja nie jest kolumną, tabelą ani numerem ceny. Pobrane wartości mogą mieć luki — np. wycofanie transakcji nie musi cofnąć wartości wydanej przez sekwencję. Dlatego nie używamy ID do wnioskowania, ile operacji zakończyło się sukcesem.

### 1D. Po co Flyway, skoro plik zawiera SQL?

Sam plik `V1__create_stocks.sql` leżący w katalogu niczego nie wykona. Potrzebujemy narzędzia, które go odnajdzie, połączy się z bazą i zapamięta, że dana zmiana została zastosowana. W naszym projekcie robi to **Flyway**.

```text
plik V1__create_stocks.sql
   → Flyway przy starcie aplikacji
   → SQL wykonany w Oracle
   → tabela + sekwencja + informacja o migracji w historii Flyway
```

`V1` to numer wersji; po nim w nazwie są dwa znaki podkreślenia. Flyway przechowuje historię migracji i sprawdza jej zgodność z plikiem. Przy następnym starcie rozpoznaje wcześniej zastosowaną wersję. Po wykonaniu `V1` nie zmieniamy jej dowolnie — nową zmianę struktury opisujemy w kolejnej migracji, np. `V2`.

W części 03 ustawiliśmy `spring.jpa.hibernate.ddl-auto=validate`. **Kto za co odpowiada?** Flyway tworzy strukturę na podstawie migracji, a Hibernate sprawdza przy starcie zgodność mapowania z odpowiednimi elementami istniejącego schematu. `validate` nie dowodzi działania wszystkich ograniczeń biznesowych.

**Co mamy po tym kroku?** Po pomyślnym starcie Oracle ma strukturę tabeli i sekwencję. Nadal nie mamy w Javie obiektu reprezentującego jeden wiersz — dlatego następna jest encja.

### 1E. Trzeci krok: encja `Stock`, czyli wiersz opisany w Javie

**Potrzeba:** w Javie nie chcemy operować wyłącznie na nazwach kolumn i surowych wynikach SQL. Potrzebujemy typu opisującego pojedynczą akcję. Taką klasą jest `Stock`.

**Gdzie był tworzony plik?** `backend/src/main/java/pl/stockpulse/stock/Stock.java`. Poniżej pełny kod z notatki 03. Czytamy go jako już istniejącą podstawę etapu 04:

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

#### Zacznijmy od pakietu i importów

`package pl.stockpulse.stock;` określa pakiet klasy. Importy `jakarta.persistence...` pozwalają korzystać z adnotacji JPA, np. `@Entity`. `import java.math.BigDecimal;` pozwala użyć `BigDecimal` jako typu ceny. Import **nie tworzy tabeli**, nie uruchamia bazy i nie tworzy obiektu.

#### `@Entity`, `@Table` i definicja klasy

```java
@Entity
@Table(name = "stocks")
public class Stock {
    // pola, konstruktory i metody
}
```

- `@Entity` mówi JPA, że ta klasa jest encją — typem, który ma być mapowany na dane relacyjne.
- `@Table(name = "stocks")` wskazuje nazwę tabeli, z którą wiążemy encję. W Oracle niecytowane nazwy często zobaczysz wielkimi literami jako `STOCKS`; chodzi o tę samą tabelę.
- `public class Stock` definiuje typ Javy. Plik publicznej klasy nazywa się `Stock.java`.
- Klamry `{ ... }` zawierają pola, konstruktory i metody tej klasy.

**Czego to nie oznacza?** Adnotacje nie są tu przepisem Flyway i przy `ddl-auto=validate` Hibernate nie tworzy tabeli za nas. Encja opisuje mapowanie do struktury, którą przygotowaliśmy w bazie.

#### Identyfikator: `@Id` i generator

```java
@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "stock_generator")
@SequenceGenerator(name = "stock_generator", sequenceName = "stock_seq", allocationSize = 1)
private Long id;
```

Czytamy kolejno:

1. `private Long id;` deklaruje pole obiektu. `private` oznacza, że nie jest publicznym polem dostępnym bezpośrednio z każdej klasy. `Long` to obiektowy typ liczby całkowitej; może mieć wartość `null`.
2. `@Id` wskazuje JPA, że to pole jest identyfikatorem encji. Odpowiada kluczowi `id` tabeli.
3. `@GeneratedValue` mówi, że wartość ma być generowana. `GenerationType.SEQUENCE` wybiera strategię opartą na sekwencji.
4. `generator = "stock_generator"` odwołuje się do **nazwy generatora w konfiguracji JPA**, opisanej w następnym wierszu.
5. `@SequenceGenerator` definiuje ten generator. `sequenceName = "stock_seq"` wskazuje sekwencję w Oracle, którą utworzyliśmy w SQL. `allocationSize = 1` dopasowuje sposób przydzielania do przyjętego kroku sekwencji.

Nowo utworzony obiekt może początkowo mieć `id == null`; podczas zapisu JPA przypisze mu wartość według skonfigurowanej strategii. Szczegóły chwili przypisania zależą od operacji i implementacji. Nie wymyślamy ID w formularzu klienta.

#### Pozostałe pola i `@Column`

Spójrzmy na jeden fragment:

```java
@Column(name = "symbol", nullable = false, length = 20)
private String symbol;
```

`private String symbol;` oznacza prywatne pole tekstowe obiektu. `@Column` opisuje mapowanie tego pola na kolumnę bazy: `name = "symbol"` wskazuje nazwę, `nullable = false` opisuje, że wartość nie powinna być `null`, a `length = 20` odpowiada przyjętemu limitowi. To są właściwości mapowania JPA — osobno istnieje ograniczenie `NOT NULL` w SQL, a jeszcze osobno walidacja żądania HTTP.

Cena ma inny typ:

```java
@Column(name = "price", nullable = false, precision = 19, scale = 4)
private BigDecimal price;
```

`BigDecimal` reprezentuje wartość dziesiętną w Javie. `precision = 19` i `scale = 4` odpowiadają założeniom kolumny `NUMBER(19,4)`. Nie używamy `Double` dla tej ceny, bo reprezentacja binarna liczb zmiennoprzecinkowych może prowadzić do nieoczekiwanych wyników dziesiętnych. Wartości użyte w przykładach nie są prawdziwymi notowaniami.

#### Dlaczego są dwa konstruktory?

```java
protected Stock() {
}
```

To konstruktor bez argumentów. JPA potrzebuje odpowiedniego konstruktora bezargumentowego, aby móc tworzyć encję m.in. podczas odczytu danych. `protected` pozwala na jego użycie w odpowiednim zakresie; nie jest to zwykła ścieżka, którą pokazujemy klientowi API.

```java
public Stock(String symbol, String name, BigDecimal price, String currency) {
    this.symbol = symbol;
    this.name = name;
    this.price = price;
    this.currency = currency;
}
```

To nasz drugi konstruktor, używany do utworzenia nowej akcji w kodzie. Jego nazwa jest taka sama jak nazwa klasy, nie ma typu zwracanego, a w nawiasie wymieniamy parametry. `this.symbol` to pole **nowo tworzonego obiektu**, `symbol` po prawej to wartość przekazana do konstruktora. Podobnie dla pozostałych pól.

Przy wywołaniu:

```java
Stock stock = new Stock("AAPL", "Apple Inc.", new BigDecimal("180.2500"), "USD");
```

Java tworzy obiekt i zapisuje w nim przekazane wartości. **To jeszcze nie jest trwały zapis w Oracle.** Po zapisaniu encji repozytorium i Hibernate wykonają odpowiednie operacje w bazie.

#### Po co są gettery?

```java
public String getSymbol() {
    return symbol;
}
```

`public` oznacza, że metoda jest dostępna także poza klasą. `String` to typ zwracanej wartości, `getSymbol` to nazwa, a `()` oznacza brak parametrów. `return symbol;` oddaje pole wywołującemu. Ponieważ pole jest `private`, getter jest jednym z jawnie udostępnionych sposobów odczytu.

Późniejsza metoda `StockResponse.from(stock)` używa `stock.getId()`, `stock.getSymbol()` i pozostałych getterów, żeby skopiować wybrane dane do DTO odpowiedzi. Getter sam z siebie nie wysyła JSON-a.

### 1F. Czwarty krok: `StockRepository`, czyli jak prosimy o dane?

**Co już mamy?** Tabelę w Oracle i klasę `Stock` opisującą jej wiersze. **Czego nadal brakuje?** Wygodnego miejsca, przez które kod aplikacji może poprosić o zapis i odczyt. Samo istnienie encji nie sprawia, że serwis ma metodę `findAll()`.

**Gdzie był tworzony plik?** `backend/src/main/java/pl/stockpulse/stock/StockRepository.java`. Pełny kod z notatki 03:

```java
package pl.stockpulse.stock;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockRepository extends JpaRepository<Stock, Long> {

    Optional<Stock> findBySymbol(String symbol);
}
```

#### Jak czytać deklarację interfejsu?

```java
public interface StockRepository extends JpaRepository<Stock, Long> {
```

- `public` — typ może być użyty poza pakietem.
- `interface` — definiujemy kontrakt, czyli jakie operacje są dostępne. Nie piszemy tu zwykłej klasy z ciałem każdej metody.
- `StockRepository` — nasza nazwa typu.
- `extends JpaRepository<Stock, Long>` — rozszerzamy interfejs Spring Data. `Stock` to typ encji, a `Long` typ jej identyfikatora. Zapis `<...>` podaje parametry typów, tzw. generyki.

Spring Data potrafi przygotować implementację repozytorium i udostępnić ją jako bean. Dlatego `StockService` może otrzymać `StockRepository` w konstruktorze. Nie musimy tworzyć `new StockRepository()`; nie możemy też zakładać, że sam interfejs jest bazą czy połączeniem JDBC.

#### Skąd biorą się `findAll()` i `saveAndFlush()`?

Te metody są dostępne przez rozszerzenie `JpaRepository`. Nie wpisaliśmy ich osobno w naszym interfejsie. `findAll()` prosi o listę encji; `saveAndFlush(stock)` prosi o zapis i synchronizację zmian z bazą. Hibernate/JPA i JDBC wykonują pracę niższych warstw.

`flush` to synchronizacja oczekujących zmian, **nie synonim commitu**. Kiedy transakcja zostanie zatwierdzona, zależy od jej granicy. Poza tym `findAll()` bez jawnego sortowania nie obiecuje nam określonej kolejności rekordów.

#### Dlaczego piszemy `findBySymbol`?

```java
Optional<Stock> findBySymbol(String symbol);
```

Rozłóżmy ten wiersz:

| Część | Znaczenie |
|---|---|
| `Optional<Stock>` | Wynikiem może być obecny obiekt `Stock` albo brak wyniku |
| `findBySymbol` | Nazwa metody; Spring Data rozpoznaje wyszukiwanie według pola `symbol` |
| `String symbol` | Przyjmujemy szukany tekst jako parametr |
| `;` | W interfejsie deklaracja kończy się średnikiem — nie piszemy tu ciała metody |

Przykład: kod serwisu wywołuje `findBySymbol("AAPL")`. Jeżeli repozytorium znajdzie taki rekord, wynik może zawierać encję; jeśli nie, `Optional` jest pusty. `isPresent()` zwraca odpowiednio `true` albo `false`.

`Optional` nie jest samym rekordem i nie wysyła statusu HTTP. Późniejszy serwis zdecyduje, co zrobić z wynikiem, a handler może przełożyć wybrany wyjątek na odpowiedź klienta. Nazwa metody musi odpowiadać rzeczywistemu polu encji; literówka nie jest automatycznie inną poprawną kolumną.

### 1G. Połączmy tabelę, encję i repozytorium na jednym przykładzie

Załóżmy, że kod w serwisie tworzy akcję `AAPL` i prosi o zapis:

```text
1. new Stock(...)             → powstaje obiekt Javy w pamięci
2. repository.saveAndFlush(...) → serwis prosi o operację na danych
3. Hibernate korzysta z mapowania Stock → kolumny STOCKS
4. JDBC i sterownik przekazują operacje do Oracle
5. Oracle stosuje ograniczenia i zapisuje dane w transakcji
6. serwis otrzymuje wynik, z którego może przygotować StockResponse
```

To obraz objaśniający odpowiedzialności, nie dosłowny zapis każdego wewnętrznego wywołania Hibernate. Ograniczenie w bazie może odrzucić zapis, np. dla duplikatu symbolu. `saveAndFlush` nie oznacza automatycznie, że w dowolnym kontekście nastąpił commit.

W drugą stronę dla listy:

```text
serwis: repository.findAll()
  → Oracle zwraca dane
  → JPA/Hibernate odwzorowuje je na obiekty Stock
  → repozytorium oddaje listę encji serwisowi
  → serwis tworzy z nich listę StockResponse
```

**Co mamy po części 03?** Miejsce trwałego zapisu, typ Javy opisujący dane oraz metody dostępu do nich. **Czego wciąż brakuje?** Publicznej drogi HTTP dla klienta, walidacji wejścia i odpowiedzi API — właśnie tym zajmujemy się w części 04.

#### Pytania kontrolne przed dalszą lekturą

1. Gdzie znajduje się trwały wiersz: w pliku `Stock.java` czy w Oracle?
2. Czy wykonanie `new Stock(...)` samo zapisuje wiersz? Nie — tworzy obiekt w pamięci.
3. Kto opisuje kształt tabeli w naszym projekcie: migracja Flyway czy DTO odpowiedzi? Migracja.
4. Czy `StockRepository` to baza? Nie — to interfejs operacji, którego implementacja korzysta z warstw dostępu do bazy.
5. Czy repozytorium automatycznie udostępnia URL? Nie — w tym celu potrzebny jest kontroler HTTP.


### Czego potrzebujemy teraz?

Chcemy umożliwić dwa działania:

1. Klient pyta o listę zapisanych akcji: `GET /api/v1/stocks`.
2. Klient prosi o dodanie akcji: `POST /api/v1/stocks` i przesyła dane w JSON-ie.

Nie chcemy jednak zapisywać wszystkiego bez sprawdzenia. Potrzebujemy reguł wejścia, np. że cena nie może być ujemna. Chcemy też pokazać klientowi wynik, nie wystawiając automatycznie całej wewnętrznej encji. A jeśli symbol już istnieje, zamiast surowego komunikatu bazy chcemy zwrócić czytelną odmowę.

### Jak składamy rozwiązanie?

```text
MAMY: tabela + encja Stock + StockRepository
  ↓
USTALAMY: jakie pola klient może wysłać i dostać
  ↓
DOKŁADAMY: DTO wejścia, DTO odpowiedzi i reguły walidacji
  ↓
DOKŁADAMY: serwis, który przygotowuje dane i używa repozytorium
  ↓
DOKŁADAMY: kontroler, który łączy HTTP z serwisem
  ↓
DOKŁADAMY: obsługę wybranych błędów i testy
```

W tej notatce najpierw przygotujemy DTO, następnie typy błędów i handler, potem serwis, na końcu kontroler oraz testy. To kolejność **powstawania i łączenia kodu**. Faktyczne żądanie przechodzi przez działające elementy w kolejności pokazanej na następnej mapie. Podczas pisania jednego pliku projekt może chwilowo pokazywać błędy brakujących klas — usuwa je dopiero utworzenie wymaganych plików w następnych krokach.

### Czego jeszcze nie robimy?

Nie pobieramy notowań od dostawcy, nie mamy aktualizacji i kasowania oraz nie udostępniamy jeszcze szczegółów akcji po ID. Wspomniany później `Location` jest planowanym adresem rekordu; nie tworzy endpointu szczegółów. Nie wdrażamy tego lokalnego CRUD-a publicznie bez zaprojektowania zabezpieczeń.

## 2. Mapa całego etapu: co już mamy, a co dokładamy?

### Co dzieje się przy `POST`?

```text
KLIENT
  1. Wysyła POST + tekst JSON
       ↓
SPRING I KONTROLER
  2. Odczytują JSON do StockCreateRequest
  3. @Valid sprawdza reguły wejścia
       ↓ jeżeli dane są poprawne
STOCKSERVICE
  4. Normalizuje tekst i sprawdza duplikat
  5. Tworzy encję Stock i prosi repozytorium o zapis
       ↓
REPOZYTORIUM → JPA/HIBERNATE → JDBC → ORACLE
  6. Zapisuje wiersz i zwraca wynik
       ↓
STOCKSERVICE
  7. Przygotowuje StockResponse na podstawie zapisanej encji
       ↓
KONTROLER / SPRING
  8. Zwraca 201, Location i JSON
```

Jeśli dane są błędne, przepływ zatrzyma się wcześniej. Przy rozpoznanym duplikacie powstanie wyjątek, który handler może przełożyć na odpowiedź `409`. Tego nie należy mieszać z udaną drogą.

### Jedna akcja — kilka postaci danych

| Postać | Gdzie występuje? | Przykładowa rola |
|---|---|---|
| JSON wejściowy | W treści żądania HTTP | Klient przesyła tekst z polami |
| `StockCreateRequest` | W pamięci Javy | Reprezentuje dane odczytane z żądania |
| `Stock` | W pamięci Javy, pod opieką JPA podczas pracy z danymi | Encja mapowana na tabelę |
| Wiersz w `STOCKS` | W Oracle | Trwały zapis danych |
| `StockResponse` | W pamięci Javy | Pola wybrane do odpowiedzi |
| JSON wyjściowy | W treści odpowiedzi HTTP | Dane, które odbiera klient |

To nie oznacza, że ręcznie kopiujemy pliki albo tworzymy kilka baz. Różne formy są potrzebne, bo aplikacja, baza i klient pracują w różnych kontekstach.

## 3. HTTP i kontrakt: co klient wysyła, co otrzymuje?

### Co oznacza „kontrakt”?

Wyobraź sobie formularz na stronie. Autor frontendu musi wiedzieć: pod jaki adres wysłać dane, jakich pól użyć i jak rozpoznać odpowiedź. Te ustalenia to **kontrakt API**, czyli umowa pomiędzy klientem a serwerem. Nie jest to specjalna klasa Javy ani plik, który automatycznie utworzył Spring.

### Dwie metody, jedna podstawowa ścieżka

| Żądanie | Potrzeba | Oczekiwany sukces |
|---|---|---|
| `GET /api/v1/stocks` | Pobranie listy | `200 OK` i tablica, np. `[]` |
| `POST /api/v1/stocks` | Utworzenie rekordu | `201 Created`, body i `Location` |

`GET` i `POST` mogą mieć tę samą ścieżkę, ponieważ metoda HTTP jest częścią informacji o żądaniu. `v1` oznacza wersję naszej umowy API, a nie wersję Javy.

### Przykładowe wejście

```http
POST /api/v1/stocks
Content-Type: application/json

{"symbol":"aapl","name":"  Apple Inc.  ","price":180.25,"currency":"usd"}
```

`Content-Type` informuje, że przesyłamy JSON. Tekst po pustej linii to **body**, czyli treść żądania. Klient nie podaje tutaj `id`: nadamy je podczas zapisu.

### Przykładowy sukces

```http
HTTP/1.1 201 Created
Content-Type: application/json
Location: /api/v1/stocks/42

{"id":42,"symbol":"AAPL","name":"Apple Inc.","price":180.25,"currency":"USD"}
```

`42` jest przykładowym ID, a cena demonstracyjna. Symbol i waluta zostały ujednolicone w serwisie, nazwa przycięta. `201` jest statusem HTTP, a JSON po pustej linii — treścią. `Location` pokazuje planowany adres tego rekordu, ale obsługę `GET /api/v1/stocks/{id}` dodamy później. Jeśli spróbujemy go otworzyć już teraz, możemy dostać `404`.

### Możliwe odmowy

- `400 Bad Request` — np. cena jest ujemna albo JSON nie daje się odczytać.
- `409 Conflict` — np. rozpoznany konflikt symbolu.
- `5xx` — problem po stronie serwera, którego nie należy automatycznie przedstawiać jako błędnego symbolu.

Te liczby nie są wyjątkami Javy. Wyjątek to obiekt w kodzie; handler i Spring mogą go przełożyć na status odpowiedzi.

## 4. `StockCreateRequest`: wejście i walidacja

### Co mamy, czego brakuje i co teraz piszemy?

Mamy umowę: klient wysyła cztery pola. Ale przesyła je jako tekst JSON, a serwis jest napisany w Javie i potrzebuje obiektu, z którego może odczytać wartości. Dlatego przygotowaliśmy `StockCreateRequest` — **DTO wejściowe**.

DTO (*Data Transfer Object*) to obiekt przenoszący dane. Słowo „request” oznacza w nazwie, że chodzi o dane wejściowego żądania. Ten obiekt nie zapisuje niczego do bazy i nie jest endpointem.

### Krok 1 w VS Code — pełny plik wejścia

**Gdzie:** `backend/src/main/java/pl/stockpulse/stock/StockCreateRequest.java`. **Co robiliśmy:** tworzyliśmy ten plik w istniejącym folderze `stock`. **Co z niego skorzysta później:** parametr metody kontrolera i metody serwisu. Poniżej kompletny plik odniesienia; dalej rozłożymy go na części.

```java
package pl.stockpulse.stock;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record StockCreateRequest(
        @NotBlank
        @Pattern(regexp = "[A-Za-z0-9][A-Za-z0-9.\\-]{0,19}")
        String symbol,

        @NotBlank
        @Size(max = 255)
        String name,

        @NotNull
        @DecimalMin("0.0")
        @Digits(integer = 15, fraction = 4)
        BigDecimal price,

        @NotBlank
        @Pattern(regexp = "[A-Za-z]{3}")
        String currency
) {
}
```

### Najpierw uproszczony kształt

```java
public record StockCreateRequest(
        String symbol,
        String name,
        BigDecimal price,
        String currency
) {
}
```

To **uproszczenie do czytania**, nie pełny plik z walidacją. `record` definiuje typ przenoszący dane. W nawiasie wymieniamy jego składniki i ich typy. `String` to tekst, `BigDecimal` to liczba dziesiętna odpowiednia do przyjętego modelu ceny. Java zapewnia metody dostępu o nazwach `symbol()`, `name()`, `price()` i `currency()`.

Spring podczas obsługi `@RequestBody` próbuje odczytać pola JSON i utworzyć taki obiekt. Tę zmianę z tekstu JSON na obiekt Javy nazywamy **deserializacją**. Jeśli JSON jest uszkodzony, Spring może nie zdołać utworzyć obiektu.

### Po co osobne DTO, skoro istnieje `Stock`?

`Stock` jest encją przeznaczoną do pracy z bazą i ma m.in. pole `id`. Klient przy tworzeniu nie powinien sam wybierać ID tylko dlatego, że encja je posiada. `StockCreateRequest` opisuje cztery pola, z których na tym etapie korzystamy jako z wejścia.

Wyobraź sobie przyszłe pole techniczne w encji. Nie powinno ono automatycznie stać się edytowalne przez osobę wysyłającą JSON. Osobne DTO pomaga oddzielić te decyzje. **Uwaga:** nasze DTO samo nie gwarantuje odrzucania wszystkich dodatkowych kluczy JSON; to zależy też od konfiguracji odczytu JSON.

### Jak wygląda odczyt danych — przykład jednej wartości

Wyobraźmy sobie, że klient wysłał `"symbol":"aapl"`. Przy poprawnym odczycie Spring umieszcza `"aapl"` w składniku `symbol` obiektu `StockCreateRequest`. Dopiero później serwis wywoła `request.symbol()` i dostanie z tego obiektu tekst. `request` nie jest zmienną globalną ani połączeniem z przeglądarką: jest konkretnym parametrem przekazanym metodzie dla danego wywołania.

Jeśli w body `symbol` jest pominięty, wynik odczytu będzie zależał od konfiguracji deserializacji, a `@NotBlank` ma odrzucić wartość `null`, jeśli zostanie ona przekazana do walidacji. Jeżeli zamiast JSON-a dotrze nieczytelny tekst, obiekt może w ogóle nie powstać i zadziała inny rodzaj obsługi błędu. Nie zakładamy, że każda zła prośba kończy się w tym samym miejscu.

### Skąd wiadomo, że dane są poprawne?

W pełnym pliku nad składnikami rekordu są adnotacje. Spójrzmy na jedną grupę:

```java
@NotNull
@DecimalMin("0.0")
@Digits(integer = 15, fraction = 4)
BigDecimal price
```

Czytamy od góry:

1. `@NotNull` — cena musi mieć wartość; `null` jest niedozwolone.
2. `@DecimalMin("0.0")` — cena nie może być mniejsza niż zero. Tekst w nawiasie opisuje granicę liczbową reguły.
3. `@Digits(integer = 15, fraction = 4)` — ograniczamy liczbę cyfr: maksymalnie 15 części całkowitej i 4 części ułamkowej.
4. `BigDecimal price` — deklarujemy składnik rekordu o nazwie `price` i typie dziesiętnym.

Te reguły są dopasowane do przyjętej kolumny `NUMBER(19,4)`. Cena `-1` jest niepoprawna, a `12.50` przechodzi te trzy warunki. Brak wartości też jest błędem.

### Co oznacza wzorzec symbolu?

W pełnym DTO jest fragment:

```java
@NotBlank
@Pattern(regexp = "[A-Za-z0-9][A-Za-z0-9.\\-]{0,19}")
String symbol
```

- `@NotBlank` odrzuca `null`, pusty tekst i same białe znaki.
- `@Pattern` sprawdza wzorzec tekstu. W `regexp = ...` podajemy regułę w postaci wyrażenia regularnego.
- `[A-Za-z0-9]` oznacza pierwszą literę ASCII albo cyfrę.
- Kolejna grupa dopuszcza litery, cyfry, kropkę lub myślnik; `{0,19}` to od zera do 19 kolejnych znaków. Łącznie daje to od 1 do 20 znaków.
- `\\` w tekście Javy zapisuje jeden znak ukośnika potrzebny we wzorcu, dzięki czemu `-` jest traktowany jako dosłowny myślnik w tej grupie.

Nie musisz zapamiętywać całej składni wyrażeń regularnych. Tutaj sprawdzamy konkretną umowę, nie opis wszystkich możliwych symboli świata. `aapl` jest dopuszczalne, a `" aapl "` zawiera niedozwolone spacje.

`@Size(max = 255)` ogranicza długość nazwy przed jej przycięciem w serwisie. Waluta ma mieć dokładnie trzy litery ASCII. Ta reguła nie potwierdza, że waluta faktycznie istnieje.

### Kto uruchamia walidację?

Same adnotacje są opisem reguł. W kontrolerze zobaczymy:

```java
@Valid @RequestBody StockCreateRequest request
```

`@RequestBody` zleca odczyt body, a `@Valid` zleca sprawdzenie reguł obiektu w tym przepływie HTTP. Jeżeli cena jest ujemna, kontroler nie wywoła serwisu dla tego żądania. Samo `new StockCreateRequest(...)` w zwykłym kodzie Javy **nie uruchamia automatycznie** `@Valid`.

**Co mamy po tym kroku?** Obiekt wejściowy i reguły jego sprawdzania. Nie mamy jeszcze odpowiedzi dla klienta ani kodu zapisu — to kolejne odpowiedzialności.

## 5. `StockResponse`: jak przygotowujemy odpowiedź

### Co już mamy, a czego brakuje?

Potrafimy opisać wejście. Po udanym zapisie chcemy też odpowiedzieć klientowi: jaki rekord powstał, jaki ma ID i jak wyglądają zapisane wartości. Do tego przygotowujemy **DTO odpowiedzi** `StockResponse`.

```text
zapisany Stock w Javie → StockResponse w Javie → JSON w odpowiedzi
```

`Stock` i `StockResponse` mogą mieć podobne pola, ale pełnią inne zadania. Encja służy do pracy z bazą; DTO pozwala świadomie wybrać informacje zwracane klientowi. Żadne z nich samo nie jest tekstem JSON.

### Krok 2 w VS Code — pełny plik odpowiedzi

**Gdzie:** `backend/src/main/java/pl/stockpulse/stock/StockResponse.java`. Wiemy już, jakie dane przyjmujemy; teraz osobno określamy dane, które chcemy oddać. Napisany później serwis wywoła metodę `from`. Sam plik nie otwiera adresu HTTP.

```java
package pl.stockpulse.stock;

import java.math.BigDecimal;

public record StockResponse(
        Long id,
        String symbol,
        String name,
        BigDecimal price,
        String currency
) {
    public static StockResponse from(Stock stock) {
        return new StockResponse(
                stock.getId(),
                stock.getSymbol(),
                stock.getName(),
                stock.getPrice(),
                stock.getCurrency()
        );
    }
}
```

### Fragment: metoda mapująca

```java
public static StockResponse from(Stock stock) {
    return new StockResponse(
            stock.getId(),
            stock.getSymbol(),
            stock.getName(),
            stock.getPrice(),
            stock.getCurrency()
    );
}
```

To metoda z pełnego `record StockResponse` umieszczonego na końcu podręcznika.

### Rozbijmy nagłówek

| Część | Co oznacza? |
|---|---|
| `public` | Inne klasy mogą wywołać metodę |
| `static` | Wywołujemy ją przez nazwę typu, np. `StockResponse.from(stock)` |
| `StockResponse` | Typ wyniku, który metoda ma zwrócić |
| `from` | Wybrana nazwa metody: „utwórz odpowiedź na podstawie” |
| `(Stock stock)` | Parametr: obiekt typu `Stock`, nazywany wewnątrz metody `stock` |

### Konstruktor rekordu — dlaczego argumenty są w tej kolejności?

Pełna deklaracja rekordu ma składniki w kolejności `id`, `symbol`, `name`, `price`, `currency`. Java udostępnia konstruktor z argumentami w tej samej kolejności. Dlatego w `new StockResponse(...)` najpierw wpisujemy `stock.getId()`, następnie `stock.getSymbol()` itd. Kompilator sprawdzi zgodność typów, ale dwa pola typu `String` można przez pomyłkę zamienić miejscami i nadal uzyskać poprawną kompilację. Znaczenie argumentów musimy więc sprawdzić sami oraz w testach.

**Przykład myślowy:** jeśli `stock.getId()` zwróci `42L`, a `stock.getSymbol()` zwróci `"AAPL"`, nowy rekord odpowiedzi będzie miał `id = 42` i `symbol = AAPL`. To są wartości w obiekcie Javy; JSON powstaje dopiero później.

### Co dzieje się w środku?

`stock.getId()` pobiera ID z przekazanej encji. Pozostałe gettery odczytują symbol, nazwę, cenę i walutę. `new StockResponse(...)` tworzy nowy obiekt odpowiedzi. Argumenty odpowiadają kolejności składników rekordu. `return` oddaje gotowe DTO do miejsca wywołania.

Na przykład, jeśli encja ma ID `42` i symbol `AAPL`, DTO otrzyma te same wartości. Metoda `from` **nie wykonuje HTTP i nie pyta sama o dane w bazie**. Spring zamieni DTO na JSON dopiero w drodze odpowiedzi z kontrolera.

## 6. Encja i repozytorium: co było gotowe wcześniej

### Dlaczego wracamy do części 03?

Wiemy już, jakie dane przychodzą i wychodzą. Zanim napiszemy serwis, przypomnijmy sobie, z czego może skorzystać. Encję `Stock` i repozytorium przygotowaliśmy przy bazie — nie musimy ich tworzyć drugi raz.

### Krótki powrót do encji i repozytorium

Szczegółowe omówienie połączenia, migracji, tabeli, encji i repozytorium znajduje się w punktach **1A–1G**. Tutaj przypominamy je tylko po to, aby połączyć je z kodem serwisu.

### `Stock` to encja

`Stock` jest klasą oznaczoną `@Entity`, z polami odpowiadającymi kolumnom tabeli. `new Stock(...)` tworzy obiekt w pamięci Javy; **samo w sobie nie tworzy wiersza w Oracle**. Dopiero dalsza operacja zapisu za pośrednictwem JPA/repozytorium prowadzi do pracy z bazą.

### `StockRepository` daje operacje

```java
public interface StockRepository extends JpaRepository<Stock, Long> {
    Optional<Stock> findBySymbol(String symbol);
}
```

`interface` opisuje metody, a Spring Data przygotowuje ich implementację. `JpaRepository<Stock, Long>` oznacza: pracujemy z encją `Stock`, której ID ma typ `Long`. Otrzymujemy m.in. `findAll()` i `saveAndFlush(...)`. `findBySymbol` to dodatkowe wyszukiwanie wynikające z nazwy metody i pola encji.

`Optional<Stock>` mówi: wynik może zawierać `Stock` albo być pusty. Nie oznacza jeszcze `404` ani `409`. To serwis i obsługa HTTP decydują, co zrobić w danym przypadku.

**Ważne:** repozytorium nie jest bazą danych, a `@Entity` nie jest połączeniem z bazą. Potrzebne są konfiguracja, sterownik JDBC, działające Oracle i schemat z migracji.

## 7. Błędy: wyjątek, `ApiError` i handler

### Co już mamy, a czego jeszcze brakuje?

Serwis może zgłosić `StockAlreadyExistsException`. Ale klient nie widzi obiektu wyjątku w pamięci Javy — czeka na **odpowiedź HTTP**. Potrzebujemy trzech rzeczy: nazwy problemu w kodzie, opisu danych odpowiedzi i miejsca, które połączy je ze statusem.

### Krok 3 — przygotowujemy komunikację o problemie

**Po poprzednim kroku:** mamy typ odpowiedzi na sukces. Wiemy też, że dodanie symbolu może się nie udać. **Czego potrzebujemy teraz?** Własnego typu opisującego tę sytuację w Javie, formatu danych dla klienta i miejsca, które przetłumaczy wyjątek na HTTP. Przygotujemy trzy niezależne pliki, zanim użyjemy ich w serwisie.

```text
StockAlreadyExistsException → co wydarzyło się w kodzie Java
ApiError                    → jakie dane chcemy przesłać
StockExceptionHandler       → jaki status i jakie body wysłać przez HTTP
```

Przy czytaniu poniższych przykładów ważne jest, że to trzy **różne** klasy, a nie trzy nazwy jednego obiektu.

### 7.1. Własny typ wyjątku

#### 3A. Najpierw plik wyjątku — pełna zawartość

**Gdzie:** `backend/src/main/java/pl/stockpulse/stock/StockAlreadyExistsException.java`. Ten typ będzie potrzebny zarówno serwisowi, jak i handlerowi. Ponieważ to własna klasa Javy, jej publiczna nazwa musi odpowiadać nazwie pliku.

```java
package pl.stockpulse.stock;

public class StockAlreadyExistsException extends RuntimeException {
    public StockAlreadyExistsException() {
        super("Stock with this symbol already exists");
    }
}
```

Teraz zobaczmy jeszcze raz samą definicję, tym razem jako fragment do analizy:

```java
public class StockAlreadyExistsException extends RuntimeException {
    public StockAlreadyExistsException() {
        super("Stock with this symbol already exists");
    }
}
```

`class` definiuje typ, `extends RuntimeException` oznacza, że jest on rodzajem wyjątku Javy. Konstruktor ma nazwę klasy. `super(...)` wywołuje konstruktor klasy nadrzędnej i przekazuje mu komunikat. Serwis może użyć `throw new StockAlreadyExistsException()`.

Wyjątek nie jest jeszcze statusem 409 ani JSON-em. Jest informacją o sytuacji **w programie Java**.

#### Jak dokładnie wykonałoby się `throw`?

Załóżmy, że w serwisie warunek duplikatu dał `true`. Program najpierw wykonuje `new StockAlreadyExistsException()`: tworzy obiekt i wywołuje jego konstruktor. Ten za pomocą `super(...)` przekazuje komunikat do `RuntimeException`. Następnie `throw` zgłasza obiekt; kod znajdujący się **po tym throw w danej ścieżce** nie jest wykonywany. Jeśli błąd dojdzie do Springa podczas obsługi HTTP i pasuje nasz handler, framework może go obsłużyć. Typ wyjątku, nie sama treść jego komunikatu, pomaga znaleźć właściwy handler.

### 7.2. Obiekt danych błędu

#### 3B. Następnie plik z danymi błędu — pełna zawartość

**Gdzie:** `backend/src/main/java/pl/stockpulse/stock/ApiError.java`. Po przygotowaniu wyjątku ustalamy, co chcemy pokazać klientowi. To nie jest sam wyjątek ani numer statusu.

```java
package pl.stockpulse.stock;

public record ApiError(String code, String message) {
}
```

Poniżej powtarzamy samą deklarację rekordu jako fragment do wyjaśnienia:

```java
public record ApiError(String code, String message) {
}
```

`record` opisuje dwie wartości: `code` i `message`. Przykład utworzenia:

```java
new ApiError("SYMBOL_EXISTS", "Stock with this symbol already exists")
```

Pierwszy argument trafia do `code`, drugi do `message`. Po serializacji powstanie np.:

```json
{"code":"SYMBOL_EXISTS","message":"Stock with this symbol already exists"}
```

To jest **body**, czyli treść. `SYMBOL_EXISTS` nie jest statusem HTTP; status 409 ustawimy osobno.

#### Co jest czym w `ApiError`?

Podwójne cudzysłowy oznaczają literały tekstowe Javy. `String` jest typem wartości; `code` i `message` to nazwy składników rekordu, nie słowa kluczowe języka. W `new ApiError("SYMBOL_EXISTS", "Stock with this symbol already exists")` Java umieszcza pierwszy argument w pierwszym składniku, drugi w drugim. Zmiana `message` nie zmienia automatycznie statusu HTTP, bo status wybiera handler przez `ResponseEntity`.

Obiekt DTO żyje po stronie Javy. Przekształcenie go w JSON wykonuje Spring w drodze odpowiedzi; DTO samo niczego nie wysyła przez sieć.

### 7.3. Handler — przełożenie wyjątku na HTTP

#### 3C. Następnie handler — pełny plik

**Gdzie:** `backend/src/main/java/pl/stockpulse/stock/StockExceptionHandler.java`. Ma już do dyspozycji nasz typ wyjątku i DTO błędu, więc może opisać, jak je połączyć z odpowiedzią HTTP.

```java
package pl.stockpulse.stock;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class StockExceptionHandler {

    @ExceptionHandler(StockAlreadyExistsException.class)
    public ResponseEntity<ApiError> handleDuplicate(StockAlreadyExistsException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError("SYMBOL_EXISTS", "Stock with this symbol already exists"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException exception) {
        return ResponseEntity.badRequest()
                .body(new ApiError("INVALID_REQUEST", "Check the request fields"));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadable(HttpMessageNotReadableException exception) {
        return ResponseEntity.badRequest()
                .body(new ApiError("INVALID_JSON", "Request body is missing or malformed"));
    }
}
```

Poniżej wyodrębniamy pierwszą metodę z tego samego pliku. To fragment do czytania, a nie coś, co dopisujemy drugi raz:

```java
@RestControllerAdvice
public class StockExceptionHandler {

    @ExceptionHandler(StockAlreadyExistsException.class)
    public ResponseEntity<ApiError> handleDuplicate(StockAlreadyExistsException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError("SYMBOL_EXISTS", "Stock with this symbol already exists"));
    }
}
```

To fragment z jedną metodą; pełny handler jest na końcu notatki.

1. `@RestControllerAdvice` wskazuje Springowi klasę ze wspólną obsługą błędów REST. Nazwa `StockExceptionHandler` nie ogranicza jej automatycznie tylko do `StockController`.
2. `@ExceptionHandler(StockAlreadyExistsException.class)` wskazuje typ wyjątku, dla którego jest ta metoda. `.class` to informacja o typie, nie tworzenie wyjątku.
3. `ResponseEntity<ApiError>` oznacza odpowiedź HTTP, której body jest typu `ApiError`. `<ApiError>` to parametr typu.
4. Parametr `exception` może otrzymać obiekt wyjątku; w tym przykładzie go nie odczytujemy. Handler zwraca własny stały komunikat.
5. `ResponseEntity.status(HttpStatus.CONFLICT)` ustawia status 409, a `.body(new ApiError(...))` ustawia treść.
6. `return` przekazuje przygotowaną odpowiedź Springowi; Spring wysyła ją klientowi i zamienia `ApiError` na JSON.

#### Jak czytać `ResponseEntity.status(...).body(...)`?

Warto przeczytać łańcuch od lewej do prawej. `ResponseEntity.status(HttpStatus.CONFLICT)` rozpoczyna budowanie odpowiedzi ze statusem 409. Wynik tego kroku pozwala wywołać `.body(...)`, które ustawia treść i kończy przygotowanie `ResponseEntity<ApiError>`. `return` przekazuje gotowy wynik Springowi. Kropka oznacza wywołanie metody na obiekcie zwróconym przez poprzednie wyrażenie; podział na dwie linie to kwestia czytelności.

**Porównanie:** `ApiError("SYMBOL_EXISTS", ...)` mówi, jakie pola ma treść; `HttpStatus.CONFLICT` mówi, jaki jest status. Klient może dostać obie informacje w jednej odpowiedzi, ale nie są one tym samym.

### 7.4. Dlaczego są jeszcze dwa handlery?

`MethodArgumentNotValidException` dotyczy tutaj sytuacji, gdy body zostało odczytane, ale reguły DTO nie przeszły, np. cena jest ujemna. Handler zwraca `400` i `INVALID_REQUEST`.

`HttpMessageNotReadableException` może wystąpić, gdy Spring nie potrafi odczytać wymaganego body, np. JSON jest uszkodzony. Handler zwraca `400` i `INVALID_JSON`.

Nie każdy problem HTTP musi trafić do tych dwóch metod. W obecnym formacie klient nie dostaje dokładnej nazwy błędnego pola. Nie przechwytujemy też każdej awarii bazy jako duplikatu i nie zwracamy haseł w komunikatach.

## 8. `StockService`: skąd bierze repozytorium i jak działa?

### Potrzeba i kolejność

Mamy DTO i możliwość dostępu do bazy, ale potrzebujemy klasy, która **ułoży działania**: odczyt, normalizację, sprawdzenie i zapis. Serwis nie powinien musieć sam decydować o szczegółach HTTP. Dlatego kontroler zleca mu pracę, a serwis korzysta z repozytorium.

### Krok 4 w VS Code — pełny plik serwisu

**Gdzie:** `backend/src/main/java/pl/stockpulse/stock/StockService.java`. Mamy DTO oraz nazwy oczekiwanych błędów. Teraz potrzebujemy kodu, który rozstrzygnie **co zrobić** z żądaniem. Serwis używa istniejącego repozytorium i przygotowanych typów. Najpierw pokażmy całość, a zaraz potem przejdźmy po niej linijka po linijce.

```java
package pl.stockpulse.stock;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class StockService {

    private final StockRepository stockRepository;

    public StockService(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    public List<StockResponse> getAll() {
        return stockRepository.findAll().stream()
                .map(StockResponse::from)
                .toList();
    }

    public StockResponse create(StockCreateRequest request) {
        String symbol = request.symbol().toUpperCase(Locale.ROOT);
        String currency = request.currency().toUpperCase(Locale.ROOT);
        String name = request.name().strip();

        if (stockRepository.findBySymbol(symbol).isPresent()) {
            throw new StockAlreadyExistsException();
        }

        Stock stock = new Stock(symbol, name, request.price(), currency);
        try {
            return StockResponse.from(stockRepository.saveAndFlush(stock));
        } catch (DataIntegrityViolationException exception) {
            if (isSymbolUniqueViolation(exception)) {
                throw new StockAlreadyExistsException();
            }
            throw exception;
        }
    }

    private boolean isSymbolUniqueViolation(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sqlException
                    && sqlException.getErrorCode() == 1
                    && sqlException.getMessage() != null
                    && sqlException.getMessage().toUpperCase(Locale.ROOT).contains("UK_STOCKS_SYMBOL")) {
                return true;
            }
        }
        return false;
    }
}
```

### Najpierw czytamy importy pełnego serwisu

`package pl.stockpulse.stock` oznacza, gdzie leży klasa. `import` pozwala używać krótszej nazwy typu, ale nie tworzy obiektu i nie wysyła zapytania. `List` opisuje listę odpowiedzi, `Locale` potrzebujemy do ujednolicenia wielkości liter, a `SQLException` i `DataIntegrityViolationException` wykorzystamy przy rozpoznawaniu wybranego błędu zapisu. `Service` jest adnotacją Springa. Typy z tego samego pakietu, np. `StockRepository`, w tym pliku nie wymagają osobnego importu.

### 8.1. `@Service` — skąd Spring wie o klasie?

```java
@Service
public class StockService {
    // pola i metody
}
```

`@Service` oznacza komponent serwisowy. Spring może go wykryć w skanowanym pakiecie, utworzyć jego obiekt i zarządzać nim jako **beanem**. Bean to obiekt zarządzany przez Springa. Adnotacja nie pisze nam metod ani nie sprawia, że każdy obiekt utworzony przez `new` staje się beanem.

### 8.2. Pole — czego serwis potrzebuje?

```java
private final StockRepository stockRepository;
```

Rozbijmy to:

| Fragment | Znaczenie |
|---|---|
| `private` | Pole nie jest bezpośrednio dostępne z dowolnej innej klasy |
| `final` | Po przypisaniu pole nie może wskazywać innej referencji |
| `StockRepository` | Typ pola — jaki współpracownik jest potrzebny |
| `stockRepository` | Nazwa pola, której będziemy używać w serwisie |

To zdanie można przeczytać: „Obiekt `StockService` przechowuje referencję do repozytorium akcji”. `final` nie zamraża bazy i nie zabrania wywoływać metod repozytorium. Zapobiega ponownemu przypisaniu tego pola.

### 8.3. Konstruktor — jak obiekt otrzymuje współpracownika?

```java
public StockService(StockRepository stockRepository) {
    this.stockRepository = stockRepository;
}
```

**Czym jest konstruktor?** To specjalny element klasy używany przy tworzeniu obiektu. Ma nazwę klasy i nie ma typu zwracanego. Nie jest zwykłą metodą zwracającą `void`.

Prosty przykład w zwykłej Javie:

```java
class Car {
    private final String brand;

    public Car(String brand) {
        this.brand = brand;
    }
}

Car car = new Car("Volvo");
```

Ostatnia linia to przykład użycia **w innej metodzie lub klasie**, nie część definicji `Car`. Przy `new Car("Volvo")` przekazujemy tekst do konstruktora. Parametr `brand` otrzymuje wartość `"Volvo"`, a przypisanie zapisuje ją w polu obiektu.

W `StockService` zamiast tekstu przekazujemy współpracownika typu `StockRepository`.

### 8.4. Co oznacza `this.stockRepository = stockRepository`?

Po lewej stronie `this.stockRepository` to pole **bieżącego obiektu**. Po prawej `stockRepository` to parametr przyjęty przez konstruktor. Nazwy są takie same, ale odnoszą się do dwóch różnych miejsc. `this` pozwala wyraźnie wskazać pole.

```text
parametr konstruktora → przypisanie → pole obiektu serwisu
```

### 8.5. Kto wywołuje konstruktor w aplikacji?

W naszym przypadku robi to Spring podczas przygotowywania komponentów:

1. Spring Data udostępnia implementację `StockRepository` jako bean.
2. Spring wykrywa `StockService` oznaczony `@Service`.
3. Widzi konstruktor wymagający `StockRepository`.
4. Przekazuje pasujące repozytorium podczas tworzenia serwisu.
5. Później kontroler może otrzymać serwis w podobny sposób.

To **dependency injection** — wstrzykiwanie zależności. „Zależność” to tu po prostu coś, czego serwis potrzebuje do pracy. W teście możemy utworzyć serwis samodzielnie i przekazać atrapę repozytorium. Nie piszemy `new StockRepository()`, bo w naszym projekcie jest ono interfejsem.

### 8.5a. Czy to samo dzieje się przy każdym żądaniu?

Nie. **Podczas startu aplikacji** Spring przygotowuje serwis i przekazuje mu repozytorium. **Podczas żądania** kontroler wywołuje jedną z metod na istniejącym bean‑serwisie. Konstruktor nie musi być wywoływany od nowa dla każdego `GET` czy `POST`. Dzięki temu oddzielamy tworzenie współpracujących obiektów od wykonywania konkretnego zadania.

### 8.6. `getAll()` — najpierw po polsku

Zadanie: „Pobierz akcje, zamień każdą encję na odpowiedź dla klienta i zwróć listę”.

```java
public List<StockResponse> getAll() {
    return stockRepository.findAll().stream()
            .map(StockResponse::from)
            .toList();
}
```

`public` — metodę mogą wywołać inne klasy. `List<StockResponse>` — wynik jest listą DTO. `getAll` — nazwa. `()` — brak parametrów. `return` — zwrócenie wyniku.

**Działanie krok po kroku:**

1. `stockRepository.findAll()` prosi o wszystkie encje. Bez jawnego sortowania nie gwarantujemy kolejności.
2. `.stream()` pozwala opisać przetwarzanie elementów listy.
3. `.map(StockResponse::from)` oznacza: dla każdego `Stock` wywołaj `StockResponse.from`.
4. `.toList()` zbiera wyniki do listy DTO. Dla pustego wejścia wynikiem jest pusta lista.

`StockResponse::from` to referencja do metody. W tym kontekście odpowiada zapisowi `stock -> StockResponse.from(stock)`. Strumień przetwarza elementy przy operacji końcowej `toList()`; nie jest nową bazą ani tabelą. Lista zwrócona przez `Stream.toList()` jest niemodyfikowalna.

Dla zobrazowania, można podobny wynik uzyskać pętlą:

```java
List<StockResponse> responses = new ArrayList<>();
for (Stock stock : stockRepository.findAll()) {
    responses.add(StockResponse.from(stock));
}
return responses;
```

To fragment wewnątrz metody, wymaga importu `ArrayList`. Ta konkretna lista `ArrayList` jest modyfikowalna; przy samym zwracaniu danych idea mapowania jest taka sama, ale właściwości list różnią się.

### 8.6a. Dlaczego tu jest `return`, a nie `System.out.println`?

`System.out.println(...)` pokazałby tekst w konsoli programu, ale sam nie przekazałby listy kontrolerowi. `return` kończy metodę i przekazuje jej wynik do miejsca wywołania. Kontroler może następnie zwrócić listę Springowi jako odpowiedź. Jeśli lista jest pusta, serwis nadal zwraca listę — jej rozmiar wynosi zero.

### 8.7. `create()` — wejście i normalizacja

```java
public StockResponse create(StockCreateRequest request) {
    String symbol = request.symbol().toUpperCase(Locale.ROOT);
    String currency = request.currency().toUpperCase(Locale.ROOT);
    String name = request.name().strip();
    // dalsza część
}
```

`StockResponse` przed nazwą to typ wyniku. `StockCreateRequest request` to parametr: metoda otrzymuje obiekt DTO. `request.symbol()` jest metodą dostępu rekordu, a nie odczytem JSON-a w tej linijce — JSON odczytano wcześniej na granicy HTTP.

`String symbol = ...` deklaruje zmienną o typie tekstowym. `toUpperCase(Locale.ROOT)` zwraca wersję wielkimi literami niezależnie od domyślnego języka systemu. `strip()` usuwa białe znaki z początku i końca nazwy. Dla `aapl`, `usd`, `  Apple Inc.  ` otrzymujemy `AAPL`, `USD`, `Apple Inc.`.

Walidacja HTTP odbywa się wcześniej: `" aapl "` nie przejdzie wzorca symbolu. Normalizacja nie poprawia starych wierszy w bazie i nie jest pełną walidacją innych sposobów wywołania serwisu.

### 8.7a. Rozpiszmy jedną instrukcję znak po znaku

```java
String symbol = request.symbol().toUpperCase(Locale.ROOT);
```

- `String` — typ nowej zmiennej: tekst.
- `symbol` — jej nazwa; możemy się do niej odwołać w następnych liniach tej metody.
- `=` — przypisz wynik wyrażenia z prawej do zmiennej z lewej.
- `request.symbol()` — wywołaj metodę dostępu wygenerowaną dla rekordu `StockCreateRequest` i odczytaj przesłany symbol.
- `.toUpperCase(Locale.ROOT)` — na otrzymanym tekście wywołaj metodę zwracającą zapis wielkimi literami według neutralnego locale.
- `;` — koniec instrukcji.

Dla wejścia `"aapl"` w lokalnej zmiennej `symbol` znajdzie się `"AAPL"`. Nie jest to jeszcze zapis w tabeli. `String` jest niemutowalny; powstaje wynik operacji, a nie zmienia się składnik rekordu wejściowego.

### 8.8. Sprawdzenie symbolu: `Optional`, `if`, `throw`

```java
if (stockRepository.findBySymbol(symbol).isPresent()) {
    throw new StockAlreadyExistsException();
}
```

1. `findBySymbol(symbol)` zwraca `Optional<Stock>`.
2. `.isPresent()` daje `true`, jeśli zawiera znalezioną encję, lub `false`, jeśli jest pusty.
3. `if` wykonuje zawartość klamer dla `true`.
4. `new StockAlreadyExistsException()` tworzy obiekt wyjątku; `throw` go zgłasza i przerywa normalne wykonanie metody.

Jeśli symbol istnieje, nie przechodzimy do nowego zapisu. Handler opisany dalej może przełożyć wyjątek na 409. Samo wstępne sprawdzenie nie gwarantuje unikalności przy równoczesnych żądaniach — to rola ograniczenia `UNIQUE` w bazie.

### 8.8a. Co byłoby przy `false`?

Jeśli `findBySymbol(symbol)` zwróci puste `Optional`, `isPresent()` da `false`. Kod w klamrach `if` zostanie pominięty i program przejdzie do następnej instrukcji — tworzenia `Stock`. Jeśli wynik wynosi `true`, program wejdzie do klamer i `throw` przerwie zwykły przepływ. Obie drogi zależą od wyniku **tej konkretnej operacji**; wynik `false` nie rezerwuje symbolu na czas następnych operacji.

### 8.9. Obiekt, zapis i wynik

```java
Stock stock = new Stock(symbol, name, request.price(), currency);
return StockResponse.from(stockRepository.saveAndFlush(stock));
```

To uproszczony fragment: w pełnym pliku druga linia znajduje się wewnątrz `try`. Pierwsza tworzy encję w pamięci. W drugiej czytamy od środka: `saveAndFlush(stock)` prosi repozytorium o zapis i synchronizację, `StockResponse.from(...)` mapuje wynik, a `return` zwraca DTO.

`flush` to nie `commit`. W aktualnym przykładzie metoda repozytorium bez zewnętrznej transakcji zarządza własną transakcją. Jeśli później dodamy transakcję obejmującą cały serwis, ponownie przeanalizujemy moment zatwierdzenia i obsługi błędów.

### 8.9a. Czytajmy zagnieżdżone wywołanie od środka

```java
return StockResponse.from(stockRepository.saveAndFlush(stock));
```

Najpierw `stockRepository.saveAndFlush(stock)` wykonuje swoją pracę i daje wynik. Wynik ten staje się argumentem dla `StockResponse.from(...)`, która tworzy DTO. Dopiero na końcu `return` zwraca DTO. Gdy `saveAndFlush` zgłosi wyjątek, nie powstaje normalny wynik do mapowania i `return` nie zostaje wykonany.

Równoważna idea w trzech liniach — **fragment poglądowy**, nie dodatkowy kod:

```java
Stock saved = stockRepository.saveAndFlush(stock);
StockResponse response = StockResponse.from(saved);
return response;
```

Takie rozpisanie jest dobrą metodą nauki: można zobaczyć typ i sens każdego pośredniego wyniku.

### 8.10. Dlaczego jest `try/catch`?

Dwa żądania mogą jednocześnie zobaczyć, że symbol jeszcze nie istnieje. Jedno zapisze rekord, a drugie może dostać błąd ograniczenia `UNIQUE`. Chcemy rozpoznać **konkretny** konflikt, ale nie chcemy nazwać każdej awarii bazy duplikatem.

```java
try {
    return StockResponse.from(stockRepository.saveAndFlush(stock));
} catch (DataIntegrityViolationException exception) {
    if (isSymbolUniqueViolation(exception)) {
        throw new StockAlreadyExistsException();
    }
    throw exception;
}
```

`try` obejmuje fragment zapisu i mapowania. `catch` przechwytuje wybrany rodzaj wyjątku Springa. Metoda pomocnicza sprawdza kod Oracle i nazwę ograniczenia w łańcuchu przyczyn. Jeśli je rozpozna, zgłaszamy nasz wyjątek. W przeciwnym razie `throw exception` przekazuje oryginalny problem dalej.

Ten fragment jest trudniejszy i zależy od rzeczywistego komunikatu Oracle. Nie obejmuje każdego możliwego wyjątku ani osobnego łańcucha `SQLException.getNextException()`. Dokładna analiza `for`, `instanceof` i `&&` znajduje się w [notatce 04b](04b-stock-service-spokojnie-krok-po-kroku.md), punkt 10. Najpierw wystarczy rozumieć **po co** to sprawdzenie istnieje.

### 8.11. Co robi metoda pomocnicza od początku do końca?

W pełnym pliku widzimy `private boolean isSymbolUniqueViolation(Throwable error)`. `private` ogranicza dostęp do klasy, `boolean` oznacza wynik `true` albo `false`, a parametr `error` przechowuje przekazany obiekt błędu.

Pętla ma postać `for (początek; warunek; następny krok)`. Tutaj:

```java
for (Throwable cause = error; cause != null; cause = cause.getCause()) {
    // sprawdzenie aktualnej przyczyny
}
```

Zaczynamy od wyjątku otrzymanego przez metodę. Dopóki `cause` nie jest `null`, oglądamy go i przechodzimy przez `getCause()` do kolejnej przyczyny. Warunek `instanceof SQLException sqlException` sprawdza typ i, gdy pasuje, pozwala używać zmiennej `sqlException`. Następne warunki połączone `&&` wymagają kodu `1`, niepustego komunikatu oraz nazwy `UK_STOCKS_SYMBOL` w komunikacie. Jeśli wszystkie są prawdziwe, `return true` kończy metodę. Po przejrzeniu łańcucha `return false` oznacza tylko, że **ten algorytm nie znalazł dopasowania**.

`&&` przestaje sprawdzać dalsze warunki po pierwszym `false`; dzięki temu kod nie próbuje wywołać `toUpperCase` na komunikacie `null`. Ta metoda nie przegląda `SQLException.getNextException()` i może nie rozpoznać rzeczywistego błędu, gdy sterownik podaje inne dane. Nie jest więc ogólnym parserem wszystkich błędów Oracle. Więcej przykładów jest w 04b, ale ta informacja wystarcza do przeczytania przepływu w tym podręczniku.

## 9. `StockController`: składamy drogę HTTP

### Co mamy przed tym krokiem?

Mamy DTO wejściowe i odpowiedzi, serwis oraz obsługę wybranych błędów. Nadal potrzebujemy elementu, który połączy **adres i metodę HTTP** z wywołaniem serwisu. Tę rolę ma kontroler.

### Krok 5 w VS Code — pełny plik kontrolera

**Gdzie:** `backend/src/main/java/pl/stockpulse/stock/StockController.java`. Serwis potrafi już przyjąć DTO i przygotować wynik, ale nadal nie mamy połączenia z HTTP. Kontroler jest ostatnim elementem drogi od klienta do gotowej logiki. Oto całość; następnie czytamy ją kawałek po kawałku.

```java
package pl.stockpulse.stock;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/stocks")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping
    public List<StockResponse> getAll() {
        return stockService.getAll();
    }

    @PostMapping
    public ResponseEntity<StockResponse> create(@Valid @RequestBody StockCreateRequest request) {
        StockResponse response = stockService.create(request);
        URI location = URI.create("/api/v1/stocks/" + response.id());
        return ResponseEntity.created(location).body(response);
    }
}
```

### 9.1. Adnotacje i wspólny adres

```java
@RestController
@RequestMapping("/api/v1/stocks")
public class StockController {
    // pole, konstruktor i metody
}
```

`@RestController` oznacza klasę obsługującą żądania REST i zwracającą dane w odpowiedzi. `@RequestMapping` ustala wspólny fragment ścieżki. To Spring podczas startu odnajduje mapowania; sama nazwa pliku nie tworzy adresu.

### 9.2. Skąd kontroler ma serwis?

```java
private final StockService stockService;

public StockController(StockService stockService) {
    this.stockService = stockService;
}
```

To ten sam wzorzec, co w serwisie z repozytorium. Pole przechowuje zależność, a konstruktor ją otrzymuje. `this.stockService` oznacza pole, `stockService` po prawej — parametr. Spring przekazuje bean serwisu podczas tworzenia kontrolera. Kontroler nie musi robić `new StockService(...)`.

### 9.2a. Dlaczego konstruktor przyjmuje typ, a nie gotową nazwę zmiennej z innej klasy?

`StockService` w parametrze to **typ** zależności. `stockService` to nazwa lokalnego parametru konstruktora. Spring szuka odpowiedniego obiektu według konfiguracji i typu, a następnie go przekazuje. Nazwa parametru pomaga czytelnikowi, ale nie sprawia, że klasa sama utworzy serwis. Tak samo jak `Car(String brand)` nie produkuje napisu `Volvo` — ktoś musi go przekazać podczas tworzenia obiektu.

### 9.3. Lista: `@GetMapping`

```java
@GetMapping
public List<StockResponse> getAll() {
    return stockService.getAll();
}
```

`@GetMapping` mapuje metodę HTTP `GET`. Ponieważ nie ma tu dodatkowej ścieżki, używana jest ścieżka z klasy: `/api/v1/stocks`. Metoda wywołuje serwis i zwraca jego listę. Spring zamieni listę DTO na JSON i przy normalnym sukcesie odpowie 200. Pusta lista staje się `[]`.

### 9.4. Tworzenie: `@PostMapping`

```java
@PostMapping
public ResponseEntity<StockResponse> create(@Valid @RequestBody StockCreateRequest request) {
    StockResponse response = stockService.create(request);
    URI location = URI.create("/api/v1/stocks/" + response.id());
    return ResponseEntity.created(location).body(response);
}
```

Rozbijmy to:

1. `@PostMapping` wybiera `POST` pod wspólnym adresem klasy.
2. `@RequestBody StockCreateRequest request` prosi o odczyt JSON-a do obiektu `request`.
3. `@Valid` zleca sprawdzenie reguł. Przy błędzie metoda nie zostanie wywołana przez ten przepływ HTTP.
4. `stockService.create(request)` przekazuje poprawne wejście do serwisu i otrzymuje `StockResponse`.
5. `response.id()` odczytuje ID z rekordu odpowiedzi. `URI.create(...)` tworzy względny adres, np. `/api/v1/stocks/42`.
6. `ResponseEntity.created(location)` przygotowuje status 201 i nagłówek `Location`; `.body(response)` ustawia DTO jako treść odpowiedzi.

Przypomnienie: `Location` opisuje planowany adres zasobu, ale `GET /{id}` dopiero napiszemy. W tej części wejście pod ten adres może dać 404.

## 10. Dwa żądania od początku do końca

### 10.1. Poprawne dodanie

**Wejście:** `symbol = aapl`, `name = "  Apple Inc.  "`, cena `180.25`, waluta `usd`.

1. Spring odczytuje JSON do `StockCreateRequest`.
2. Walidacja sprawdza wymagane pola i ich format.
3. Kontroler przekazuje DTO do serwisu.
4. Serwis tworzy wartości `AAPL`, `Apple Inc.`, `USD`.
5. Repozytorium nie znajduje `AAPL`.
6. Serwis tworzy encję i prosi repozytorium o zapis.
7. JPA korzysta z sekwencji i bazy; wynik jest mapowany na `StockResponse`.
8. Kontroler oddaje 201, `Location` i DTO; Spring tworzy JSON.

### 10.2. Cena jest ujemna

1. Spring odczytuje poprawny składniowo JSON do DTO.
2. `@Valid` wykrywa, że cena nie spełnia `@DecimalMin`.
3. Przepływ nie wchodzi do metody kontrolera wywołującej serwis.
4. Handler walidacji przygotowuje `400` i `ApiError` z kodem `INVALID_REQUEST`.
5. Rekord nie został zapisany przez tę drogę żądania.

### 10.3. Symbol już istnieje

1. Walidacja wejścia przechodzi.
2. Serwis normalizuje symbol i znajduje go przez repozytorium.
3. Serwis zgłasza `StockAlreadyExistsException`.
4. Handler przygotowuje `409` z kodem `SYMBOL_EXISTS`.

Przy wyścigu dwóch zapisów ograniczenie bazy może odrzucić drugi zapis. Serwis próbuje rozpoznać tylko określony błąd Oracle; jeśli nie może, nie obiecuje odpowiedzi 409. To ważna granica implementacji.

## 11. Testy: co sprawdzają i czego nie sprawdzają

### Po co test, skoro można wysłać żądanie ręcznie?

Ręczne sprawdzenie pokazuje, co dzieje się w działającej aplikacji. Test automatyczny można uruchomić ponownie po zmianie kodu i szybciej zauważyć regresję. Różne testy odpowiadają na różne pytania.

### Krok 6 w VS Code — pełny plik testu serwisu

**Gdzie:** `backend/src/test/java/pl/stockpulse/stock/StockServiceTest.java`. Po napisaniu serwisu sprawdzamy jego decyzje automatycznie. To katalog `src/test`, nie `src/main`: biblioteki testowe nie są kodem produkcyjnym. Poniższy plik jest punktem odniesienia z etapu 04; nie dopisuj go ponownie, jeśli już go masz.

```java
package pl.stockpulse.stock;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StockServiceTest {

    private final StockRepository repository = mock(StockRepository.class);
    private final StockService service = new StockService(repository);

    @Test
    void normalizesAndReturnsSavedStock() {
        Stock saved = mock(Stock.class);
        when(repository.findBySymbol("AAPL")).thenReturn(Optional.empty());
        when(repository.saveAndFlush(any(Stock.class))).thenReturn(saved);
        when(saved.getId()).thenReturn(42L);
        when(saved.getSymbol()).thenReturn("AAPL");
        when(saved.getName()).thenReturn("Apple Inc.");
        when(saved.getPrice()).thenReturn(new BigDecimal("180.2500"));
        when(saved.getCurrency()).thenReturn("USD");

        StockResponse response = service.create(new StockCreateRequest(
                "aapl", "  Apple Inc.  ", new BigDecimal("180.2500"), "usd"));

        assertEquals(42L, response.id());
        assertEquals("AAPL", response.symbol());
        verify(repository).saveAndFlush(org.mockito.ArgumentMatchers.argThat(stock ->
                stock.getSymbol().equals("AAPL")
                        && stock.getName().equals("Apple Inc.")
                        && stock.getCurrency().equals("USD")));
    }

    @Test
    void rejectsExistingSymbolBeforeSaving() {
        when(repository.findBySymbol("AAPL")).thenReturn(Optional.of(mock(Stock.class)));

        assertThrows(StockAlreadyExistsException.class, () -> service.create(
                new StockCreateRequest("aapl", "Apple Inc.", new BigDecimal("1.00"), "USD")));
        verify(repository, never()).saveAndFlush(any(Stock.class));
    }

    @Test
    void translatesNamedOracleUniqueViolation() {
        when(repository.findBySymbol("AAPL")).thenReturn(Optional.empty());
        SQLException oracleError = new SQLException("constraint UK_STOCKS_SYMBOL violated", "23000", 1);
        when(repository.saveAndFlush(any(Stock.class)))
                .thenThrow(new DataIntegrityViolationException("database error", oracleError));

        assertThrows(StockAlreadyExistsException.class, () -> service.create(
                new StockCreateRequest("AAPL", "Apple Inc.", new BigDecimal("1.00"), "USD")));
    }

    @Test
    void doesNotMislabelOtherIntegrityProblemsAsDuplicate() {
        when(repository.findBySymbol("AAPL")).thenReturn(Optional.empty());
        DataIntegrityViolationException error = new DataIntegrityViolationException("other constraint");
        when(repository.saveAndFlush(any(Stock.class))).thenThrow(error);

        assertThrows(DataIntegrityViolationException.class, () -> service.create(
                new StockCreateRequest("AAPL", "Apple Inc.", new BigDecimal("1.00"), "USD")));
    }
}
```

### Test jednostkowy serwisu z atrapą

W etapie 04 używamy Mockito do utworzenia atrapy repozytorium:

```java
StockRepository repository = mock(StockRepository.class);
StockService service = new StockService(repository);
```

W teście **to my** przekazujemy współpracownika do konstruktora, nie kontener Springa. Atrapa nie jest prawdziwym Oracle. Możemy ustalić, co zwróci `findBySymbol`, i sprawdzić, czy serwis zachował się zgodnie z oczekiwaniem.

- `when(...).thenReturn(...)` — dla wybranego wywołania ustawiamy wynik atrapy.
- `assertEquals(...)` — porównujemy wynik z oczekiwaniem.
- `assertThrows(...)` — sprawdzamy, czy pojawi się oczekiwany typ wyjątku.
- `verify(...)` — sprawdzamy, czy atrapa otrzymała określone wywołanie.
- `never()` — sprawdzamy, że np. zapis nie został wywołany, gdy znaleziono duplikat.

Taki test nie uruchamia automatycznie walidacji `@Valid`, bo wywołuje serwis bezpośrednio. Sztuczny `SQLException` nie potwierdza też, jak wygląda rzeczywisty błąd Oracle.

### Czytamy cztery testy po kolei

**Test 1 — `normalizesAndReturnsSavedStock`:** przygotowujemy atrapę repozytorium i atrapę zapisanej encji. `when(repository.findBySymbol("AAPL")).thenReturn(Optional.empty())` mówi: gdy serwis zapyta o znormalizowany symbol, udawaj brak rekordu. `when(...saveAndFlush...).thenReturn(saved)` ustawia wynik zapisu. `service.create(...)` wykonuje badaną metodę. Asercje sprawdzają DTO; `verify(...argThat(...))` sprawdza również pola **argumentu przekazanego do zapisu**, więc nie opieramy sprawdzenia normalizacji wyłącznie na sztucznie ustawionych getterach wyniku.

**Test 2 — `rejectsExistingSymbolBeforeSaving`:** `Optional.of(...)` oznacza znaleziony obiekt. `assertThrows` sprawdza rodzaj zgłoszonego wyjątku; `verify(repository, never())` sprawdza, że serwis nie wywołał zapisu.

**Test 3 — `translatesNamedOracleUniqueViolation`:** sztucznie tworzymy `SQLException` o kodzie 1 i treści zawierającej nazwę ograniczenia. Atrapa zgłasza go opakowanego w `DataIntegrityViolationException`. Test sprawdza, jak serwis reaguje na **taki przygotowany przypadek**. Nie uruchamia Oracle i nie dowodzi rzeczywistej treści komunikatu sterownika.

**Test 4 — `doesNotMislabelOtherIntegrityProblemsAsDuplicate`:** atrapa zgłasza inny błąd integralności. Sprawdzamy, że nie zostaje on przełożony na `StockAlreadyExistsException`. Dzięki temu nie nazywamy każdego problemu bazy duplikatem.

Wszystkie te testy bezpośrednio wywołują serwis, więc **nie** uruchamiają HTTP ani automatycznej walidacji kontrolera. To nie wada testu, tylko jego zakres.

### Test bazy i test HTTP

Test repozytorium z części 03 korzysta z prawdziwego lokalnego Oracle i transakcji testowej. `rollback` wycofuje zmiany testowej transakcji, ale nie cofa migracji Flyway ani pobranych wartości sekwencji. Ręczny `POST` z części 04 zapisuje natomiast trwały rekord.

Przed testami modyfikującymi dane upewniamy się, że wskazują **lokalną lub osobną bazę testową**, nigdy produkcję. Automatyczne testy HTTP i rzeczywistego wyścigu na odizolowanym Oracle są dalszą pracą, nie czymś, co sam test z atrapą już udowodnił.

## 12. Samodzielne myślenie, ćwiczenia i odpowiedzi

### Jak podejść do podobnego zadania w przyszłości?

Nie musisz od razu pisać całej klasy. Najpierw odpowiedz na pytania:

1. **Co klient chce zrobić?** Odczytać listę czy coś utworzyć?
2. **Co otrzymuję?** Jakie pola i typy ma żądanie?
3. **Jakie reguły są potrzebne?** Kto je sprawdza i co dzieje się przy odmowie?
4. **Czego potrzebuje logika?** Np. repozytorium do odczytu i zapisu.
5. **Co przechowuję?** Encję i kolumny przygotowane wcześniej w bazie.
6. **Co zwracam?** DTO, status i ewentualne nagłówki.
7. **Jak rozpoznam błędy?** Osobno znany konflikt i niespodziewana awaria.
8. **Jak sprawdzę, że to działa?** Testy różnych warstw, świadome ich granic.

### Pytania z krótkimi odpowiedziami

**1. Czy `@Service` samo tworzy endpoint?** Nie. Oznacza komponent serwisowy; mapowanie HTTP zapewnia kontroler.

**2. Co oznacza `this.stockRepository = stockRepository`?** Przypisuje parametr konstruktora do pola bieżącego obiektu serwisu.

**3. Dlaczego `StockCreateRequest` nie ma ID, a `StockResponse` ma?** Klient przy tworzeniu nie nadaje ID; po zapisie chcemy mu powiedzieć, jaki identyfikator otrzymał rekord.

**4. Czy `new Stock(...)` zapisuje w bazie?** Nie. Tworzy obiekt Javy; zapis wykonuje dalsza operacja repozytorium/JPA.

**5. Dlaczego sprawdzenie duplikatu w serwisie nie wystarczy?** Dwa równoczesne żądania mogą oba zobaczyć brak symbolu; baza potrzebuje własnego ograniczenia `UNIQUE`.

**6. Czy wyjątek `StockAlreadyExistsException` to odpowiedź HTTP?** Nie. To obiekt wyjątku. Handler tłumaczy go na 409 i body.

**7. Czy `saveAndFlush` zawsze oznacza commit?** Nie. Flush i commit są różne; moment zatwierdzenia zależy od granicy transakcji.

**8. Czy zielony test z Mockito dowodzi, że Oracle działa?** Nie. Atrapa pozwala sprawdzić logikę serwisu, ale nie jest prawdziwą bazą.

### Najkrótszy schemat do powtarzania

```text
Request DTO → dane wejściowe i reguły
Controller  → HTTP i przekazanie pracy dalej
Service     → kolejność działań i reguły aplikacji
Repository  → operacje na danych
Stock       → encja mapowana na tabelę
Response DTO→ pola wybrane do odpowiedzi
Advice      → wybrane wyjątki na status i body
```

## 13. Pełne pliki etapu 04 do porównania

Poniższe pliki są **wersją odniesienia z notatki 04**, nie automatycznie sprawdzonym zrzutem Twojego lokalnego katalogu. Mogą wymagać istniejących typów i zależności z części 03. Służą do porównania po przeczytaniu powyższych wyjaśnień. Nie wpisuj ich ponownie tylko dlatego, że są zebrane w jednym miejscu.

### `backend/src/main/java/pl/stockpulse/stock/StockCreateRequest.java`

```java
package pl.stockpulse.stock;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record StockCreateRequest(
        @NotBlank
        @Pattern(regexp = "[A-Za-z0-9][A-Za-z0-9.\\-]{0,19}")
        String symbol,

        @NotBlank
        @Size(max = 255)
        String name,

        @NotNull
        @DecimalMin("0.0")
        @Digits(integer = 15, fraction = 4)
        BigDecimal price,

        @NotBlank
        @Pattern(regexp = "[A-Za-z]{3}")
        String currency
) {
}
```

### `backend/src/main/java/pl/stockpulse/stock/StockResponse.java`

```java
package pl.stockpulse.stock;

import java.math.BigDecimal;

public record StockResponse(
        Long id,
        String symbol,
        String name,
        BigDecimal price,
        String currency
) {
    public static StockResponse from(Stock stock) {
        return new StockResponse(
                stock.getId(),
                stock.getSymbol(),
                stock.getName(),
                stock.getPrice(),
                stock.getCurrency()
        );
    }
}
```

### `backend/src/main/java/pl/stockpulse/stock/StockAlreadyExistsException.java`

```java
package pl.stockpulse.stock;

public class StockAlreadyExistsException extends RuntimeException {
    public StockAlreadyExistsException() {
        super("Stock with this symbol already exists");
    }
}
```

### `backend/src/main/java/pl/stockpulse/stock/ApiError.java`

```java
package pl.stockpulse.stock;

public record ApiError(String code, String message) {
}
```

### `backend/src/main/java/pl/stockpulse/stock/StockExceptionHandler.java`

```java
package pl.stockpulse.stock;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class StockExceptionHandler {

    @ExceptionHandler(StockAlreadyExistsException.class)
    public ResponseEntity<ApiError> handleDuplicate(StockAlreadyExistsException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError("SYMBOL_EXISTS", "Stock with this symbol already exists"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException exception) {
        return ResponseEntity.badRequest()
                .body(new ApiError("INVALID_REQUEST", "Check the request fields"));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadable(HttpMessageNotReadableException exception) {
        return ResponseEntity.badRequest()
                .body(new ApiError("INVALID_JSON", "Request body is missing or malformed"));
    }
}
```

### `backend/src/main/java/pl/stockpulse/stock/StockService.java`

```java
package pl.stockpulse.stock;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class StockService {

    private final StockRepository stockRepository;

    public StockService(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    public List<StockResponse> getAll() {
        return stockRepository.findAll().stream()
                .map(StockResponse::from)
                .toList();
    }

    public StockResponse create(StockCreateRequest request) {
        String symbol = request.symbol().toUpperCase(Locale.ROOT);
        String currency = request.currency().toUpperCase(Locale.ROOT);
        String name = request.name().strip();

        if (stockRepository.findBySymbol(symbol).isPresent()) {
            throw new StockAlreadyExistsException();
        }

        Stock stock = new Stock(symbol, name, request.price(), currency);
        try {
            return StockResponse.from(stockRepository.saveAndFlush(stock));
        } catch (DataIntegrityViolationException exception) {
            if (isSymbolUniqueViolation(exception)) {
                throw new StockAlreadyExistsException();
            }
            throw exception;
        }
    }

    private boolean isSymbolUniqueViolation(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sqlException
                    && sqlException.getErrorCode() == 1
                    && sqlException.getMessage() != null
                    && sqlException.getMessage().toUpperCase(Locale.ROOT).contains("UK_STOCKS_SYMBOL")) {
                return true;
            }
        }
        return false;
    }
}
```

### `backend/src/main/java/pl/stockpulse/stock/StockController.java`

```java
package pl.stockpulse.stock;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/stocks")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping
    public List<StockResponse> getAll() {
        return stockService.getAll();
    }

    @PostMapping
    public ResponseEntity<StockResponse> create(@Valid @RequestBody StockCreateRequest request) {
        StockResponse response = stockService.create(request);
        URI location = URI.create("/api/v1/stocks/" + response.id());
        return ResponseEntity.created(location).body(response);
    }
}
```

### `backend/src/test/java/pl/stockpulse/stock/StockServiceTest.java`

```java
package pl.stockpulse.stock;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StockServiceTest {

    private final StockRepository repository = mock(StockRepository.class);
    private final StockService service = new StockService(repository);

    @Test
    void normalizesAndReturnsSavedStock() {
        Stock saved = mock(Stock.class);
        when(repository.findBySymbol("AAPL")).thenReturn(Optional.empty());
        when(repository.saveAndFlush(any(Stock.class))).thenReturn(saved);
        when(saved.getId()).thenReturn(42L);
        when(saved.getSymbol()).thenReturn("AAPL");
        when(saved.getName()).thenReturn("Apple Inc.");
        when(saved.getPrice()).thenReturn(new BigDecimal("180.2500"));
        when(saved.getCurrency()).thenReturn("USD");

        StockResponse response = service.create(new StockCreateRequest(
                "aapl", "  Apple Inc.  ", new BigDecimal("180.2500"), "usd"));

        assertEquals(42L, response.id());
        assertEquals("AAPL", response.symbol());
        verify(repository).saveAndFlush(org.mockito.ArgumentMatchers.argThat(stock ->
                stock.getSymbol().equals("AAPL")
                        && stock.getName().equals("Apple Inc.")
                        && stock.getCurrency().equals("USD")));
    }

    @Test
    void rejectsExistingSymbolBeforeSaving() {
        when(repository.findBySymbol("AAPL")).thenReturn(Optional.of(mock(Stock.class)));

        assertThrows(StockAlreadyExistsException.class, () -> service.create(
                new StockCreateRequest("aapl", "Apple Inc.", new BigDecimal("1.00"), "USD")));
        verify(repository, never()).saveAndFlush(any(Stock.class));
    }

    @Test
    void translatesNamedOracleUniqueViolation() {
        when(repository.findBySymbol("AAPL")).thenReturn(Optional.empty());
        SQLException oracleError = new SQLException("constraint UK_STOCKS_SYMBOL violated", "23000", 1);
        when(repository.saveAndFlush(any(Stock.class)))
                .thenThrow(new DataIntegrityViolationException("database error", oracleError));

        assertThrows(StockAlreadyExistsException.class, () -> service.create(
                new StockCreateRequest("AAPL", "Apple Inc.", new BigDecimal("1.00"), "USD")));
    }

    @Test
    void doesNotMislabelOtherIntegrityProblemsAsDuplicate() {
        when(repository.findBySymbol("AAPL")).thenReturn(Optional.empty());
        DataIntegrityViolationException error = new DataIntegrityViolationException("other constraint");
        when(repository.saveAndFlush(any(Stock.class))).thenThrow(error);

        assertThrows(DataIntegrityViolationException.class, () -> service.create(
                new StockCreateRequest("AAPL", "Apple Inc.", new BigDecimal("1.00"), "USD")));
    }
}
```

Istniejące `Stock.java`, `StockRepository.java`, migracja, konfiguracja oraz testy z części 02–03 pozostają osobnymi plikami. Jeśli potrzebujesz porównać ich treść, wróć do odpowiedniej notatki.