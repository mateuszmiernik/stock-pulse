# 05. Szczegóły, edycja i usuwanie akcji — krok po kroku

## Charakter tej notatki

To instrukcja do **czytania i druku**, a następnie do samodzielnej pracy w VS Code. Najpierw wyjaśniamy potrzebę, potem zmieniamy kod w takiej kolejności, by każda nowa część miała przygotowane zależności. Przy plikach pokazuję, **gdzie dopisać kod, czego nie usuwać, jak czytać składnię i jak dane przechodzą dalej**.

Bloki opisane jako „fragment” dopisujemy w istniejącym pliku, a nie tworzymy z nich osobnej klasy. Pełne nowe pliki są wyraźnie oznaczone. Nie kopiuj obu wersji tej samej metody. Na końcu są testy, przykłady żądań oraz pytania do powtórki.

**Powiązanie z planem:** notatka 05 odpowiada etapowi **4 — szczegóły, aktualizacja i usuwanie**. Numer notatki nie oznacza etapu integracji z dostawcą; ten będzie później.

**Punkt odniesienia:** zakładam kod zaproponowany w notatkach 03 i 04: `Stock`, `StockRepository`, `StockCreateRequest`, `StockResponse`, `StockService`, `StockController` i `StockExceptionHandler`. Powiedziałeś, że etap 04 jest skończony, ale nie widzę wszystkich Twoich lokalnych zmian. Jeżeli nazwy lub fragmenty są inne, **nie nadpisuj ich w ciemno** — pokaż mi różnicę bez sekretów. Instrukcja nie zmienia kodu za Ciebie.

> **Bezpieczeństwo:** operacje PUT i DELETE zmieniają lub usuwają rzeczywiste rekordy w bazie wskazanej przez lokalny `.env`. Przykłady wykonujemy wyłącznie na lokalnej bazie rozwojowej i na nowym, demonstracyjnym rekordzie. Nigdy nie podawaj tu haseł ani zawartości `.env`. Publiczne wystawienie CRUD wymaga wcześniejszego zaprojektowania uwierzytelniania i autoryzacji.

## Spis punktów

1. **Zanim zaczniemy — potrzeba i miejsce tego etapu**
2. **Kontrakt: `GET`, `PUT`, `DELETE` i odpowiedzi**
3. **Przypomnienie: gdzie znajdują się dane i jak używamy ID?**
4. **Encja `Stock`: dodajemy sposób zmiany pól**
5. **Brak rekordu: własny wyjątek i odpowiedź 404**
6. **Serwis: odczyt jednego rekordu**
7. **Serwis: aktualizacja i konflikt symbolu**
8. **Serwis: usunięcie rekordu**
9. **Kontroler: podłączamy trzy ścieżki HTTP**
10. **Sprawdzenie ręczne w PowerShell**
11. **Testy jednostkowe serwisu**
12. **Typowe problemy, granice i powtórka**
13. **Mapa zmian w plikach**

---

## 1. Zanim zaczniemy — potrzeba i miejsce tego etapu

### Co mamy po etapie 04?

Nasza aplikacja umie przyjąć `POST /api/v1/stocks`, sprawdzić dane, zapisać akcję w Oracle i odesłać jej ID. Umie również zwrócić listę pod `GET /api/v1/stocks`. Każda zapisana akcja ma identyfikator `id` — techniczny numer rekordu w naszej bazie.

To dobry początek, ale lista i tworzenie nie zamykają całego CRUD-a. Gdy użytkownik widzi interesujący go rekord, potrzebuje sposobu, aby poprosić o jego szczegóły, poprawić dane albo go usunąć.

**CRUD** to skrót od czterech rodzajów operacji: *Create* — utworzenie, *Read* — odczyt, *Update* — aktualizacja i *Delete* — usunięcie. Poprzednio zrobiliśmy tworzenie oraz odczyt listy. Teraz dokładamy odczyt jednego rekordu, aktualizację i usuwanie.

### Czego potrzebujemy?

- **Identyfikatora w adresie**, aby wskazać konkretny rekord.
- **Repozytorium** do odnalezienia i usunięcia danych. Już mamy `StockRepository extends JpaRepository<Stock, Long>`, więc nie tworzymy go ponownie.
- **Sposobu zmiany encji** `Stock`, która w części 03 miała tylko gettery i konstruktor.
- **Serwisu**, który zdecyduje, co zrobić, gdy rekord istnieje albo nie istnieje.
- **Kontrolera**, który skojarzy metody HTTP i adresy z tymi operacjami.
- **Odpowiedzi 404**, gdy wskazane ID nie odpowiada żadnej akcji.

### Jak złożymy rozwiązanie i dlaczego w tej kolejności?

1. Ustalimy, co klient może wysłać i otrzymać — zanim napiszemy kod.
2. Dopiszemy do encji metodę zmiany pól. Bez niej serwis nie może w naszym modelu zaktualizować prywatnych pól.
3. Przygotujemy wyjątek „nie znaleziono” i handler. Serwis będzie mógł z niego skorzystać.
4. Dodamy metody serwisu: znajdź, zaktualizuj i usuń. Dopiero tutaj składamy reguły i repozytorium.
5. Na końcu dopiszemy mapowania kontrolera, które połączą HTTP z gotowym serwisem.
6. Sprawdzimy ręcznie cały przepływ i napiszemy testy decyzji serwisu.

To kolejność **pisania i rozumienia**. W działającym programie żądanie przechodzi najpierw przez kontroler, potem serwis i repozytorium.

### Mapa całej części

