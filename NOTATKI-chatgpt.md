# 04b. StockService bez pośpiechu — jak czytać i samodzielnie budować serwis w Javie

## Na początek: to normalne, że jest tego dużo

W jednym pliku spotykasz naraz Javę, Springa, bazę danych, typy, listy i obsługę błędów. To dużo nowych rzeczy, nawet jeśli każda osobno jest niewielka. **Nie musisz rozumieć i zapamiętywać ich wszystkich za pierwszym razem.** Najpierw zrozumiemy cel metody i drogę danych, potem pojedyncze fragmenty, a najtrudniejszą część — rozpoznawanie błędu Oracle — potraktujemy jako osobny temat.

Ta notatka porządkuje i poprawia dostarczony materiał. Opiera się na kodzie `StockService` **zaproponowanym w punkcie 4.5 notatki 04**, a nie na założeniu, że mogę zobaczyć każdą zmianę w Twoim lokalnym VS Code. Jeśli Twój plik różni się od pełnej wersji na końcu, pokaż różnicę bez sekretów — omówimy ją razem.

**Korekty względem dostarczonego przykładu:** w naszym projekcie adres API ma wersję `/api/v1/stocks`, a cenę modelujemy jako `BigDecimal`, nie `Double`. To ważne: uczymy się kodu pasującego do ustalonego projektu, a nie przypadkowej wersji przykładowej.

## Charakter notatki

Materiał nadaje się do czytania i drukowania, także bez komputera. Nie jest poleceniem przepisywania działającego kodu. Krótkie bloki są **fragmentami do analizy**; pełny plik z etapu 04 znajduje się w punkcie 12. Dane i ceny są przykładowe, nie są aktualnymi notowaniami.

## Plan czytania

- **Poziom 1 — najważniejszy:** punkty 1–5: po co jest serwis, skąd ma repozytorium, co robi `getAll()`.
- **Poziom 2 — tworzenie akcji:** punkty 6–8: `create()`, normalizacja, `Optional` i zapis.
- **Poziom 3 — trudniejsza diagnostyka:** punkty 9–10: wyjątki, `try/catch` i szukanie przyczyny z Oracle.
- **Powtórka:** punkty 11–14: sposób samodzielnego myślenia, cały plik, ćwiczenia i krótka ściąga.

Nie musisz opanować poziomu 3, zanim przejdziesz do następnej lekcji. Najpierw wystarczy wiedzieć: **jeśli zapis wykryje konkretny duplikat, chcemy go rozpoznać; innych błędów nie wolno nazywać duplikatem**.

## Spis punktów

1. Co robi `StockService` i czego nie robi?
2. Mapa przepływu — od HTTP do bazy
3. Pakiet, importy i `@Service`
4. Repozytorium, pole, konstruktor i wstrzykiwanie zależności
5. `getAll()` — lista, pętla, stream i mapowanie
6. `create()` — dane wejściowe i normalizacja
7. Duplikat: `Optional`, `isPresent()` i `throw`
8. Encja, zapis i odpowiedź
9. `try`, `catch` i dwa żądania naraz
10. Rozpoznawanie wyjątku Oracle — wolno i krok po kroku
11. Jak samemu podejść do pisania serwisu?
12. Pełny `StockService` do porównania
13. Ćwiczenia i odpowiedzi
14. Ściąga i plan nauki

---

## 1. Co robi `StockService` i czego nie robi?

### Potrzeba

Chcemy, żeby aplikacja umiała pokazać zapisane akcje i przyjąć prośbę o dodanie kolejnej. Ale samo przyjęcie żądania HTTP nie wystarcza: należy przygotować dane, sprawdzić, czy symbol już istnieje, i zapisać rekord. Potrzebujemy miejsca, które **ułoży te czynności w odpowiedniej kolejności**.

Taką rolę w naszej propozycji pełni `StockService`. To zwykła klasa Javy, którą Spring zarządza jako komponentem. Słowo „serwis” nie oznacza tu osobnego serwera ani zewnętrznego API. To fragment backendu.

| Metoda | Pytanie, na które odpowiada | Co zwraca? |
|---|---|---|
| `getAll()` | Jakie akcje są zapisane? | Listę `StockResponse` |
| `create(request)` | Czy możemy dodać tę akcję i jaki jest wynik zapisu? | Jeden `StockResponse` lub wyjątek |

