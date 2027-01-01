# 04. Pierwsze API akcji — tworzenie, lista i walidacja

## Charakter tej części

To notatka do **czytania i wydrukowania**, a także instrukcja kolejnego etapu do samodzielnego wykonania. Najpierw wyjaśniamy potrzebę i przepływ, następnie budujemy rozwiązanie kawałek po kawałku. Przy każdym pliku pokazujemy jego odpowiedzialność, pełny kod, znaczenie składni i to, co przekazujemy dalej. Na końcu sprawdzamy zachowanie i testy. Nie musisz pisać kodu podczas pierwszego czytania.

Numer `04` to numer notatki; w `plan.md` odpowiada ona **etapowi 3 — tworzenie i lista**. Zakładamy ukończone części 02 i 03: działający endpoint statusu, tabelę `STOCKS`, migrację, encję `Stock` z getterami i konstruktorem, `StockRepository extends JpaRepository<Stock, Long>` z metodą `findBySymbol`, JDK 25 i Spring Boot 4.1.2. Twoje pliki lokalne mogą różnić się od przykładów — jeśli tak, najpierw je porównajmy. Samo powstanie tej notatki **nie zmienia kodu aplikacji**.

## Spis punktów

- **4.1. Kontrakt HTTP i decyzje o danych**
- **4.2. DTO wejściowe i walidacja**
- **4.3. DTO odpowiedzi: dane dla klienta, nie encja**
- **4.4. Konflikt symbolu i obsługa błędów**
- **4.5. Serwis: normalizacja, zapis i odczyt**
- **4.6. Kontroler: połączenie HTTP z serwisem**
- **4.7. Uruchomienie i ręczne sprawdzenie**
- **4.8. Testy serwisu i testowanie kontraktu**
- **4.9. Podsumowanie, diagnostyka i następny etap**

## Zanim zaczniemy etap — jaka potrzeba prowadzi do kodu?

Mamy już tabelę Oracle oraz repozytorium potrafiące pracować z encją `Stock`. Sprawdziliśmy tę współpracę w teście, ale użytkownik aplikacji nie może jeszcze pobrać listy akcji ani dodać własnego rekordu przez HTTP. Repozytorium jest elementem backendu — nie jest adresem, pod który przeglądarka może wysłać żądanie.

**Czego potrzebujemy?** Umowy określającej dozwolone pola danych, sposobu sprawdzania ich poprawności oraz serwisu, który przygotuje i zapisze encję. Potrzebujemy też kontrolera, który rozpozna żądania HTTP i zwróci odpowiedzi, oraz sposobu poinformowania klienta o błędzie bez pokazywania szczegółów bazy.

**Jak złożymy etap?** Najpierw ustalimy kontrakt `GET` i `POST`. Zbudujemy DTO wejścia i odpowiedzi. Potem przygotujemy błąd duplikatu, serwis i kontroler. Na końcu przetestujemy poprawny zapis, walidację i duplikat, a także sprawdzimy, że lista odczytuje dane z Oracle.

**Co ma stać się zrozumiałe?** Dane przesłane przez klienta nie stają się automatycznie bezpiecznym rekordem. Walidacja sprawdza wejście HTTP, serwis stosuje reguły i korzysta z repozytorium, a ograniczenie w bazie pilnuje unikalności również przy równoczesnych zapisach. Encja, DTO i JSON są różnymi elementami tej drogi.

## Mapa całej części — od klienta do Oracle i z powrotem

```text
POST /api/v1/stocks + JSON
  → Spring odczytuje JSON do StockCreateRequest
  → @Valid sprawdza pola
  → StockController wywołuje StockService
  → serwis normalizuje symbol, tworzy Stock i używa repozytorium
  → Hibernate/JDBC → Oracle → zapis w STOCKS
  → StockResponse → JSON + 201 + Location

GET /api/v1/stocks
  → kontroler → serwis → repozytorium → Oracle
  → lista StockResponse → JSON + 200

BŁĘDY
niepoprawne body → 400
istniejący symbol / rozpoznany konflikt UNIQUE → 409
inny problem z bazą → błąd serwera, nie udajemy duplikatu
```

**Granice:** nie tworzymy jeszcze `GET /{id}`, edycji, usuwania, paginacji ani integracji z dostawcą. Nie zapisujemy czasu notowania — jego kolumny zaplanujemy później w osobnej migracji. To publiczne lokalne API bez logowania; nie wdrażamy go w internecie bez uwierzytelniania i autoryzacji.

---

## Zanim przejdziemy do plików — jedna akcja w czterech postaciach

W poprzedniej części zapisywaliśmy obiekt `Stock` w teście. Teraz wyobraź sobie osobę korzystającą z przeglądarki. Nie może ona bezpośrednio przekazać obiektu Javy z pamięci serwera: wysyła przez sieć **tekst JSON**. Backend musi ten tekst odczytać, sprawdzić, zapisać dane i odesłać odpowiedź. Na każdym kroku dane mają inną postać i inne zadanie:

```text
1. JSON od klienta               {"symbol":"aapl", ...}
                 ↓ Spring odczytuje tekst
2. StockCreateRequest           obiekt Javy z polami przesłanymi przez klienta
                 ↓ sprawdzamy, przygotowujemy i przekazujemy dalej
3. Stock                        encja Javy, z którą pracują JPA i repozytorium
                 ↓ Hibernate / JDBC
4. wiersz w tabeli STOCKS        dane zapisane w Oracle
                 ↓ po zapisie przygotowujemy dane odpowiedzi
5. StockResponse                obiekt Javy z polami, które chcemy odesłać
                 ↓ Spring zamienia obiekt na tekst
6. JSON dla klienta              {"id":42,"symbol":"AAPL", ...}
```

To **nie są cztery osobne akcje** ani cztery bazy. To różne reprezentacje informacji o tym samym papierze, potrzebne na różnych granicach aplikacji. Wiersz `STOCKS` jest trwały, a obiekty Javy są używane przez działający program. DTO to skrót od *Data Transfer Object*, czyli obiekt służący do przeniesienia danych; nie oznacza nowej biblioteki, tabeli ani bazy.

**Dlaczego w tej kolejności tworzymy pliki?** Najpierw określamy, co klient może wysłać i dostać. Potem przygotowujemy reguły zapisu i obsługę odmów. Na końcu kontroler łączy HTTP z gotowymi elementami. Kolejność tworzenia pomaga nam zrozumieć odpowiedzialności; podczas rzeczywistego żądania kontroler uczestniczy na początku przepływu.

## 4.1. Kontrakt HTTP i decyzje o danych

### Co teraz ustalamy i dlaczego przed kodem?