```text
GET /api/v1/stocks/42
 → kontroler odczytuje id = 42
 → serwis → repozytorium.findById(42)
 → znaleziono Stock → StockResponse → HTTP 200 + JSON
 → brak Stock → wyjątek → handler → HTTP 404 + ApiError

PUT /api/v1/stocks/42 + JSON z kompletem pól
 → kontroler: odczyt i walidacja
 → serwis: znajdź → normalizuj → sprawdź symbol → zmień → zapisz
 → HTTP 200 + aktualny StockResponse

DELETE /api/v1/stocks/42
 → kontroler → serwis: znajdź → usuń
 → HTTP 204 bez body
```

Liczba `42` jest wyłącznie przykładem. Do ręcznych prób użyjesz rzeczywistego ID nowego rekordu w swojej lokalnej bazie.

## 2. Kontrakt: `GET`, `PUT`, `DELETE` i odpowiedzi

### Co oznacza `{id}`?

W opisie ścieżki zapisujemy nawiasy klamrowe jako **miejsce na wartość**:

```text
/api/v1/stocks/{id}
```

Klient nie wysyła dosłownie `{id}`. Dla rekordu o ID `42` wysyła np. `/api/v1/stocks/42`. Spring odczyta ten fragment adresu i przekaże go metodzie kontrolera jako liczbę `Long`.

| Metoda i ścieżka | Działanie | Sukces | Typowe odmowy |
|---|---|---|---|
| `GET /api/v1/stocks/{id}` | Odczyt jednego rekordu | `200` i JSON | `404`, gdy ID nie istnieje |
| `PUT /api/v1/stocks/{id}` | Zastąpienie kompletu edytowalnych pól | `200` i aktualny JSON | `400`, `404`, `409` |
| `DELETE /api/v1/stocks/{id}` | Usunięcie | `204` bez body | `404`, gdy ID nie istnieje |

### Co dokładnie zmienia `PUT`?

W tym projekcie `PUT` wymaga **całego kompletu edytowalnych pól**: `symbol`, `name`, `price` i `currency`. Nie oznacza „zmień tylko pole, które wysłałem”. Wykorzystamy tę samą klasę `StockCreateRequest` i te same reguły walidacji co przy tworzeniu. Nazwa `CreateRequest` nie jest idealna dla edycji, ale pozwala na razie uniknąć powielania identycznych reguł. Później możemy świadomie zmienić nazwę DTO; nie jest to konieczne do działania.

```http
PUT /api/v1/stocks/42
Content-Type: application/json

{"symbol":"msft","name":"Microsoft","price":123.4500,"currency":"usd"}
```

`id` pochodzi z adresu, a nie z body. Serwis znormalizuje symbol i walutę oraz przytnie nazwę tak samo jak w etapie 04. To przykładowe dane, nie aktualna cena.

### Co oznacza `204 No Content`?

To status powodzenia informujący, że w odpowiedzi **nie ma treści body**. Nie zwracamy wtedy `null`, pustego JSON-a ani komunikatu „usunięto”. Klient sprawdza status HTTP.

**Uwaga o kolejności sprawdzeń:** walidacja body `PUT` zachodzi przed wejściem do metody kontrolera. Niepoprawne body może więc dać `400` nawet wtedy, gdy podane ID nie istnieje. Dla poprawnego body i nieistniejącego ID otrzymamy `404`.

## 3. Przypomnienie: gdzie znajdują się dane i jak używamy ID?

### Co już mamy?

W części 03 powstała tabela `STOCKS`, encja `Stock` i interfejs repozytorium. Przypomnijmy sobie ich role na jednym przykładzie:

```text
Oracle: wiersz w STOCKS z ID 42
    ↕ mapowanie JPA/Hibernate
Java: obiekt Stock z id = 42
    ↕ operacje przez repozytorium
Java: serwis pracuje na odnalezionym obiekcie
```

ID jest identyfikatorem **naszego rekordu**, a symbol jest nazwą papieru, np. `AAPL`. ID jest typu `Long` w encji i repozytorium. `findById(id)` dostarcza `JpaRepository` — nie trzeba osobno dopisywać go do interfejsu.

### Co zwraca `findById`?

Przykładowy fragment do czytania:

```java
Optional<Stock> result = stockRepository.findById(id);
```

`Optional<Stock>` oznacza, że wynik może zawierać obiekt `Stock` albo być pusty. Pusty wynik jest normalny: ktoś mógł podać ID, którego nie ma. Samo `Optional` nie odsyła statusu HTTP. W tym etapie serwis zamieni brak na nasz wyjątek, a handler — na `404`.

## 4. Encja `Stock`: dodajemy sposób zmiany pól

### Co mamy, czego brakuje i co teraz dopisujemy?

Klasa `Stock` z etapu 03 ma prywatne pola, konstruktor i gettery. Getter pozwala **odczytać** wartość, np. `stock.getName()`, ale nie zmienia nazwy. Serwis nie powinien bezpośrednio pisać `stock.name = ...`, bo `name` jest polem `private`.

Potrzebujemy więc jawnej metody, która zmieni cztery edytowalne pola. Nie zmienia ona `id`: aktualizujemy ten sam rekord, nie tworzymy nowego tylko po to, aby zmienić cenę.

### Krok w VS Code

Otwórz istniejący plik:

```text
backend/src/main/java/pl/stockpulse/stock/Stock.java
```

Nie twórz drugiej klasy `Stock` i nie usuwaj konstruktora bezargumentowego, adnotacji JPA ani getterów. **Wewnątrz klasy**, np. po publicznym konstruktorze, dopisz tę metodę:

```java
public void updateDetails(String symbol, String name, BigDecimal price, String currency) {
    this.symbol = symbol;
    this.name = name;
    this.price = price;
    this.currency = currency;
}
```

To **fragment istniejącego pliku**, nie pełna klasa. `BigDecimal` powinien być już zaimportowany z `java.math.BigDecimal` w kodzie z części 03.

### Czytamy nagłówek metody

| Część | Znaczenie |
|---|---|
| `public` | Serwis może wywołać metodę na obiekcie `Stock` |
| `void` | Metoda nie zwraca nowej wartości przez `return` |
| `updateDetails` | Nasza nazwa metody: aktualizuj szczegóły |
| `String symbol, ...` | Parametry — nowe wartości przekazane podczas wywołania |

W środku `this.symbol = symbol` znaczy: przypisz wartość parametru `symbol` do pola `symbol` **tego konkretnego obiektu**. `this` odróżnia pole od parametru o tej samej nazwie. Następne linie działają analogicznie.

### Co ta metoda robi, a czego nie robi?

Zmienia wartości w obiekcie Javy. **Sama nie wysyła odpowiedzi HTTP i nie jest kompletną walidacją.** W naszym serwisie wywołamy ją po odnalezieniu encji i przygotowaniu wartości. Następnie JPA wykona zapis w ramach transakcji. Wcześniejsze `@Valid` sprawdza body na granicy HTTP; inne wywołania tej metody nie są automatycznie walidowane.

Przykład do czytania:

```java
stock.updateDetails("MSFT", "Microsoft", new BigDecimal("123.4500"), "USD");
```

To wywołanie metody na konkretnym obiekcie `stock`. Sam przykład nie jest nowym plikiem i nie wysyła zapisu do bazy.

**Po tym kroku:** encja ma sposób zmiany pól. Nadal nie wiemy, co odpowiedzieć, gdy ID nie istnieje — przygotujemy to teraz.

## 5. Brak rekordu: własny wyjątek i odpowiedź 404

### Potrzeba: co jeśli repozytorium nic nie znajdzie?

Przy `GET`, `PUT` i `DELETE` klient może podać nieistniejące ID. Nie chcemy zwrócić pustego obiektu, który udaje prawdziwą akcję. Chcemy jasno powiedzieć: **nie znaleziono rekordu**. W kodzie użyjemy własnego wyjątku, a na granicy HTTP przełożymy go na `404`.

```text
findById → pusty Optional → StockNotFoundException → handler → HTTP 404
```

### 5.1. Tworzymy wyjątek

Utwórz nowy plik:

```text
backend/src/main/java/pl/stockpulse/stock/StockNotFoundException.java
```

Pełna zawartość pliku:

```java
package pl.stockpulse.stock;

public class StockNotFoundException extends RuntimeException {

    public StockNotFoundException() {
        super("Stock not found");
    }
}
```

### Jak czytać tę klasę?

- `package` określa pakiet. Plik leży obok pozostałych klas akcji.
- `public class StockNotFoundException` definiuje nowy typ; nazwa publicznej klasy odpowiada nazwie pliku.
- `extends RuntimeException` oznacza, że ten typ jest rodzajem wyjątku Javy.
- `public StockNotFoundException()` to konstruktor bez parametrów. Ma nazwę klasy i nie ma typu zwracanego.
- `super("Stock not found")` przekazuje tekst do konstruktora klasy nadrzędnej `RuntimeException`.

Przy `throw new StockNotFoundException()` Java tworzy i zgłasza obiekt wyjątku. To jeszcze nie jest odpowiedź 404 ani JSON. Tłumaczenie nastąpi w handlerze.

### 5.2. Dopisujemy obsługę wyjątku do istniejącego handlera

Otwórz:

```text
backend/src/main/java/pl/stockpulse/stock/StockExceptionHandler.java
```

**Wewnątrz istniejącej klasy**, obok metod dla duplikatu i walidacji, dodaj:

```java
@ExceptionHandler(StockNotFoundException.class)
public ResponseEntity<ApiError> handleNotFound(StockNotFoundException exception) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(new ApiError("STOCK_NOT_FOUND", "Stock not found"));
}
```

Nie usuwaj istniejących metod. `ExceptionHandler`, `ResponseEntity` i `HttpStatus` powinny być już zaimportowane z etapu 04. `StockNotFoundException` oraz `ApiError` są w tym samym pakiecie, dlatego nie potrzebują osobnego importu w tym pliku.

### Jak działa ten fragment?

1. `@ExceptionHandler(StockNotFoundException.class)` mówi Springowi, jakiego rodzaju wyjątek ma obsłużyć metoda.
2. `ResponseEntity<ApiError>` oznacza odpowiedź HTTP, której body jest obiektem `ApiError`.
3. `exception` to parametr z przechwyconym wyjątkiem. W tej wersji nie odczytujemy go — zwracamy stały, bezpieczny komunikat.
4. `HttpStatus.NOT_FOUND` odpowiada statusowi `404`.
5. `.body(new ApiError(...))` tworzy dane błędu; Spring przekształci je w JSON.

Przykładowa odpowiedź:

```http
HTTP/1.1 404 Not Found
Content-Type: application/json

{"code":"STOCK_NOT_FOUND","message":"Stock not found"}
```

**Po tym kroku:** potrafimy nazwać brak rekordu i opisać odpowiedź. Nikt jeszcze nie zgłasza wyjątku dla ID — zrobimy to w serwisie.

## 6. Serwis: odczyt jednego rekordu

### Co piszemy i dlaczego właśnie teraz?