**Czego serwis tutaj nie robi?** Nie odbiera bezpośrednio żądania HTTP, nie ustawia statusu `201` lub `409`, nie zamienia sam wyniku na tekst JSON i nie zapisuje sekretów. W tym przykładzie korzysta z repozytorium zamiast samemu pisać SQL.

**Ważne ograniczenie:** walidacja `@Valid` z etapu 04 zachodzi na granicy kontrolera HTTP. Gdy ktoś wywoła `service.create(...)` bezpośrednio, same adnotacje DTO nie zostaną automatycznie sprawdzone. Normalizacja w serwisie to nie jest pełna walidacja wszystkich możliwych danych.

## 2. Mapa przepływu — od HTTP do bazy

### Pobranie listy

```text
Klient: GET /api/v1/stocks
  → StockController: odbiera HTTP
  → StockService.getAll(): organizuje odczyt i przekształcenie
  → StockRepository.findAll(): prosi o zapisane encje
  → JPA / Hibernate / JDBC → Oracle
  ← lista Stock
  → serwis tworzy listę StockResponse
  → kontroler / Spring: JSON + odpowiedź HTTP
```

### Dodanie akcji

```text
Klient: POST /api/v1/stocks + JSON
  → kontroler: odczyt body i @Valid
  → serwis: normalizacja i sprawdzenie symbolu
  → repozytorium: zapis Stock
  → Oracle: ograniczenia tabeli i zapis
  ← zapisana encja
  → serwis: StockResponse
  → kontroler: HTTP 201 + JSON
```

W tym obrazie `StockService` stoi **pomiędzy** kontrolerem a repozytorium. Przechowuje logikę wykonania zadania, a nie wszystkie szczegóły każdej warstwy. To popularny podział, ale nie jedyna możliwa architektura aplikacji.

## 3. Pakiet, importy i `@Service`

### Co chcemy osiągnąć?

Zanim napiszemy zachowanie, deklarujemy klasę i informujemy Javę oraz Springa, jakich typów potrzebujemy. Ten fragment nie wykonuje jeszcze zapytania do bazy.

```java
package pl.stockpulse.stock;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class StockService {
    // dalsza część klasy
}
```

To fragment do czytania, nie cały plik.

### `package` — gdzie znajduje się klasa?

`package pl.stockpulse.stock;` określa pakiet Javy. Grupuje on powiązane typy i pozwala rozróżnić klasy o podobnych nazwach. W naszym projekcie odpowiada mu katalog `backend/src/main/java/pl/stockpulse/stock`.

Pakiet nie jest adresem HTTP ani nazwą tabeli. `StockService`, `Stock`, `StockRepository` i DTO w tym samym pakiecie mogą korzystać z siebie bez osobnych importów tych klas.

### `import` — jakich nazw używamy?

`import java.util.List;` pozwala pisać `List<StockResponse>` zamiast pełnej nazwy `java.util.List<StockResponse>`. Import nie pobiera danych z sieci i nie tworzy obiektu.

| Import | Po co jest nam potrzebny? |
|---|---|
| `SQLException` | Typ wyjątku JDBC; w trudniejszym fragmencie sprawdzamy kod i komunikat przyczyny SQL |
| `List` | Typ listy elementów, np. `List<StockResponse>` |
| `Locale` | Pozwala jawnie wskazać zasady zamiany wielkości liter |
| `DataIntegrityViolationException` | Typ wyjątku Springa dla pewnych naruszeń integralności danych |
| `Service` | Adnotacja oznaczająca klasę jako komponent serwisowy |

### `@Service` — co robi Spring?

`@Service` oznacza klasę jako komponent, który Spring może wykryć podczas skanowania pakietów i którym może zarządzać. W naszym projekcie `pl.stockpulse.stock` jest podpakietem `pl.stockpulse`, więc znajduje się w domyślnym obszarze skanowania klasy startowej.

Spring przygotowuje obiekt — **bean** — i może przekazać go innym komponentom, np. kontrolerowi. `@Service` nie tworzy metod `getAll()` i `create()` za nas, nie łączy automatycznie dowolnej klasy z bazą i nie oznacza walidacji wejścia.

## 4. Repozytorium, pole, konstruktor i wstrzykiwanie zależności

### Potrzeba: serwis chce danych, ale sam nie jest bazą

Serwis ma pobrać i zapisać akcje. Potrzebuje więc współpracownika — `StockRepository`. Zamiast tworzyć go w środku metody, deklarujemy, że klasa go potrzebuje:

```java
private final StockRepository stockRepository;

public StockService(StockRepository stockRepository) {
    this.stockRepository = stockRepository;
}
```

### Najpierw pole

```java
private final StockRepository stockRepository;
```

| Element | Znaczenie |
|---|---|
| `private` | Pole jest dostępne bezpośrednio wewnątrz tej klasy, a nie jako publiczne pole dla innych klas |
| `final` | Po przypisaniu tego pola nie można przypisać mu innej referencji |
| `StockRepository` | Typ pola — rodzaj współpracownika |
| `stockRepository` | Nazwa, pod którą odwołujemy się do niego w klasie |

`final` nie oznacza, że repozytorium ani baza przestają się zmieniać. Oznacza tylko, że pole nie będzie później wskazywało innego obiektu.

### Potem konstruktor

```java
public StockService(StockRepository stockRepository) {
    this.stockRepository = stockRepository;
}
```

Konstruktor jest specjalnym elementem klasy używanym podczas tworzenia obiektu. Ma taką samą nazwę jak klasa i **nie ma typu zwracanego** — to nie zwykła metoda `void`. Oczekuje parametru `stockRepository` typu `StockRepository`.

W instrukcji `this.stockRepository = stockRepository;`:

- po lewej `this.stockRepository` oznacza **pole tego obiektu**;
- po prawej `stockRepository` oznacza **parametr konstruktora**;
- `=` przypisuje przekazaną referencję do pola.

### Kto przekazuje zależność?

W działającej aplikacji Spring wykrywa serwis, a Spring Data przygotowuje implementację interfejsu repozytorium. Spring widzi parametr konstruktora i przekazuje pasujący bean repozytorium. To **dependency injection**, po polsku wstrzykiwanie zależności.

Nie piszemy `new StockRepository()`: w naszym projekcie `StockRepository` jest interfejsem, a implementację dostarcza Spring Data. W teście można natomiast przekazać do konstruktora atrapę repozytorium, by sprawdzić logikę bez Oracle.

```text
Spring Data → repozytorium jako bean
                     ↓ przekazane do konstruktora
Spring → StockService → korzysta z metod repozytorium
```

To uproszczony schemat współpracy, nie obietnica, że każdy komponent powstaje w identycznej kolejności w każdej konfiguracji.

## 5. `getAll()` — lista, pętla, stream i mapowanie

### Cel i miejsce metody

Chcemy odczytać zapisane encje, zamienić każdą na DTO odpowiedzi i oddać listę do kontrolera. Serwis nie buduje tekstu JSON — robi to później Spring podczas obsługi HTTP.

```java
public List<StockResponse> getAll() {
    return stockRepository.findAll().stream()
            .map(StockResponse::from)
            .toList();
}
```

### Krok 1: nagłówek metody

`public` pozwala wywołać metodę z innych klas. `List<StockResponse>` oznacza, że wynik jest listą obiektów typu `StockResponse`. `getAll` to nazwa, a puste `()` oznacza brak parametrów. `return` oddaje wynik wywołującemu.

### Krok 2: `findAll()`

`stockRepository.findAll()` prosi repozytorium o wszystkie encje `Stock`. Metoda pochodzi z `JpaRepository`; nie pisaliśmy jej implementacji w interfejsie. Spring Data i Hibernate obsługują operację dostępu do bazy.

Dla wyobrażenia, nie jako dosłowna obietnica SQL generowanego w każdej konfiguracji:

```sql
SELECT * FROM stocks;
```

Wynikiem w Javie jest lista encji. Bez jawnego sortowania nie obiecujemy kolejności, a dla pustej tabeli otrzymamy pustą listę.

### Krok 3: jak wyglądałoby to bez strumienia?

Można najpierw pomyśleć o zwykłej pętli. Ten **równoważny poglądowo fragment** wymagałby importu `java.util.ArrayList` i umieszczenia wewnątrz metody:

```java
List<Stock> stocks = stockRepository.findAll();
List<StockResponse> responses = new ArrayList<>();

for (Stock stock : stocks) {
    StockResponse response = StockResponse.from(stock);
    responses.add(response);
}
return responses;
```

Czytamy: pobierz listę, przygotuj pustą listę wynikową, **dla każdej** encji wykonaj mapowanie, dodaj odpowiedź i na koniec zwróć listę. Taki zapis może być łatwiejszy do zrozumienia; nie jest „gorszą Javą” tylko dlatego, że jest dłuższy.