Klient i backend muszą wiedzieć, co wysłać i co otrzymać. Tę umowę nazywamy **kontraktem API**: jakie są adresy i metody, jakie pola wysyłamy, jaki kształt ma odpowiedź i co oznacza błąd. To nie jest osobny plik, który musisz teraz utworzyć — kontrakt opisujemy poniżej, a następnie realizujemy w kodzie.

Ustalenie umowy przed implementacją pozwala ocenić, czy walidacja, baza i odpowiedź mówią o tym samym. Nie zmieniamy jeszcze struktury tabeli z części 03. `GET` poprosi o odczyt, a `POST` prześle dane do utworzenia nowego rekordu; żadna z tych metod nie jest nazwą funkcji bazy.

| Żądanie | Działanie | Sukces | Przykładowa odmowa |
|---|---|---|---|
| `GET /api/v1/stocks` | lista wszystkich zapisanych rekordów | `200` i tablica JSON; pusta baza daje `[]` | błąd bazy może dać 5xx |
| `POST /api/v1/stocks` | dodanie rekordu | `201`, JSON i nagłówek `Location` | `400` dla błędnego body; `409` dla duplikatu |

Przykładowe body `POST`:

```json
{
  "symbol": "aapl",
  "name": "Apple Inc.",
  "price": 180.2500,
  "currency": "usd"
}
```

To dane demonstracyjne, **nie rzeczywista cena**. `id` nie jest polem wejściowym: nadaje go baza wraz z mechanizmem JPA. Ustalamy reguły:

- `symbol`: 1–20 znaków ASCII; pierwsza litera lub cyfra, dalej także `.` i `-`. Bez spacji. Serwis zapisze wielkie litery według `Locale.ROOT`.
- `name`: wymagany tekst, nie same białe znaki, maksymalnie 255 znaków **przed przycięciem**. Serwis usuwa białe znaki z początku i końca.
- `price`: wymagana nieujemna liczba dziesiętna, maksymalnie 15 cyfr przed i 4 po przecinku; zgodna z `NUMBER(19,4)`.
- `currency`: dokładnie 3 litery ASCII, bez spacji; serwis zapisze wielkie litery. Na razie nie sprawdzamy, czy to rzeczywisty kod ISO ani czy waluta pasuje do symbolu.

Normalizacja zmienia `aapl` w `AAPL` i `usd` w `USD`. Walidacja działa **przed** serwisem: np. `" aapl "` jest odrzucane, a nie automatycznie przycinane. Tylko `name` przycinamy po walidacji. Takie jawne reguły zapobiegają niespodziankom.

**Ważne ograniczenie danych z wcześniejszych etapów:** nowy zapis jest normalizowany, ale istniejące rekordy, np. wprowadzone ręcznie jako `aapl`, nie są w tym etapie automatycznie poprawiane. Oracle'owe porównanie tekstu i unikalność mogą zależeć od kolacji. Przed produkcją trzeba zaplanować oczyszczenie istniejących danych i wymuszenie spójnej normalizacji również na granicy bazy.

## 4.2. DTO wejściowe i walidacja

### Co piszemy i dlaczego właśnie to?

Klient przesyła tekst JSON, ale nasz serwis powinien otrzymać dane o znanym kształcie. Tworzymy `StockCreateRequest`: obiekt opisujący **dozwolone i wymagane pola żądania**. Nie używamy bezpośrednio encji `Stock`, ponieważ nie chcemy, by klient sterował np. `id` tylko dlatego, że istnieje ono w modelu bazy.

### Co dokładnie otrzymuje program?

Klient wysyła np. `{"symbol":"aapl","name":"Apple Inc.","price":180.25,"currency":"usd"}`. To **tekst przesłany w body**, czyli treści żądania. Spring korzysta z mechanizmu obsługi JSON (Jackson), aby odczytać pola i utworzyć obiekt `StockCreateRequest`. Ten proces nazywamy **deserializacją**: od tekstu do obiektu w Javie.

Dopiero później sprawdzamy wartości. JSON może być poprawnie zapisany, a mimo to zawierać ujemną cenę; poprawna składnia nie oznacza poprawnych danych. W kontrolerze użyjemy `@Valid`, aby Spring zlecił sprawdzenie adnotacji. Jeśli walidacja wykryje problem, żądanie zakończy się odmową, zanim kontroler wywoła serwis.

**W przepływie:** body JSON → deserializacja do DTO → walidacja `@Valid` w kontrolerze → serwis. Samo istnienie pliku DTO nie tworzy wpisu w tabeli i nie otwiera endpointu.

### Dlaczego nie przesyłamy od razu encji `Stock`?

Encja jest modelem używanym do pracy z bazą. Zawiera także `id`, które ma nadać nasz system, a nie osoba wysyłająca żądanie. DTO wejściowe opisuje dokładnie to, co **chcemy przyjąć na tym etapie**: symbol, nazwę, cenę i walutę. Później encja może dostać nowe pole wewnętrzne, ale nie oznacza to, że klient automatycznie powinien móc je podawać.

DTO nie jest jednak w tym przykładzie mechanizmem odrzucającym każdy dodatkowy klucz JSON: zależy to od konfiguracji Jacksona. Jego rola tutaj to zdefiniowanie pól, z których korzysta kod.

### Plik `backend/src/main/java/pl/stockpulse/stock/StockCreateRequest.java`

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

### Czytamy kod i zasady

`record` opisuje dane wejściowe. Spring za pomocą mechanizmu JSON tworzy taki obiekt z pól przesłanych w body. Adnotacje z `jakarta.validation` opisują reguły, ale **same adnotacje nie uruchamiają walidacji przy każdym zwykłym `new`**. W kontrolerze dopiszemy `@Valid`, które zleci sprawdzenie danych otrzymanych przez HTTP.

- `@NotBlank` dla tekstu odrzuca `null`, pusty napis i same białe znaki. `@Pattern` dodaje regułę znaków; sam wzorzec może dopuszczać `null`, dlatego łączymy go z `@NotBlank`.
- W wyrażeniu symbolu `[A-Za-z0-9]` dopuszcza pierwszy znak, a `[A-Za-z0-9.\\-]{0,19}` od zera do 19 kolejnych. Dwa ukośniki w kodzie Javy są sposobem zapisania jednego ukośnika w tekście przekazywanym mechanizmowi wyrażeń regularnych; `\-` oznacza dosłowny myślnik. Wzorzec jest dopasowywany do całej wartości.
- `@Size(max = 255)` dotyczy długości przesłanej nazwy, zanim serwis ją przytnie. `@NotBlank` wymusza, by nie była pusta po uwzględnieniu białych znaków.
- `@NotNull` wymaga ceny, `@DecimalMin("0.0")` odrzuca liczby ujemne, a `@Digits(integer = 15, fraction = 4)` ogranicza liczbę cyfr. Cena używa `BigDecimal`, nie `double`.
- Wzorzec waluty `[A-Za-z]{3}` dopuszcza dokładnie trzy litery ASCII. Weryfikuje kształt, nie istnienie waluty.