Mamy `findById` z repozytorium oraz wyjątek `StockNotFoundException`. Potrzebujemy metody, która je połączy, a następnie zamieni znalezioną encję na DTO odpowiedzi. Kontroler nie powinien sam powielać tej decyzji przy każdej operacji.

### 6.1. Metoda pomocnicza `findStock`

Otwórz istniejący plik:

```text
backend/src/main/java/pl/stockpulse/stock/StockService.java
```

Wewnątrz klasy dopisz:

```java
private Stock findStock(Long id) {
    return stockRepository.findById(id)
            .orElseThrow(StockNotFoundException::new);
}
```

### Czytamy kod bardzo dokładnie

- `private` — metoda jest szczegółem pracy serwisu. Kontroler nie wywołuje jej bezpośrednio.
- `Stock` — jeśli metoda zakończy się normalnie, zwróci encję typu `Stock`.
- `findStock` — nazwa wybrana przez nas; nie jest to specjalna adnotacja Springa.
- `Long id` — parametr z identyfikatorem przekazanym przez wywołującego.
- `stockRepository.findById(id)` — zapytanie do repozytorium, dające `Optional<Stock>`.
- `.orElseThrow(StockNotFoundException::new)` — jeśli `Optional` zawiera obiekt, oddaj ten obiekt. Jeśli jest pusty, utwórz i zgłoś `StockNotFoundException`.
- `return` — przy znalezieniu zwróć encję do metody, która wywołała `findStock`.

`StockNotFoundException::new` jest referencją do konstruktora. W tym miejscu można o niej myśleć jak o instrukcji: „gdy wyniku brak, utwórz nowy taki wyjątek”. To nie tworzy wyjątku dla poprawnego wyniku.

Dla zrozumienia, podobna decyzja zapisana bardziej opisowo wyglądałaby tak:

```java
Optional<Stock> result = stockRepository.findById(id);
if (result.isEmpty()) {
    throw new StockNotFoundException();
}
return result.get();
```

To **fragment poglądowy**, nie dopisuj go do serwisu obok gotowej metody. Wymagałby importu `java.util.Optional`. `orElseThrow` pozwala tę samą decyzję zapisać zwięźlej.

### 6.2. Publiczna metoda odpowiedzi

Dopisz w tej samej klasie:

```java
public StockResponse getById(Long id) {
    Stock stock = findStock(id);
    return StockResponse.from(stock);
}
```

`public` pozwala kontrolerowi wywołać metodę. `StockResponse` jest typem zwracanego DTO. Najpierw `findStock(id)` zwraca encję albo zgłasza wyjątek. Jeśli zwróci encję, `StockResponse.from(stock)` tworzy odpowiedź. Serwis nie buduje tu JSON-a.

**Po tym kroku:** mamy logikę odczytu jednego rekordu, ale nie mamy jeszcze mapowania URL. Dodamy je w punkcie 9 po pozostałych metodach.

## 7. Serwis: aktualizacja i konflikt symbolu

### Potrzeba: jak zmienić właściwy rekord?

Klient wskazuje rekord przez ID i wysyła komplet nowych wartości. Serwis powinien znaleźć **ten sam** obiekt, ujednolicić dane, sprawdzić, czy nowy symbol nie należy do innego rekordu, a następnie zapisać zmiany. Nie chcemy odmówić sytuacji, w której klient pozostawia dotychczasowy symbol tej samej akcji.

### 7.1. Dodaj import transakcji

W górnej części istniejącego `StockService.java`, obok innych importów Springa, dopisz:

```java
import org.springframework.transaction.annotation.Transactional;
```

Import pozwala używać krótszej nazwy `@Transactional`. Sam import nie rozpoczyna transakcji.

### 7.2. Dopisz metodę aktualizacji

Wewnątrz `StockService` dodaj **nową metodę**, nie zastępując `create()` ani `getAll()`:

```java
@Transactional
public StockResponse update(Long id, StockCreateRequest request) {
    Stock stock = findStock(id);

    String symbol = request.symbol().toUpperCase(Locale.ROOT);
    String currency = request.currency().toUpperCase(Locale.ROOT);
    String name = request.name().strip();

    stockRepository.findBySymbol(symbol).ifPresent(existing -> {
        if (!existing.getId().equals(id)) {
            throw new StockAlreadyExistsException();
        }
    });

    stock.updateDetails(symbol, name, request.price(), currency);
    try {
        return StockResponse.from(stockRepository.saveAndFlush(stock));
    } catch (DataIntegrityViolationException exception) {
        if (isSymbolUniqueViolation(exception)) {
            throw new StockAlreadyExistsException();
        }
        throw exception;
    }
}
```

Metoda korzysta z istniejących importów `Locale` i `DataIntegrityViolationException` oraz z istniejącej prywatnej metody `isSymbolUniqueViolation(...)` z etapu 04. Nie tworzymy jej ponownie. Jeśli jej nie masz lub wygląda inaczej, pokaż mi swój kod przed kontynuacją.

### 7.3. Co robi `@Transactional`?

Transakcja to jednostka pracy z bazą. W tym przykładzie oznaczamy publiczną metodę serwisu `@Transactional`, aby Spring zarządzał transakcją obejmującą odnalezienie i zmianę encji, gdy metoda jest wywołana przez Springowego beana z zewnątrz, np. przez kontroler.

Typowy przebieg: Spring rozpoczyna transakcję → metoda wykonuje operacje → po normalnym zakończeniu Spring próbuje ją zatwierdzić; przy naszym niekontrolowanym wyjątku (`RuntimeException`) domyślnie wycofuje transakcję. Szczegółowe zachowanie może zależeć od konfiguracji. Bezpośrednie `new StockService(...)` w teście jednostkowym **nie uruchamia** mechanizmu transakcyjnego Springa.