Różnica techniczna: pokazana lista `ArrayList` jest modyfikowalna, natomiast `Stream.toList()` zwraca listę niemodyfikowalną. Dla samego odczytu i zwrócenia wyników idea przekształcenia jest ta sama, ale nie są to identyczne listy we wszystkich zastosowaniach.

### Krok 4: `stream()`, `map()` i `toList()`

W oryginalnym kodzie:

1. `.stream()` tworzy strumień do przetwarzania elementów listy.
2. `.map(...)` opisuje, jak przekształcić **każdy** `Stock` w `StockResponse`.
3. `.toList()` zbiera przekształcone wyniki do listy. To operacja końcowa uruchamiająca przetwarzanie strumienia.

Dla dwóch encji:

```text
[Stock AAPL, Stock MSFT]
  → mapowanie każdego elementu
[StockResponse AAPL, StockResponse MSFT]
```

Dla pustej listy nie ma elementów do mapowania i wynikiem jest pusta lista.

### Co znaczy `StockResponse::from`?

To **referencja do metody**. W tym miejscu przekazujemy sposób przekształcenia jednego `Stock` w `StockResponse`. Można ją zapisać równoważnie w tym konkretnym wyrażeniu:

```java
.map(stock -> StockResponse.from(stock))
```

`stock -> ...` to lambda: dla elementu nazwanego tu `stock` wykonaj wyrażenie po strzałce. Samo `StockResponse.from(stock)` tworzy DTO z encji. Jeśli składnia `::` jest na razie nieczytelna, najpierw myśl o wersji z pętlą i dopiero potem wróć do skrótu.

## 6. `create()` — dane wejściowe i normalizacja

### Potrzeba i miejsce w przepływie

W żądaniu POST klient podaje dane nowej akcji. Kontroler odczytuje JSON i uruchamia walidację DTO. Jeśli dane są poprawne, przekazuje obiekt do metody:

```java
public StockResponse create(StockCreateRequest request) {
    // dalsze czynności w kolejnych punktach
}
```

Typ `StockCreateRequest` opisuje to, co metoda otrzymuje; `request` to nazwa parametru. `StockResponse` przed nazwą metody oznacza typ wyniku. Gdy metoda zgłosi wyjątek, nie zwraca poprawnego wyniku — zwykły przebieg zostaje przerwany.

### Dane przykładowe

```json
{"symbol":"aapl","name":"  Apple Inc.  ","price":180.25,"currency":"usd"}
```

Po odczycie w Javie `request` jest obiektem rekordu, nie surowym tekstem JSON. `request.symbol()`, `request.name()`, `request.price()` i `request.currency()` to metody dostępu wygenerowane dla `record`. Dlatego mają nawiasy `()`.

### Po co normalizacja?

Chcemy używać jednej postaci identyfikatora przy zapisie i wyszukiwaniu. `aapl` i `AAPL` wyglądają inaczej jako tekst, ale w naszym API nowy symbol chcemy zapisywać wielkimi literami.

```java
String symbol = request.symbol().toUpperCase(Locale.ROOT);
String currency = request.currency().toUpperCase(Locale.ROOT);
String name = request.name().strip();
```

Przy pierwszej linijce: odczytaj `request.symbol()` → zamień litery na wielkie → zapisz wynik w zmiennej `symbol` typu `String`. `Locale.ROOT` uniezależnia tę operację od domyślnego języka komputera. Ta decyzja ma sens dla naszych ograniczonych do ASCII symboli i kodów walut; nie jest ogólną metodą porównywania każdego tekstu w każdym języku.

`strip()` usuwa białe znaki z początku i końca nazwy, a nie spacje między słowami. String jest niemutowalny: operacje zwracają wynik, nie zmieniają pola wewnątrz rekordu `request`.

| Dane z DTO | Wartość używana dalej |
|---|---|
| `aapl` | `AAPL` |
| `usd` | `USD` |
| `  Apple Inc.  ` | `Apple Inc.` |

**Granice:** według reguł etapu 04 symbol ze spacjami, np. `" aapl "`, zostanie odrzucony przez walidację HTTP przed wywołaniem serwisu; nie jest tutaj przycinany. Stare wiersze zapisane wcześniej małymi literami nie są automatycznie zmieniane. Różnice kolacji i normalizacji w bazie wymagają dalszego zaprojektowania.