Przykłady: `aapl` jest dopuszczalne i zostanie zapisane jako `AAPL`; ` AAPL ` jest niepoprawne. `price: -1` i `price: null` są niepoprawne. Tekst `"  Apple Inc.  "` przejdzie walidację nazwy i zostanie przycięty w serwisie. Zachowanie dla dodatkowych pól JSON zależy od konfiguracji Jacksona — w tym etapie **nie obiecujemy ich odrzucenia**, ale nie używamy ich do ustawiania ID.

## 4.3. DTO odpowiedzi: dane dla klienta, nie encja

### Co już mamy, a czego jeszcze potrzebujemy?

W punkcie 4.2 opisaliśmy **wejście**: dane, które klient może nam przesłać. Po ich sprawdzeniu serwis zapisze akcję przez repozytorium. Wyobraźmy sobie, że zapis się udał i baza nadała rekordowi `id` o wartości `42`.

Co teraz? Klient wysłał prośbę i czeka na odpowiedź. Chcemy odesłać mu informację, **co zostało zapisane**: nadane `id`, symbol, nazwę, cenę i walutę. Potrzebujemy więc sposobu opisania odpowiedzi w Javie, zanim Spring wyśle ją jako JSON. Taką rolę pełni właśnie `StockResponse`.

### Najpierw prosty przykład — co dostaje klient?

Klient wysłał `aapl`, a serwis przed zapisem zmienił go na `AAPL`. Po zapisie odpowiedź może wyglądać tak:

```json
{
  "id": 42,
  "symbol": "AAPL",
  "name": "Apple Inc.",
  "price": 180.25,
  "currency": "USD"
}
```

Dane są demonstracyjne. `42` nadał system podczas zapisu — klient nie musiał go wysyłać. JSON jest tekstem, który może odebrać np. React. **Nie jest obiektem Javy i sam nie tworzy wiersza w Oracle.**

### Skąd bierzemy te dane i po co drugi obiekt?

Po zapisie repozytorium oddaje serwisowi obiekt typu `Stock`. To nasza **encja**, czyli klasa związana z przechowywaniem danych przez JPA. Z tej encji odczytujemy wartości i przepisujemy je do nowego obiektu `StockResponse`. Następnie kontroler zwraca ten obiekt, a Spring zamienia go na JSON:

```text
Oracle: wiersz STOCKS
   → Stock: obiekt Javy związany z bazą
   → StockResponse: osobny obiekt Javy przeznaczony do odpowiedzi
   → JSON: tekst wysłany do klienta
```

`Stock` i `StockResponse` w tym małym przykładzie mają podobne pola, dlatego mogą wyglądać na zbędne duplikowanie. Ich zadania są jednak inne. **Encja** pomaga aplikacji pracować z bazą. **DTO odpowiedzi** pomaga ustalić, jakie dane pokazujemy klientowi. Nazwa DTO oznacza po prostu obiekt przenoszący dane.

Wyobraź sobie przyszłą zmianę: dodajemy do encji wewnętrzne pole, np. informację techniczną używaną przez backend. Nie oznacza to, że musi ono pojawić się w odpowiedzi. Dopóki nie dopiszemy go do `StockResponse`, nasz obecny sposób mapowania go nie zwróci. Z drugiej strony, gdy chcemy celowo pokazać nowe pole klientowi, zmieniamy DTO i świadomie zmieniamy kontrakt API. To **wybór i granica odpowiedzialności**, a nie automatyczna ochrona wszystkich danych w każdej sytuacji.

### Co konkretnie piszemy i w jakiej kolejności?

1. Tworzymy plik `StockResponse.java` w tym samym pakiecie co encja.
2. W rekordzie wymieniamy pola, które mają się znaleźć w odpowiedzi.
3. Dodajemy metodę `from`, która otrzyma encję `Stock` i przepisze jej wartości do nowego `StockResponse`.
4. W następnym punkcie serwis użyje tej metody; później kontroler zwróci DTO do klienta.

Ten plik nie wykonuje zapisu ani nie obsługuje adresu HTTP. Przygotowuje tylko sposób przedstawienia danych po tym, jak inne części wykonały swoją pracę.

### Plik `backend/src/main/java/pl/stockpulse/stock/StockResponse.java`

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

### Rozbieramy kod na małe części

1. `package pl.stockpulse.stock;` mówi, w jakim pakiecie leży typ. Umieszczamy go obok `Stock`, więc nie musimy importować tej klasy z innego pakietu.
2. `import java.math.BigDecimal;` pozwala zapisać typ ceny jako `BigDecimal`, bez pełnej nazwy `java.math.BigDecimal`.
3. `public record StockResponse(...)` tworzy typ przeznaczony do przechowywania danych. W nawiasie podajemy składniki: `id`, `symbol`, `name`, `price` i `currency`. **Kolejność i typy** tych składników określają, jak później wywołujemy konstruktor `new StockResponse(...)`.
4. `public static StockResponse from(Stock stock)` deklaruje metodę. `public` oznacza, że może być wywoływana z innych klas; `static` pozwala wywołać ją przez nazwę `StockResponse`; pierwsze `StockResponse` to **typ zwracany**; `from` to nazwa metody; `Stock stock` w nawiasie oznacza parametr: oczekujemy obiektu typu `Stock`, któremu w tej metodzie nadajemy nazwę `stock`.
5. `return new StockResponse(...)` tworzy **nowy obiekt DTO** i zwraca go do kodu, który wywołał `from`. `stock.getId()` i pozostałe gettery pobierają wartości z otrzymanej encji. Dla `id = 42` pierwszym argumentem konstruktora będzie `42`.

Możemy to zobaczyć jako przykład **do czytania**, nie jako nowy plik:

```java
// savedStock to przykładowa, już istniejąca encja Stock.
StockResponse response = StockResponse.from(savedStock);
```

Po prawej przekazujemy encję do metody `from`. Wewnątrz metody powstaje DTO. Po lewej zmienna `response` wskazuje wynik typu `StockResponse`. Sam zapis tej linijki **nie wysyła** jeszcze odpowiedzi do klienta. Zrobi to dopiero Spring, kiedy kontroler zwróci DTO.