`saveAndFlush` wymusza synchronizację zmian z bazą, ale **flush nie oznacza commit**. Jeśli pojawi się inny błąd już podczas późniejszego zatwierdzania transakcji, ten konkretny `catch` wewnątrz metody nie musi go przechwycić. Nie udajemy, że każdy błąd bazy staje się 409.

### 7.4. Czytamy metodę po kolei

#### Najpierw odnalezienie

```java
Stock stock = findStock(id);
```

Prawa strona wywołuje metodę z punktu 6. Jeśli ID istnieje, otrzymujemy encję do zmiennej `stock`. Jeśli nie istnieje, zgłaszany jest wyjątek i kolejne linie `update` nie wykonują się.

#### Potem normalizacja

```java
String symbol = request.symbol().toUpperCase(Locale.ROOT);
String currency = request.currency().toUpperCase(Locale.ROOT);
String name = request.name().strip();
```

To te same zasady co przy tworzeniu: symbol i waluta wielkimi literami z neutralnym `Locale.ROOT`, a nazwa bez białych znaków na początku i końcu. `request.price()` zwróci `BigDecimal`. Sama normalizacja nie jest walidacją HTTP — tę wykonuje `@Valid` w kontrolerze.

#### Sprawdzenie symbolu: co oznacza `ifPresent`?

```java
stockRepository.findBySymbol(symbol).ifPresent(existing -> {
    if (!existing.getId().equals(id)) {
        throw new StockAlreadyExistsException();
    }
});
```

1. `findBySymbol(symbol)` zwraca `Optional<Stock>`.
2. `.ifPresent(...)` wykona przekazaną czynność **tylko wtedy**, gdy w `Optional` znajduje się rekord. Jeśli wynik jest pusty, kod w środku nie wykona się.
3. `existing -> { ... }` to lambda: `existing` jest nazwą dla znalezionej encji w tej czynności.
4. `existing.getId().equals(id)` sprawdza, czy ID znalezionej encji jest równe ID aktualizowanego rekordu. Dla obiektów `Long` używamy `.equals`, by porównywać wartości, a nie referencje.
5. `!` odwraca wynik: „jeżeli ID **nie** jest takie samo, symbol należy do innego rekordu”. Wtedy zgłaszamy znany już wyjątek duplikatu.

Przykłady:

| Aktualizujemy | Znaleziony symbol | ID znalezionej akcji | Co robimy? |
|---|---|---|---|
| ID 42 | `AAPL` już jest przy ID 42 | 42 | Pozwalamy zachować symbol |
| ID 42 | `MSFT` jest przy ID 57 | 57 | Zgłaszamy konflikt |
| ID 42 | `DEMO2` nie istnieje | brak | Kontynuujemy |

ID `42` i `57` są tylko przykładem. W tej drodze zakładamy, że rekord odczytany z bazy ma niepuste ID.

#### Zmiana i zapis

`stock.updateDetails(...)` zmienia pola odnalezionej encji. `saveAndFlush(stock)` prosi o zapis i synchronizację w bieżącej transakcji; `StockResponse.from(...)` przygotowuje DTO. `try/catch` rozpoznaje wybrane naruszenie ograniczenia symbolu tak jak w `create()`. Jeżeli wyjątek nie pasuje do naszego rozpoznania, `throw exception` przekazuje go dalej.

Wstępne `findBySymbol` nie rezerwuje symbolu: baza nadal musi egzekwować `UNIQUE`. Nazwa ograniczenia i komunikat sterownika wpływają na rozpoznanie błędu; test z atrapą nie dowodzi, że rzeczywisty błąd Oracle zostanie prawidłowo rozpoznany w każdej sytuacji.

**Ograniczenie obecnego podejścia:** nie dodajemy blokady ani wersjonowania rekordu. Jednoczesne aktualizacje tego samego ID mogą się nadpisać; równoległe usuwanie i aktualizacja także wymagają osobnego zaprojektowania. Przy produkcyjnym użyciu potrzebne są odpowiednia strategia współbieżności oraz testy integracyjne.

## 8. Serwis: usunięcie rekordu

### Potrzeba: co ma zrobić metoda usuwająca?

Klient wskazuje ID. Chcemy odróżnić istniejący rekord od nieistniejącego, a następnie usunąć znalezioną encję. Nie zwracamy DTO, bo docelowy status `204` nie ma body.

W istniejącym `StockService.java` dopisz:

```java
@Transactional
public void delete(Long id) {
    Stock stock = findStock(id);
    stockRepository.delete(stock);
    stockRepository.flush();
}
```

### Czytamy każdą linię

- `@Transactional` — Spring zarządza transakcją przy wywołaniu przez beana.
- `public void delete(Long id)` — metoda dostępna dla kontrolera, przyjmująca ID i **niezwracająca wartości**. `void` nie oznacza statusu HTTP; status ustali kontroler.
- `Stock stock = findStock(id)` — odnajduje encję albo zgłasza `StockNotFoundException`.
- `stockRepository.delete(stock)` — zleca usunięcie encji.
- `stockRepository.flush()` — wymusza synchronizację oczekujących zmian z bazą w tej transakcji. Nie jest commitem; po normalnym zakończeniu Spring próbuje zatwierdzić transakcję.

W przypadku typowego pojedynczego żądania brak ID prowadzi do 404. Ta implementacja nie daje szczególnych gwarancji dla dwóch równoczesnych usunięć tego samego rekordu — te scenariusze zaprojektujemy osobno.