## 7. Duplikat: `Optional`, `isPresent()` i `throw`

### Potrzeba

Nie chcemy dodać drugiego rekordu o tym samym znormalizowanym symbolu. Najpierw pytamy repozytorium, czy już istnieje:

```java
if (stockRepository.findBySymbol(symbol).isPresent()) {
    throw new StockAlreadyExistsException();
}
```

### Jak czytać łańcuch wywołań?

1. `stockRepository.findBySymbol(symbol)` wywołuje metodę repozytorium z wartością, np. `"AAPL"`.
2. Metoda zwraca `Optional<Stock>`: pojemnik, który zawiera znalezioną encję albo jest pusty.
3. `.isPresent()` zwraca `true`, jeśli wartość jest obecna, albo `false`, jeśli nie ma wyniku.
4. `if (...)` wykonuje kod w klamrach tylko wtedy, gdy wynik jest `true`.

`Optional` pomaga jawnie pokazać brak wyniku. Nie jest komunikatem HTTP i sam nie decyduje, czy klient dostanie 404 lub 409.

### Co robi `throw`?

`new StockAlreadyExistsException()` tworzy obiekt wyjątku. `throw` go zgłasza. Zwykły przepływ metody zostaje przerwany: nie dochodzimy do `new Stock(...)` i zapisu. Przy obsłudze HTTP Spring może przekazać ten wyjątek do naszego `@RestControllerAdvice`, który przygotuje odpowiedź 409.

### Dlaczego samo sprawdzenie nie wystarcza?

Dwa równoczesne żądania mogą zobaczyć, że symbolu jeszcze nie ma, a następnie oba próbować go zapisać. Dlatego oprócz sprawdzenia potrzebujemy ograniczenia `UNIQUE` w Oracle. Baza rozstrzygnie konflikt przy zapisie; omówimy jego obsługę w punkcie 9.

## 8. Encja, zapis i odpowiedź

### Najpierw obiekt, potem baza

Jeśli wstępne sprawdzenie nie znalazło symbolu, serwis tworzy encję:

```java
Stock stock = new Stock(symbol, name, request.price(), currency);
```

`new Stock(...)` wywołuje konstruktor klasy `Stock` z części 03. Obiekt znajduje się w pamięci Javy. **Samo `new` nie zapisuje wiersza** w Oracle. `request.price()` zwraca `BigDecimal` z DTO; nie zmieniamy ceny na `Double`.

### Następnie zapis i mapowanie

Fragment z metody `create()`:

```java
return StockResponse.from(stockRepository.saveAndFlush(stock));
```

Aby to przeczytać, zacznij od środka:

1. `stockRepository.saveAndFlush(stock)` przekazuje encję repozytorium. JPA wykonuje operację zapisu, a `flush` wymusza synchronizację oczekujących zmian z bazą.
2. Metoda repozytorium zwraca encję. `StockResponse.from(...)` tworzy z niej osobne DTO odpowiedzi.
3. `return` oddaje DTO metodzie wywołującej serwis, np. kontrolerowi.

**Flush nie jest commitem.** Przy aktualnym przykładzie bez zewnętrznej transakcji metoda repozytorium zarządza własną transakcją. Jeśli w przyszłości dodamy transakcję obejmującą cały serwis, moment zatwierdzenia i obsługę błędów należy ponownie przeanalizować. Nie uogólniamy tego zachowania na każdą konfigurację.

### Dlaczego zwracamy `StockResponse`, a nie `Stock`?

`Stock` jest encją do pracy z bazą. `StockResponse` jest obiektem zawierającym pola wybrane dla klienta. Nawet jeśli teraz wyglądają podobnie, w przyszłości encja może mieć dane techniczne, których nie chcemy zwracać w API. Kontroler zwróci DTO, a Spring przekształci je w JSON.

## 9. `try`, `catch` i dwa żądania naraz

### Potrzeba: zapis może się nie udać mimo wstępnego sprawdzenia

```text
A pyta: czy AAPL istnieje? → nie
B pyta: czy AAPL istnieje? → nie
A zapisuje AAPL → sukces
B próbuje zapisać AAPL → ograniczenie UNIQUE odrzuca zapis
```

Sprawdzenie przed zapisem jest przydatne, ale nie rezerwuje symbolu. Ograniczenie w bazie chroni dane w sytuacji wyścigu. Musimy jednak odróżnić naruszenie tego konkretnego ograniczenia od innych problemów.