### Wejście i wyjście — czy potrzebujemy dwóch DTO?

`StockResponse` opisuje wyjście, a `StockCreateRequest` wejście: pierwszy ma `id`, drugi go nie potrzebuje. Metoda `static from` tworzy DTO z encji. `static` oznacza, że wywołujemy ją przez klasę: `StockResponse.from(stock)`; nie potrzebujemy istniejącego DTO, aby utworzyć następne. Gettery odczytują pola `Stock`, a `new StockResponse(...)` umieszcza je w nowym obiekcie. Spring później przekształci DTO w JSON.

**Granica:** sam mapper nie wysyła żądania ani nie pobiera danych z bazy. Liczba JSON nie niesie ze sobą typu `BigDecimal` — klient musi uważać na reprezentację liczbową, zwłaszcza przy obliczeniach.

## 4.4. Konflikt symbolu i obsługa błędów

### Zanim przejdziemy do wyjątków — co może pójść nie tak?

Po przygotowaniu DTO wiemy, jakie dane przyjmujemy i zwracamy. Nadal musimy ustalić, co odpowiedzieć, gdy nie można utworzyć rekordu. Np. ktoś próbuje ponownie dodać `AAPL`. Zamiast wysyłać klientowi wewnętrzny błąd Oracle, chcemy przekazać prostą informację: symbol już istnieje. To sytuacja konfliktu, dla której wybieramy HTTP 409.

**Wyjątek** w Javie jest sposobem przerwania zwykłego przepływu, gdy nie da się go kontynuować zgodnie z umową. Serwis zgłosi nasz wyjątek; osobny handler przełoży go na odpowiedź HTTP. Sam wyjątek nie jest jeszcze JSON-em ani statusem 409.

### Dlaczego potrzebujemy oddzielnego błędu?

Tabela z części 03 ma ograniczenie `uk_stocks_symbol`. Możemy wcześniej zapytać repozytorium, czy symbol istnieje, by zwrócić czytelny błąd. Dwa żądania mogą jednak wykonać takie sprawdzenie równocześnie, zanim którekolwiek zapisze rekord. Dlatego **ograniczenie UNIQUE w bazie pozostaje rozstrzygające**.

Wyobraź sobie wyścig dwóch użytkowników:

```text
Żądanie A: sprawdza AAPL → jeszcze nie ma
Żądanie B: sprawdza AAPL → jeszcze nie ma
Żądanie A: zapisuje AAPL → sukces
Żądanie B: próbuje zapisać AAPL → baza odrzuca UNIQUE
```

Oba wstępne sprawdzenia były poprawne w chwili wykonania, ale nie zarezerwowały symbolu. To dlatego sprawdzenie w serwisie daje czytelny komunikat w typowej sytuacji, a ograniczenie bazy chroni dane także w wyścigu. Serwis próbuje rozpoznać i tę drugą sytuację, aby przełożyć ją na ten sam rodzaj odmowy.

Nie każdy błąd zapisu to duplikat. Brak wymaganej kolumny albo awaria bazy nie powinny być przedstawione jako `409 SYMBOL_EXISTS`. W tym etapie rozpoznamy konflikt po wyjątku Oracle o kodzie `1` (`ORA-00001`) i nazwie konkretnego ograniczenia `UK_STOCKS_SYMBOL`. Jeżeli nie da się go jednoznacznie rozpoznać, przekazujemy błąd dalej jako błąd serwera. To rozwiązanie świadomie związane z Oracle i nazwą ograniczenia z migracji.

### Plik `backend/src/main/java/pl/stockpulse/stock/StockAlreadyExistsException.java`

#### Co piszemy i dlaczego?

Najpierw tworzymy własną nazwę dla jednej konkretnej sytuacji: „akcja o takim symbolu już istnieje”. Dzięki oddzielnej klasie reszta kodu może rozpoznać **rodzaj** problemu, zamiast sprawdzać, czy tekst komunikatu zawiera jakieś słowo. W punkcie 4.5 serwis zgłosi ten wyjątek, a napisany za chwilę handler przełoży go na HTTP 409.

```java
package pl.stockpulse.stock;

public class StockAlreadyExistsException extends RuntimeException {
    public StockAlreadyExistsException() {
        super("Stock with this symbol already exists");
    }
}
```

#### Czytamy kod krok po kroku

1. `package pl.stockpulse.stock;` określa pakiet, w którym leży nasza klasa. W tym samym pakiecie będą serwis i handler, które z niej skorzystają.
2. `public class StockAlreadyExistsException` deklaruje nowy typ. Końcówka `Exception` w nazwie podpowiada, że reprezentuje on wyjątkową sytuację.
3. `extends RuntimeException` oznacza **dziedziczenie**: nasza klasa jest szczególnym rodzajem wyjątku `RuntimeException`. Dzięki temu możemy utworzyć i zgłosić ją za pomocą `throw`. Jest to wyjątek niekontrolowany (*unchecked*): kompilator nie wymaga wpisania go w `throws` ani obsłużenia w każdej metodzie po drodze.
4. `public StockAlreadyExistsException()` to konstruktor. Ma taką samą nazwę jak klasa, nie ma typu zwracanego i tutaj nie przyjmuje żadnych argumentów.
5. `super("Stock with this symbol already exists")` wywołuje konstruktor klasy nadrzędnej, czyli `RuntimeException`, i przekazuje mu komunikat. Ten tekst zostaje zapisany w obiekcie wyjątku i można go odczytać np. przez `getMessage()`.

**Przykład drogi danych — tylko do czytania:**

```java
throw new StockAlreadyExistsException();
```

`new` tworzy obiekt wyjątku. `throw` zgłasza ten obiekt i przerywa zwykłe wykonywanie bieżącej metody. Jeśli serwis go nie obsłuży, wyjątek przejdzie w górę do kodu wywołującego, a w obsłudze HTTP Spring może przekazać go do naszego handlera. **Samo utworzenie wyjątku nie zwraca jeszcze odpowiedzi 409** — odpowiedź przygotujemy osobno. Ten wyjątek nie zawiera SQL, hasła ani treści wyjątku sterownika.

W tym konkretnym rozwiązaniu handler zwraca własny, taki sam komunikat, a nie pobiera go z `exception.getMessage()`. Treść z `super(...)` należy do obiektu wyjątku; treść w handlerze należy do odpowiedzi HTTP. Są to dwa osobne miejsca, mimo że teraz zawierają podobny tekst.

### Plik `backend/src/main/java/pl/stockpulse/stock/ApiError.java`

#### Co piszemy i dlaczego właśnie teraz?

