# 06. Pierwsze prawdziwe notowania — zewnętrzne API i zapis przy starcie

## Charakter tej notatki

To instrukcja **krok po kroku do czytania, nauki i wydrukowania**. Najpierw zrozumiemy, co już działa i czego potrzebujemy. Następnie będziemy tworzyć kolejne pliki w kolejności ich wykorzystania. Przy każdym pliku jest pełny kod oraz wyjaśnienie: co przyjmuje, co zwraca, jak czytać najważniejsze linie i co dzieje się dalej.

Nie musisz pisać kodu podczas pierwszego czytania. Kod w tej notatce jest propozycją do samodzielnego wykonania, a nie zmianą, którą już wprowadziłem do aplikacji. **Nie wysyłaj nikomu zawartości `.env` ani klucza API.**

### Gdzie jesteśmy w planie?

Notatka **05** dotyczyła szczegółów, edycji i usuwania akcji. Teraz notatka **06** realizuje etap planu nazwany „dostawca i synchronizacja przy starcie”. To nie jest jeszcze etap frontendu.

Punktem odniesienia jest ostatni widoczny kod w repozytorium `main`: Java 25, Spring Boot 4.1.2, Oracle, `Stock`, `StockRepository` oraz CRUD. Widziałem tam metodę `Stock.updateDetails(...)` i `findBySymbol(...)`. Jeśli Twoje lokalne pliki różnią się od opisanych, nie nadpisuj ich w ciemno — pokaż mi odpowiedni fragment bez sekretów.

### Ważne zanim zaczniemy