### Kod z serwisu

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

**Uwaga na zakres:** `try` obejmuje tutaj zapis i mapowanie odpowiedzi. Wcześniejsze `findBySymbol(...)` oraz tworzenie encji są poza tym blokiem. Zapisany kod nie przechwytuje wszystkich możliwych problemów bazy ani wszystkich wyjątków w metodzie.

### Czytamy krok po kroku

- `try { ... }` mówi: wykonaj ten blok; jeśli powstanie pasujący wyjątek, można go obsłużyć w `catch`.
- `catch (DataIntegrityViolationException exception)` przechwytuje wybrany typ wyjątku i udostępnia go pod nazwą `exception`. Nie przechwytuje dowolnego wyjątku, np. każdej awarii połączenia.
- `isSymbolUniqueViolation(exception)` pyta metodę pomocniczą, czy błąd wygląda jak naruszenie naszego ograniczenia symbolu.
- Jeśli odpowiedź to `true`, zgłaszamy własny `StockAlreadyExistsException`.
- Jeśli nie, `throw exception;` przekazuje oryginalny błąd dalej. Nie mówimy klientowi, że symbol istnieje, jeśli przyczyna może być zupełnie inna.

Wyjątek podczas zapisu nie przechodzi do normalnego `return` z DTO. Handler HTTP opisany w notatce 04 zajmuje się wybranymi wyjątkami na granicy kontrolera.

## 10. Rozpoznawanie wyjątku Oracle — wolno i krok po kroku

### Najpierw sens, dopiero potem składnia

Metoda pomocnicza próbuje odpowiedzieć na jedno pytanie: **czy w łańcuchu przyczyn jest wyjątek SQL Oracle z kodem 1 i nazwą naszego ograniczenia `UK_STOCKS_SYMBOL`?**

To techniczny i zależny od konkretnego sterownika fragment. Jeśli go nie zrozumiesz od razu, wróć do prostego obrazu: `true` → klasyfikujemy jako znany duplikat; `false` → nie mamy wystarczającej pewności i przekazujemy błąd dalej.

```java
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
```

### Nagłówek: `private boolean ...`

- `private` — metoda jest pomocnicza i wywoływana wewnątrz klasy `StockService`.
- `boolean` — zwraca `true` albo `false`.
- `isSymbolUniqueViolation` — nazwa czytana jako pytanie: „czy to naruszenie unikalności symbolu?”.
- `Throwable error` — parametr otrzymujący obiekt błędu. `Throwable` jest typem bazowym dla `Exception` i `Error` w hierarchii Javy; tutaj przekazujemy złapany wyjątek.

### Pętla `for`: przechodzimy przez przyczyny

```java
for (Throwable cause = error; cause != null; cause = cause.getCause()) {
    // sprawdzamy bieżącą przyczynę
}
```

Klasyczna pętla `for` ma trzy części:

| Część | Ten kod | Sens |
|---|---|---|
| Początek | `Throwable cause = error` | zaczynamy od przekazanego błędu |
| Warunek | `cause != null` | działamy, dopóki mamy obiekt przyczyny |
| Aktualizacja | `cause = cause.getCause()` | przechodzimy do następnej przyczyny |

Wyjątki mogą być opakowane: zewnętrzny wyjątek Springa może mieć przyczynę pochodzącą z niższej warstwy. Możliwy **poglądowy** obraz:

```text
DataIntegrityViolationException
  → przyczyna z warstwy Hibernate
  → SQLException z kodem i komunikatem Oracle
  → null: brak dalszej przyczyny
```

Dokładne klasy i kolejność zależą od wersji i sytuacji. `getCause()` sprawdza łańcuch przyczyn; ten kod **nie przegląda osobnego łańcucha `SQLException.getNextException()`** i nie gwarantuje znalezienia każdego możliwego błędu sterownika.

### `instanceof` i zmienna `sqlException`

```java
cause instanceof SQLException sqlException
```

Ta konstrukcja pyta, czy bieżący obiekt jest typu `SQLException`. Jeśli tak, Java udostępnia go jako zmienną `sqlException` tego typu w odpowiednim zakresie. Możemy wtedy wywołać `getErrorCode()` i `getMessage()`. To nowoczesna składnia sprawdzania typu — bez konieczności osobnego ręcznego rzutowania.