Mamy już typ wyjątku, ale klient nie może bezpośrednio odczytać obiektu wyjątku w pamięci naszego serwera. Potrzebuje **odpowiedzi HTTP**, np. statusu 409 oraz treści, którą umie przeczytać. Ustalamy więc prosty kształt treści błędu: `code` będzie krótką nazwą problemu, a `message` opisem dla człowieka.

`ApiError` jest DTO błędu: przechowuje dane, które mają znaleźć się w odpowiedzi. Nie zgłasza wyjątku, nie wybiera statusu i sam nie wysyła nic przez sieć. W następnym pliku handler stworzy `ApiError` i połączy go ze statusem HTTP.

```java
package pl.stockpulse.stock;

public record ApiError(String code, String message) {
}
```

#### Co oznacza każda część?

- `package pl.stockpulse.stock;` określa pakiet pliku.
- `public` oznacza, że typ może być używany także z innych pakietów. To nie znaczy, że jest automatycznie publicznym endpointem.
- `record ApiError(...)` tworzy typ do przechowywania danych. Java generuje dla niego m.in. konstruktor i metody dostępu do składników.
- `String code` to krótki kod, np. `SYMBOL_EXISTS`. Klient może użyć go do rozpoznania sytuacji, bez analizowania całego zdania.
- `String message` to czytelny komunikat, np. `Stock with this symbol already exists`.
- Puste klamry `{ }` znaczą, że nie dodajemy własnych metod. Są częścią definicji rekordu.

#### Od obiektu do odpowiedzi

Handler z kolejnego punktu utworzy obiekt:

```java
new ApiError("SYMBOL_EXISTS", "Stock with this symbol already exists")
```

Pierwszy tekst odpowiada składnikowi `code`, drugi — `message`; liczy się kolejność z deklaracji rekordu. Ten obiekt istnieje w Javie. Kiedy handler umieści go w odpowiedzi, Spring przekształci go do JSON-a, np.:

```json
{
  "code": "SYMBOL_EXISTS",
  "message": "Stock with this symbol already exists"
}
```

JSON jest **treścią** odpowiedzi. Status HTTP 409 jest oddzielną informacją w nagłówkowej części odpowiedzi, a nie polem `code`. W tym DTO nie umieszczamy haseł, szczegółów infrastruktury ani stosu wyjątku. Dla innych nieobsłużonych błędów format odpowiedzi może być inny — ten rekord sam nie przechwytuje wszystkich problemów.

### Plik `backend/src/main/java/pl/stockpulse/stock/StockExceptionHandler.java`

#### Co piszemy i czego brakowało po poprzednich dwóch plikach?

Mamy klasę wyjątku oraz klasę danych odpowiedzi. Nadal jednak brakuje **łącznika**: ktoś musi powiedzieć Springowi, że `StockAlreadyExistsException` podczas obsługi HTTP ma stać się odpowiedzią 409 z odpowiednim `ApiError`. Podobnie chcemy przetłumaczyć błędną walidację i nieczytelne body na 400.

`StockExceptionHandler` jest miejscem tego tłumaczenia. Nie sprawdza sam ceny ani nie szuka symbolu w bazie — odpowiada, **jak przedstawić określony błąd klientowi**, kiedy inna część programu go zgłosi. Adnotacje wskażą Springowi, która metoda pasuje do którego typu wyjątku.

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

#### Najpierw importy i klasa

Importy udostępniają typy Springa użyte niżej. `HttpStatus` zawiera nazwane statusy HTTP, a `ResponseEntity` pozwala przygotować odpowiedź ze statusem, nagłówkami i body. Pozostałe importy opisują adnotacje albo konkretne rodzaje błędów, które chcemy obsłużyć.

`@RestControllerAdvice` oznacza klasę jako miejsce wspólnej obsługi wyjątków dla kontrolerów REST. Spring wykrywa ją przy starcie, a podczas obsługi żądania może skorzystać z oznaczonych metod. **Uwaga:** sama nazwa `StockExceptionHandler` nie ogranicza działania do `StockController`. W tym przykładzie obsługa podanych typów błędów może dotyczyć także innych kontrolerów aplikacji.

#### Pierwsza metoda: konflikt symbolu

Przyjrzyjmy się najpierw tylko tej części pełnego pliku powyżej:

```java
@ExceptionHandler(StockAlreadyExistsException.class)
public ResponseEntity<ApiError> handleDuplicate(StockAlreadyExistsException exception) {
    return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(new ApiError("SYMBOL_EXISTS", "Stock with this symbol already exists"));
}
```

To **fragment do omówienia**, nie dodatkowy kod do dopisania drugi raz.

1. `@ExceptionHandler(StockAlreadyExistsException.class)` mówi Springowi: ta metoda jest przeznaczona do obsługi wskazanego rodzaju wyjątku. `.class` odnosi się do informacji o typie, a nie tworzy nowego wyjątku.
2. `public ResponseEntity<ApiError> handleDuplicate(...)` deklaruje metodę. `handleDuplicate` to wybrana przez nas nazwa; o powiązaniu z wyjątkiem decyduje adnotacja. `ResponseEntity<ApiError>` oznacza odpowiedź HTTP, której body ma typ `ApiError`. Zapis `<ApiError>` to parametr typu — podobny mechanizm widziałeś przy `Optional<Stock>`.
3. `StockAlreadyExistsException exception` to parametr: Spring może przekazać metodzie zgłoszony obiekt wyjątku. W naszym przykładzie nie odczytujemy zmiennej `exception`; moglibyśmy jej użyć, ale świadomie zwracamy stały, bezpieczny komunikat. Kompilator nie traktuje samego nieużytego parametru jako błędu.
4. `ResponseEntity.status(HttpStatus.CONFLICT)` rozpoczyna budowanie odpowiedzi ze statusem **409**. `HttpStatus.CONFLICT` jest nazwą wartości w Springu; nie jest polem JSON-a.
5. `.body(new ApiError(...))` ustawia treść odpowiedzi na nowo utworzony obiekt `ApiError`. Łańcuch wywołań można czytać: „ustaw status, a następnie ustaw body”. Podział na dwie linie nie tworzy dwóch osobnych odpowiedzi.
6. `return` oddaje gotowy `ResponseEntity` Springowi. Spring wysyła status i serializuje obiekt body do JSON-a.

**Przykładowa odpowiedź HTTP — wartości demonstracyjne:**

```http
HTTP/1.1 409 Conflict
Content-Type: application/json

{"code":"SYMBOL_EXISTS","message":"Stock with this symbol already exists"}
```