- Darmowy plan dostawcy ma limity i może się zmienić. **Jeden start włączonej synchronizacji to maksymalnie trzy zapytania.** Każdy restart aplikacji ponawia próbę. Nie wykonuj bez potrzeby wielu restartów z prawdziwym kluczem.
- Alpha Vantage może zwracać opóźnione lub nieaktualne dane. Aplikacja nie jest źródłem porad inwestycyjnych. Sprawdź aktualne [warunki i limity dostawcy](https://www.alphavantage.co/support/) oraz [dokumentację API](https://www.alphavantage.co/documentation/).
- Nie podajemy fikcyjnej ceny jako rzeczywistego notowania. Gdy nie otrzymamy poprawnej ceny, **nie zmieniamy rekordu tego symbolu**.
- Testy nie mogą zużywać prawdziwego limitu ani zapisywać danych w cennej bazie. Wyłączymy startową synchronizację w istniejących testach kontekstu i napiszemy testy z atrapami.

## Spis punktów

1. Zanim zaczniemy — po co nam zewnętrzny dostawca?
2. Kontrakt i decyzje: co pobieramy, a czego nie wiemy?
3. Konfiguracja klucza i bezpieczne uruchamianie testów
4. `QuoteException`: jak nazywamy problem pobrania?
5. `StockQuoteClient`: umowa z dostawcą, niezależna od jego szczegółów
6. `AlphaVantageQuoteClient`: żądanie HTTP i odczyt odpowiedzi
7. `StockSynchronizationService`: zapis albo aktualizacja w Oracle
8. `StockSyncRunner`: uruchomienie synchronizacji przy starcie
9. Co dzieje się podczas sukcesu, limitu i błędu?
10. Testy jednostkowe bez prawdziwej sieci
11. Bezpieczne pierwsze uruchomienie i weryfikacja
12. Diagnostyka, ograniczenia i pytania do nauki
13. Mapa plików i lista kontrolna

---

## 1. Zanim zaczniemy — po co nam zewnętrzny dostawca?

### Co mamy po etapie 05?

Aplikacja ma własne API. Użytkownik może ręcznie dodać akcję, obejrzeć listę i szczegóły, zmienić rekord oraz go usunąć. Te dane zapisujemy w Oracle dzięki encji `Stock` i repozytorium `StockRepository`.

Ale skąd pochodzą wartości pól, np. cena? **Na razie wpisujemy je ręcznie.** Sama baza danych nie zna aktualnej ceny akcji, a `StockRepository` nie pyta giełdy o notowania. Potrzebujemy programu zewnętrznego — dostawcy API — który odpowie na nasze żądanie danymi rynkowymi.

### Jaka potrzeba prowadzi do poszczególnych plików?

1. Musimy wysłać żądanie do dostawcy i bezpiecznie użyć klucza — potrzebna jest konfiguracja.
2. Reszta aplikacji nie powinna zależeć od dziwnych nazw pól dostawcy — przygotujemy mały interfejs i obiekt wyniku.
3. Potrzebujemy klasy, która wykona HTTP i przetłumaczy odpowiedź dostawcy na nasz obiekt — to klient Alpha Vantage.
4. Otrzymanie ceny nie zapisuje jej automatycznie w Oracle — serwis synchronizacji połączy wynik z repozytorium.
5. Chcemy uruchomić ten proces przy starcie — potrzebny będzie `ApplicationRunner`.
6. Musimy sprawdzić różne wyniki bez prawdziwej sieci — przygotujemy testy.

### Jak samodzielnie wymyślić plan takiego zadania?

To najważniejsze pytanie tej notatki. Nie zaczynamy od myśli: „muszę napisać `QuoteException`, potem interfejs”. **Nazwy klas nie wynikają automatycznie z treści zadania.** Wymyślamy je dopiero wtedy, gdy rozbijemy zadanie na potrzeby i zdecydujemy, które odpowiedzialności chcemy od siebie oddzielić.

Zróbmy to teraz na naszym przykładzie. Mentor mówi w uproszczeniu: „przy starcie pobierz ceny kilku akcji i zapisz je w bazie”. W jednym zdaniu ukrywa się kilka pytań:

1. **Kiedy?** Podczas startu aplikacji, a nie po każdym żądaniu `GET` od użytkownika.
2. **Co?** Cena dla każdego z trzech symboli, które sami wskazujemy.
3. **Skąd?** Od zewnętrznego dostawcy, do którego trzeba wysłać żądanie HTTP i klucz.
4. **Co może pójść źle?** Brak klucza, limit, błąd sieci, inna struktura odpowiedzi, niepoprawna cena albo błąd bazy.
5. **Co zrobić z wynikiem?** Znaleźć istniejący rekord po symbolu albo utworzyć nowy, a następnie zapisać go w Oracle.
6. **Jak sprawdzić kod bez zużywania limitu?** Oddzielić logikę od prawdziwej sieci i korzystać w testach z przykładów oraz atrap.

Dopiero teraz wybieramy narzędzia. Np. „kiedy uruchomić?” można w Spring Boot rozwiązać przez `ApplicationRunner`. „Jak przechować dane?” — przez już istniejące `StockRepository`. „Jak dostać cenę?” — przez klienta HTTP. To są **nasze wybory projektowe**, nie jedyny dopuszczalny sposób rozwiązania zadania.

#### Od pytań do konkretnych plików

| Pytanie podczas planowania | Potrzeba | Nasza decyzja i miejsce |
|---|---|---|
| Co zrobić, gdy odpowiedź nie zawiera ceny? | Zasygnalizować problem, zamiast zwrócić fikcyjne `0` | `QuoteException` — własny typ wyjątku |
| Jak serwis poprosi o cenę, nie znając JSON-a dostawcy? | Opisać prostą operację: symbol → cena albo błąd | `StockQuoteClient` — interfejs |
| Kto faktycznie wyśle HTTP i przeczyta odpowiedź? | Zamienić symbol w żądanie i sprawdzić wynik | `AlphaVantageQuoteClient` — implementacja interfejsu |
| Kto połączy cenę z bazą? | Znaleźć rekord albo go utworzyć i zapisać | `StockSynchronizationService` — serwis |
| Kto zdecyduje, kiedy i dla których symboli to zrobić? | Uruchomić proces przy starcie dla wybranej listy | `StockSyncRunner` — runner |
| Jak uniknąć prawdziwych żądań w testach? | Móc zastąpić współpracowników atrapami | Testy parsera, serwisu i runnera |

Zwróć uwagę: **nie każda potrzeba wymagałaby osobnego pliku w każdej aplikacji**. Moglibyśmy napisać prostszy przykład bez interfejsu albo inaczej nazwać wyjątek. Wybieramy ten podział, bo pokazuje granice odpowiedzialności i pomaga testować bez prawdziwego API. Jest użyteczny w tym projekcie, ale nie jest niezmiennym przepisem Springa.

### Dlaczego w notatce najpierw `QuoteException`, a dopiero potem `StockQuoteClient`?

To **kolejność, w której stopniowo przygotowujemy elementy kodu**, nie kolejność wywołań przy udanym pobraniu. Najpierw dajemy nazwę sytuacji „nie udało się uzyskać poprawnej ceny”. Następnie opisujemy operację „pobierz cenę”, a później piszemy klasę, która w razie potrzeby może zgłosić przygotowany wyjątek.

Równie dobrze można najpierw naszkicować interfejs, potem dodać wyjątek, gdy stanie się potrzebny. Interfejs `StockQuoteClient` w tej wersji **nie wymaga** istnienia `QuoteException` do kompilacji: nie zapisujemy w nim `throws QuoteException`, ponieważ jest to wyjątek dziedziczący po `RuntimeException`. Nasza kolejność jest dydaktyczna, nie obowiązkowa technicznie.

Pomyśl o tym jak o przygotowaniu części przed złożeniem urządzenia:

```text
KOLEJNOŚĆ PISANIA / CZYTANIA
konfiguracja → wyjątek → interfejs → klient HTTP → serwis → runner → testy

KOLEJNOŚĆ DZIAŁANIA PO STARCIE
runner → serwis → interfejs wywołuje implementację klienta → dostawca
       ← cena albo wyjątek ←
serwis → repozytorium → Oracle
```

`QuoteException` nie jest dodatkowym krokiem na drodze każdego poprawnego żądania: pojawia się **tylko wtedy**, gdy nasz kod zgłosi określony problem. Przy sukcesie klient zwraca `BigDecimal`, a żaden taki wyjątek nie musi powstać.

### Plan etapu — co mamy po każdej części?

| Po części | Co jest gotowe? | Czego jeszcze nie ma? |
|---|---|---|
| **3. Konfiguracja** | Miejsce na klucz i przełącznik; testy kontekstu nie powinny włączać runnera | Nadal nie ma kodu pobierającego ceny |
| **4. Wyjątek** | Typ nazywający problem pobrania | Sam wyjątek nie wysyła HTTP ani nie zapisuje bazy |
| **5. Interfejs** | Opis metody `fetchPrice(symbol)` | Nadal nie ma implementacji ani odpowiedzi od dostawcy |
| **6. Klient** | Implementacja, która może wysłać żądanie i sprawdzić odpowiedź | Sam klient nie decyduje o zapisie w `STOCKS` |
| **7. Serwis** | Logika jednego symbolu: cena → wyszukanie → zapis/aktualizacja | Nikt jeszcze automatycznie nie uruchamia jej na starcie |
| **8. Runner** | Lista symboli i wywołanie serwisu przy włączonym starcie | Nie jest to harmonogram i nie powstaje historia |
| **10. Testy** | Sprawdzenie wybranych decyzji bez prawdziwej sieci | Nie jest to pełny test rzeczywistego API ani współbieżności Oracle |

W trakcie tworzenia projektu VS Code może chwilowo pokazywać, że jakaś klasa nie istnieje, jeśli inna część już się do niej odwołuje. To normalne przy stopniowym składaniu rozwiązania; po utworzeniu wszystkich wymaganych plików i odświeżeniu projektu sprawdzimy kompilację. Nie musisz kopiować całego etapu naraz.

### Dwa najważniejsze obiekty: cena i akcja

- Klient dostawcy zwraca `BigDecimal`, czyli **samą cenę**. Nie zwraca encji `Stock`, nie decyduje o nazwie ani walucie i nie zapisuje niczego w bazie.
- Serwis synchronizacji otrzymuje tę cenę oraz nasze metadane, a następnie przygotowuje lub zmienia **encję `Stock`**. Dopiero repozytorium współpracuje z JPA i Oracle przy zapisie.

Dla wyobrażenia — cena jest kartką z liczbą, a `Stock` jest obiektem zawierającym kilka pól. To tylko metafora: w rzeczywistym kodzie obie wartości są obiektami Javy, a trwały rekord jest osobno w Oracle.

### Mapa całej części

```text
START BACKENDU
  → Spring przygotowuje aplikację i bazę
  → StockSyncRunner: czy synchronizacja jest włączona i klucz istnieje?
  → dla AAPL, MSFT, IBM kolejno:
      → StockQuoteClient.fetchPrice(symbol)
      → Alpha Vantage: żądanie HTTP + klucz
      ← JSON dostawcy z ceną LUB błąd
      → StockSynchronizationService sprawdza / tworzy / aktualizuje Stock
      → StockRepository → Hibernate/JDBC → Oracle

KLIENT NASZEGO API
  → GET /api/v1/stocks → odczytuje już zapisane rekordy z Oracle
```

To dwa różne API. **Zewnętrzne API** udostępnia ceny naszej aplikacji. **Nasze API** udostępnia zapisane dane klientowi. Przeglądarka nie dostaje klucza dostawcy i nie łączy się z nim w tym etapie.

### Co nie wydarzy się automatycznie?

Nie dodajemy historii, czasu pobrania, harmonogramu ani przycisku odświeżania. Ta pierwsza wersja próbuje synchronizacji **raz na start procesu**. Spring może już mieć uruchomiony serwer, zanim `ApplicationRunner` skończy pracę, więc nie zakładamy, że każde wczesne żądanie GET zobaczy komplet danych.

## 2. Kontrakt i decyzje: co pobieramy, a czego nie wiemy?

### Plan tej fazy — podejmujemy decyzje, jeszcze nie piszemy klienta

**Co już wiemy?** Mamy działający CRUD i chcemy dodać dane od dostawcy. **Czego jeszcze nie wiemy?** Które symbole obsłużymy, jakie pola dostaniemy z odpowiedzi i co zrobimy, jeśli rekord już jest w bazie.

Najpierw odpowiemy na te pytania po polsku. To ważne, ponieważ sposób napisania serwisu zależy od decyzji: jeśli cena może nadpisać ręczną zmianę, kod będzie inny niż przy zakazie nadpisywania. Po tej fazie nadal nie będziemy wykonywać HTTP — będziemy mieli **umowę działania** do zastosowania w kolejnych plikach.

### 2.1. Wybór symboli i źródła

Wybieramy trzy przykładowe symbole: `AAPL`, `MSFT`, `IBM`. To tylko dane edukacyjne. Będziemy używać Alpha Vantage `GLOBAL_QUOTE`: jedno żądanie na symbol. Sprawdź w dokumentacji dostawcy aktualną dostępność, limity i warunki planu przed użyciem.

W przykładzie odpowiedzi, który nas interesuje, nazwy pól wyglądają tak:

```json
{
  "Global Quote": {
    "01. symbol": "AAPL",
    "05. price": "180.2500"
  }
}
```

**To uproszczony przykład do nauki, nie wynik rzeczywistego zapytania ani aktualna cena.** W JSON cena dostawcy jest tekstem, dlatego w Javie przekształcimy ją na `BigDecimal`. Nie zakładamy, że każde żądanie zwróci te pola — odpowiedź limitu albo błędu może mieć inny kształt, nawet przy HTTP 200.

### 2.2. Skąd nazwa i waluta?

Nasz model `Stock` wymaga `symbol`, `name`, `price`, `currency`. Wybrany endpoint w tej lekcji wykorzystujemy **wyłącznie jako źródło ceny i potwierdzenia symbolu**. Nie będziemy udawać, że odczytaliśmy nazwę i walutę z pól odpowiedzi, których nie przetwarzamy.

Dla **trzech konkretnie wybranych amerykańskich instrumentów** zapisujemy metadane edukacyjne w kodzie:

| Symbol | Konfiguracja nazwy | Konfiguracja waluty |
|---|---|---|
| `AAPL` | `Apple Inc.` | `USD` |
| `MSFT` | `Microsoft Corporation` | `USD` |
| `IBM` | `International Business Machines Corporation` | `USD` |

To jawna konfiguracja dla tej listy, **nie algorytm ustalania waluty dla dowolnej akcji**. Nazwy i waluty mogą wymagać weryfikacji w prawdziwym produkcie. Jeśli dostawca nie obsłuży wybranego symbolu, nie tworzymy fałszywej ceny.

### 2.3. Co robimy z rekordem w bazie?

- Jeżeli symbol nie istnieje i cena jest poprawna — dodajemy rekord z ceną i naszymi skonfigurowanymi metadanymi.
- Jeżeli symbol istnieje — aktualizujemy cenę **oraz nazwę i walutę** wartościami z tej lekcji.
- Jeżeli pobranie lub zapis jednego symbolu się nie uda — nie usuwamy poprzednich danych; próbujemy następnego symbolu.
- Jeżeli użytkownik ręcznie zmieni cenę, nazwę lub walutę jednego z tych symboli, kolejny udany start **może nadpisać tę zmianę**.
- Jeżeli użytkownik usunie jeden z trzech symboli, kolejny udany start **może dodać go ponownie**.

To świadomy, prosty **upsert**: utwórz, jeśli nie istnieje; zaktualizuj, jeśli istnieje. Wstępne wyszukanie i zapis nie są pojedynczą atomową operacją SQL. Ograniczenie unikalności w Oracle nadal chroni dane, ale przy jednoczesnych zapisach może dojść do konfliktu; ten etap go bezpiecznie zaloguje i pominie, bez automatycznego ponawiania.

**Co z czasem i historią?** W obecnej tabeli nie ma pól czasu i nie przechowujemy historii. Nie twierdzimy, że cena pochodzi z bieżącej chwili. Pola te wymagają osobnej decyzji i migracji.

## 3. Konfiguracja klucza i bezpieczne uruchamianie testów

### Plan tej fazy — przygotowujemy warunki bezpiecznej pracy

**Mamy:** ustaloną listę symboli i sposób postępowania z rekordem. **Potrzebujemy:** miejsca na sekret i możliwości wyłączenia automatycznej synchronizacji, szczególnie podczas testów.

Wykonamy trzy rzeczy w kolejności: sprawdzimy lokalny `.env`, dopiszemy przełącznik do `application.properties`, a w testach ładujących kontekst wyłączymy przyszły runner. Po tej fazie nie ma jeszcze klienta HTTP, więc samo ustawienie właściwości **nie pobiera cen**. To przygotowanie warunków dla kodu z kolejnych punktów.

### Co tutaj przygotowujemy i jaka jest rola każdego pliku?

Zanim powstanie kod, ustalamy, **skąd aplikacja weźmie ustawienia i jak bezpiecznie wyłączyć synchronizację**. Nie tworzymy tu ani klienta giełdowego, ani rekordu w bazie.

- **`.env` w katalogu głównym** przechowuje lokalne wartości, m.in. klucz oraz opcjonalnie `STOCK_SYNC_ENABLED=false`. Plik jest lokalny i nie powinien trafić do repozytorium; upewnij się, że Twój `.gitignore` go obejmuje.
- **`.env.example`** jest szablonem nazw ustawień dla człowieka, który konfiguruje projekt. Zawiera przykładowe wartości, nigdy prawdziwy klucz. Sam w sobie nie jest naszym sekretnym magazynem.
- **`backend/src/main/resources/application.properties`** podaje Springowi m.in. skąd importować konfigurację i jak wyliczyć `stock.sync.enabled`. Przełącznik nie wykonuje synchronizacji: dopiero runner w punkcie 8 sprawdzi tę właściwość przy tworzeniu beana.
- **Istniejące testy `@SpringBootTest`** dostają testową wartość `stock.sync.enabled=false`, aby nie zależały od lokalnie włączonej synchronizacji. Sama zmiana testów nie wyłącza jej w normalnie uruchomionej aplikacji.

```text
.env ──import konfiguracji──> Spring Environment ──@Value──> klient / runner
                                   │
application.properties ────────────┴──> stock.sync.enabled ──warunek──> runner
```

**Kolejność:** sprawdź miejsce i ochronę sekretu → ustaw przełącznik → zabezpiecz testy → dopiero później dodaj kod korzystający z tych wartości. Konfiguracja opisuje dostęp do ustawień, lecz nie potwierdza, że klucz jest ważny ani że dostawca działa.

### 3.1. Dlaczego klucz nie może być w kodzie?

Dostawca rozpoznaje konto po kluczu API. Jeśli wpiszemy go w plik Java i wyślemy do Git, inni mogą go zobaczyć i użyć naszego limitu. Klucz trzymamy w lokalnym `.env`, który jest ignorowany przez Git.

1. Na stronie dostawcy uzyskaj własny klucz zgodnie z jego aktualną procedurą.
2. W głównym folderze projektu, w istniejącym lokalnym `.env`, ustaw wartość przy `ALPHA_VANTAGE_API_KEY` na swój klucz.
3. W `.env.example` zostaw tylko przykładowy tekst, np. `replace_with_api_key`. **Nie wpisuj prawdziwego klucza do `.env.example`.**
4. Nie wysyłaj zawartości `.env`, zrzutów z kluczem ani pełnego URL dostawcy.

W `application.properties` mamy już jawny import `.env`; Spring nie czyta plików `.env` automatycznie bez takiej konfiguracji. Zmienna będzie pobierana przez `@Value` w klasach poniżej. Jeśli klucza nie ma lub nadal jest przykładowy, runner pominie synchronizację i nie będzie próbował sieci.

### 3.2. Dodatkowy przełącznik

Do istniejącego `backend/src/main/resources/application.properties` **dopisz na końcu**:

```properties
stock.sync.enabled=${STOCK_SYNC_ENABLED:true}
```

`stock.sync.enabled` to nasza własna nazwa ustawienia, nie magiczna wbudowana funkcja Springa. `${STOCK_SYNC_ENABLED:true}` oznacza: użyj wartości `STOCK_SYNC_ENABLED`, jeśli została podana; w przeciwnym razie użyj `true`. Później runner sprawdzi tę wartość. Aby lokalnie wyłączyć synchronizację bez usuwania klucza, możesz w `.env` dopisać:

```properties
STOCK_SYNC_ENABLED=false
```

Po zapisaniu zmiany uruchom backend ponownie. **Na czas pisania kodu i testów ustaw `false`**. Włączymy synchronizację dopiero przy świadomym teście ręcznym.

### 3.3. Istniejące testy kontekstu — bez niechcianej sieci

W repozytorium widziałem dwa testy z `@SpringBootTest`: `backend/src/test/java/pl/stockpulse/BackendApplicationTests.java` oraz `backend/src/test/java/pl/stockpulse/stock/StockRepositoryTest.java`. Każdy może uruchomić aplikacyjny runner, gdy ładuje kontekst Springa. Nawet mając klucz lokalnie, test nie powinien wysyłać prawdziwych żądań.

W **każdym z tych istniejących plików** zamień samą adnotację:

```java
@SpringBootTest
```

na:

```java
@SpringBootTest(properties = "stock.sync.enabled=false")
```

Nie usuwaj reszty testu ani `@Transactional` z testu repozytorium. Parametr `properties` ustawia tę właściwość dla danego kontekstu testowego. Test repozytorium nadal korzysta z lokalnej bazy zgodnie ze swoim dotychczasowym setupem — wyłączamy tylko synchronizację zewnętrzną.

Jeśli masz **inne** testy oznaczone `@SpringBootTest`, zrób to samo również w nich. Nowe testy jednostkowe z punktu 10 nie ładują Springa. Po tym kroku testy kontekstu nie uruchomią naszego runnera, niezależnie od tego, czy masz klucz w `.env`.

## 4. `QuoteException`: jak nazywamy problem pobrania?

### Plan fazy — jedna nazwana sytuacja, nie cały mechanizm obsługi błędów

**Mamy:** ustalone dane i konfigurację. **Potrzebujemy:** sposobu, by kod pobierający cenę powiedział dalej „nie uzyskałem poprawnego wyniku”. Najpierw przygotujemy nazwę tej sytuacji w Javie.

**Wprowadzamy:** jedną klasę dziedziczącą po `RuntimeException`. **Nie wprowadzamy:** endpointu, klienta HTTP, kodu 404 ani odpowiedzi JSON. W części 6 klient będzie mógł zgłosić ten typ, a w części 8 runner przerwie pracę nad danym symbolem i spróbuje następny.

Nie musisz samodzielnie wpadać na tę klasę jako pierwszą. Punktem wyjścia jest pytanie: „co zwrócę, jeśli cena nie istnieje albo odpowiedź jest niepoprawna?”. Można rozważyć różne rozwiązania; tutaj wybieramy wyjątek, ponieważ chcemy przerwać zwykłą drogę przetwarzania tego symbolu.

### Co już mamy, a czego brakuje?

Mamy założenia konfiguracji. Zanim napiszemy klienta, potrzebujemy sposobu przekazania informacji: „nie udało się uzyskać poprawnej ceny”. Nie chcemy w serwisie zapisywać wartości `0` albo `-1` tylko dlatego, że API zawiodło — taka liczba mogłaby zostać pomylona z rzeczywistą ceną.

Tworzymy własny wyjątek. W dalszym kroku runner przechwyci go dla danego symbolu i przejdzie do następnego.

### Co tutaj budujemy i jaka jest rola tego pliku?

Tworzymy **`QuoteException` — własny typ wyjątku**, który daje naszej aplikacji nazwę dla sytuacji, w której kod klienta nie potrafi przekazać poprawnej ceny. Dzięki tej nazwie łatwiej rozpoznać, co poszło nie tak, niż po fikcyjnej cenie `0`.

- **Dlaczego osobny typ?** Chcemy, aby problem pobrania lub walidacji notowania był czytelny w kodzie i w testach. To decyzja projektowa: Java nie wymaga osobnego wyjątku dla każdego zadania.
- **Czego nie robi?** Nie wysyła żądania, sam nie sprawdza odpowiedzi i nie naprawia problemu. Nie jest także automatycznie błędem HTTP zwracanym frontendowi.
- **Kto go użyje?** W punkcie 6 klient utworzy i zgłosi go w wybranych sytuacjach, np. gdy brak ceny. W punkcie 8 runner przechwyci go jako jeden z rodzajów `RuntimeException` i przejdzie do następnego symbolu.

```text
klient wykrywa niepoprawne dane → throw new QuoteException(...)
→ metoda serwisu dla tego symbolu przerywa wykonanie → runner obsługuje błąd
```

Nie każdy błąd zewnętrzny będzie miał ten typ: błędy połączenia, HTTP czy bazy mogą być innymi `RuntimeException`. Nasz runner łapie szerszą grupę, nie tylko `QuoteException`. Klasa dostarcza **typ i komunikat**, a nie całą obsługę sytuacji awaryjnej.

### Zanim wpiszesz cały plik: zbudujmy wyjątek

**Plan:** (1) stworzyć typ o własnej nazwie, (2) powiedzieć Javie, że jest rodzajem wyjątku, (3) przekazać komunikat do istniejącego mechanizmu wyjątków. Nie budujemy obsługi wszystkich błędów HTTP ani odpowiedzi REST.

1. W folderze `backend/src/main/java/pl/stockpulse/stock/` utwórz `QuoteException.java`. Nazwa pliku musi zgadzać się z nazwą publicznego typu.
2. Wpisz `package pl.stockpulse.stock;`. To deklaracja pakietu, nie import i nie nazwa folderu, w którym przechowywana jest baza.
3. Dodaj szkielet `public class QuoteException extends RuntimeException { }`. `extends` oznacza dziedziczenie: nasza klasa **jest rodzajem** `RuntimeException`. `RuntimeException` jest w `java.lang`, więc nie wymaga jawnego importu.
4. Między klamrami klasy dodaj konstruktor `public QuoteException(String message) { super(message); }`. Nazwa konstruktora jest taka sama jak klasy. `message` jest parametrem lokalnym. `super(message)` wywołuje konstruktor klasy nadrzędnej, który zapamiętuje komunikat; w konstruktorze musi być pierwszą instrukcją.
5. Porównaj z kompletnym plikiem poniżej. Samo utworzenie klasy nie zgłasza wyjątku. Dopiero późniejsze `throw new QuoteException("...")` tworzy go i przerywa normalne wykonanie metody.

**Co dalej?** Potrzebujemy umowy o zwracaniu ceny. Nie dopisujemy `throws QuoteException` do umowy, bo to wyjątek niekontrolowany (`RuntimeException`); może jednak zostać zgłoszony podczas wykonania.

### Plik `backend/src/main/java/pl/stockpulse/stock/QuoteException.java`

```java
package pl.stockpulse.stock;

public class QuoteException extends RuntimeException {

    public QuoteException(String message) {
        super(message);
    }
}
```

### Czytamy kod

`class QuoteException` definiuje nowy typ; `extends RuntimeException` oznacza, że jest on wyjątkiem Javy. Konstruktor `QuoteException(String message)` przyjmuje tekst, a `super(message)` przekazuje go do klasy nadrzędnej. Później napiszemy np. `throw new QuoteException("Provider returned an invalid response")`.

**Bezpieczeństwo:** do komunikatu nie wkładamy pełnego URL, klucza ani surowej odpowiedzi dostawcy. W runnerze i tak nie wypiszemy treści wyjątku: zewnętrzny klient HTTP może umieścić URL z kluczem w szczegółach błędu.

## 5. `StockQuoteClient`: umowa z dostawcą

### Plan fazy — ustalamy granicę między „chcę cenę” a „umiem ją pobrać”

**Mamy:** typ błędu z poprzedniego kroku. **Nadal brakuje:** operacji, którą serwis będzie mógł wywołać. Serwis chce znać cenę, ale nie musi wiedzieć, pod jakim adresem jest Alpha Vantage ani jak nazywa się pole w jego JSON-ie.

Dlatego najpierw opisujemy prostą umowę w interfejsie: podaj symbol, otrzymaj `BigDecimal` albo zakończ pracę wyjątkiem. W następnym rozdziale napiszemy klasę, która tę umowę spełnia. Interfejs **nie jest warunkiem koniecznym w każdym projekcie**; tutaj wybieramy go, żeby łatwiej zastąpić prawdziwy HTTP atrapą w testach i oddzielić logikę od konkretnego dostawcy.

Po utworzeniu tego pliku nadal nie wysłaliśmy żadnego zapytania. Mamy tylko opis metody; ciało powstanie później.

### Po co interfejs, skoro wiemy, jakiego dostawcy użyjemy?

Serwis synchronizacji powinien wiedzieć: „potrzebuję ceny danego symbolu”. Nie musi znać nazw `Global Quote` czy `05. price` w zewnętrznym JSON-ie. Wydzielamy więc **interfejs**, który opisuje jedną operację. Za chwilę klasa Alpha Vantage ją zaimplementuje.

### Co tutaj budujemy i jaka jest rola tego pliku?

Tworzymy **`StockQuoteClient` — interfejs, czyli umowę o pobieraniu ceny**. Mówi on kodowi serwisu: „przekaż mi symbol, a przy powodzeniu dostaniesz cenę jako `BigDecimal`”. Nie opisuje jeszcze, jak to uzyskać.

- **Dlaczego osobny plik?** Serwis potrzebuje operacji pobrania ceny, ale nie musi zależeć od nazw pól JSON konkretnego dostawcy. Umowa wyznacza granicę między zadaniem serwisu i sposobem realizacji.
- **Co robi?** Deklaruje podpis `fetchPrice(String symbol)`. Dzięki temu inne klasy mogą używać `StockQuoteClient` jako typu współpracownika.
- **Czego nie robi?** Nie jest działającym klientem sieciowym, sam nie ma klucza, nie odczytuje JSON-a i nie zapisuje do Oracle. Nie tworzy automatycznie obiektu Springa.
- **Co będzie dalej?** Klasa `AlphaVantageQuoteClient` z punktu 6 realizuje tę umowę. W punkcie 7 serwis prosi Spring o współpracownika typu interfejsu. W teście możemy podstawić atrapę zamiast prawdziwego klienta.

```text
SERWIS potrzebuje ceny → StockQuoteClient opisuje „symbol → cena”
                                ↑ implements
                     AlphaVantageQuoteClient wykonuje HTTP
```

Ta strzałka `implements` opisuje związek typu i implementacji; sam interfejs nie jest dodatkowym pośrednikiem wykonującym żądanie. Interfejs to przydatny wybór, nie obowiązek w każdym podobnym projekcie.

### 5.0. Budujemy interfejs od zera — plan i kolejność

Nie musisz jeszcze wiedzieć, jak napisać klienta HTTP. Zatrzymajmy się na pytaniu: **jaką najprostszą usługę kod synchronizacji potrzebuje otrzymać?** Podaje symbol, np. `AAPL`, a chce dostać cenę. Całą resztę — adres, klucz i JSON — zostawiamy implementacji.

```text
W PRZYSZŁOŚCI, W CZASIE DZIAŁANIA:
StockSynchronizationService
    │  fetchPrice("AAPL")  — zwykłe wywołanie metody Java
    ▼
StockQuoteClient          — typ/umowa widziana przez serwis
    ▲ implements
AlphaVantageQuoteClient   — rzeczywisty obiekt implementujący tę umowę
    │  HTTP GET
    ▼
Alpha Vantage → odpowiedź → BigDecimal → serwis → repozytorium
```

Strzałka przy `implements` pokazuje **relację typów**, nie dodatkowe wywołanie przez osobny obiekt interfejsu. W tej wersji Spring dostarczy serwisowi obiekt `AlphaVantageQuoteClient`, który można traktować jak `StockQuoteClient`. Interfejs sam nie tworzy obiektu, nie pobiera ceny i nie jest endpointem. Jeśli będą dwie implementacje-beany, trzeba będzie wskazać Springowi wybór.

**Plan pisania:**

1. Utwórz osobny plik w pakiecie `stock`, obok `QuoteException`.
2. Wskaż pakiet i zaimportuj typ, który będzie wynikiem.
3. Zdefiniuj publiczny interfejs, a w nim deklarację jednej metody.
4. Sprawdź, że nie dopisujesz ciała metody ani konfiguracji HTTP.
5. Dopiero w punkcie 6 napisz klasę, która umowę realizuje.

#### Krok 1 — plik i pakiet

W VS Code otwórz `backend/src/main/java/pl/stockpulse/stock/`. Utwórz tam plik `StockQuoteClient.java` i wpisz:

```java
package pl.stockpulse.stock;
```

`package` deklaruje przynależność typu do pakietu; średnik kończy instrukcję. Dzięki wspólnemu pakietowi późniejsze klasy z tego folderu mogą użyć `StockQuoteClient` bez importowania go z innego pakietu. Samo istnienie folderu nie wpisuje tej deklaracji automatycznie.

#### Krok 2 — typ przyszłej odpowiedzi

Pod deklaracją pakietu dopisz:

```java
import java.math.BigDecimal;
```

`import` pozwala pisać krótką nazwę `BigDecimal` zamiast `java.math.BigDecimal`. Nie tworzy liczby ani nie kontaktuje się z siecią. Wybieramy typ dziesiętny zgodny z encją; dokładne zasady skali i walidacji ceny przygotujemy w implementacji. Import jest potrzebny, bo `BigDecimal` znajduje się w innym pakiecie.

#### Krok 3 — deklaracja interfejsu

Pod importem dopisz:

```java
public interface StockQuoteClient {
}
```

- `public`: typ jest dostępny także poza tym pakietem.
- `interface`: definiujemy kontrakt, a nie konkretny kod HTTP.
- `StockQuoteClient`: nazwa typu; taki sam początek ma nazwa pliku `.java`.
- `{` i `}` obejmują zawartość interfejsu. Na tym etapie jest ona pusta.

#### Krok 4 — pytanie, odpowiedź i nazwa operacji

Między klamrami interfejsu wpisz **jedną deklarację**:

```java
BigDecimal fetchPrice(String symbol);
```

Czytaj od lewej do prawej: „operacja `fetchPrice` przyjmuje argument typu `String`, który wewnątrz metody będzie nazywany `symbol`, i przy normalnym zakończeniu zwraca `BigDecimal`”.

| Element | Pytanie projektowe | Odpowiedź w kodzie |
|---|---|---|
| `BigDecimal` | Co dostajemy przy sukcesie? | Cenę jako liczbę dziesiętną |
| `fetchPrice` | Jak nazywa się operacja? | Pobierz cenę |
| `String symbol` | Jaką informację przekazuje wywołujący? | Jeden symbol jako tekst |
| `;` | Gdzie jest instrukcja pobierania? | Nie ma jej w tej deklaracji — implementacja będzie osobno |

Metoda w tym interfejsie jest domyślnie `public` i abstrakcyjna, mimo że tych słów nie wpisujemy. Nie dodawaj tutaj `return`, adresu API ani `@Component`: nie ma tu ciała metody ani konkretnej klasy do utworzenia przez Spring.

Przykładowe **późniejsze** wywołanie, już wewnątrz serwisu, będzie wyglądało tak:

```java
BigDecimal price = quoteClient.fetchPrice("AAPL");
```

`quoteClient` musi być wcześniej polem zawierającym obiekt implementujący interfejs. `"AAPL"` jest argumentem, którego wartość trafi do parametru `symbol`; wartość zwrócona trafi do zmiennej `price`. Jeśli wykonanie zgłosi wyjątek, przypisanie nie nastąpi. **Nie dopisuj teraz tej instrukcji do interfejsu** — zobaczysz analogiczne wywołanie w serwisie w punkcie 7.

#### Krok 5 — kontrola i następny krok

Porównaj swój plik z kompletną wersją poniżej. Powinna istnieć jedna deklaracja pakietu, jeden import, jedna para klamer interfejsu i jedna deklaracja metody. Nie ma prawdziwego klucza, HTTP ani bazy. To nadal tylko umowa: dopóki nie utworzymy implementacji, sama nie dostarczy ceny. W punkcie 6 `implements StockQuoteClient` połączy tę umowę z konkretnym kodem dostawcy.

### Plik `backend/src/main/java/pl/stockpulse/stock/StockQuoteClient.java`

```java
package pl.stockpulse.stock;

import java.math.BigDecimal;

public interface StockQuoteClient {

    BigDecimal fetchPrice(String symbol);
}
```

### Co oznacza każda część?

- `interface` opisuje, **jaką metodę** klient udostępnia. Nie zawiera tu szczegółów wykonywania HTTP.
- `BigDecimal` to typ wyniku — cena dziesiętna, zgodna z naszym modelem. Nie zwracamy `double`.
- `fetchPrice` to nazwa metody, a `String symbol` to parametr: pytamy o cenę konkretnego symbolu.
- Średnik kończy deklarację metody. Nie ma tu jej ciała — napiszemy je w implementacji.

To nie jest endpoint HTTP. Kod serwisu będzie wywoływał tę metodę jako zwykłą metodę Javy. W teście możemy w miejsce implementacji przekazać atrapę, bez kontaktu z dostawcą.

## 6. `AlphaVantageQuoteClient`: żądanie HTTP i odczyt odpowiedzi

### Plan fazy — od umowy do konkretnej implementacji

**Mamy:** interfejs `StockQuoteClient`, który mówi, jak serwis poprosi o cenę. **Potrzebujemy:** kodu, który naprawdę podejmie próbę HTTP, odczyta odpowiedź i zdecyduje, czy jest ona przydatna.

Rozbijamy pracę na cztery mniejsze decyzje: (1) skąd klient dostanie klucz, (2) jak zbuduje żądanie i ograniczy czas oczekiwania, (3) co uznamy za poprawną odpowiedź, (4) co zrobi przy problemie. Najpierw zbudujemy plik stopniowo w punkcie 6.0, a pełny kod z punktu 6.1 posłuży do porównania. Nie próbuj rozumieć wszystkich importów naraz.

Po tej fazie będziemy umieli otrzymać cenę **jednego** symbolu jako `BigDecimal`. Nadal nie zapiszemy jej automatycznie w Oracle. Zrobimy to dopiero w serwisie w punkcie 7.

### Co mamy i czego brakuje?

Interfejs mówi, że chcemy metodę `fetchPrice`, ale sam nie wie, jak uzyskać cenę. Teraz tworzymy implementację, która wyśle żądanie do Alpha Vantage i **sprawdzi**, czy odpowiedź rzeczywiście zawiera cenę właściwego symbolu.

### Co tutaj budujemy i jaka jest rola tego pliku?

Tworzymy **`AlphaVantageQuoteClient` — konkretną implementację `StockQuoteClient`**. To część aplikacji odpowiedzialna za rozmowę z dostawcą: dostaje symbol, próbuje pobrać i sprawdzić cenę, a przy powodzeniu zwraca ją jako `BigDecimal`.

- **Dlaczego osobna klasa?** Szczegóły dostawcy — adres, parametry zapytania i nazwy pól odpowiedzi — trzymamy w jednym miejscu, zamiast rozpraszać je po serwisie i runnerze.
- **Co robi?** Odczytuje ustawiony klucz, konfiguruje klienta HTTP, buduje zapytanie, odbiera odpowiedź i weryfikuje jej strukturę, symbol oraz format i precyzję ceny.
- **Czego nie robi?** Nie decyduje, które trzy akcje mają być śledzone, nie wykonuje zapisu do Oracle, nie ustala nazwy ani waluty i nie uruchamia się sam przy starcie. Nie zapewnia też, że dostawca zwróci cenę w czasie rzeczywistym.
- **Z kim współpracuje?** Spring dostarcza mu konfigurację; serwis wywołuje go przez `StockQuoteClient`; zewnętrzny dostawca odpowiada na HTTP. W razie części problemów klient zgłasza `QuoteException`, a biblioteka HTTP może zgłosić inny wyjątek.

**Schemat działania:**

```text
fetchPrice("AAPL")
  → sprawdź, czy klucz nie jest pusty/przykładowy
  → przygotuj GET i odbierz odpowiedź
  → parsePrice: sprawdź strukturę, symbol, format i precyzję ceny
  → zwróć BigDecimal do serwisu
  └─ jeśli nie uzyskano poprawnego wyniku → wyjątek zamiast ceny
```

To droga jednej próby pobrania, a nie mechanizm zapisujący dane w bazie. Przy tworzeniu obiektu klienta nie wysyłamy żądania; wysyłka następuje podczas wywołania `fetchPrice`.

### 6.0. Piszemy klienta małymi krokami — instrukcja do VS Code

Masz rację: pokazanie od razu całego pliku utrudnia zrozumienie, skąd biorą się poszczególne fragmenty. Dlatego teraz **zbudujemy ten sam plik w sześciu małych ruchach**. Po każdym kroku powiem, co mamy i czego jeszcze brakuje. Pełny kod w punkcie 6.1 zostawiamy na koniec jako wzór do porównania, a nie coś, co należy dopisać drugi raz.

#### Zanim dotkniemy kodu: co klient ma zrobić?

Zadanie „pobierz cenę” rozpisujemy w zwykłym języku:

```text
1. Otrzymaj symbol, np. AAPL.
2. Sprawdź, czy mamy klucz dostawcy.
3. Wyślij żądanie HTTP do dostawcy.
4. Odbierz jego odpowiedź jako dane w Javie.
5. Upewnij się, że odpowiedź opisuje oczekiwany symbol i ma poprawną cenę.
6. Zamień tekst ceny na BigDecimal i oddaj wynik wywołującemu.
7. Jeżeli nie ma poprawnej ceny — zgłoś problem, nie wymyślaj wartości.
```

**Co mamy z poprzednich punktów?** `StockQuoteClient` mówi, że istnieje metoda `fetchPrice(String symbol)` zwracająca `BigDecimal`. `QuoteException` daje nazwę problemowi w naszym kodzie. W `.env` mamy miejsce na klucz, a przełącznik synchronizacji ustawiliśmy na `false` podczas pracy.

**Co dokładnie robimy w tym rozdziale?** Tworzymy implementację interfejsu. Jeszcze nie piszemy serwisu zapisującego dane ani runnera. Żeby się nie pogubić, będziemy przez chwilę używać **tymczasowych metod**, które zgłaszają wyjątek. Potem je zastąpimy; tymczasowy kod nie powinien zostać w gotowej wersji.

> **Bezpieczeństwo na czas pracy:** ustaw `STOCK_SYNC_ENABLED=false` zgodnie z punktem 3.2 i nie uruchamiaj prawdziwych wywołań HTTP podczas budowania klasy. W razie ponownego uruchomienia backendu najpierw upewnij się, że proces wczytał ustawienie `false`. Samo utworzenie kodu lub uruchomienie kompilacji nie powinno odpytywać dostawcy; późniejsze ręczne wywołanie `fetchPrice` już tak.

#### Krok 1 — tworzymy plik i szkielet klasy

W VS Code znajdź folder:

```text
backend/src/main/java/pl/stockpulse/stock/
```

Utwórz w nim plik **`AlphaVantageQuoteClient.java`**. Jeśli plik już istnieje, nie twórz drugiego i nie nadpisuj go bez sprawdzenia — porównaj go z kolejnymi etapami. Na początku plik może wyglądać tak:

```java
package pl.stockpulse.stock;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class AlphaVantageQuoteClient implements StockQuoteClient {

    @Override
    public BigDecimal fetchPrice(String symbol) {
        throw new QuoteException("Client is not implemented yet");
    }
}
```

**Dlaczego zaczynamy tak?** Potrzebujemy klasy o nazwie odpowiadającej plikowi oraz metody wymaganej przez interfejs. Nie napisaliśmy jeszcze HTTP, więc zgłaszamy jawny wyjątek zamiast zwracać wymyśloną cenę.

Rozbijmy deklarację:

| Fragment | Co oznacza? |
|---|---|
| `package pl.stockpulse.stock;` | Klasa należy do tego samego pakietu co interfejs i nasz wyjątek |
| `import java.math.BigDecimal;` | Pozwala użyć typu ceny bez pisania pełnej nazwy pakietu |
| `@Component` | Spring może wykryć tę klasę i przygotować jej obiekt jako bean |
| `public class AlphaVantageQuoteClient` | Definiujemy publiczną klasę; nazwa zgadza się z nazwą pliku |
| `implements StockQuoteClient` | Klasa zobowiązuje się udostępnić metodę opisaną w interfejsie |
| `@Override` | Kompilator sprawdza, że poniższa metoda realizuje metodę z interfejsu |
| `fetchPrice(String symbol)` | Otrzymujemy jeden tekstowy symbol; na razie nic z nim jeszcze nie robimy |
| `BigDecimal` przed nazwą | Metoda ma zwrócić cenę tego typu, jeśli zakończy się normalnie |
| `throw new QuoteException(...)` | Tymczasowo przerywamy wykonanie, bo pobieranie jeszcze nie istnieje |

**Co mamy po kroku 1?** Spring ma potencjalną implementację interfejsu, ale żadnej ceny nie pobieramy. Jeśli ktoś teraz wywoła `fetchPrice`, dostanie wyjątek `Client is not implemented yet`. Nie zostawiamy tego jako wersji końcowej.

#### Krok 2 — dodajemy pola i konstruktor

**Potrzeba:** klient musi mieć dwa narzędzia: klucz do konta dostawcy oraz obiekt, który wykona HTTP. Nie chcemy wpisywać klucza na stałe w Javie. Chcemy też ustalić timeouty, żeby próba nie czekała bez ograniczenia na nawiązanie połączenia i odpowiedź.

Najpierw dopisz w górnej części **tego samego pliku**, razem z istniejącymi importami:

```java
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
```

Teraz wewnątrz klasy, **przed istniejącą metodą `fetchPrice`**, dopisz:

```java
private final RestClient restClient;
private final String apiKey;

public AlphaVantageQuoteClient(@Value("${ALPHA_VANTAGE_API_KEY:}") String apiKey) {
    SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
    factory.setConnectTimeout(5000);
    factory.setReadTimeout(5000);
    this.restClient = RestClient.builder()
            .requestFactory(factory)
            .build();
    this.apiKey = apiKey;
}
```

**Nie tworzymy drugiej klasy.** Te pola i konstruktor trafiają między `{` otwierającą istniejącą klasę a jej metodę `fetchPrice`.

##### Najpierw pola

`private final RestClient restClient;` oznacza: ten obiekt będzie przechowywał referencję do klienta HTTP. `private final String apiKey;` oznacza: będzie też przechowywał tekst z kluczem. `private` ogranicza bezpośredni dostęp do pól, a `final` oznacza, że po przypisaniu nie przypiszemy do danego pola innej referencji. Nie oznacza to, że klucz jest zaszyfrowany albo że samym `final` chronimy sekret.

##### Potem konstruktor

`public AlphaVantageQuoteClient(...)` to konstruktor: ma taką samą nazwę jak klasa i nie ma typu zwracanego. Spring użyje go przy tworzeniu beana. W nawiasie konstruktor przyjmuje parametr typu `String`, nazwany `apiKey`.

`@Value("${ALPHA_VANTAGE_API_KEY:}")` prosi Spring o wartość konfiguracji `ALPHA_VANTAGE_API_KEY`; pusta wartość po dwukropku jest wartością domyślną, gdy ustawienie nie istnieje. Dzięki temu brak klucza nie musi sam w sobie uniemożliwić utworzenia obiektu. Nie wpisujemy tu prawdziwego klucza.

`SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();` tworzy obiekt konfigurujący sposób wykonywania żądań HTTP. Nazwa lokalnej zmiennej `factory` oznacza go tylko **wewnątrz konstruktora**. `setConnectTimeout(5000)` ustawia limit nawiązania połączenia, a `setReadTimeout(5000)` limit oczekiwania na odczyt; jednostką są milisekundy. Nie jest to pewny całkowity limit trwania całej operacji.

`RestClient.builder()` rozpoczyna budowanie klienta HTTP. `.requestFactory(factory)` podaje mu naszą konfigurację, a `.build()` tworzy gotowy obiekt. `this.restClient = ...` zapisuje wynik w polu klasy. `this.apiKey = apiKey` przypisuje do pola wartość przekazaną konstruktorowi. `this.apiKey` i sam parametr `apiKey` to dwa różne miejsca, mimo podobnej nazwy.

**Co mamy po kroku 2?** Obiekt klienta może przechowywać konfigurację i ma narzędzie HTTP. Jeszcze go nie używamy: metoda nadal kończy się tymczasowym wyjątkiem. Sam konstruktor buduje klienta, ale nie wysyła zapytania.

#### Krok 3 — zastępujemy tymczasową metodę budowaniem żądania

**Potrzeba:** mamy klienta HTTP, ale musimy powiedzieć mu *dokąd*, *jaką metodą* i *dla jakiego symbolu* wysłać żądanie. Następnie potrzebujemy miejsca na odczytaną odpowiedź.

Dopisz import:

```java
import java.util.Map;
```

Teraz znajdź istniejącą tymczasową metodę `fetchPrice` z kroku 1 i **zastąp całą tę jedną metodę** poniższą wersją. Nie zostawiaj w klasie dwóch metod `fetchPrice` o tym samym podpisie.

```java
@Override
public BigDecimal fetchPrice(String symbol) {
    if (apiKey.isBlank() || apiKey.equals("replace_with_api_key")) {
        throw new QuoteException("Provider key is not configured");
    }

    Map<?, ?> response = restClient.get()
            .uri(builder -> builder
                    .scheme("https")
                    .host("www.alphavantage.co")
                    .path("/query")
                    .queryParam("function", "GLOBAL_QUOTE")
                    .queryParam("symbol", symbol)
                    .queryParam("apikey", apiKey)
                    .build())
            .retrieve()
            .body(Map.class);

    return parsePrice(response, symbol);
}
```

Po zapisaniu edytor może chwilowo wskazywać brak `parsePrice` — dodamy tę metodę w następnym kroku. Nie uruchamiaj na razie `fetchPrice` z prawdziwym kluczem.

##### Najpierw sprawdzamy klucz

`apiKey.isBlank()` pyta, czy tekst jest pusty albo zawiera tylko białe znaki. `apiKey.equals("replace_with_api_key")` sprawdza, czy pozostawiono dokładnie nasz przykładowy tekst. `||` oznacza logiczne **lub**: jeśli którykolwiek z warunków jest spełniony, zgłaszamy `QuoteException`. `throw` przerywa metodę, więc nie dochodzi do żądania HTTP.

To sprawdzenie nie potwierdza, że każdy inny tekst jest prawidłowym kluczem. Poprawność klucza i uprawnienia zależą od dostawcy.

##### Potem przygotowujemy HTTP — skąd się bierze `builder`?

`restClient.get()` rozpoczyna konfigurację żądania metodą GET. `.uri(builder -> ...)` przekazuje funkcji Springa instrukcję budowy adresu. `builder` to **nazwa parametru lambdy**, obiektu służącego do przygotowania URI. To Spring przekazuje go do naszej lambdy; nie jest to ten sam builder, którego wcześniej użyliśmy przy `RestClient.builder()`.

Po strzałce `->` opisujemy adres przez kolejne wywołania:

| Wywołanie | Co ustawiamy? |
|---|---|
| `.scheme("https")` | Bezpieczny schemat połączenia HTTPS |
| `.host("www.alphavantage.co")` | Nazwę serwera dostawcy |
| `.path("/query")` | Ścieżkę na tym serwerze |
| `.queryParam("function", "GLOBAL_QUOTE")` | Rodzaj operacji po stronie dostawcy |
| `.queryParam("symbol", symbol)` | Symbol przekazany do `fetchPrice`, np. `AAPL` |
| `.queryParam("apikey", apiKey)` | Klucz pobrany z konfiguracji |
| `.build()` | Złożenie URI, które zostanie użyte dla żądania |

To nie jest adres naszego API `/api/v1/stocks`. Ten URI służy **backendowi do rozmowy z zewnętrznym dostawcą**. Ponieważ zawiera klucz, nie wypisujemy go w logach ani nie wklejamy do rozmowy.

##### Co oznacza `Map<?, ?> response`?

Mapa przechowuje pary: klucz i wartość. W JSON-ie kluczem może być np. `"Global Quote"`, a jego wartością kolejny obiekt. Spring próbuje odczytać body jako `Map.class` po wywołaniu `.retrieve().body(Map.class)`.

`Map<?, ?>` oznacza, że nie deklarujemy tutaj konkretnych typów kluczy i wartości odczytanych z sieci. Znaki zapytania `?` nie oznaczają błędu — mówią, że typy są nieznane na tym poziomie. Dlatego **zanim** użyjemy wartości jako mapy albo tekstu, sprawdzimy jej rzeczywisty typ w `parsePrice`.

Na końcu `return parsePrice(response, symbol);` przekazuje odebrane dane i oczekiwany symbol do metody pomocniczej. Jeśli parser zwróci cenę, `fetchPrice` zwróci tę cenę wywołującemu. Jeśli parser zgłosi wyjątek, nie ma normalnego wyniku do zwrócenia.

**Co mamy po kroku 3?** Opis żądania i miejsce na odpowiedź. Nadal brakuje metody, która sprawdzi mapę. To celowa, krótkotrwała luka — w kolejnym kroku projekt znów będzie miał kompletny zestaw metod.

#### Krok 4 — dodajemy metodę parsera ze sprawdzeniem struktury

**Potrzeba:** HTTP może zakończyć się odpowiedzią, która nie jest poprawnym notowaniem. Nie wolno zakładać, że w mapie na pewno są pola `Global Quote`, `01. symbol` i `05. price`. Najpierw sprawdzimy typ i zawartość odpowiedzi, dopiero potem zajmiemy się liczbą.

Wewnątrz tej samej klasy, **po metodzie `fetchPrice` i przed ostatnią klamrą zamykającą klasę**, dopisz tymczasową wersję parsera:

```java
static BigDecimal parsePrice(Map<?, ?> response, String expectedSymbol) {
    if (response == null) {
        throw new QuoteException("Provider returned an empty response");
    }
    if (response.containsKey("Note") || response.containsKey("Information")) {
        throw new QuoteException("Provider returned a limit or information message");
    }
    if (!(response.get("Global Quote") instanceof Map<?, ?> quote)) {
        throw new QuoteException("Provider response has no quote");
    }
    if (!(quote.get("01. symbol") instanceof String actualSymbol)
            || !expectedSymbol.equalsIgnoreCase(actualSymbol)) {
        throw new QuoteException("Provider returned an unexpected symbol");
    }
    if (!(quote.get("05. price") instanceof String priceText)
            || !priceText.matches("[0-9]+(\\.[0-9]+)?")) {
        throw new QuoteException("Provider returned an invalid price");
    }

    throw new QuoteException("Price conversion is not implemented yet");
}
```

Ostatni `throw` jest **tymczasowy**. Metoda deklaruje wynik `BigDecimal`, ale nie napisaliśmy jeszcze konwersji, więc jawnie przerywamy jej pracę. Zastąpimy tę linię w kroku 5. Nie zostawiaj jej w gotowym pliku.

##### Nagłówek metody

`static BigDecimal parsePrice(Map<?, ?> response, String expectedSymbol)` to deklaracja metody pomocniczej. `static` oznacza, że nie potrzebuje pól konkretnego obiektu klienta — otrzymuje potrzebne dane w parametrach. `BigDecimal` to typ oczekiwanego wyniku. `response` jest mapą z odpowiedzi, a `expectedSymbol` — symbolem, o który prosiliśmy.

Metoda nie ma słowa `public` ani `private`: jest dostępna w swoim pakiecie. Dzięki temu test w tym samym pakiecie będzie mógł ją bezpośrednio wywołać. Nie oznacza to, że stała się endpointem HTTP.

##### Pusta odpowiedź i komunikat dostawcy

Jeżeli `response == null`, nie ma mapy do analizy. Zgłaszamy wyjątek, zanim spróbujemy wywołać `response.get(...)`. `containsKey("Note")` pyta, czy mapa zawiera taki klucz. `||` oznacza „lub”: `Note` albo `Information` powoduje odmowę przetwarzania jako ceny. Komunikat dostawcy nie musi dokładnie mówić o tym samym rodzaju limitu w każdym przypadku.

##### Jak czytać `instanceof Map<?, ?> quote`?

```java
if (!(response.get("Global Quote") instanceof Map<?, ?> quote)) {
    throw new QuoteException("Provider response has no quote");
}
```

1. `response.get("Global Quote")` pobiera wartość przypisaną do tego klucza. Jeśli klucz nie istnieje, dla typowej mapy dostaniemy `null`.
2. `instanceof Map<?, ?> quote` sprawdza, czy wartość jest mapą. Jeśli tak, Java może udostępnić ją pod nazwą `quote`.
3. `!` odwraca wynik. Jeśli wartość **nie** jest mapą, wchodzimy do `if` i zgłaszamy wyjątek.
4. Jeśli wykonanie przeszło za `if`, warunek odmowy nie zaszedł. Java wie, że `quote` jest dostępna jako mapa do dalszego czytania.

Nie rzutujemy na ślepo wartości z sieci. Sprawdzamy jej rzeczywisty kształt.

##### Dlaczego sprawdzamy symbol i cenę?

`quote.get("01. symbol") instanceof String actualSymbol` sprawdza, czy symbol z odpowiedzi jest tekstem. `equalsIgnoreCase` porównuje go z oczekiwanym, ignorując różnicę wielkich i małych liter. Operator `||` oznacza, że odmówimy, jeśli wartość nie jest tekstem **lub** jest innym symbolem. Gdy pierwszy warunek odmowy jest prawdziwy, Java nie musi wykonywać porównania dalej.

Podobnie sprawdzamy, czy `"05. price"` jest tekstem nazwanym `priceText` i czy pasuje do wzorca. `matches(...)` sprawdza tutaj cały tekst:

- `[0-9]+` — jedna lub więcej cyfr;
- `( ... )?` — część w nawiasie jest opcjonalna;
- `\\.` w zapisie Javy — sposób przekazania do wzorca informacji o dosłownej kropce;
- kolejne `[0-9]+` — po kropce musi być przynajmniej jedna cyfra.

Przykładowo `"180"` i `"180.2500"` przejdą sprawdzenie formatu; `"-1"`, `"abc"` i `"12."` nie przejdą. Sam poprawny format tekstu jeszcze nie gwarantuje, że liczba mieści się w naszej kolumnie bazy — to sprawdzimy za chwilę.

**Co mamy po kroku 4?** Strukturę i tekst możemy sprawdzić bez zgadywania typów. Wciąż nie zwracamy ceny: tymczasowy `throw` przypomina, że brakuje konwersji.

#### Krok 5 — zamieniamy tekst ceny na `BigDecimal`

**Potrzeba:** dostawca podaje cenę jako tekst, ale serwis i encja potrzebują wartości dziesiętnej. Nasza kolumna ma ograniczenie `NUMBER(19,4)`, więc nie chcemy po cichu zapisać liczby, która wymagałaby niedozwolonego zaokrąglenia albo przekracza precyzję.

Dopisz import:

```java
import java.math.RoundingMode;
```

W metodzie `parsePrice` znajdź **jedynie ostatnią tymczasową linię**:

```java
throw new QuoteException("Price conversion is not implemented yet");
```

Zastąp ją poniższym blokiem, pozostawiając wcześniejsze sprawdzenia oraz końcową klamrę metody:

```java
try {
    BigDecimal price = new BigDecimal(priceText).setScale(4, RoundingMode.UNNECESSARY);
    if (price.precision() > 19) {
        throw new QuoteException("Provider price exceeds database precision");
    }
    return price;
} catch (ArithmeticException exception) {
    throw new QuoteException("Provider price has too many decimal places");
}
```

##### Co się dzieje w `try`?

1. `new BigDecimal(priceText)` tworzy liczbę dziesiętną na podstawie **tekstu** dostawcy, np. `"180.2500"`.
2. `.setScale(4, RoundingMode.UNNECESSARY)` ustala cztery miejsca po przecinku. `UNNECESSARY` mówi: nie zaokrąglaj — jeśli do zmiany skali trzeba by odrzucić niezerowe cyfry, zgłoś `ArithmeticException`.
3. `price.precision()` zwraca precyzję liczby. Po ustaleniu skali sprawdzamy, czy nie przekracza 19 cyfr, zgodnie z przyjętym modelem kolumny.
4. `return price` zwraca gotowy `BigDecimal` do `fetchPrice`.

Przykłady: `"180.25"` można przedstawić jako `180.2500`; `"1.12345"` wymagałoby odrzucenia ostatniej niezerowej cyfry i zostanie odrzucone. Dodatkowe zera na końcu, jeśli mogą być usunięte bez zmiany wartości, nie wymagają zaokrąglenia.

##### Co dzieje się w `catch`?

Jeśli `setScale(...)` zgłosi `ArithmeticException`, `catch` przechwytuje ten typ i zamiast niego zgłasza nasz `QuoteException`. Nie zwracamy `0`. Inny wyjątek, którego `catch` nie obejmuje, może przejść dalej. To świadoma granica tego fragmentu.

**Co mamy po kroku 5?** Metoda `parsePrice` albo zwróci sprawdzoną cenę dziesiętną, albo zgłosi problem. Cały `fetchPrice` może już przekazać wynik dalej. Nadal nie zapisujemy danych w bazie.

#### Krok 6 — porównujemy cały plik i sprawdzamy składnię

Porównaj swój plik z kompletną wersją w **punkcie 6.1 poniżej**:

- [ ] Jest jedna klasa `AlphaVantageQuoteClient`, jeden konstruktor i jedna metoda `fetchPrice`.
- [ ] Jest jedna metoda `parsePrice`; nie została druga wersja tymczasowa.
- [ ] Nie ma tekstów `Client is not implemented yet` ani `Price conversion is not implemented yet` w kodzie końcowym.
- [ ] Importy `BigDecimal`, `RoundingMode`, `Map`, `Value`, `SimpleClientHttpRequestFactory`, `Component` i `RestClient` są obecne.
- [ ] Klamra metody `parsePrice` znajduje się **wewnątrz** klamry klasy.
- [ ] W kodzie nie ma prawdziwego klucza.

Jeśli chcesz po tym kroku sprawdzić samą kompilację, z katalogu `backend` możesz wykonać:

```powershell
.\mvnw.cmd -DskipTests compile
```

To polecenie sprawdza kompilację źródeł; **nie uruchamia testów ani nie dowodzi działania HTTP**. Nie traktuj `-DskipTests` jako zastępstwa testowania gotowej aplikacji — testy uruchomimy w punkcie 10. Jeśli PowerShell lub Maven zgłosi błąd, pokaż pierwszy komunikat kompilacji, bez sekretów.

Dopiero po porównaniu z pełnym plikiem przechodzimy do serwisu w punkcie 7. **Nie wywołujemy teraz `fetchPrice` z prawdziwym kluczem**: najpierw skończymy integrację i testy bez sieci.


### 6.1. Pełny plik `backend/src/main/java/pl/stockpulse/stock/AlphaVantageQuoteClient.java`

To kompletna wersja **po krokach 1–5**, do porównania. Nie dopisuj jej jako drugiej klasy, jeśli zbudowałeś plik zgodnie z punktem 6.0.

```java
package pl.stockpulse.stock;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class AlphaVantageQuoteClient implements StockQuoteClient {

    private final RestClient restClient;
    private final String apiKey;

    public AlphaVantageQuoteClient(@Value("${ALPHA_VANTAGE_API_KEY:}") String apiKey) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(5000);
        this.restClient = RestClient.builder()
                .requestFactory(factory)
                .build();
        this.apiKey = apiKey;
    }

    @Override
    public BigDecimal fetchPrice(String symbol) {
        if (apiKey.isBlank() || apiKey.equals("replace_with_api_key")) {
            throw new QuoteException("Provider key is not configured");
        }

        Map<?, ?> response = restClient.get()
                .uri(builder -> builder
                        .scheme("https")
                        .host("www.alphavantage.co")
                        .path("/query")
                        .queryParam("function", "GLOBAL_QUOTE")
                        .queryParam("symbol", symbol)
                        .queryParam("apikey", apiKey)
                        .build())
                .retrieve()
                .body(Map.class);

        return parsePrice(response, symbol);
    }

    static BigDecimal parsePrice(Map<?, ?> response, String expectedSymbol) {
        if (response == null) {
            throw new QuoteException("Provider returned an empty response");
        }
        if (response.containsKey("Note") || response.containsKey("Information")) {
            throw new QuoteException("Provider returned a limit or information message");
        }
        if (!(response.get("Global Quote") instanceof Map<?, ?> quote)) {
            throw new QuoteException("Provider response has no quote");
        }
        if (!(quote.get("01. symbol") instanceof String actualSymbol)
                || !expectedSymbol.equalsIgnoreCase(actualSymbol)) {
            throw new QuoteException("Provider returned an unexpected symbol");
        }
        if (!(quote.get("05. price") instanceof String priceText)
                || !priceText.matches("[0-9]+(\\.[0-9]+)?")) {
            throw new QuoteException("Provider returned an invalid price");
        }

        try {
            BigDecimal price = new BigDecimal(priceText).setScale(4, RoundingMode.UNNECESSARY);
            if (price.precision() > 19) {
                throw new QuoteException("Provider price exceeds database precision");
            }
            return price;
        } catch (ArithmeticException exception) {
            throw new QuoteException("Provider price has too many decimal places");
        }
    }
}
```

### 6.2. Importy, klasa i zależność

- `@Component` mówi Springowi, że ma wykryć tę klasę i zarządzać jej obiektem jako beanem. Trzymamy ją w pakiecie `pl.stockpulse.stock`, który jest podpakietem klasy startowej.
- `implements StockQuoteClient` oznacza, że klasa zobowiązuje się zrealizować metodę z interfejsu. Dzięki temu serwis może zależeć od `StockQuoteClient`, nie od konkretnej nazwy dostawcy.
- `@Override` przy `fetchPrice` informuje kompilator, że implementujemy metodę zadeklarowaną w interfejsie. Literówka w podpisie zostanie wychwycona.
- `Map` pozwala pracować z odpowiedzią JSON jako strukturą kluczy i wartości. Używamy `Map<?, ?>`, bo dane z sieci nie są automatycznie zaufanymi polami naszego modelu.

Przy obecnej konfiguracji Spring powinien znaleźć **jedną** implementację `StockQuoteClient`. Gdy kiedyś dodamy drugą, trzeba jawnie zdecydować, którą wstrzyknąć, np. przez `@Qualifier`.

### 6.3. Konstruktor, klucz i timeouty

```java
public AlphaVantageQuoteClient(@Value("${ALPHA_VANTAGE_API_KEY:}") String apiKey)
```

`@Value` prosi Spring o ustawienie o nazwie `ALPHA_VANTAGE_API_KEY`. Dwukropek z pustą wartością na końcu `${...:}` oznacza: jeśli ustawienia nie ma, użyj pustego tekstu. To nie jest prawdziwy klucz. `this.apiKey = apiKey` zapisuje przekazany parametr w polu obiektu.

`RestClient` to klient HTTP Springa. `SimpleClientHttpRequestFactory` pozwala skonfigurować limity czasu: `5000` to **milisekundy**, czyli 5 sekund. `connectTimeout` ogranicza czas nawiązania połączenia, a `readTimeout` czas oczekiwania podczas odczytu. Nie jest to gwarantowany całkowity limit czasu dla wszystkich etapów żądania. Jeśli dostawca nie odpowie, wyjątek trafi do runnera.

### 6.4. Jak budujemy żądanie?

`restClient.get()` wybiera HTTP GET. `.uri(builder -> ...)` używa lambdy do zbudowania adresu: schemat `https`, host dostawcy, ścieżka `/query` i parametry `function`, `symbol`, `apikey`. Klucz jest wysyłany jako parametr, ponieważ takiego sposobu używa to API; **nie pokazujemy pełnego adresu w logach ani przeglądarce**.

`.retrieve()` rozpoczyna obsługę odpowiedzi, a `.body(Map.class)` prosi Spring o przekształcenie JSON-a w mapę. Błędy sieci, nieobsługiwany status HTTP lub niepoprawny JSON mogą zgłosić wyjątek. Nie łapiemy go i nie wypisujemy tu jego treści; runner bezpiecznie obsłuży niepowodzenie dla symbolu.

### 6.5. Jak sprawdzamy odpowiedź?

`parsePrice(response, symbol)` dostaje mapę z sieci i symbol, o który pytaliśmy. To metoda pomocnicza, nie endpoint. Jest `static`, bo nie korzysta z pól obiektu; wywołujemy ją tutaj bez tworzenia drugiego klienta. Nie ma `public`, więc test w tym samym pakiecie może ją wywołać, ale nie jest częścią publicznego API HTTP.

Kolejność decyzji:

1. `response == null` — nie ma danych do odczytu; zgłaszamy wyjątek.
2. `Note` lub `Information` — dostawca przysłał komunikat informacyjny/limit, a nie cenę. Nie zakładamy, że każdy taki komunikat oznacza dokładnie ten sam limit.
3. `instanceof Map<?, ?> quote` — sprawdzamy, czy `Global Quote` jest mapą. Jeśli tak, zmienna `quote` daje dostęp do jej pól.
4. Porównujemy `01. symbol` z oczekiwanym. Nie chcemy zapisać ceny innego papieru.
5. Sprawdzamy, czy `05. price` jest tekstem z cyframi i opcjonalną częścią dziesiętną.
6. Tworzymy `BigDecimal` **z tekstu**, a następnie ustawiamy skalę 4. `RoundingMode.UNNECESSARY` zabrania niejawnego zaokrąglania: jeśli trzeba by odrzucić niezerowe cyfry, powstanie `ArithmeticException` i nie zapiszemy ceny.
7. `precision() > 19` odrzuca liczbę, która nie mieści się w przyjętej precyzji `NUMBER(19,4)`. Po ustawieniu skali 4 pozostaje najwyżej 15 cyfr przed przecinkiem.

Przykład: `"180.2500"` staje się `BigDecimal` o wartości `180.2500`. `"-1"`, pusty tekst albo niezgodny symbol są odmową. Nie zakładamy, że HTTP 200 zawsze oznacza poprawne notowanie.

## 7. `StockSynchronizationService`: zapis albo aktualizacja w Oracle
### Plan fazy — łączymy wynik dostawcy z tym, co już mamy z CRUD-a

**Mamy:** klienta zwracającego cenę i, z wcześniejszych etapów, encję `Stock` oraz `StockRepository`. **Brakuje:** decyzji, co zrobić z ceną w naszej bazie.

Plan dla jednego symbolu brzmi: poproś o cenę → sprawdź, czy istnieje rekord → użyj istniejącego albo utwórz nowy → ustaw pola → zapisz. Jeśli cena nie zostanie uzyskana, zatrzymujemy tę drogę przed pracą na repozytorium.

Po tej fazie kod będzie umiał zsynchronizować jeden symbol, **gdy ktoś go wywoła**. Nadal nie wskazaliśmy automatycznego momentu wywołania ani listy trzech symboli; to odpowiedzialność kolejnego kroku.

### Co już mamy, czego brakuje?

Klient potrafi zwrócić cenę w Javie, ale wciąż nie zapisał żadnej akcji. Potrzebujemy serwisu, który połączy tę cenę z metadanymi naszej listy i repozytorium. Nie zmieniamy starego `StockService`: tam znajduje się logika żądań CRUD; tutaj opisujemy osobne zadanie synchronizacji.

### Co tutaj budujemy i jaka jest rola tego pliku?

Tworzymy **`StockSynchronizationService` (`@Service`) — koordynatora jednego zadania synchronizacji**. Łączy on klienta zwracającego cenę z istniejącym repozytorium akcji. Nie zastępuje dotychczasowego `StockService`, który obsługuje logikę CRUD.

- **Dlaczego osobny serwis?** Synchronizacja jest odrębnym przypadkiem użycia: pobieramy dane od dostawcy i na ich podstawie przygotowujemy rekord. Wydzielając go, nie musimy umieszczać tego procesu ani w runnerze, ani w kodzie pobierającym HTTP.
- **Czego nie robi?** Nie zna szczegółów URL ani JSON-a — to odpowiedzialność `AlphaVantageQuoteClient`, dostępnego przez interfejs `StockQuoteClient`. Nie ustala też sam momentu startu i listy symboli; robi to runner.
- **Jakie dane otrzymuje?** Symbol, nazwę i walutę od wywołującego; tylko cena pochodzi od klienta. Otrzymana cena nie musi być ceną w czasie rzeczywistym — zależy to od dostawcy i planu.

**Schemat pracy `synchronize(...)`:**

```text
Runner przekazuje symbol, nazwę i walutę
          │
          ▼
1. quoteClient.fetchPrice(symbol)
          │ cena                   └─ wyjątek → przerwij tę metodę
          ▼                                     bez wywołania repozytorium
2. stockRepository.findBySymbol(symbol)
          │
          ├─ znaleziono → użyj istniejącego Stock
          └─ brak      → new Stock(...) w pamięci
          ▼
3. updateDetails(...) → ustaw dane na obiekcie
          ▼
4. saveAndFlush(...) → zleć zapis i synchronizację z bazą
```

**Zależności otrzymujemy wcześniej w konstruktorze:** klient i repozytorium są narzędziami serwisu, a nie kolejnymi etapami każdego wywołania metody. `findBySymbol` i zapis są osobnymi operacjami, nie atomowym upsertem. `flush` nie jest ogólnie tym samym co commit. W razie błędu zapisu metoda nie obiecuje sukcesu; runner obsłuży błąd tego symbolu.

### 7.0. Piszemy serwis etapami

#### Co tutaj budujemy i jaka jest rola tego pliku?

Tworzymy klasę **`StockSynchronizationService` (`@Service`)**, która pełni rolę **łącznika (koordynatora)** między światem zewnętrznym (klientem API z punktu 6) a Twoją bazą danych Oracle (`StockRepository`).

*   **Dlaczego osobny serwis?** Dotychczasowy `StockService` obsługuje zwykłe żądania użytkownika z frontendu (CRUD). Nowy serwis ma jedno, wyspecjalizowane zadanie: **pobrać aktualną cenę z giełdy i upewnić się, że w bazie danych znajduje się aktualny wpis dla danej spółki**.
*   **Czego ta klasa NIE robi:** Nie wie, jak połączyć się z internetem ani jak wygląda JSON (to rola `StockQuoteClient`). Nie uruchamia się też sama przy starcie programu (tym zajmie się Runner w punkcie 8).

#### Schemat działania metody `synchronize(...)` (4 etapy):

1.  **Zależności (Konstruktor):** Serwis pobiera dwa narzędzia: `StockQuoteClient` (do zdobycia ceny z sieci) oraz `StockRepository` (do rozmowy z bazą Oracle).
2.  **Pobranie ceny:** Wywołuje `quoteClient.fetchPrice(symbol)`. *Ważna zasada:* robimy to na samym początku — jeśli API zwróci błąd (`QuoteException`), metoda natychmiast przerywa pracę i nie dotyka bazy danych.
3.  **Wyszukanie lub utworzenie obiektu (`Optional`):** Sprawdza w bazie przez `findBySymbol(symbol)`, czy spółka już istnieje. Jeśli tak — pobiera ją; jeśli nie — tworzy nowy obiekt `new Stock(...)` w pamięci programu.
4.  **Aktualizacja i zapis:** Wpisuje najświeższe dane (`updateDetails`) i zapisuje całość w tabeli `STOCKS` (`saveAndFlush`).

**Zanim zaczniesz:** sprawdź, że masz `Stock`, `StockRepository.findBySymbol(...)`, `StockQuoteClient` i klienta z punktu 6. Ten serwis nie jest zamiennikiem dotychczasowego `StockService`. Poniższe fragmenty składają się na jeden nowy plik; kompletny wzór jest w punkcie 7.1.

#### Krok 1 — szkielet i zależności

Utwórz `backend/src/main/java/pl/stockpulse/stock/StockSynchronizationService.java`:

```java
package pl.stockpulse.stock;

import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class StockSynchronizationService {
    private final StockQuoteClient quoteClient;
    private final StockRepository stockRepository;

    public StockSynchronizationService(StockQuoteClient quoteClient, StockRepository stockRepository) {
        this.quoteClient = quoteClient;
        this.stockRepository = stockRepository;
    }
}
```

`@Service` oznacza komponent Springa pełniący rolę serwisu. Dwa pola to jego współpracownicy: jeden dostarcza cenę, drugi zapewnia dostęp do akcji. Spring tworząc ten serwis dostarcza je przez konstruktor. `this.quoteClient` to pole obiektu, a `quoteClient` po prawej stronie to parametr konstruktora; analogicznie dla repozytorium. `final` zabezpiecza przed ponownym przypisaniem referencji do pola.

#### Krok 2 — metoda dla jednego symbolu

Przed ostatnią klamrą klasy dodaj szkielet:

```java
public void synchronize(String symbol, String name, String currency) {
    BigDecimal price = quoteClient.fetchPrice(symbol);
}
```

`public` pozwoli runnerowi wywołać metodę. `void` oznacza, że nie zwracamy wyniku wywołującemu; nie oznacza, że metoda nie robi niczego. Parametry to symbol oraz ustalone przez nas nazwa i waluta. Klient pobiera tylko cenę. Jeżeli `fetchPrice` zgłosi wyjątek, metoda przerwie działanie, więc nie przejdzie do zapisu.

#### Krok 3 — znajdź akcję albo przygotuj nową

W tej samej metodzie, **po pobraniu ceny**, dodaj:

```java
Stock stock = stockRepository.findBySymbol(symbol)
        .orElseGet(() -> new Stock(symbol, name, price, currency));
```

`findBySymbol` zwraca `Optional<Stock>`, czyli opakowanie: może zawierać znaleziony obiekt albo być puste. `orElseGet` zwraca znalezioną akcję, a gdy brak wyniku, wykonuje lambdę `() -> new Stock(...)`. Puste `()` oznacza, że lambda nie przyjmuje argumentów; po `->` opisujemy, jak utworzyć nowy obiekt. `new Stock(...)` tworzy obiekt w pamięci, a **nie** zapis w bazie.

#### Krok 4 — przygotuj i zapisz obiekt

W tej samej metodzie dopisz po poprzednim fragmencie:

```java
stock.updateDetails(symbol, name, price, currency);
stockRepository.saveAndFlush(stock);
```

Pierwsza linia aktualizuje obiekt znaleziony albo nowo utworzony; druga zleca repozytorium zapis i synchronizację zmian. `flush` nie jest ogólnie tym samym co `commit`. Dla istniejącej akcji podmieniamy też nazwę i walutę na wartości z naszej listy — to świadoma decyzja, nie dane automatycznie uzyskane od dostawcy.

**Kontrola:** porównaj z punktem 7.1: jedna metoda, jedna kolejność: cena → wyszukanie/stworzenie → aktualizacja → zapis. Ta metoda sama nie wystartuje przy uruchomieniu backendu; w punkcie 8 stworzymy wywołującego. Wyszukanie i zapis są tu osobne, więc nie gwarantujemy pełnej odporności na wyścigi.

### 7.1. Pełny plik `backend/src/main/java/pl/stockpulse/stock/StockSynchronizationService.java`

```java
package pl.stockpulse.stock;

import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class StockSynchronizationService {

    private final StockQuoteClient quoteClient;
    private final StockRepository stockRepository;

    public StockSynchronizationService(StockQuoteClient quoteClient, StockRepository stockRepository) {
        this.quoteClient = quoteClient;
        this.stockRepository = stockRepository;
    }

    public void synchronize(String symbol, String name, String currency) {
        BigDecimal price = quoteClient.fetchPrice(symbol);

        Stock stock = stockRepository.findBySymbol(symbol)
                .orElseGet(() -> new Stock(symbol, name, price, currency));

        stock.updateDetails(symbol, name, price, currency);
        stockRepository.saveAndFlush(stock);
    }
}
```

### 7.2. Skąd serwis bierze współpracowników?

`private final StockQuoteClient quoteClient` to pole przechowujące klienta cen. `private final StockRepository stockRepository` to pole repozytorium. Konstruktor przyjmuje oba obiekty, a `this.quoteClient = quoteClient` zapisuje parametr w polu. Spring dostarczy implementację klienta i repozytorium, gdy utworzy serwis.

To takie samo wstrzykiwanie przez konstruktor, które ćwiczyliśmy przy `StockService`. `final` oznacza, że pole nie zostanie przypisane do innej referencji; nie oznacza, że dane w bazie są niezmienne.

### 7.3. Prześledźmy `synchronize` linia po linii

```java
BigDecimal price = quoteClient.fetchPrice(symbol);
```

Najpierw pytamy dostawcę. Jeśli klient zgłosi wyjątek, następne linie metody nie wykonają się, więc nie tworzymy ani nie zmieniamy rekordu. To świadoma kolejność: **najpierw sprawdzona cena, potem zmiana danych**.

```java
Stock stock = stockRepository.findBySymbol(symbol)
        .orElseGet(() -> new Stock(symbol, name, price, currency));
```

`findBySymbol` zwraca `Optional<Stock>`. Jeśli obiekt istnieje, `orElseGet` zwróci go. Jeśli nie, wykona `() -> new Stock(...)` i zwróci nową encję. `() -> ...` to lambda bez parametrów: „jeśli trzeba, wykonaj to wyrażenie”. Samo `new Stock(...)` tworzy obiekt w pamięci, nie zapisuje jeszcze bazy.

```java
stock.updateDetails(symbol, name, price, currency);
stockRepository.saveAndFlush(stock);
```

`updateDetails` ustawia pola na obiekcie znalezionym albo nowym. Nowa encja dostaje te same wartości drugi raz — to drobne uproszczenie, by obie drogi kończyły się tym samym sposobem przygotowania danych. `saveAndFlush` prosi repozytorium o zapis i synchronizację zmian z bazą. **Flush nie jest ogólnie tym samym co commit.** W tym kodzie nie otaczamy całej metody zewnętrznym `@Transactional`; metoda repozytorium działa według swojej konfiguracji transakcyjnej.

Warto zauważyć granicę: `findBySymbol` i zapis to osobne operacje, a my nie rozwiązujemy tu wszystkich wyścigów ani równoczesnych edycji. Jeśli zapis jednego symbolu zawiedzie, runner złapie błąd i przejdzie dalej. Nie ponawiamy żądań automatycznie, żeby nie zużywać limitu.

## 8. `StockSyncRunner`: uruchomienie synchronizacji przy starcie

### Plan fazy — decydujemy kiedy, ile razy i co dalej po błędzie

**Mamy:** metodę synchronizującą jeden symbol. **Czego brakuje?** Kodu, który wywoła tę metodę przy starcie i poda jej nasze trzy symbole oraz ich metadane.

Można byłoby włożyć listę i pętlę do serwisu, ale tutaj rozdzielamy pytania: serwis odpowiada „jak przetworzyć jeden symbol?”, a runner „kiedy i dla jakiej listy to uruchomić?”. Dzięki temu łatwiej czytać oraz osobno przetestować oba zadania. To podział wybrany na potrzeby tego projektu, a nie jedyna architektura.

Po napisaniu runnera cały łańcuch jest złożony, ale nie włączamy od razu prawdziwej sieci. Najpierw w punkcie 10 sprawdzimy decyzje kodu z atrapami. Punkt 11 to dopiero świadoma próba z kluczem.

### Dlaczego potrzebujemy kolejnej klasy?

Serwis potrafi wykonać synchronizację **jednego** symbolu, ale ktoś musi zdecydować, kiedy ją wywołać i dla jakich symboli. `ApplicationRunner` jest mechanizmem Spring Boot uruchamianym w procesie startu aplikacji. Nasz runner przechowuje listę edukacyjnych symboli i wywołuje serwis kolejno.

### Co tutaj budujemy i jaka jest rola tego pliku?

Tworzymy **`StockSyncRunner` — komponent organizujący synchronizację przy starcie**. Posiada listę trzech przykładowych akcji i dla każdej wywołuje serwis. To odpowiedź na pytanie „kiedy i dla czego?”, a nie „jak dokładnie pobrać cenę?”.

- **Dlaczego osobny plik?** Logika synchronizacji jednego symbolu pozostaje w serwisie, natomiast decyzję o uruchomieniu i iteracji łatwo zobaczyć i przetestować osobno.
- **Co robi?** W zależności od konfiguracji Spring może go utworzyć, po czym podczas startu wywołuje `run`. Runner sprawdza klucz i kolejno wywołuje serwis; przy `RuntimeException` danego symbolu zapisuje ogólny komunikat i kontynuuje.
- **Czego nie robi?** Nie parsuje JSON-a i bezpośrednio nie zapisuje do repozytorium. Nie jest harmonogramem cyklicznym ani endpointem wywoływanym przez frontend. Nie gwarantuje sukcesu wszystkich symboli.

```text
start Spring Boot
   → warunek stock.sync.enabled
   → runner.run(...)
   → kontrola klucza
   → [AAPL, MSFT, IBM] → po kolei service.synchronize(...)
                              ├─ sukces → informacja w logu
                              └─ RuntimeException → ostrzeżenie → następny symbol
```

**Ważna granica:** przy `stock.sync.enabled=false` bean runnera nie powstaje. W przedstawionym kodzie brak właściwości i `matchIfMissing=true` mogą go natomiast włączyć. Podczas pracy ustaw `false` świadomie; dopiero późniejszy test ręczny może zużyć limit API i nadpisać dane akcji.

### 8.0. Budujemy runner małymi krokami

**Plan:** przygotować komponent startowy → dostarczyć mu serwis i klucz → zatrzymać się przy braku klucza → zdefiniować listę → wykonać pętlę, obsługując błędy każdego symbolu. Poniższe fragmenty trafiają do jednego nowego pliku. Finalny komplet importów i klamer sprawdzisz w punkcie 8.1.

**Zabezpieczenie:** na czas pisania ustaw `STOCK_SYNC_ENABLED=false`, upewnij się, że konfiguracja została wczytana, i nie uruchamiaj synchronizacji z prawdziwym kluczem. W przykładzie końcowym `matchIfMissing=true`: jeśli właściwość naprawdę nie zostanie ustawiona, runner może powstać. Kompilacja nie uruchamia runnera.

## Po co tworzymy `StockSyncRunner` i jak działa ten mechanizm?

Do tej pory napisaliśmy `StockSynchronizationService`, który potrafi pobrać cenę z internetu i zapisać ją w bazie dla **jednej** spółki. Brakuje nam jednak „wyzwalacza” — w Javie metoda sama się nie uruchomi, dopóki ktoś jej nie wywoła.

Tworzymy **`StockSyncRunner`** jako **automatyczny starter**, który uruchamia się raz przy starcie aplikacji Spring Boot, bierze naszą listę startową spółek (`AAPL`, `MSFT`, `IBM`) i dla każdej z nich wywołuje serwis synchronizacji.

#### Dlaczego używamy tutaj konkretnych elementów Springa i Javy?
1.  **`implements ApplicationRunner` (Kiedy to ruszy?):** To wbudowany interfejs Spring Boota. Kiedy aplikacja zakończy uruchamianie (połączy się z bazą Oracle i utworzy wszystkie serwisy), Spring automatycznie znajduje każdą klasę z tym interfejsem i wywołuje jej metodę `run(...)`.
2.  **`@ConditionalOnProperty(...)` (Bezpiecznik):** Działa jak główny wyłącznik. Jeśli w `.env` ustawisz `STOCK_SYNC_ENABLED=false`, Spring **w ogóle nie utworzy tej klasy w pamięci** — dzięki temu podczas pisania testów nie zużywasz darmowego limitu zapytań na giełdzie.
3.  **`Logger` (`LoggerFactory.getLogger(...)`):** Profesjonalny zamiennik `System.out.println` (z biblioteki SLF4J). Wypisuje w konsoli komunikaty z dokładnym czasem, nazwą klasy i poziomem ważności (`INFO` / `WARN`), a znak `{}` bezpiecznie podstawia symbol spółki bez ryzyka wycieku klucza API.
4.  **`private record TrackedStock(...)`:** Nowoczesny, jednoliniowy typ danych w Javie służący wyłącznie do wygodnego przechowania 3 informacji o spółce (`symbol`, `name`, `currency`) wewnątrz tej klasy, bez pisania zbędnych getterów i konstruktorów.
5.  **`try-catch` wewnątrz pętli `for` (Izolacja błędów):** Blok łapania błędów umieszczamy **w środku** pętli, a nie na zewnątrz. Dzięki temu, jeśli pobieranie pierwszej spółki (`AAPL`) zawiedzie, program zapisze ostrzeżenie w logach i spokojnie przejdzie do aktualizacji kolejnych spółek (`MSFT` i `IBM`).

#### Schemat myślenia przy pisaniu dowolnego Runnera (5 kroków):
1.  **Ustal warunki startu:** Dodaj `@Component`, `@ConditionalOnProperty` oraz `implements ApplicationRunner`.
2.  **Wstrzyknij narzędzia:** Przygotuj `Logger`, pole na serwis oraz klucz API w konstruktorze.
3.  **Zabezpiecz wejście (Early Return):** Na samym początku `run(...)` sprawdź, czy klucz API jest ustawiony — jeśli nie, wypisz ostrzeżenie i przerwij (`return`).
4.  **Przygotuj dane wejściowe:** Zdefiniuj mały `record` i utwórz stałą listę obiektów (`List.of(...)`).
5.  **Przetwórz w bezpiecznej pętli:** Przejdź pętlą `for` po liście i wywołuj serwis wewnątrz bloku `try-catch`, aby błąd jednego elementu nie zatrzymał całej reszty.

#### Krok 1 — plik i umowa startowa

Utwórz `backend/src/main/java/pl/stockpulse/stock/StockSyncRunner.java`. Dodaj pakiet, importy wymienione w pełnym pliku 8.1, a potem szkielet:

```java
@Component
@ConditionalOnProperty(name = "stock.sync.enabled", havingValue = "true", matchIfMissing = true)
public class StockSyncRunner implements ApplicationRunner {
    @Override
    public void run(ApplicationArguments args) {
    }
}
```

`@Component` pozwala Springowi wykryć klasę; `@ConditionalOnProperty` decyduje, czy bean ma powstać. Tu powstaje dla `true` albo brakującej właściwości, nie powstaje dla `false`. `implements ApplicationRunner` zobowiązuje nas do dostarczenia `run(...)`. Spring Boot wywołuje tę metodę w procesie startu. `args` zawiera argumenty startowe; w tym przykładzie ich nie używamy. Na razie metoda jest pusta i nie robi synchronizacji.

#### Krok 2 — pola i konstruktor

Wewnątrz klasy, **przed metodą `run`**, dodaj:

```java
private static final Logger log = LoggerFactory.getLogger(StockSyncRunner.class);
private final StockSynchronizationService synchronizationService;
private final String apiKey;

public StockSyncRunner(
        StockSynchronizationService synchronizationService,
        @Value("${ALPHA_VANTAGE_API_KEY:}") String apiKey) {
    this.synchronizationService = synchronizationService;
    this.apiKey = apiKey;
}
```

`log` pozwala bezpiecznie zapisać ogólne informacje. `static` oznacza pole należące do klasy, `final` brak możliwości ponownego przypisania pola. Konstruktor otrzymuje serwis jako bean i klucz z konfiguracji; `this...` zapisuje parametry w polach. Pusty tekst po dwukropku to wartość domyślna, nie prawdziwy klucz. Nie wypisuj wartości `apiKey` ani treści wyjątku, która może zawierać URL.

#### Krok 3 — sprawdź klucz przed jakimkolwiek wywołaniem serwisu

Wewnątrz `run`, jako pierwsze instrukcje, wpisz:

```java
if (apiKey.isBlank() || apiKey.equals("replace_with_api_key")) {
    log.warn("Stock synchronization skipped: provider key is not configured");
    return;
}
```

`||` oznacza „lub”; gdy klucz pusty/biały albo równy przykładowemu tekstowi, logujemy ogólny komunikat i `return` kończy `run`. To nie potwierdza poprawności innych kluczy. Tu nie tworzymy jeszcze listy ani nie wysyłamy żądań.

#### Krok 4 — typ elementu i lista

Przed ostatnią klamrą **klasy**, ale poza metodą `run`, dodaj:

```java
private record TrackedStock(String symbol, String name, String currency) {
}
```

`record` opisuje prosty typ danych z trzema składnikami. Java udostępnia m.in. metody `symbol()`, `name()` i `currency()`. `private` ogranicza widoczność tego zagnieżdżonego typu do klasy runnera. To nie jest encja `Stock` ani tabela; jest tylko opisem tego, co chcemy zsynchronizować.

W `run`, **po bloku `if` z poprzedniego kroku**, dodaj:

```java
List<TrackedStock> stocks = List.of(
        new TrackedStock("AAPL", "Apple Inc.", "USD"),
        new TrackedStock("MSFT", "Microsoft Corporation", "USD"),
        new TrackedStock("IBM", "International Business Machines Corporation", "USD")
);
```

`List<TrackedStock>` to lista elementów naszego typu; `List.of(...)` tworzy listę, której nie będziemy modyfikować. Nazwy i waluta są przez nas wpisane, nie pochodzą z JSON-a dostawcy. Na razie lista sama nie wywołuje serwisu.

#### Krok 5 — przetwórz każdy element i odizoluj błędy

W tej samej metodzie `run`, po liście, dodaj:

```java
for (TrackedStock stock : stocks) {
    try {
        synchronizationService.synchronize(stock.symbol(), stock.name(), stock.currency());
        log.info("Stock synchronization succeeded for {}", stock.symbol());
    } catch (RuntimeException exception) {
        log.warn("Stock synchronization failed for {}; existing data was not deliberately deleted", stock.symbol());
    }
}
```

`for (TrackedStock stock : stocks)` oznacza: kolejno przypisz każdy element listy do lokalnej zmiennej `stock` i wykonaj ciało pętli. `stock.symbol()` itd. odczytują składniki rekordu i przekazują je serwisowi. `try` obejmuje próbę dla jednego symbolu; `catch` przechwytuje `RuntimeException` i pozwala kontynuować kolejną iterację. Nie obejmuje każdego możliwego błędu Javy. `{}` w logu jest miejscem na symbol, a nie klucz.

**Kontrola:** porównaj cały plik z 8.1, szczególnie importy i klamry `run`, pętli, rekordu i klasy. Przy włączonej synchronizacji uruchomienie może wykonać do trzech żądań — nie włączaj jej jeszcze; najpierw testy z punktu 10.

### 8.1. Pełny plik `backend/src/main/java/pl/stockpulse/stock/StockSyncRunner.java`

```java
package pl.stockpulse.stock;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "stock.sync.enabled", havingValue = "true", matchIfMissing = true)
public class StockSyncRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(StockSyncRunner.class);

    private final StockSynchronizationService synchronizationService;
    private final String apiKey;

    public StockSyncRunner(
            StockSynchronizationService synchronizationService,
            @Value("${ALPHA_VANTAGE_API_KEY:}") String apiKey) {
        this.synchronizationService = synchronizationService;
        this.apiKey = apiKey;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (apiKey.isBlank() || apiKey.equals("replace_with_api_key")) {
            log.warn("Stock synchronization skipped: provider key is not configured");
            return;
        }

        List<TrackedStock> stocks = List.of(
                new TrackedStock("AAPL", "Apple Inc.", "USD"),
                new TrackedStock("MSFT", "Microsoft Corporation", "USD"),
                new TrackedStock("IBM", "International Business Machines Corporation", "USD")
        );

        for (TrackedStock stock : stocks) {
            try {
                synchronizationService.synchronize(stock.symbol(), stock.name(), stock.currency());
                log.info("Stock synchronization succeeded for {}", stock.symbol());
            } catch (RuntimeException exception) {
                log.warn("Stock synchronization failed for {}; existing data was not deliberately deleted", stock.symbol());
            }
        }
    }

    private record TrackedStock(String symbol, String name, String currency) {
    }
}
```

### 8.2. Dlaczego `ApplicationRunner` i przełącznik?

`implements ApplicationRunner` oznacza, że klasa realizuje interfejs Spring Boot. Spring wywoła metodę `run(ApplicationArguments args)` w procesie uruchamiania aplikacji. `args` zawiera argumenty startowe; w tej lekcji ich nie używamy.

`@ConditionalOnProperty(...)` mówi Springowi, aby utworzył runner, gdy `stock.sync.enabled` ma wartość `true` lub nie ustawiono właściwości (`matchIfMissing = true`). Gdy ustawimy `false`, bean runnera nie powstanie, więc nie wykona żądań. Pozostałe klasy mogą nadal zostać utworzone; sam ich konstruktor nie wysyła HTTP.

### 8.3. Co robi sprawdzenie klucza?

Jeżeli klucz jest pusty lub nadal równy przykładowemu `replace_with_api_key`, runner wypisuje ostrzeżenie i `return` kończy metodę **przed utworzeniem żądań HTTP**. Nie wpisujemy klucza do logu. Jeśli masz inną przykładową wartość, zmień ją albo usuń z lokalnej konfiguracji; nie zakładamy, że kod rozpozna każdy fikcyjny klucz.

Brak klucza lub awaria dostawcy nie powinna sama w sobie wyłączyć backendu. Natomiast jeśli Oracle lub konfiguracja Springa nie pozwolą aplikacji w ogóle wystartować, runner może nie zostać osiągnięty — to osobny problem.

### 8.4. Lista i pętla

`private record TrackedStock(...)` to mały typ danych używany tylko wewnątrz runnera: przechowuje symbol, nazwę i walutę z naszej konfiguracji. `List.of(...)` tworzy listę trzech takich obiektów. To metadane wpisane przez nas, nie dane pobrane z odpowiedzi API.

Pętla `for (TrackedStock stock : stocks)` czyta się: dla każdego elementu listy nazwij bieżący element `stock` i wykonaj kod w klamrach. `stock.symbol()` i pozostałe wywołania to metody dostępu rekordu.

### 8.5. Dlaczego `try/catch` znajduje się wewnątrz pętli?

Chcemy próbować symbole niezależnie. Jeśli `AAPL` się nie uda, `catch` zapisze ogólne ostrzeżenie, a pętla przejdzie do `MSFT`. Gdyby `try/catch` obejmował całą pętlę od zewnątrz, pierwszy błąd mógłby przerwać resztę.

Łapiemy `RuntimeException` celowo **na granicy zadania startowego**, aby awaria pojedynczego symbolu nie przerywała całej aplikacji. Logujemy tylko znany symbol, nie `exception`, jego treść ani pełny URL. To chroni klucz, ale utrudnia diagnostykę — na potrzeby nauki najpierw rozpoznajemy rodzaj problemu przez bezpieczne testy i konfigurację. W systemie produkcyjnym zaprojektowalibyśmy dokładniejsze, redagowane logowanie i metryki.

Log nie twierdzi, że każdy błąd jest błędem dostawcy: może dotyczyć także zapisu do bazy. Nie usuwamy świadomie istniejących danych przy błędzie, ale przy awarii transakcji lub równoczesnych zmianach trzeba analizować rzeczywisty stan Oracle.

## 9. Co dzieje się podczas sukcesu, limitu i błędu?

### Scenariusz A: nowy symbol i poprawna cena

```text
runner: AAPL
 → klient pyta o AAPL
 → odpowiedź ma symbol AAPL i poprawną cenę
 → serwis pyta bazę: czy AAPL istnieje?
 → nie istnieje: nowy Stock z nazwą i walutą z konfiguracji
 → saveAndFlush → Oracle
 → log sukcesu
```

Późniejszy `GET /api/v1/stocks` odczytuje rekord z naszej bazy. **Nie odpytuje wtedy dostawcy ponownie**.

### Scenariusz B: rekord już istnieje

Serwis otrzymuje cenę, znajduje encję po symbolu, ustawia skonfigurowaną nazwę i walutę oraz nową cenę. Zapis aktualizuje rekord zamiast celowo tworzyć drugi o tym samym symbolu. Wartość wpisana ręcznie może zostać nadpisana.

### Scenariusz C: limit albo niepoprawna odpowiedź

Dostawca może zwrócić HTTP 200, ale zamiast `Global Quote` przesłać `Note` lub `Information`. Nasz parser zgłasza `QuoteException`. Serwis nie dochodzi do operacji na repozytorium dla tego symbolu, runner zapisuje ogólne ostrzeżenie i próbuje kolejny.

### Scenariusz D: błąd sieci albo bazy

Błąd HTTP może wystąpić jeszcze przed parserem. Błąd Oracle może wystąpić po otrzymaniu ceny. Runner łapie wyjątek dla bieżącego symbolu i nie wpisuje go jako fikcyjnej ceny. Błędy różnych symboli nie mają wspólnej transakcji obejmującej wszystkie trzy: zapis pierwszego nie jest automatycznie cofany tylko dlatego, że drugi zawiódł.

## 10. Testy jednostkowe bez prawdziwej sieci
!TUTAJ!
### Plan fazy — sprawdzamy pojedyncze decyzje, nie cały świat naraz

**Mamy:** klienta, serwis i runner. **Nie wiemy jeszcze:** czy kod zachowuje się zgodnie z naszymi decyzjami. Nie potrzebujemy od razu pytać prawdziwego dostawcy, aby sprawdzić np. reakcję parsera na brak symbolu.

Podzielimy testy według odpowiedzialności: parser dostaje przygotowaną mapę, serwis dostaje atrapę klienta i repozytorium, a runner — atrapę serwisu. Dzięki temu dla każdego błędu łatwiej zobaczyć, **która decyzja** nie działa. Te testy nie zastępują testu współpracy z prawdziwym Oracle lub lokalnym serwerem HTTP — wskazujemy to przy każdym przykładzie.

### Co chcemy sprawdzić?

1. Parser poprawnie odczytuje cenę i odrzuca komunikat dostawcy lub zły symbol.
2. Serwis nie zapisuje danych, jeśli klient zgłosi błąd.
3. Serwis zapisuje nowy rekord i aktualizuje istniejący.
4. Runner pomija pracę bez klucza oraz kontynuuje po awarii jednego symbolu.

To testy jednostkowe z atrapami i przykładowymi mapami. Nie dowodzą rzeczywistej współpracy HTTP ani Oracle. Dodatkowy test integracyjny na osobnej bazie i lokalnym serwerze HTTP byłby następnym krokiem, ale nie wysyłamy prawdziwego klucza do testu.

### 10.0. Jak czytać i pisać testy — zanim skopiujesz pełne pliki

W tej fazie nie tworzymy produkcyjnych komponentów. W `backend/src/test/java/pl/stockpulse/stock/` umieścimy trzy osobne pliki testowe. Pakiet jest taki sam jak w kodzie głównym, ale katalog to **`src/test`**, nie `src/main`. Testy poniżej nie ładują kontekstu Springa i nie wysyłają prawdziwego HTTP.

Przy każdym teście używaj planu **przygotuj → wykonaj → sprawdź** (Arrange → Act → Assert):

1. **Parser:** przygotuj przykładową zagnieżdżoną mapę podobną do odpowiedzi dostawcy → wywołaj `parsePrice` → sprawdź wynik lub wyjątek. To test przetwarzania danych w pamięci, nie sieci.
2. **Serwis:** przygotuj atrapy klienta i repozytorium oraz ustaw ich odpowiedzi → wywołaj `synchronize` → zweryfikuj wywołania i wartości. Atrapa repozytorium nie dowodzi rzeczywistego zapisu w Oracle.
3. **Runner:** przygotuj atrapę serwisu → wywołaj `run` ręcznie → sprawdź, dla których symboli metoda została wywołana, również po symulowanym błędzie. To nie testuje automatycznego startu Springa ani warunku `@ConditionalOnProperty`.

Czytając kod, `@Test` wskazuje metodę testową, `assertEquals` porównuje oczekiwaną i rzeczywistą wartość, a `assertThrows` sprawdza zgłoszenie określonego typu wyjątku. W Mockito `mock(...)` tworzy atrapę, `when(...).thenReturn(...)` ustala odpowiedź, `verify(...)` sprawdza wywołanie, a `doThrow(...)` pozwala zasymulować wyjątek w metodzie `void`. Przykłady w następnych punktach pokazują konkretne zastosowania; **nie wszystkie testy udowadniają wszystko**.

Twórz pliki po kolei, przepisując w każdym importy, klasę i poszczególne metody testowe z podanego kompletnego wzoru. Po każdym teście zaznacz sobie trzy fazy: jakie dane przygotowuje, co dokładnie wywołuje i co sprawdza. Polecenie uruchomienia wszystkich testów jest w punkcie 10.4; istniejące testy Spring/Oracle nadal mogą wymagać dostępnej bazy.

### Rola pliku testowego klienta — co sprawdzamy, a czego nie?

`AlphaVantageQuoteClientTest` sprawdza **parser odpowiedzi**, czyli decyzje podejmowane przez `parsePrice`. Przygotowuje mapy w pamięci, które przypominają odpowiedzi dostawcy, i pyta parser o wynik lub oczekiwany błąd.

```text
przykładowa mapa → parsePrice(...) → sprawdzenie ceny / wyjątku
```

Test poprawnego przypadku chroni drogę sukcesu; osobne przypadki informacji dostawcy, innego symbolu i ceny wymagającej zaokrąglenia sprawdzają drogi odmowy. Ten plik **nie wykonuje HTTP**, nie weryfikuje klucza, nie sprawdza rzeczywistego formatu odpowiedzi dostawcy i nie zapisuje do bazy. Przeczytaj każdy test: co przygotowuje, co wywołuje, co porównuje.

### 10.1. Parser — `backend/src/test/java/pl/stockpulse/stock/AlphaVantageQuoteClientTest.java`

```java
package pl.stockpulse.stock;

import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AlphaVantageQuoteClientTest {

    @Test
    void readsValidPrice() {
        Map<String, Object> response = Map.of("Global Quote", Map.of(
                "01. symbol", "AAPL",
                "05. price", "180.2500"));

        assertEquals(new BigDecimal("180.2500"),
                AlphaVantageQuoteClient.parsePrice(response, "AAPL"));
    }

    @Test
    void rejectsProviderInformation() {
        Map<String, Object> response = Map.of("Information", "Limit reached");
        assertThrows(QuoteException.class,
                () -> AlphaVantageQuoteClient.parsePrice(response, "AAPL"));
    }

    @Test
    void rejectsWrongSymbol() {
        Map<String, Object> response = Map.of("Global Quote", Map.of(
                "01. symbol", "MSFT",
                "05. price", "180.2500"));
        assertThrows(QuoteException.class,
                () -> AlphaVantageQuoteClient.parsePrice(response, "AAPL"));
    }

    @Test
    void rejectsPriceThatNeedsRounding() {
        Map<String, Object> response = Map.of("Global Quote", Map.of(
                "01. symbol", "AAPL",
                "05. price", "1.12345"));
        assertThrows(QuoteException.class,
                () -> AlphaVantageQuoteClient.parsePrice(response, "AAPL"));
    }
}
```

`Map.of(...)` tworzy przykładową mapę w pamięci. Nie wykonujemy `restClient.get()`, nie potrzebujemy klucza i nie wysyłamy żądania. `assertThrows` sprawdza odmowę; test ceny porównuje `BigDecimal` o tej samej skali 4.

### Rola pliku testowego serwisu — po co atrapy?

`StockSynchronizationServiceTest` sprawdza **decyzje serwisu**, bez kontaktu z dostawcą i Oracle. Zamiast prawdziwych współpracowników konstruuje atrapy klienta i repozytorium, a następnie przekazuje je serwisowi przez konstruktor.

```text
ustaw odpowiedzi atrap → service.synchronize(...) → sprawdź zapis / jego brak
```

Przypadki odpowiadają na trzy pytania: czy serwis przygotuje nowy rekord przy pustym `Optional`, czy zmieni istniejący obiekt, i czy zaniecha pracy z repozytorium po błędzie klienta. `verify` sprawdza wywołanie atrapy — **nie dowodzi, że Oracle przyjął zapis**. Do sprawdzenia współpracy z prawdziwą bazą potrzebny byłby osobny test integracyjny.

### 10.2. Serwis — `backend/src/test/java/pl/stockpulse/stock/StockSynchronizationServiceTest.java`

```java
package pl.stockpulse.stock;

import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StockSynchronizationServiceTest {

    private final StockQuoteClient client = mock(StockQuoteClient.class);
    private final StockRepository repository = mock(StockRepository.class);
    private final StockSynchronizationService service =
            new StockSynchronizationService(client, repository);

    @Test
    void createsStockWhenSymbolIsMissing() {
        when(client.fetchPrice("AAPL")).thenReturn(new BigDecimal("180.2500"));
        when(repository.findBySymbol("AAPL")).thenReturn(Optional.empty());

        service.synchronize("AAPL", "Apple Inc.", "USD");

        verify(repository).saveAndFlush(argThat(stock ->
                stock.getSymbol().equals("AAPL")
                        && stock.getName().equals("Apple Inc.")
                        && stock.getCurrency().equals("USD")
                        && stock.getPrice().compareTo(new BigDecimal("180.2500")) == 0));
    }

    @Test
    void updatesExistingStock() {
        Stock existing = new Stock("AAPL", "Old name", new BigDecimal("1.0000"), "USD");
        when(client.fetchPrice("AAPL")).thenReturn(new BigDecimal("180.2500"));
        when(repository.findBySymbol("AAPL")).thenReturn(Optional.of(existing));

        service.synchronize("AAPL", "Apple Inc.", "USD");

        assertEquals("Apple Inc.", existing.getName());
        assertEquals(new BigDecimal("180.2500"), existing.getPrice());
        verify(repository).saveAndFlush(existing);
    }

    @Test
    void doesNotSaveWhenProviderFails() {
        when(client.fetchPrice("AAPL")).thenThrow(new QuoteException("Unavailable"));

        assertThrows(QuoteException.class,
                () -> service.synchronize("AAPL", "Apple Inc.", "USD"));
        verify(repository, never()).findBySymbol("AAPL");
        verify(repository, never()).saveAndFlush(any(Stock.class));
    }
}
```

`mock(...)` tworzy atrapę, a `when(...).thenReturn(...)` ustawia odpowiedź. `verify(...)` sprawdza, czy serwis wywołał repozytorium z właściwym obiektem. W ostatnim teście klient rzuca wyjątek, więc kod nie powinien dojść ani do wyszukiwania, ani do zapisu. Nie uruchamiamy tu transakcji ani prawdziwego Springa.

### Rola pliku testowego runnera — co ma się wydarzyć po błędzie?

`StockSyncRunnerTest` sprawdza **sterowanie przebiegiem pętli**. Test sam tworzy runner z atrapą serwisu i ręcznie wywołuje `run` — nie uruchamia całej aplikacji ani rzeczywistego HTTP.

```text
pusty klucz → run → brak wywołań serwisu
błąd AAPL   → run → mimo błędu runner próbuje również pozostałe symbole
```

Atrapa pozwala bezpiecznie zasymulować wyjątek dla pierwszego symbolu. Dzięki temu możemy sprawdzić kontynuację pętli bez zużycia limitu. Ten test **nie weryfikuje** tworzenia beana przez Spring, wartości `@ConditionalOnProperty` ani poprawności prawdziwego klucza.

### 10.3. Runner — `backend/src/test/java/pl/stockpulse/stock/StockSyncRunnerTest.java`

```java
package pl.stockpulse.stock;

import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class StockSyncRunnerTest {

    @Test
    void skipsWhenKeyIsMissing() {
        StockSynchronizationService service = mock(StockSynchronizationService.class);
        StockSyncRunner runner = new StockSyncRunner(service, "");

        runner.run(null);

        verify(service, never()).synchronize(anyString(), anyString(), anyString());
    }

    @Test
    void continuesAfterOneSymbolFails() {
        StockSynchronizationService service = mock(StockSynchronizationService.class);
        doThrow(new QuoteException("Unavailable"))
                .when(service).synchronize("AAPL", "Apple Inc.", "USD");
        StockSyncRunner runner = new StockSyncRunner(service, "test-key-not-real");

        runner.run(null);

        verify(service).synchronize("AAPL", "Apple Inc.", "USD");
        verify(service).synchronize("MSFT", "Microsoft Corporation", "USD");
        verify(service).synchronize("IBM", "International Business Machines Corporation", "USD");
    }
}
```

`test-key-not-real` jest tylko wartością w pamięci testu; atrapa serwisu nie wykonuje HTTP. `run(null)` jest bezpieczne w tej wersji, bo runner nie korzysta z argumentów. Test pokazuje, że po wyjątku dla pierwszego symbolu runner wywołuje kolejne. **Nie testuje** samego `@ConditionalOnProperty`, ponieważ tworzymy obiekt przez `new`, a nie uruchamiamy kontekstu Springa.

### 10.4. Uruchomienie testów

Z katalogu `backend`:

```powershell
.\mvnw.cmd '-Dtest=AlphaVantageQuoteClientTest,StockSynchronizationServiceTest,StockSyncRunnerTest' test
```

Potem sprawdź pełny zestaw:

```powershell
.\mvnw.cmd test
```

Nowe testy nie używają sieci ani Oracle. Pełny zestaw może nadal potrzebować Oracle dla wcześniejszych testów kontekstu/repozytorium. Punkt 3.3 jest ważny: bez wyłączenia runnera w **każdym** teście ładującym kontekst można niechcący wysłać prawdziwe zapytania. Jeśli pojawi się błąd kompilacji lub Mockito na JDK 25, podeślij pierwszy istotny komunikat bez sekretów.

## 11. Bezpieczne pierwsze uruchomienie i weryfikacja

### Plan fazy — najpierw bezpiecznie, dopiero potem jedno prawdziwe uruchomienie

**Mamy:** komplet kodu i testy jednostkowe. Najpierw upewniamy się, że aplikacja działa z wyłączonym runnerem. Dopiero potem, znając limit konta, świadomie włączamy jedną próbę z prawdziwym kluczem. To kolejność zmniejszająca ryzyko niepotrzebnego wykorzystania limitu i przypadkowego nadpisania ręcznych danych.

Przed startem pamiętaj o decyzji z punktu 2: dla trzech wybranych symboli udana synchronizacja może nadpisać nazwę, walutę i cenę albo dodać usunięty symbol ponownie.

### 11.1. Sprawdzenie bez zewnętrznych żądań

1. Upewnij się, że testy z punktu 10 przechodzą.
2. Ustaw `STOCK_SYNC_ENABLED=false` w lokalnym `.env` i uruchom Oracle oraz backend tak jak wcześniej.
3. Sprawdź, że `GET /api/v1/stocks` działa. Przy wyłączonym runnerze nie powinno być nowych zapytań do dostawcy.
4. Zatrzymaj backend przez `Ctrl+C`.

### 11.2. Jedna świadoma próba z prawdziwym kluczem

1. Sprawdź aktualny limit konta dostawcy. Trzy symbole to do trzech wywołań w jednym starcie.
2. W lokalnym `.env` ustaw `STOCK_SYNC_ENABLED=true` i własny `ALPHA_VANTAGE_API_KEY`. Nie przesyłaj ich tutaj.
3. Uruchom backend **z katalogu `backend`**:

```powershell
.\mvnw.cmd spring-boot:run
```

4. W logach szukaj bezpiecznych komunikatów o sukcesie lub niepowodzeniu dla poszczególnych symboli. Nie oczekuj surowej odpowiedzi ani klucza.
5. W drugim terminalu wykonaj:

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/v1/stocks'
```

Jeśli startowa synchronizacja się jeszcze wykonuje, odczekaj, aż pojawią się logi dla trzech symboli, i dopiero wtedy sprawdź listę. Poprawny wynik może zawierać także Twoje wcześniejsze ręcznie dodane rekordy. Cena może być opóźniona; nie traktuj jej jako aktualnej ceny transakcyjnej.

Po sprawdzeniu możesz ponownie ustawić `STOCK_SYNC_ENABLED=false`, aby kolejne restarty nie zużywały limitu. Zmiana `.env` wymaga ponownego startu procesu, który już wczytał konfigurację.

### Co zrobić, jeśli nie widać wszystkich trzech rekordów?

Nie próbuj restartować aplikacji wiele razy — każdy start może ponowić żądania. Sprawdź, czy runner był włączony, czy klucz nie jest pusty/przykładowy, czy dostawca ma dostępny limit oraz czy symbole i konto są obsługiwane. Jeżeli wybrany symbol zawiódł, wcześniejsze dane pozostają; brak ceny nie tworzy nowego fałszywego rekordu.

Nie przesyłaj tutaj klucza, pełnych URL dostawcy ani zawartości `.env`. Wystarczy informacja, dla którego z trzech publicznych symboli pojawił się ogólny komunikat i czy pozostałe zadziałały.

## 12. Diagnostyka, ograniczenia i pytania do nauki

### Typowe problemy

| Objaw | Co sprawdzić? |
|---|---|
| Synchronizacja pominięta | `STOCK_SYNC_ENABLED` oraz czy klucz jest skonfigurowany, bez pokazywania go komukolwiek |
| Komunikat niepowodzenia jednego symbolu | Dostępność planu i limitu, połączenie oraz stan bazy; nie restartuj wielokrotnie |
| Błąd kompilacji `RestClient` lub timeoutu | Czy aplikacja ma wygenerowany starter Web i Spring Boot 4.1.2? Podeślij komunikat kompilatora |
| Dwa beany `StockQuoteClient` | Czy nie utworzyłeś drugiej implementacji? Spring potrzebuje jednoznacznego wyboru |
| Testy wysyłają prawdziwe żądania | Sprawdź każdy test z `@SpringBootTest` i ustawienie z punktu 3.3; wyłącz runner przed ponowieniem |
| Dane zmieniły się po restarcie | To przewidziane: udana synchronizacja nadpisuje cenę oraz skonfigurowaną nazwę i walutę trzech symboli |
| Błąd bazy przy starcie | Sprawdź gotowość Oracle i wcześniejszy kod błędu, nie podawaj hasła |

### Pytania do powtórki

1. Dlaczego nasze `GET /api/v1/stocks` nie musi podczas każdego żądania pytać zewnętrznego API?
2. Jak różni się `StockQuoteClient` od `AlphaVantageQuoteClient`?
3. Co oznacza `implements` i dlaczego `@Override` pomaga kompilatorowi?
4. Dlaczego przed zapisem sprawdzamy kształt odpowiedzi, nawet jeśli dostawca zwraca HTTP 200?
5. Skąd w tej wersji pochodzą nazwa i waluta, a skąd cena?
6. Co się stanie, jeśli klient zgłosi wyjątek przed `findBySymbol`?
7. Dlaczego `try/catch` jest wewnątrz pętli, a nie tylko wokół całego procesu?
8. Co dokładnie testuje sztuczna mapa w `AlphaVantageQuoteClientTest` i czego nie dowodzi?
9. Dlaczego test z `new StockSyncRunner(...)` nie sprawdza `@ConditionalOnProperty`?
10. Co stanie się z ręcznie usuniętym `AAPL` przy następnym udanym starcie?

### Odpowiedzi w skrócie

1. Odczytuje wcześniej zapisane dane z Oracle; dostawcę odpytuje osobny runner przy starcie.
2. Interfejs opisuje operację, implementacja zna szczegóły konkretnego dostawcy.
3. Klasa realizuje interfejs; `@Override` pozwala sprawdzić zgodność metody.
4. Odpowiedź może zawierać informację o limicie, błąd albo niepełne dane.
5. Nazwa i waluta są jawną lokalną konfiguracją tych trzech symboli; cena pochodzi z API.
6. Serwis nie dochodzi do wyszukiwania i zapisu dla tego symbolu.
7. Żeby awaria jednego symbolu nie zatrzymała prób kolejnych.
8. Sprawdza nasz parser dla przykładowej mapy, a nie prawdziwą sieć czy format odpowiedzi w przyszłości.
9. Warunki tworzenia beanów są obsługiwane przez Spring, a obiekt w teście utworzyliśmy sami.
10. Udana synchronizacja może dodać go ponownie — to świadoma reguła MVP.

### Ograniczenia, których nie ukrywamy

- Nie zapisujemy czasu notowania ani czasu synchronizacji i nie prezentujemy historii.
- Metadane nazwy i waluty są lokalne; nie używamy ich jako rozwiązania dla dowolnego symbolu.
- Nie ma automatycznego ponawiania, harmonogramu ani blokad współbieżności.
- Klient wysyła klucz w parametrze URL wymaganym przez dostawcę. Nie logujemy adresu ani wyjątków zawierających URL; także konfiguracja proxy i narzędzia monitorujące muszą unikać zapisu sekretów.
- Nie testowaliśmy tu prawdziwego formatu odpowiedzi, rzeczywistego limitu konta ani atomowości współbieżnego upsertu. Przed produkcją potrzebne są dodatkowe testy integracyjne, bezpieczne logowanie i strategia spójności.

## 13. Mapa plików i lista kontrolna

```text
backend/
├── src/main/resources/application.properties          ← jedna nowa właściwość
├── src/main/java/pl/stockpulse/stock/
│   ├── QuoteException.java                            ← nowy
│   ├── StockQuoteClient.java                          ← nowy interfejs
│   ├── AlphaVantageQuoteClient.java                   ← nowy klient HTTP
│   ├── StockSynchronizationService.java              ← nowy serwis
│   └── StockSyncRunner.java                           ← nowy runner
└── src/test/java/pl/stockpulse/
    ├── BackendApplicationTests.java                   ← wyłączenie runnera
    └── stock/
        ├── StockRepositoryTest.java                   ← wyłączenie runnera
        ├── AlphaVantageQuoteClientTest.java           ← nowy
        ├── StockSynchronizationServiceTest.java       ← nowy
        └── StockSyncRunnerTest.java                   ← nowy
```

- [ ] Wiem, które dane pochodzą od dostawcy, a które z naszej konfiguracji.
- [ ] Klucz jest tylko lokalnie; `.env.example` i kod nie zawierają prawdziwego klucza.
- [ ] Wszystkie testy ładujące kontekst mają wyłączoną synchronizację.
- [ ] Nowe testy i pełny zestaw przechodzą bez kontaktu z rzeczywistym API.
- [ ] Świadoma próba ręczna mieści się w limicie dostawcy i nie usuwa ważnych danych.
- [ ] Rozumiem, że uruchomienie z włączoną synchronizacją może nadpisać ręczne zmiany.

**Następny etap:** po upewnieniu się, że backend działa, przejdziemy do frontendu React, konfiguracji Tailwind i shadcn/ui oraz wyświetlania danych z naszego API. Nie musimy robić wszystkiego naraz: jeśli punkt 6 lub 8 jest nowy i trudny, zatrzymaj się na nim, a prześledzimy każdą linię razem.