### `&&` — wszystkie warunki muszą pasować

Warunek po kolei sprawdza:

1. Czy `cause` jest `SQLException`?
2. Czy `getErrorCode() == 1`? Oracle używa kodu 1 dla `ORA-00001`, naruszenia unikalności.
3. Czy `getMessage() != null`? Jeśli komunikatu nie ma, nie można bezpiecznie wywołać na nim `toUpperCase`.
4. Czy komunikat po zamianie na wielkie litery zawiera `UK_STOCKS_SYMBOL`? Kod `1` sam w sobie może dotyczyć innego ograniczenia unikalności.

`&&` działa z krótkim spięciem: jeśli wcześniejszy warunek jest `false`, dalszy nie musi być sprawdzany. Dlatego przy `null` nie dochodzimy do wywołania `toUpperCase` na brakującym komunikacie.

### `return true` i `return false`

`return true` kończy metodę od razu, gdy znajdziemy pasującą przyczynę. `return false` znajduje się po pętli: oznacza, że **ten algorytm nie znalazł rozpoznawalnego dopasowania**, a nie że w rzeczywistości na pewno nie było żadnego problemu z unikalnością.

| Informacja w sprawdzonym łańcuchu przyczyn | Wynik tej metody |
|---|---|
| `SQLException`, kod 1 i komunikat zawiera `UK_STOCKS_SYMBOL` | `true` |
| Kod 1, ale nazwa innego ograniczenia | `false` |
| Inny kod, `null` komunikatu albo brak `SQLException` | `false` |

**Ograniczenie techniczne:** wykrywanie na podstawie tekstu komunikatu zależy od tego, co rzeczywiście udostępni Oracle i sterownik. Jednostkowy test ze sztucznym `SQLException` sprawdza tylko logikę naszej metody, nie rzeczywistą treść błędu Oracle ani równoczesny zapis. Jeśli komunikat nie zawiera nazwy ograniczenia lub jest poza przeszukiwanym łańcuchem, kod przekaże błąd dalej zamiast zwrócić fałszywy 409. Rzeczywistą ścieżkę trzeba sprawdzić testem integracyjnym na odizolowanej bazie.

## 11. Jak samemu podejść do pisania serwisu?

Nie zaczynaj od zapamiętania `stream()`, `try/catch` i wyjątków Oracle. Najpierw zapisz **słowami**, co aplikacja ma zrobić. Dopiero potem szukaj składni potrzebnej w danym kroku.

### Przykład zadania: dodaj akcję

1. **Jakie dane dostaję?** DTO z symbolem, nazwą, ceną i walutą.
2. **Co ma dostać kod wywołujący?** DTO zapisanej akcji albo informację o problemie.
3. **Kto sprawdza format wejścia?** W naszej drodze HTTP: DTO + `@Valid` w kontrolerze. Bezpośrednie wywołania serwisu to osobna kwestia.
4. **Jakie reguły stosuję?** Ujednolicenie symbolu i waluty oraz przycięcie nazwy.
5. **Jaką informację muszę odczytać?** Czy dany symbol już istnieje — potrzebne repozytorium.
6. **Co tworzę?** Encję `Stock`, którą mogę przekazać do zapisu.
7. **Co zwracam?** Po zapisie mapuję encję na `StockResponse`.
8. **Co może się nie udać?** Rozpoznany duplikat i inne błędy bazy wymagają różnych reakcji.
9. **Jak to sprawdzę?** Najpierw prosty test decyzji serwisu, później test współpracy z prawdziwą bazą i test HTTP.

To nie jest uniwersalna recepta na każdy projekt. Np. walidacja biznesowa, granica transakcji i rodzaje odpowiedzi zależą od zadania. Dobry nawyk to zapytać: **jakie założenie ten kod robi i kto je gwarantuje?**

## 12. Pełny `StockService` do porównania

To cały plik **zaproponowany w notatce 04**, nie dodatkowy fragment do dopisywania do już istniejącej klasy. Jego poprawne działanie zakłada typy i konfigurację z etapów 03–04.

**`backend/src/main/java/pl/stockpulse/stock/StockService.java`:**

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

## 13. Ćwiczenia i odpowiedzi

### Ćwiczenie 1 — odczyt listy

**Pytanie:** Baza zwraca dwie encje. Co robi `getAll()` i kto zamienia wynik na JSON?