Pierwsza linia to status HTTP, a tekst po pustej linii to JSON w body. Ani `ApiError`, ani wyjątek nie wysłały odpowiedzi samodzielnie: zrobił to Spring w ramach obsługi żądania.

#### Druga metoda: błędne wartości pól

```java
@ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException exception) {
    return ResponseEntity.badRequest()
            .body(new ApiError("INVALID_REQUEST", "Check the request fields"));
}
```

Gdy Spring odczyta body do `StockCreateRequest`, kontroler poprosi przez `@Valid` o sprawdzenie reguł z DTO. Jeśli np. cena jest ujemna, walidacja nie przejdzie i w tym przepływie Spring zgłosi `MethodArgumentNotValidException`. Nasza metoda zwraca status **400 Bad Request** i obiekt `ApiError` z kodem `INVALID_REQUEST`.

`badRequest()` to wygodny sposób rozpoczęcia budowania odpowiedzi ze statusem 400. Nazwa `handleValidation` to nasza nazwa metody. Parametr `exception` mógłby posłużyć do odczytania szczegółów błędów pól, ale w tej wersji go nie wykorzystujemy. Dlatego klient dostaje **ogólny komunikat**, a nie informację, czy problemem było `price`, `symbol` czy `currency`. Dokładniejszy format zaprojektujemy osobno.

#### Trzecia metoda: body nie da się odczytać

```java
@ExceptionHandler(HttpMessageNotReadableException.class)
public ResponseEntity<ApiError> handleUnreadable(HttpMessageNotReadableException exception) {
    return ResponseEntity.badRequest()
            .body(new ApiError("INVALID_JSON", "Request body is missing or malformed"));
}
```

To inna sytuacja niż niepoprawna wartość pola. Jeśli obowiązkowego body brakuje albo JSON jest uszkodzony, Spring może nie zdołać utworzyć obiektu `StockCreateRequest`. Wtedy reguły DTO nie mają jeszcze prawidłowo odczytanego obiektu do sprawdzenia. `HttpMessageNotReadableException` pozwala odpowiedzieć 400 z kodem `INVALID_JSON`. Niektóre przypadki niezgodnego typu w JSON-ie również mogą tu trafić.

Przykład uszkodzonego tekstu: `{"symbol":` — brakuje wartości i zamknięcia obiektu. Porównaj to z poprawnym JSON-em, w którym `price` jest ujemne: ten drugi można odczytać, ale nie przejdzie walidacji. Nie obiecujemy, że **każdy** rodzaj niepoprawnego żądania, np. nieobsługiwany `Content-Type`, trafi do jednej z tych trzech metod.

#### Cała droga błędu: od duplikatu do klienta

```text
POST z symbolem aapl
 → walidacja DTO przechodzi
 → serwis zmienia symbol na AAPL
 → repozytorium znajduje istniejący AAPL
 → serwis: throw new StockAlreadyExistsException()
 → Spring odnajduje handler dla tego typu
 → handler tworzy ApiError i ResponseEntity z 409
 → klient dostaje status 409 oraz JSON z SYMBOL_EXISTS
```

Gdy pole ceny jest niepoprawne, droga jest inna: `@Valid` zatrzymuje żądanie **przed wywołaniem metody kontrolera i serwisu**, a handler obsługuje błąd walidacji. Gdy baza jest niedostępna, nie udajemy konfliktu symbolu: nie mamy tutaj ogólnego handlera dla każdej awarii, więc odpowiedź i log zależą od konfiguracji Springa. Przed publicznym wdrożeniem trzeba świadomie zadbać o bezpieczny format błędów i logów.

**Podsumowanie odpowiedzialności:** `StockAlreadyExistsException` nazywa problem w Javie; `ApiError` przechowuje dane odpowiedzi; `StockExceptionHandler` wybiera status i tworzy body; Spring wysyła je przez HTTP. Każdy z tych elementów odpowiada na inne pytanie.

## 4.5. Serwis: normalizacja, zapis i odczyt

### Co piszemy i dlaczego teraz?

Mamy kontrakty i błędy, ale kontroler nadal nie ma logiki, którą mógłby wywołać. `StockService` łączy zasady tworzenia, repozytorium i mapowanie odpowiedzi. Nie zna szczegółów formatowania HTTP. Przy obecnym układzie metod repozytorium `saveAndFlush` wykonuje zapis w swojej transakcji; **nie dodajemy tu jeszcze zewnętrznego `@Transactional`**. W przyszłości przy złożonych operacjach zaprojektujemy granicę transakcji świadomie.

### Plik `backend/src/main/java/pl/stockpulse/stock/StockService.java`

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

### Zanim czytamy metody — kto komu co przekazuje?

Kontroler przekaże serwisowi `StockCreateRequest`. Serwis wydobędzie wartości z tego DTO, przygotuje je i zbuduje encję `Stock`. Repozytorium otrzyma encję, a po zapisie serwis utworzy `StockResponse` z wyniku. Kontroler odbierze DTO i zadecyduje o odpowiedzi HTTP.

Serwis **nie jest drugim serwerem**. To klasa Javy zarządzana przez Springa. `@Service` pozwala Springowi ją znaleźć, a konstruktor mówi, że do działania potrzebuje `StockRepository`. `private final` przechowuje przekazane repozytorium w polu; tak jak wcześniej z `StatusService`, nie musimy tworzyć implementacji repozytorium przez `new`.

### Czytamy listę

`findAll()` pobiera encje z repozytorium. `.stream()` rozpoczyna przetwarzanie kolekcji, `.map(StockResponse::from)` przekształca każdą encję w DTO, a `.toList()` zbiera wyniki do listy. `StockResponse::from` jest referencją do metody: dla każdego elementu wywołuje `from`. Pusta lista z bazy daje pustą listę DTO; nie jest błędem.

Przykład: jeśli `findAll()` zwróci dwie encje, `map` wykona `StockResponse.from(...)` dla pierwszej, potem dla drugiej. Rezultatem są dwie odpowiedzi DTO, a nie jedna wspólna encja. Jeśli zwróci zero encji, `map` nie ma czego przetwarzać i `toList()` da pustą listę.

Na tym etapie pobieramy **wszystkie** rekordy i nie obiecujemy kolejności. To wystarczy dla małego projektu; paginacja i jawne sortowanie są w planie na później.

### Czytamy tworzenie — po kolei