**Po tym kroku:** serwis ma wszystkie trzy operacje, ale klient nadal nie może ich wywołać po HTTP. Teraz połączymy je z kontrolerem.

## 9. Kontroler: podłączamy trzy ścieżki HTTP
TUTAJ
### Co mamy i czego jeszcze potrzeba?

Kontroler z etapu 04 ma `@RequestMapping("/api/v1/stocks")`, pole `stockService`, konstruktor oraz metody listy i tworzenia. Nie tworzymy drugiego kontrolera dla tej samej ścieżki. Dopiszemy trzy metody **wewnątrz istniejącej klasy**.

W pliku:

```text
backend/src/main/java/pl/stockpulse/stock/StockController.java
```

Dopisz brakujący import:

```java
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
```

`GetMapping`, `Valid`, `RequestBody`, `ResponseEntity` i pozostałe importy były już potrzebne w etapie 04. Jeśli w Twoim pliku któregoś brakuje, VS Code może pomóc dodać poprawny import. Nie duplikuj istniejących.

### 9.2. `GET` szczegółów

Dopisz metodę do klasy:

```java
@GetMapping("/{id}")
public StockResponse getById(@PathVariable("id") Long id) {
    return stockService.getById(id);
}
```

- `@GetMapping("/{id}")` dodaje fragment ścieżki do klasowego `/api/v1/stocks`. Razem daje `/api/v1/stocks/{id}` dla metody GET.
- `@PathVariable("id")` wiąże fragment adresu o nazwie `id` z parametrem Javy `Long id`.
- `stockService.getById(id)` przekazuje pracę do serwisu.
- DTO wraca do Springa i jest serializowane do JSON-a; typowy sukces to 200.

Dla `/api/v1/stocks/42` wartością parametru będzie liczba `42`. Jeśli ID nie istnieje, serwis zgłasza wyjątek, a handler tworzy 404. Jeśli fragment nie może zostać odczytany jako `Long`, Spring zwykle odpowiada błędem klienta 400, ale format tego błędu nie musi być naszym `ApiError` — nie dodaliśmy jeszcze obsługi wszystkich błędów konwersji.

### 9.3. `PUT` pełnej zmiany

Dopisz:

```java
@PutMapping("/{id}")
public StockResponse update(
        @PathVariable("id") Long id,
        @Valid @RequestBody StockCreateRequest request) {
    return stockService.update(id, request);
}
```

`@PutMapping` wybiera metodę HTTP PUT. Pierwszy parametr pochodzi z adresu; drugi z body JSON. `@Valid` uruchamia te same reguły DTO, które stosowaliśmy dla POST. Gdy dane przejdą walidację, kontroler przekazuje oba parametry do serwisu. Przy normalnym powodzeniu Spring zwróci 200 i JSON z `StockResponse`.

Zauważ, że `id` i `request` pochodzą z **dwóch miejsc**: ścieżki i body. W ten sposób klient nie decyduje o ID przez pole formularza.

### 9.4. `DELETE`

Dopisz:

```java
@DeleteMapping("/{id}")
public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
    stockService.delete(id);
    return ResponseEntity.noContent().build();
}
```

`@DeleteMapping` mapuje DELETE. `ResponseEntity<Void>` opisuje odpowiedź bez wartości body — `Void` jest typem użytym w generyku, a nie słowem kluczowym `void` z metody serwisu. `stockService.delete(id)` wykonuje operację; dopiero po jej normalnym zakończeniu `noContent().build()` tworzy odpowiedź `204` bez body. Jeśli serwis zgłosi wyjątek, linia `return` nie wykona się normalnie i Spring przejdzie do obsługi wyjątku.

## 10. Sprawdzenie ręczne w PowerShell

### Zanim wykonasz polecenia

1. Upewnij się, że korzystasz z **lokalnej bazy rozwojowej** i Oracle jest gotowy.
2. Uruchom backend z katalogu `backend`: `.\mvnw.cmd spring-boot:run`. Po zmianach kodu uruchom go ponownie.
3. Otwórz drugi terminal PowerShell na **tym samym komputerze**.
4. Poniżej tworzymy osobny rekord demonstracyjny i usuwamy tylko ID zwrócone przez ten POST. Nie wpisuj ID istniejących, ważnych danych.

### 10.1. Tworzymy rekord do ćwiczenia

```powershell
$symbol = 'T' + [Guid]::NewGuid().ToString('N').Substring(0, 10).ToUpper()
$createBody = @{
    symbol = $symbol
    name = 'Demo Company'
    price = 12.50
    currency = 'USD'
} | ConvertTo-Json

$created = Invoke-RestMethod -Uri 'http://localhost:8080/api/v1/stocks' `
    -Method Post -ContentType 'application/json' -Body $createBody
$id = $created.id
$created
$id
```

`[Guid]::NewGuid()` przygotowuje losowy identyfikator; bierzemy jego fragment, aby zmniejszyć ryzyko kolizji symbolu. `ConvertTo-Json` zamienia słownik na body. `Invoke-RestMethod` odczytuje JSON odpowiedzi do obiektu PowerShell, a `$created.id` pobiera otrzymany identyfikator.

**Zatrzymaj się, jeśli POST się nie powiedzie lub `$id` jest pusty.** Nie zgaduj numeru ani nie kontynuuj DELETE. Dalsze komendy odnoszą się do tego nowego rekordu.

### 10.2. Odczytujemy i zmieniamy

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/stocks/$id"

$updateBody = @{
    symbol = $symbol
    name = 'Updated Demo Company'
    price = 25.75
    currency = 'USD'
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/v1/stocks/$id" `
    -Method Put -ContentType 'application/json' -Body $updateBody