**Odpowiedź:** Serwis mapuje każdą encję `Stock` na `StockResponse` i zwraca listę DTO. Spring serializuje wynik do JSON podczas tworzenia odpowiedzi HTTP. Serwis nie tworzy ręcznie tekstu JSON.

### Ćwiczenie 2 — odczyt `if`

**Pytanie:** Co się stanie, jeżeli `findBySymbol("AAPL")` zwróci niepusty `Optional`?

**Odpowiedź:** `isPresent()` zwróci `true`, więc serwis zgłosi `StockAlreadyExistsException`. Nie dojdzie do tworzenia i zapisu nowej encji w tej metodzie.

### Ćwiczenie 3 — kod błędu

**Pytanie:** W przyczynie jest kod Oracle `1`, ale komunikat wskazuje inne ograniczenie. Czy nasza metoda pomocnicza zwróci `true`?

**Odpowiedź:** Nie, ponieważ wymaga także nazwy `UK_STOCKS_SYMBOL`. Oryginalny wyjątek zostanie przekazany dalej, zamiast błędnie nazwać go konfliktem symbolu.

### Ćwiczenie 4 — granica walidacji

**Pytanie:** Czy samo wykonanie `new StockCreateRequest(...)` w teście automatycznie uruchomi `@Valid` z kontrolera?

**Odpowiedź:** Nie. Adnotacje opisują reguły, a w naszej drodze HTTP Spring uruchamia walidację przez `@Valid`. Bezpośrednie wywołanie wymaga osobnej strategii walidacji.

### Ćwiczenie 5 — flush

**Pytanie:** Czy `flush` i `commit` znaczą to samo?

**Odpowiedź:** Nie. Flush synchronizuje oczekujące zmiany z bazą; commit zatwierdza transakcję. Dokładny moment zatwierdzenia zależy od granicy transakcji.

## 14. Ściąga i plan nauki

| Konstrukcja | Co oznacza w tym pliku? |
|---|---|
| `@Service` | Spring może wykryć i zarządzać klasą serwisową |
| `private final` | Prywatne pole, którego referencji nie przypisujemy ponownie |
| konstruktor | Otrzymuje repozytorium potrzebne serwisowi |
| `this.x = x` | Przypisuje parametr do pola bieżącego obiektu |
| `List<T>` | Lista elementów typu `T` |
| `Optional<T>` | Wynik może zawierać wartość typu `T` albo być pusty |
| `stream().map(...).toList()` | Przekształcenie elementów i zebranie wyników |
| `::` | Referencja do metody, tutaj sposób podania mappera |
| `new` | Tworzy obiekt Javy; samo nie zapisuje go w bazie |
| `if`, `boolean` | Decyzja na podstawie `true` lub `false` |
| `throw` | Zgłasza wyjątek i przerywa normalny przebieg |
| `try` / `catch` | Pozwala obsłużyć wybrany wyjątek z określonego bloku |
| `getCause()` | Przechodzi do przyczyny wyjątku, jeśli istnieje |
| `instanceof` | Sprawdza typ obiektu; tutaj pozwala też użyć zmiennej `sqlException` |
| `&&` | Logiczne „oraz”, z krótkim spięciem |
| `return` | Zwraca wynik i kończy wykonywanie metody |

### Jak uczyć się tego etapami?

1. **Pierwsza lektura:** bez kodowania prześledź mapę z punktu 2 i powiedz własnymi słowami, czym serwis różni się od kontrolera i repozytorium.
2. **Druga lektura:** przepisz na kartce `getAll()` jako pięć czynności po polsku. Dopiero potem porównaj pętlę i `stream`.
3. **Trzecia lektura:** przejdź przez udane `create()` z przykładowym JSON-em. Zanotuj wartości `symbol`, `name` i `currency` po normalizacji.
4. **Czwarta lektura:** opowiedz, co się zmienia, gdy symbol już istnieje. Nie musisz jeszcze znać na pamięć analizy `SQLException`.
5. **Na koniec:** wróć do punktu 10 i prześledź pętlę `for` dla dwóch przykładowych przyczyn. Możemy omówić ją razem na konkretnym fragmencie, bez skakania do następnego etapu.

Jeżeli czegoś nie rozumiesz, najlepiej zatrzymać się na **jednym fragmencie** i zapytać: „co jest na wejściu, co robi ta linia i co wychodzi?”. To wystarczy, żeby krok po kroku zbudować zrozumienie całości.