1. `request.symbol()` itd. to metody dostępu rekordu. `toUpperCase(Locale.ROOT)` nie zależy od ustawień językowych komputera. `strip()` usuwa białe znaki z początku i końca nazwy.
2. `findBySymbol(symbol).isPresent()` pyta, czy mamy już dokładnie taki znormalizowany symbol. Jeśli tak, `throw` przerywa metodę i przekazuje wyjątek do obsługi.
3. `new Stock(...)` tworzy encję w pamięci. Samo utworzenie nie zapisuje jej w Oracle.
4. `saveAndFlush` zapisuje i wymusza wysłanie zmian do bazy, dzięki czemu naruszenie ograniczenia może zostać zgłoszone w tym wywołaniu. Metoda repozytorium przy braku zewnętrznej transakcji zarządza własną transakcją. Jeśli w przyszłości otoczymy całą operację inną transakcją, moment zatwierdzenia i obsługę błędów trzeba ponownie przemyśleć.
5. `DataIntegrityViolationException` oznacza problem integralności danych, ale nie zawsze duplikat. Pomocnicza metoda przegląda łańcuch przyczyn (`getCause`) i szuka `SQLException` z kodem Oracle `1` oraz nazwą naszego ograniczenia. Tylko wtedy zmieniamy błąd na `StockAlreadyExistsException`.
6. `throw exception` przekazuje pozostałe problemy dalej, zamiast udawać, że to duplikat. Metoda `StockResponse.from(...)` tworzy odpowiedź tylko po udanym zapisie.

`instanceof SQLException sqlException` sprawdza typ przyczyny i udostępnia zmienną `sqlException` po pomyślnym dopasowaniu. Nazwa ograniczenia i szczegóły wyjątku zależą od rzeczywistego Oracle/sterownika: test integracyjny wyścigu jest potrzebny, aby potwierdzić tę gałąź w konkretnym środowisku. Nie twierdzimy, że unit test z atrapą ją w pełni udowadnia. Jeśli diagnostyka Oracle nie ujawni tej nazwy, celowo dostaniemy błąd serwera zamiast fałszywego 409.

**Ważne:** walidacja z punktu 4.2 jest uruchamiana na granicy HTTP. Bezpośrednie wywołanie `create` z innego kodu nie uruchomi jej automatycznie. Przyszłe procesy synchronizacji będą potrzebowały własnego, spójnego sprawdzania danych.

## 4.6. Kontroler: połączenie HTTP z serwisem

### Potrzeba i odpowiedzialność

Serwis potrafi już przygotować listę i zapis, ale nie jest jeszcze skojarzony z adresem. Kontroler odbiera żądanie, uruchamia walidację, wywołuje serwis i ustala odpowiedź HTTP. Nie pisze SQL i nie odczytuje sekretów.

### Plik `backend/src/main/java/pl/stockpulse/stock/StockController.java`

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

### Droga `GET`

`@RestController` oznacza kontroler zwracający dane w odpowiedzi HTTP. `@RequestMapping` ustala wspólną ścieżkę. `@GetMapping` bez dodatkowej ścieżki obsługuje `GET /api/v1/stocks`. Metoda oddaje listę DTO, którą Spring serializuje do tablicy JSON ze statusem 200. Gdy baza jest pusta, odpowiedzią jest `[]`, nie `404`.

#### Jak dane wracają do użytkownika?

Repozytorium zwraca serwisowi listę encji. Serwis tworzy listę DTO. Kontroler zwraca listę Springowi, a Spring zapisuje ją jako JSON, np. `[{"id":42,"symbol":"AAPL","name":"Apple Inc.","price":180.25,"currency":"USD"}]`. Kontroler nie musi pisać pętli budującej tekst JSON.

### Droga `POST`

`@PostMapping` wybiera tę samą ścieżkę dla metody `POST`. `@RequestBody` mówi Springowi, by odczytał body JSON i utworzył `StockCreateRequest`. `@Valid` uruchamia walidację adnotacji DTO **przed wejściem do metody**, więc dla niepoprawnych pól serwis nie zostanie wywołany przez ten kontroler.

`stockService.create(request)` zwraca DTO po zapisaniu. `URI.create(...)` buduje względny adres nowego rekordu, a `ResponseEntity.created(location).body(response)` zwraca 201, nagłówek `Location` i body. Przykład: `Location: /api/v1/stocks/42`.

**Uczciwe ograniczenie tego etapu:** ścieżka szczegółów `GET /api/v1/stocks/{id}` jeszcze nie istnieje. `Location` wskazuje planowany adres zasobu, ale otwarcie go teraz może zwrócić 404. Dodamy obsługę w następnym etapie. Nie twierdzimy, że samo ustawienie nagłówka tworzy endpoint.

## 4.7. Uruchomienie i ręczne sprawdzenie

### Zanim zaczniesz

Przygotowane wcześniej Oracle i backend muszą działać. Testy i zapis w tym punkcie korzystają z lokalnej bazy z `.env`, **nie z produkcji**. Ręczny `POST` zapisuje trwały rekord — w tym etapie nie mamy jeszcze `DELETE` przez API. Używaj demonstracyjnego symbolu, którego nie chcesz później traktować jako rzeczywistego notowania.

W PowerShell z głównego folderu projektu:

```powershell
docker compose up -d
docker compose logs --tail 40 oracle
```

Gdy baza jest gotowa, w terminalu z `backend`:

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

Pierwsze polecenie uruchamia testy; drugie pozostaje uruchomione. Jeśli dopiero jesteś w katalogu głównym, najpierw wykonaj `cd backend`. Nie wklejaj `.env` ani haseł do rozmowy.

### Lista przed zapisem

W drugim terminalu:

```powershell
Invoke-WebRequest -Uri 'http://localhost:8080/api/v1/stocks' -UseBasicParsing | Select-Object StatusCode, Content
```

`200` i `[]` są prawidłowe, jeśli tabela jest pusta. Jeśli masz starsze rekordy, zobaczysz je na liście.

### Dodanie rekordu

```powershell
$body = @{
    symbol = 'demo01'
    name = '  Example Company  '
    price = 12.5
    currency = 'usd'
} | ConvertTo-Json

$response = Invoke-WebRequest -Uri 'http://localhost:8080/api/v1/stocks' `
    -Method Post -ContentType 'application/json' -Body $body -UseBasicParsing
$response.StatusCode
$response.Headers['Location']
$response.Content
```

`@{ ... }` to słownik PowerShell, a `ConvertTo-Json` zamienia go na tekst JSON. Znak `` ` `` na końcu linii kontynuuje komendę w PowerShell — nie może po nim być spacji. `Invoke-WebRequest` wysyła body z nagłówkiem `Content-Type`. Oczekujemy `201`, adresu z ID i JSON-a zawierającego `DEMO01`, `Example Company` oraz `USD`. Format ceny może mieć inną liczbę zer końcowych; ważna jest wartość.