```

GET powinien pokazać utworzony rekord. PUT zwróci ten sam `id`, z nową nazwą i ceną. Pozostawiamy symbol tego samego rekordu — to sprawdza, że nie traktujemy go jako konfliktu z samym sobą. Przy niepoprawnym body PUT spodziewamy się 400; przy symbolu innego rekordu — 409.

### 10.3. Usuwamy tylko utworzony rekord

```powershell
$deleted = Invoke-WebRequest -Uri "http://localhost:8080/api/v1/stocks/$id" `
    -Method Delete -UseBasicParsing
$deleted.StatusCode
```

Oczekiwany status to `204`; odpowiedź nie ma body. Ponowny GET **tego samego ID** powinien dać 404. PowerShell może pokazać odpowiedź 404 jako wyjątek — to nie oznacza automatycznie błędu backendu.

```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/v1/stocks/$id" -UseBasicParsing
```

W pełnym zestawie ręcznych prób sprawdź też poprawne body dla nieistniejącego ID oraz symbol istniejącego innego rekordu, ale nie zmieniaj cudzych lub cennych danych. Automatyczne testy HTTP i rzeczywistego Oracle będą osobnym krokiem.

## 11. Testy jednostkowe serwisu

### Co sprawdzamy i dlaczego?

Ręczne żądanie przechodzi przez HTTP i bazę. Test jednostkowy poniżej sprawdza **decyzje serwisu** z atrapą repozytorium — nie potrzebuje działającego Oracle. Nie potwierdza transakcji Springa, walidacji `@Valid` ani faktycznych statusów HTTP.

### 11.1. Utwórz plik testu

W katalogu testów, nie w `src/main`:

```text
backend/src/test/java/pl/stockpulse/stock/StockDetailsServiceTest.java
```

Pełna zawartość:

```java
package pl.stockpulse.stock;

import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StockDetailsServiceTest {

    private final StockRepository repository = mock(StockRepository.class);
    private final StockService service = new StockService(repository);

    @Test
    void getByIdReturnsFoundStock() {
        Stock stock = mock(Stock.class);
        when(repository.findById(42L)).thenReturn(Optional.of(stock));
        when(stock.getId()).thenReturn(42L);
        when(stock.getSymbol()).thenReturn("AAPL");

        StockResponse result = service.getById(42L);

        assertEquals(42L, result.id());
        assertEquals("AAPL", result.symbol());
    }

    @Test
    void getByIdThrowsWhenMissing() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertThrows(StockNotFoundException.class, () -> service.getById(42L));
    }

    @Test
    void updateAllowsKeepingOwnSymbol() {
        Stock stock = mock(Stock.class);
        when(repository.findById(42L)).thenReturn(Optional.of(stock));
        when(repository.findBySymbol("AAPL")).thenReturn(Optional.of(stock));
        when(stock.getId()).thenReturn(42L);
        when(repository.saveAndFlush(stock)).thenReturn(stock);

        service.update(42L, new StockCreateRequest(
                "aapl", "  Apple Inc.  ", new BigDecimal("12.50"), "usd"));

        verify(stock).updateDetails("AAPL", "Apple Inc.", new BigDecimal("12.50"), "USD");
        verify(repository).saveAndFlush(stock);
    }

    @Test
    void updateRejectsSymbolOfAnotherStock() {
        Stock target = mock(Stock.class);
        Stock other = mock(Stock.class);
        when(repository.findById(42L)).thenReturn(Optional.of(target));
        when(repository.findBySymbol("MSFT")).thenReturn(Optional.of(other));
        when(other.getId()).thenReturn(57L);

        assertThrows(StockAlreadyExistsException.class, () -> service.update(42L,
                new StockCreateRequest("MSFT", "Example", new BigDecimal("12.50"), "USD")));
        verify(repository, never()).saveAndFlush(target);
    }

    @Test
    void deleteUsesFoundStock() {
        Stock stock = mock(Stock.class);
        when(repository.findById(42L)).thenReturn(Optional.of(stock));

        service.delete(42L);

        verify(repository).delete(stock);
        verify(repository).flush();
    }

    @Test
    void deleteThrowsWhenMissing() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertThrows(StockNotFoundException.class, () -> service.delete(42L));
        verify(repository, never()).flush();
    }
}
```

### 11.2. Czytamy test krok po kroku

`mock(StockRepository.class)` tworzy atrapę, która nie łączy się z bazą. `new StockService(repository)` przekazuje atrapę do konstruktora — tutaj tworzymy serwis sami, więc Spring nie otacza metod transakcją.

- `when(...).thenReturn(...)` ustala, co atrapa ma zwrócić dla konkretnego wywołania.
- `Optional.of(stock)` oznacza znaleziony rekord, `Optional.empty()` — brak.
- `assertEquals` porównuje wartość rzeczywistą z oczekiwaną.
- `assertThrows` sprawdza, czy wywołanie zgłasza dany typ wyjątku.
- `verify(stock).updateDetails(...)` sprawdza, jakie wartości serwis przekazał do encji.
- `verify(repository, never()).saveAndFlush(target)` sprawdza, że w razie konfliktu nie próbowano zapisać tej encji.

W pierwszym teście `Stock` jest atrapą; ustawiamy tylko gettery potrzebne do sprawdzanych asercji. To nie dowód, że Oracle poprawnie odczytuje wszystkie pola. Testy nie sprawdzają jeszcze prawdziwego SQL, statusów HTTP ani współbieżności.