Powtórzenie tego samego `POST` powinno dać **409**. W PowerShell błędny status może być pokazany jako wyjątek zamiast zwykłego wyniku — to zachowanie narzędzia. Zmiana ceny na `-1` w nowym body powinna dać **400**; serwis nie powinien wtedy wykonać zapisu. Ponów `GET` i sprawdź listę. Po restarcie backendu wpis nadal powinien być w bazie.

**Sprzątanie:** świadomie nie podajemy polecenia usuwającego dane w bazie. W kolejnym etapie dodamy `DELETE`; jeśli chcesz usunąć demonstracyjny wiersz wcześniej, najpierw wspólnie sprawdzimy, co istnieje, i wykonamy precyzyjną operację na lokalnej bazie.

## 4.8. Testy serwisu i testowanie kontraktu

### Skąd wiadomo, co się faktycznie wykonało?

Przy ręcznym żądaniu porównujemy to, co widać z zewnątrz: status HTTP i body. Przy teście jednostkowym interesuje nas konkretnie decyzja serwisu. Ponieważ prawdziwe repozytorium potrzebuje bazy, zastępujemy je atrapą: sami ustalamy, co ma odpowiedzieć. Dzięki temu możemy ćwiczyć np. przypadek duplikatu bez tworzenia tabeli czy łączenia z Oracle.

**Atrapa nie jest kopią bazy.** Jeśli ustawimy, że zwraca `Optional.empty()`, to tylko informacja na potrzeby danego testu; nie sprawdzamy w ten sposób, co naprawdę znajduje się w Oracle.

### Co testujemy i dlaczego?

Ręczna próba sprawdza połączenie warstw przez HTTP i rzeczywisty Oracle. Test jednostkowy poniżej sprawdza zaś decyzje serwisu **bez bazy i Springa**, używając atrapy repozytorium Mockito. To dwa różne rodzaje sprawdzania: żaden z nich sam nie pokrywa wszystkiego.

W projekcie z testowymi starterami Spring Boot powinny być dostępne JUnit i Mockito. Jeśli edytor lub Maven zgłosi brak `org.mockito`, zatrzymaj się i sprawdźmy `pom.xml` oraz drzewo zależności; nie przenoś biblioteki testowej do kodu produkcyjnego.

### Plik `backend/src/test/java/pl/stockpulse/stock/StockServiceTest.java`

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

### Jak działa test?

`mock(StockRepository.class)` tworzy atrapę — nie łączy się z Oracle. `when(...).thenReturn(...)` ustawia jej odpowiedzi. `verify(...)` sprawdza, czy metoda została wywołana z encją o znormalizowanych danych. `argThat` przyjmuje warunek dla argumentu. `never()` sprawdza brak zapisu przy znanym duplikacie. `assertThrows` wymaga określonego wyjątku. `SQLException` w trzecim teście jest sztucznie utworzony: sprawdza naszą logikę rozpoznania, ale nie rzeczywisty komunikat sterownika.

Te testy nie uruchamiają `@Valid`: bezpośrednie wywołanie serwisu omija granicę HTTP. Dlatego walidację i statusy 400/409 sprawdziliśmy w punkcie 4.7. W kolejnym etapie dołożymy automatyczne testy kontrolera/HTTP oraz test ograniczenia i równoczesnego zapisu na **odizolowanej bazie Oracle**. Nie uruchamiamy czyszczących testów na bazie z cennymi danymi.

Uruchom pojedynczy test w `backend`:

```powershell
.\mvnw.cmd '-Dtest=StockServiceTest' test
```

Potem pełny zestaw: `.\mvnw.cmd test`. Istniejące testy integracyjne mogą wymagać działającego Oracle. Jeśli Mockito na JDK 25 zgłosi problem z agentem lub dynamicznym dołączaniem, pokaż dokładny błąd — dobierzemy poprawną konfigurację dla faktycznych wersji zależności.

## 4.9. Podsumowanie, diagnostyka i następny etap

### Co powinno działać?

- [ ] `GET /api/v1/stocks` zwraca 200 i listę DTO, również pustą.
- [ ] Poprawny `POST` zwraca 201, body i `Location`; dane przetrwają restart.
- [ ] Błędne dane zwracają 400, a znany duplikat 409.
- [ ] Symbol i waluta zapisują się wielkimi literami; nazwa jest przycięta.
- [ ] Testy serwisu i pełny zestaw przechodzą; wiemy, które sprawdzają prawdziwą bazę.
- [ ] Wiemy, że `Location` wskazuje jeszcze nieobsłużoną ścieżkę szczegółów.

### Najczęstsze problemy

| Objaw | Co sprawdzić? |
|---|---|
| 404 dla `/api/v1/stocks` | Czy kontroler jest w `pl.stockpulse.stock`, pliki zapisano i backend uruchomiono ponownie? Czy metoda i ścieżka są dokładne? |
| 400 dla ` aapl ` | To oczekiwane: symbol nie dopuszcza spacji. Wyślij `aapl`. |
| 409 przy pierwszej próbie | Symbol może już istnieć w bazie po wcześniejszym ręcznym zapisie. Wybierz nowy demonstracyjny symbol. |
| 500 przy wyścigu lub innym błędzie zapisu | Nie każdy błąd jest duplikatem; sprawdź rzeczywisty kod i nazwę ograniczenia w logu, bez sekretów. |
| Błąd JUnit/Mockito podczas kompilacji aplikacji | Test musi znajdować się w `src/test/java`, nie w `src/main/java`. |
| Błąd Oracle podczas startu | Sprawdź gotowość bazy i wcześniejszy kod `ORA-...`; nie wysyłaj `.env` ani haseł. |

### Pytania do powtórki

1. Dlaczego `StockCreateRequest` nie ma pola `id`, a `StockResponse` je ma?
2. Gdzie odbywa się walidacja HTTP i dlaczego samo `new StockCreateRequest(...)` jej nie uruchamia?
3. Po co baza ma ograniczenie UNIQUE, skoro serwis wcześniej sprawdza symbol?
4. Dlaczego nie zamieniamy każdego `DataIntegrityViolationException` na 409?
5. Co `Location` oznacza teraz i dlaczego jego adres może jeszcze zwracać 404?
6. Co dokładnie testuje atrapa repozytorium, a czego nie potwierdza o Oracle?

### Następny etap

Dodamy szczegóły `GET /{id}`, pełną aktualizację i usuwanie, reguły `404` oraz testy HTTP i bazy. Rozwiniemy spójny format błędów, a potem zajmiemy się pobieraniem danych od dostawcy. Nie zmieniamy istniejącej migracji `V1`; zmiany schematu wprowadzimy nowymi migracjami.