### 11.3. Uruchomienie

W terminalu z katalogu `backend`:

```powershell
.\mvnw.cmd '-Dtest=StockDetailsServiceTest' test
```

Oczekujemy `BUILD SUCCESS`. Następnie uruchom pełny zestaw:

```powershell
.\mvnw.cmd test
```

Pełny zestaw może obejmować testy kontekstu i repozytorium, które potrzebują lokalnego Oracle. Jeśli pojawi się błąd, prześlij pierwszy istotny komunikat bez haseł i kluczy. Automatyczne testy kontrolera/HTTP oraz ograniczeń i współbieżności na **odizolowanym Oracle** pozostają kolejnym zadaniem — ręczne próby i atrapy ich nie zastępują.

## 12. Typowe problemy, granice i powtórka

### Diagnostyka

| Objaw | Co sprawdzić? |
|---|---|
| `Cannot resolve method updateDetails` | Czy metoda została dopisana **wewnątrz** klasy `Stock` i zapisana? |
| `Cannot resolve symbol Transactional` | Czy jest import `org.springframework.transaction.annotation.Transactional`? |
| `404` dla `GET /api/v1/stocks/42` | Czy rekord istnieje, kontroler został zmieniony, a backend uruchomiony ponownie? Sprawdź odpowiedź `code`. |
| `400` przy PUT | Sprawdź komplet pól i reguły DTO, zanim szukasz błędu w serwisie. |
| `409` dla własnego symbolu | Sprawdź porównanie `existing.getId().equals(id)` i rzeczywiste ID rekordów. |
| Błąd JUnit/Mockito | Czy test jest w `src/test/java`, a nie `src/main/java`? |
| Błąd Oracle lub Hibernate przy starcie | Sprawdź gotowość bazy i wcześniejszy kod `ORA-...`. Nie wysyłaj `.env` ani haseł. |

### Pytania do nauki

1. Dlaczego GET listy i GET szczegółów mogą mieć wspólny początek ścieżki, ale różne mapowania?
2. Co oznacza `Optional.empty()` i kto przełoży brak rekordu na 404?
3. Dlaczego `PUT` w tej aplikacji wymaga wszystkich edytowalnych pól?
4. Co oznacza `this.symbol = symbol` w encji?
5. Dlaczego własny symbol tej samej akcji nie powinien wywołać 409?
6. Co się stanie, jeśli serwis zgłosi wyjątek przed `return ResponseEntity.noContent()`?
7. Dlaczego test z `new StockService(repository)` nie potwierdza działania `@Transactional`?
8. Dlaczego `flush` i `commit` nie są tym samym?

### Odpowiedzi w skrócie

1. Szczegóły mają dodatkowy fragment `/{id}`; Spring dopasowuje metodę i ścieżkę.
2. To brak wartości. `findStock` zgłasza wyjątek, a handler zwraca 404.
3. Tak ustaliliśmy kontrakt pełnej zmiany; stosujemy DTO z wymaganymi polami.
4. Przypisuje parametr do pola konkretnego obiektu.
5. Konflikt dotyczy innego ID; ten sam rekord może zachować własny symbol.
6. Normalny `return` nie nastąpi; Spring może wybrać odpowiedni handler.
7. Serwis utworzony ręcznie nie jest wywoływany przez mechanizm Springa zarządzający transakcją.
8. Flush synchronizuje zmiany, commit zatwierdza transakcję.

### Kryteria ukończenia

- [ ] GET istniejącego ID zwraca 200, a nieistniejącego 404.
- [ ] PUT z poprawnym kompletem pól aktualizuje rekord, zachowuje ID i pozwala zachować własny symbol.
- [ ] PUT z błędnymi danymi zwraca 400, a z symbolem innego rekordu — 409.
- [ ] DELETE zwraca 204 bez body; późniejszy GET tego samego ID daje 404.
- [ ] Test jednostkowy i pełny zestaw testów przechodzą w odpowiednim środowisku.
- [ ] Rozumiem, że współbieżność i automatyczne testy HTTP/Oracle wymagają dalszej pracy.

### Co dalej?

Po ukończeniu tego kroku mamy podstawowy CRUD. Następną większą częścią będzie integracja z dostawcą danych: sprawdzimy aktualną dokumentację, przygotujemy klienta i ustalimy, jak startowa synchronizacja ma wpływać na ręcznie zmienione i usunięte rekordy. Nie zakładamy jeszcze, że dane w bazie są prawdziwymi notowaniami.

## 13. Mapa zmian w plikach

```text
backend/src/main/java/pl/stockpulse/stock/
├── Stock.java                    ← dopisujemy updateDetails(...)
├── StockNotFoundException.java   ← nowy, pełny plik w punkcie 5.1
├── StockExceptionHandler.java    ← dopisujemy handleNotFound(...)
├── StockService.java             ← import i metody findStock, getById, update, delete
└── StockController.java          ← importy i mapowania GET /{id}, PUT /{id}, DELETE /{id}

backend/src/test/java/pl/stockpulse/stock/
└── StockDetailsServiceTest.java  ← nowy, pełny plik w punkcie 11
```

Nie zmieniamy w tym etapie migracji `V1`, nie tworzymy drugiej tabeli ani drugiego repozytorium. Zachowujemy dotychczasowe `POST`, `GET` listy, DTO i obsługę błędów. Jeśli po dopisywaniu którejś metody masz wątpliwości, wklej **jeden plik bez sekretów** i przejdziemy przez niego razem linia po linii.