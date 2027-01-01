# 02. Pierwsze kroki w Javie i Spring Boot — od kodu do odpowiedzi HTTP

## Spis punktów

- **2.1. Gdzie jesteśmy i co zbudujemy?**
- **2.2. Java: typy, zmienne, metody i obiekty**
- **2.3. Jak uruchamia się nasz Spring Boot?**
- **2.4. HTTP i JSON — jak rozmawiają aplikacje?**
- **2.5. Budujemy odpowiedź: `StatusResponse`**
- **2.6. Budujemy serwis: logika aplikacji**
- **2.7. Budujemy kontroler: droga żądania do serwisu**
- **2.8. Uruchamiamy i sprawdzamy endpoint w Windows**
- **2.9. Pierwszy test jednostkowy JUnit**
- **2.10. Powtórka, ćwiczenia i następny etap**
- **2.11. Pełne pliki do spokojnego porównania**

## Charakter tej części

To notatka do **czytania i wydrukowania**, również bez dostępu do komputera. Przedstawia logiczną kolejność: jaką mamy potrzebę, co przygotowujemy jako pierwsze, jak poszczególne części się łączą i co dzieje się podczas żądania. Fragmenty służą objaśnieniu; pełne pliki z tej części znajdują się także na końcu w punkcie 2.11. Przykłady wartości są demonstracyjne.

**Masz już ten etap za sobą:** nie musisz tworzyć plików ani uruchamiać komend ponownie podczas lektury. Instrukcje VS Code zachowujemy jako drogę od pustego szkieletu do działającego rozwiązania i pomoc na przyszłość. Możesz porównywać je ze swoim kodem. To nie jest polecenie nadpisania działających plików.

**Powiązanie z planem:** plik `01-setup-vscode.md` dotyczył setupu. Ta notatka dotyczy **etapu 1 z planu**: podstaw Javy, HTTP i Springa. Kolejny będzie etap bazy i migracji. Nazwa `02` oznacza numer notatki, a nie etap 2 planu.

Punktem odniesienia jest setup: Windows + PowerShell, Java 25, Spring Boot 4.1.2, Maven Wrapper, katalog `backend/` oraz Oracle. W rozmowie potwierdziłeś, że napisałeś endpoint i test; nie zakładam, że Twój lokalny kod jest identyczny znak po znaku z przykładami. Ta notatka nie zmienia kodu aplikacji. Jeśli coś się różni, omówmy to bez wysyłania sekretów.

---

## 2.1. Gdzie jesteśmy i co zbudujemy?

### Potrzeba i zakres

Po setupie Spring potrafi wystartować, ale w początkowym szkielecie nie było jeszcze naszej ścieżki API. Dlaczego to ważne? Sam uruchomiony serwer umie przyjmować połączenia, ale nie wie, co zrobić z konkretnym adresem, dopóki nie zdefiniujemy obsługi. Zanim pojawią się akcje i baza, uczymy się tej drogi na małym endpointcie:

```http
GET /api/v1/status
```

Odpowie przykładowym JSON-em:

```json
{
  "application": "Stock Pulse",
  "status": "UP"
}
```

**Co oznacza ta odpowiedź?** Tylko tyle, że aplikacja obsłużyła żądanie i zwróciła dane. Nie dowodzi ona, że Oracle jest aktualnie dostępny ani że dane zewnętrznego dostawcy działają. To **endpoint ćwiczeniowy**, a nie kompleksowy health check. Nie pobieramy tu danych finansowych i nie udajemy, że tak jest.

### Zanim zaczniemy — dlaczego taki, a nie inny zakres?

Docelowo użytkownik chce zobaczyć dane akcji, ale ich pobranie wymaga kilku jeszcze nieprzygotowanych elementów: tabeli, repozytorium, zasad zapisu i zewnętrznego dostawcy. Gdybyśmy pisali wszystko naraz i dostali błąd, nie wiedzielibyśmy, czy zawinił adres HTTP, baza czy API dostawcy. Stała odpowiedź pozwala oddzielić **sam mechanizm HTTP i współpracę klas** od reszty projektu.

**Plan kolejności:** (1) odpowiedź określa, jakie dane chcemy oddać; (2) serwis przygotowuje konkretną wartość; (3) kontroler udostępnia ją pod adresem; (4) sprawdzamy zachowanie w HTTP i testujemy serwis. Zwróć uwagę: kolejność tworzenia jest odwrotna niż początek drogi żądania — najpierw przygotowujemy to, z czego będą korzystać następne elementy.

**Gdzie kończy się ten krok?** Nie sprawdzamy stanu bazy, nie mamy jeszcze żadnego notowania i nie zapisujemy niczego między żądaniami. Rozdzielenie na trzy klasy w tak małym przykładzie jest celowo dydaktyczne, nie twierdzimy, że każda prosta odpowiedź wymaga serwisu w prawdziwej aplikacji.

### Droga danych

```text
Przeglądarka / PowerShell
  → GET /api/v1/status
  → StatusController        rozpoznaje żądanie HTTP
  → StatusService           przygotowuje odpowiedź
  → StatusResponse          przechowuje dane odpowiedzi
  → Spring zamienia obiekt na JSON
  → klient otrzymuje HTTP 200 i JSON
```

### Co utworzymy?

Wszystkie poniższe ścieżki są względem głównego folderu `stock-pulse`:

```text
backend/src/main/java/pl/stockpulse/
├── BackendApplication.java           ← już istnieje; tylko czytamy
└── status/                           ← nowy pakiet / folder
    ├── StatusResponse.java           ← dane odpowiedzi
    ├── StatusService.java            ← przygotowanie danych
    └── StatusController.java         ← obsługa HTTP

backend/src/test/java/pl/stockpulse/
├── BackendApplicationTests.java      ← już istnieje
└── status/
    └── StatusServiceTest.java        ← nowy test
```

`src/main/java` to kod aplikacji; `src/test/java` to kod testów. Foldery odpowiadają pakietom Javy. Nie dotykamy jeszcze frontendu, tabel ani istniejącej konfiguracji bazy. Kolejność ma znaczenie: najpierw ustalamy dane odpowiedzi, potem serwis, a dopiero na końcu kontroler.

## 2.2. Java: typy, zmienne, metody i obiekty

### Zanim przejdziemy do kodu — jak myśleć o Javie?

Kod Javy zapisujemy w plikach `.java`. Kompilator `javac` sprawdza kod i zamienia go na **bytecode**; JVM uruchamia ten wynik. Maven organizuje ten proces i zależności. Wcześniejszy błąd `release version 25 not supported` wynikał z próby użycia kompilatora JDK 21 dla projektu ustawionego na 25 — to oddzielna sprawa od kodu, który teraz napiszemy.

Każda wartość ma typ. Kilka przykładów **do czytania**, nie osobny plik do tworzenia:

```java
String symbol = "AAPL";
int numberOfStocks = 3;
boolean available = true;
```

- `String` reprezentuje tekst; tekst zapisujemy w podwójnych cudzysłowach.
- `int` reprezentuje liczbę całkowitą, np. liczbę rekordów.
- `boolean` może mieć wartość `true` albo `false`.
- `=` przypisuje wartość do zmiennej; `;` kończy instrukcję.
- `symbol` i `Symbol` to różne nazwy — Java rozróżnia wielkość liter.

Typ `String` jest typem referencyjnym; `int` i `boolean` są typami prostymi. Na razie ważne jest, że kompilator pilnuje, co można przypisać do zmiennej: `int numberOfStocks = "trzy";` nie przejdzie kompilacji.

### Zmienna to nie pole w bazie

Gdy piszemy `String symbol = "AAPL";`, program ma podczas wykonania wartość tekstową, do której w tym miejscu odwołujemy się nazwą `symbol`. Nie powstaje wiersz w Oracle i nie jest to jeszcze JSON. Wartości w pamięci programu, zapis w bazie i tekst wysłany przez HTTP to trzy różne postacie danych; potrzebne są jawne operacje, aby je ze sobą połączyć.

### Metoda: wejście, działanie, wynik

Poniższa metoda jest **fragmentem poglądowym** wewnątrz klasy, nie kodem do wklejenia na zewnątrz klasy:

```java
public String describe(String symbol) {
    return "Symbol: " + symbol;
}
```

`public` określa dostępność metody. `String` przed nazwą to typ wyniku. `describe` to nazwa, a `String symbol` w nawiasie jest parametrem wejściowym. `return` oddaje wynik i kończy metodę. Znak `+` w tym przypadku łączy teksty. `describe("AAPL")` zwróci `Symbol: AAPL`. Metoda zwracająca `void` nie oddaje wartości przez `return` z wyrażeniem.

### Klasa i obiekt

Klasa opisuje typ: jakie dane i zachowanie mają jego obiekty. Obiekt to konkretny egzemplarz tego typu. `new StatusService()` w teście utworzy egzemplarz klasy `StatusService`; zwykle w działającej aplikacji Spring utworzy go za nas.

Przykład myślowy: klasa `StatusService` to definicja zachowania; zmienna `service` może przechowywać referencję do utworzonego obiektu. `service.getStatus()` oznacza: na obiekcie wskazywanym przez `service` wywołaj metodę `getStatus`. Obiekt nie jest sam w sobie ścieżką URL. Do powiązania go z HTTP potrzebny będzie kontroler i Spring.

W nazwach klas stosujemy `PascalCase`, np. `StatusService`; w nazwach metod i zmiennych — `camelCase`, np. `getStatus`. Plik z publiczną klasą `StatusService` musi nazywać się `StatusService.java`.

### Dlaczego ceny to nie `double`?

`double` zapisuje liczby zmiennoprzecinkowo w systemie binarnym i nie każdą wartość dziesiętną reprezentuje dokładnie. Do cen użyjemy `BigDecimal`, np. `new BigDecimal("180.25")` — z tekstu, aby zachować zamierzoną wartość dziesiętną. Ten typ zaimportujemy z `java.math.BigDecimal`, gdy zaczniemy modelować ceny. **Nie używamy go jeszcze w naszym endpointcie statusu.** `BigDecimal` sam z siebie nie rozwiązuje kwestii waluty ani zasad zaokrąglania; ustalimy je przy modelu danych.

## 2.3. Jak uruchamia się nasz Spring Boot?

### Plik, który już istnieje

Otwórz `backend/src/main/java/pl/stockpulse/BackendApplication.java`. W repozytorium wygląda on tak:

```java
package pl.stockpulse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }
}
```

**Wyjaśnienie:**

1. `package pl.stockpulse;` określa pakiet klasy. To sposób organizowania kodu i odróżniania nazw; odpowiada katalogom `pl/stockpulse`.
2. `import` pozwala użyć typów Springa bez pisania ich pełnej nazwy za każdym razem.
3. `@SpringBootApplication` to adnotacja — informacja używana przez Spring. Włącza m.in. konfigurację automatyczną i wyszukiwanie komponentów w pakiecie klasy oraz jego podpakietach.
4. `public class BackendApplication` definiuje klasę o nazwie zgodnej z plikiem.
5. `public static void main(String[] args)` to punkt startowy aplikacji Java. `static` pozwala wywołać metodę bez tworzenia obiektu tej klasy; `args` zawiera argumenty uruchomienia.
6. `SpringApplication.run(...)` uruchamia Spring Boot. `.class` przekazuje informację o klasie startowej. Spring przygotowuje kontekst aplikacji i uruchamia serwer HTTP.

### Jak powstaje aplikacja i dlaczego w ogóle potrzebujemy Springa?

W setupie nie pisaliśmy własnego kodu otwierającego port i odczytującego surowe bajty HTTP. Zależności z `pom.xml` dostarczyły Spring Web i serwer, a uruchomienie `SpringApplication.run` skonfigurowało potrzebne elementy na podstawie tego, co jest w projekcie. Dzięki temu możemy opisać własną ścieżkę adnotacją, zamiast ręcznie implementować protokół.

`main` jest punktem wejścia, nie metodą wykonywaną przy każdym żądaniu. Najpierw aplikacja startuje i przygotowuje komponenty. Dopiero potem uruchomiony serwer może wielokrotnie obsługiwać żądania. Zatrzymanie procesu kończy działanie serwera; samo zapisanie pliku nie gwarantuje, że działający proces używa nowego kodu — w naszym setupie po zmianie uruchamiamy backend ponownie.

### Czym jest kontekst Springa?

To środowisko zarządzające obiektami aplikacji, często nazywanymi **beanami**. Spring może taki obiekt utworzyć, przechować i przekazać innemu obiektowi. Nasz `StatusService` oznaczymy jako `@Service`, a kontroler jako `@RestController`. Umieszczamy je w `pl.stockpulse.status`, czyli podpakiecie `pl.stockpulse`, żeby domyślne skanowanie mogło je znaleźć.

Gdy Spring tworzy kontroler, musi wiedzieć, skąd wziąć jego serwis. Odczytuje typ parametru konstruktora i szuka pasującego beana. Jeśli go nie znajdzie lub nie będzie umiał jednoznacznie wybrać, aplikacja może nie wystartować. Takie łączenie zależności to **dependency injection**, czyli wstrzykiwanie zależności. To nie pobieranie danych z internetu ani wstawianie SQL.

Nie każdy obiekt Javy jest automatycznie beanem. `StatusResponse` będzie zwykłą wartością stworzoną przez serwis, a nie komponentem zarządzanym przez Springa.

## 2.4. HTTP i JSON — jak rozmawiają aplikacje?

### Dlaczego potrzebujemy kontraktu?

React i backend to dwa oddzielne programy. React nie powinien wiedzieć, jakie klasy i metody istnieją wewnątrz serwera. Potrzebuje umowy: pod jaki adres wysłać żądanie, jaką metodą i jakiej odpowiedzi oczekiwać. Tę umowę nazywamy kontraktem API. Kontrakt naszego ćwiczenia to `GET /api/v1/status` i opisane dwa pola odpowiedzi. Zmiana nazwy pola może zepsuć klienta, nawet jeśli serwer nadal poprawnie się uruchamia.

### Prośba i odpowiedź

HTTP to sposób wymiany żądań i odpowiedzi. Przykład, który wykonamy później:

```http
GET /api/v1/status HTTP/1.1
Host: localhost:8080
```

- `GET` mówi, że klient chce pobrać informacje. Pozostałe metody poznamy przy CRUD: `POST` tworzy, `PUT` zmienia, `DELETE` usuwa zasób.
- `/api/v1/status` to ścieżka. `v1` oznacza pierwszą wersję naszego kontraktu API; nie jest wersją Javy ani Springa.
- `localhost:8080` oznacza serwer na **tym komputerze, który wykonuje żądanie**. W tej notatce PowerShell działa na tym samym Windowsie co backend.
- `Host` jest nagłówkiem identyfikującym serwer. Przeglądarka i PowerShell ustawiają go za nas.

W naszym przykładzie przeglądarka wysyła żądanie bez body — nie ma tu symbolu akcji ani danych do zapisu. Parametry w adresie lub body poznamy przy CRUD. `GET` to część żądania, natomiast `200` należy już do odpowiedzi; nie są tym samym.

Przykładowa odpowiedź:

```http
HTTP/1.1 200 OK
Content-Type: application/json

{"application":"Stock Pulse","status":"UP"}
```

`200 OK` oznacza udaną obsługę żądania. `Content-Type` opisuje format treści. Pusta linia oddziela nagłówki od body. JSON to tekstowy format danych: obiekt ma nazwy pól i wartości, np. `"status": "UP"`. Kolejność pól nie jest istotna dla znaczenia JSON-a.

Przykłady innych statusów: `404` — ścieżka lub zasób nie został znaleziony; `400` — niepoprawne żądanie; `500` — serwer nie poradził sobie z jego obsługą. W następnych etapach nauczymy się zwracać je świadomie.

**Granica odpowiedzialności:** klient wysyła żądanie, kontroler dopasowuje ścieżkę, a Spring serializuje obiekt do JSON. Przeglądarka nie odczytuje obiektu Javy bezpośrednio.

---

## 2.5. Budujemy odpowiedź: `StatusResponse`

### Co teraz piszemy i dlaczego właśnie to?

Mamy cel: klient chce poznać dwie informacje. Nie mamy jednak jeszcze typu, który je reprezentuje w kodzie Javy. Najpierw ustalamy, **jakie dane** chcemy zwrócić. Zamiast ręcznie sklejać tekst JSON, utworzymy mały obiekt danych. Spring zamieni go na JSON. Dopiero gdy ten typ istnieje, serwis może zadeklarować, że go zwraca, a kontroler może zwrócić wynik serwisu.

**Potrzebny element:** `StatusResponse.java` i dwa pola tekstowe. **Odpowiedzialność:** opisuje kształt danych; nie podejmuje decyzji, jakie wartości mają się w nich znaleźć. **W przepływie:** `new StatusResponse("Stock Pulse", "UP")` → obiekt Javy → serializacja → JSON.

### Krok w VS Code

1. Rozwiń `backend/src/main/java/pl/stockpulse`.
2. Utwórz pod nim folder `status`.
3. W folderze `status` utwórz `StatusResponse.java` i zapisz:

```java
package pl.stockpulse.status;

public record StatusResponse(String application, String status) {
}
```

### Co oznacza kod?

- `package pl.stockpulse.status;` mówi, w jakim pakiecie znajduje się typ. Jest zgodny ze ścieżką folderu.
- `public` pozwala użyć tego typu również z innych pakietów.
- `record` definiuje zwięzły typ do przenoszenia danych. W nawiasach opisujemy jego składniki: dwa teksty `application` oraz `status`.
- Java generuje m.in. konstruktor oraz metody dostępu `application()` i `status()`. Dla naszego rekordu można napisać `new StatusResponse("Stock Pulse", "UP")`.
- Klamry zawierają dodatkowy kod typu. Są puste, bo nic więcej nie potrzebujemy.

#### Od typu do konkretnej wartości

Sam zapis `record StatusResponse(...)` jest definicją: mówi, jakie składniki mają obiekty tego typu. Nie tworzy jeszcze odpowiedzi na żądanie. Dopiero wywołanie `new StatusResponse("Stock Pulse", "UP")` tworzy konkretny obiekt. Pierwszy argument trafia do `application`, drugi do `status`, ponieważ kolejność argumentów odpowiada kolejności składników recordu.

Wewnątrz Javy mamy obiekt z wartościami; po serializacji klient otrzymuje tekst `{"application":"Stock Pulse","status":"UP"}`. Podobieństwo nazw pól jest celowe: po tych nazwach klient będzie odczytywał wynik. Gdybyśmy zmienili nazwę składnika, moglibyśmy zmienić kształt JSON-a, czyli kontrakt z klientem.

To przykład **DTO** — obiektu służącego do przenoszenia danych. Nie jest encją JPA, nie jest tabelą ani samym JSON-em. Record przechowuje referencje do składników, których nie da się przypisać ponownie; nie oznacza to automatycznie głębokiej niemutowalności każdego obiektu w środku. Tutaj oba składniki to `String`.

## 2.6. Budujemy serwis: logika aplikacji

### Potrzeba i odpowiedzialność

Mamy już typ odpowiedzi, ale jeszcze nic nie tworzy konkretnego obiektu z wartościami. Dlatego następnym krokiem jest serwis. Kontroler nie powinien z czasem zawierać wszystkich reguł biznesowych. Serwis przygotowuje dane; w tej chwili logika jest bardzo prosta, ale podział pokaże nam, jak współpracują klasy.

**Kolejność:** oznaczamy klasę jako komponent Springa → piszemy metodę zwracającą `StatusResponse` → tworzymy i zwracamy w niej obiekt → w następnym kroku kontroler wywoła tę metodę. **Zakres:** serwis nie zna adresu URL ani nie steruje kodem HTTP. Adnotacja `@Service` nie oznacza też, że serwis automatycznie odczytuje Oracle.

Utwórz `backend/src/main/java/pl/stockpulse/status/StatusService.java`:

```java
package pl.stockpulse.status;

import org.springframework.stereotype.Service;

@Service
public class StatusService {

    public StatusResponse getStatus() {
        return new StatusResponse("Stock Pulse", "UP");
    }
}
```

### Jak czytać ten kod?

1. `import ...Service` udostępnia adnotację Springa o nazwie `Service`.
2. `@Service` oznacza klasę jako komponent. Spring znajdzie ją podczas skanowania i utworzy jej bean.
3. `public class StatusService` definiuje klasę serwisu. Nie definiujemy konstruktora, więc Java dostarcza konstruktor bezargumentowy.
4. `public StatusResponse getStatus()` to publiczna metoda, która nie potrzebuje parametrów i zwraca `StatusResponse`.
5. `new StatusResponse(...)` tworzy obiekt rekordu, a `return` zwraca go wywołującemu.

#### Co dokładnie dzieje się przy wywołaniu?

1. Kontroler wywołuje `statusService.getStatus()` — wywołanie przechodzi do ciała metody w serwisie.
2. `new` tworzy nowy obiekt `StatusResponse` z dwoma podanymi wartościami. Nie istnieje tu odczyt z pliku, sieci ani bazy.
3. `return` przekazuje referencję do tego obiektu z powrotem do metody, która wywołała serwis.
4. Po stronie serwisu nie powstaje jeszcze JSON. Serializacja nastąpi dopiero w obsłudze odpowiedzi HTTP.

Gdyby metoda miała typ `String`, nie mogłaby bezpośrednio zwrócić obiektu `StatusResponse`: kompilator sprawdza zgodność typu zwracanego. Natomiast zmiana samego tekstu `"UP"` zmieniłaby rezultat testu i odpowiedzi, ale nie sprawiłaby, że stan bazy został sprawdzony.

`"UP"` jest tu stałą wartością ćwiczeniową, nie wynikiem sprawdzenia bazy. Serwis nie wykonuje zapytania i nie zmienia stanu aplikacji.

## 2.7. Budujemy kontroler: droga żądania do serwisu

### Potrzeba i odpowiedzialność

Mamy już obiekt odpowiedzi i serwis, który go przygotowuje. Nadal jednak żądanie pod adresem `/api/v1/status` nie wie, do jakiego kodu ma trafić. Potrzebujemy miejsca, w którym Spring skojarzy URL i metodę HTTP z kodem Javy. Kontroler odbiera żądanie i wywołuje serwis. Nie tworzy on samodzielnie bazy ani nie odpowiada za pobieranie notowań.

**Kolejność:** określamy ścieżkę klasy → deklarujemy zależność od serwisu → przekazujemy ją w konstruktorze → mapujemy metodę `GET` → zwracamy wynik serwisu. Ta sama klasa mogłaby mieć inne metody, ale w tej części świadomie ma tylko jedną.

Utwórz `backend/src/main/java/pl/stockpulse/status/StatusController.java`:

```java
package pl.stockpulse.status;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

### Składnia i przepływ — linia po linii

- `@RestController` oznacza klasę obsługującą żądania, której wyniki trafiają do treści odpowiedzi. Spring wykrywa ją jako komponent.
- `@RequestMapping("/api/v1/status")` ustawia wspólną ścieżkę kontrolera. Ścieżka nie jest nazwą pliku.
- `private final StatusService statusService;` to pole obiektu: `private` ogranicza dostęp spoza klasy, a `final` oznacza, że po przypisaniu nie zmienimy referencji w tym polu.
- `public StatusController(StatusService statusService)` jest **konstruktorem**: nazywa się jak klasa i nie ma typu zwracanego. Spring przekazuje do niego bean `StatusService`. To wstrzykiwanie zależności przez konstruktor.
- `this.statusService = statusService;` zapisuje przekazany parametr w polu. `this.statusService` to pole bieżącego obiektu; samo `statusService` po prawej to parametr.
- `@GetMapping` kojarzy metodę z żądaniem `GET`. Nie podajemy tutaj dodatkowej ścieżki, więc obowiązuje `/api/v1/status` z klasy.
- `return statusService.getStatus();` wywołuje metodę serwisu i zwraca obiekt. Spring, korzystając z mechanizmu obsługi JSON, przekształca go na treść odpowiedzi HTTP.

### Co powstaje podczas startu, a co podczas żądania?

To dwie różne chwile:

**Podczas startu:** Spring skanuje pakiet → znajduje `@Service` i `@RestController` → tworzy potrzebne beany → wywołuje konstruktor kontrolera, przekazując mu serwis → zapamiętuje mapowanie `GET /api/v1/status`. Kontroler i serwis są domyślnie beanami o zakresie singleton w tym kontekście: zwykle po jednym obiekcie na kontekst, a nie nowym kontrolerem na każde żądanie.

**Podczas każdego żądania:** klient wysyła `GET` → Spring znajduje mapowanie → wywołuje `getStatus()` kontrolera → ten wywołuje `getStatus()` serwisu → serwis tworzy `StatusResponse` → Spring zapisuje wynik w JSON-ie odpowiedzi. Nowa odpowiedź jest tworzona przez `new` w metodzie, natomiast sam serwis nie musi być tworzony od nowa.

**Przykład odmowy:** jeśli klient wysyła `GET /api/v1/other`, ta metoda nie pasuje do adresu. Przy braku innego pasującego mapowania klient dostanie 404. Nie ma tu walidacji czy odmowy dostępu — ta ścieżka jest publiczna i nie przyjmuje danych wejściowych.

### Dlaczego nie `new StatusService()` w kontrolerze?

Kontroler deklaruje, **czego potrzebuje**, a Spring dostarcza mu odpowiedni obiekt. Później serwis może sam potrzebować repozytorium; kontener zajmie się połączeniem zależności. Przy testach możemy też przekazać kontrolerowi odpowiednią atrapę. W tej prostej części nie musimy jeszcze pisać testu kontrolera.

**Kolejność w działającej aplikacji:** Spring tworzy bean serwisu → tworzy kontroler z tym serwisem → po odebraniu `GET` wywołuje metodę kontrolera → kontroler prosi serwis o dane → odpowiedź jest zamieniana na JSON.

## 2.8. Uruchamiamy i sprawdzamy endpoint w Windows

### Zanim uruchomisz

- Sprawdź, czy Oracle jest gotowy. Dotychczasowy test kontekstu i konfiguracja JPA mogą wymagać połączenia z bazą nawet wtedy, gdy nasz endpoint jej nie sprawdza.
- Upewnij się, że Maven używa Javy 25: komendę sprawdzającą podano poniżej.
- Jeśli backend działa od wcześniejszego kroku, zatrzymaj go przez `Ctrl+C` i uruchom ponownie, żeby wczytał nowe klasy.

### Uruchomienie

W PowerShell, z głównego katalogu projektu:

```powershell
docker compose up -d
```

Po gotowości bazy w terminalu backendu:

```powershell
cd backend
.\mvnw.cmd -version
.\mvnw.cmd spring-boot:run
```

`cd backend` wykonaj tylko, jeśli jesteś w głównym folderze; jeśli już jesteś w `backend`, pomiń je. `mvnw.cmd` uruchamia Maven Wrapper. W logu szukamy informacji, że aplikacja została uruchomiona na porcie 8080. Ten terminal pozostaje zajęty przez backend.

### Sprawdzenie w przeglądarce

Na tym samym komputerze otwórz:

```text
http://localhost:8080/api/v1/status
```

Oczekiwany wynik to JSON z `application: Stock Pulse` i `status: UP`. Przeglądarka może wyświetlić go w jednej linii lub w innej kolejności pól.

### Sprawdzenie w PowerShell

W **drugim** terminalu:

```powershell
$response = Invoke-WebRequest -Uri 'http://localhost:8080/api/v1/status' -UseBasicParsing
$response.StatusCode
$response.Content
```

`Invoke-WebRequest` wysyła HTTP GET, a wynik zapisujemy w zmiennej `$response`. `StatusCode` powinien wynosić `200`, zaś `Content` zawierać JSON. `-UseBasicParsing` ułatwia użycie również w starszym Windows PowerShell. Jeśli żądanie zwróci błąd, nie powstanie poprawny wynik do analizy — przeczytaj komunikat.

### Co oznacza udana próba, a czego nie dowodzi?

Żądanie zakończone `200` pokazuje, że działający proces znalazł mapowanie i zdołał zwrócić obiekt jako JSON. Daje to dowód na przepływ HTTP → kontroler → odpowiedź dla tego przypadku. Nie sprawdza pełnego CRUD-a, autoryzacji ani aktualnej kondycji Oracle. Nie musi też oznaczać, że automatyczne testy przejdą — dlatego w kolejnym punkcie uruchamiamy osobny test.

### Jeśli coś nie działa

| Objaw | Co sprawdzić? |
|---|---|
| `404` dla `/` | To normalne; sprawdzamy dokładnie `/api/v1/status`. |
| `404` dla `/api/v1/status` | Czy zapisałeś pliki, uruchomiłeś backend ponownie i czy pakiet jest `pl.stockpulse.status`? |
| Nie można połączyć się z `localhost:8080` | Czy backend nadal działa? Sprawdź log oraz port, na którym wystartował. |
| Błąd kompilacji | Porównaj nazwę klasy z nazwą pliku, `package`, importy, nawiasy i średniki. |
| Błąd Oracle / `Unable to determine Dialect` | Najpierw sprawdź gotowość bazy i wcześniejszy błąd JDBC, np. kod `ORA-...`; status endpointu nie rozwiązuje problemu z bazą. Nie pokazuj haseł ani `.env`. |
| `release version 25 not supported` | `mvnw.cmd -version` pokaże JDK używane przez Maven. Powinno być 25. |

## 2.9. Pierwszy test jednostkowy JUnit

### Co testujemy i dlaczego?

Mamy już odpowiedź zwracaną przez HTTP. Teraz potrzebujemy sprawdzenia, które można wykonać ponownie po zmianie kodu i które samo zasygnalizuje różnicę. Endpoint można kliknąć ręcznie, ale test automatyczny pozwala wielokrotnie sprawdzić wynik. Najpierw przetestujemy **sam serwis** — bez Springa, sieci i bazy. Nie testujemy w tym miejscu mapowania HTTP ani serializacji JSON; sprawdzaliśmy je ręcznie w 2.8.

Utwórz folder `backend/src/test/java/pl/stockpulse/status`, a w nim `StatusServiceTest.java`:

```java
package pl.stockpulse.status;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatusServiceTest {

    @Test
    void returnsApplicationNameAndStatus() {
        StatusService service = new StatusService();

        StatusResponse result = service.getStatus();

        assertEquals("Stock Pulse", result.application());
        assertEquals("UP", result.status());
    }
}
```

### Dlaczego test znajduje się w `src/test`, a nie `src/main`?

Maven traktuje `src/main/java` jako źródła aplikacji, a `src/test/java` jako źródła testów. W `pom.xml` JUnit dociera przez zależności testowe (`scope` ustawiony na `test`). Są one dostępne podczas kompilacji i uruchamiania testów, ale nie są przeznaczone do kompilowania zwykłego kodu z `src/main`. Dlatego wcześniejszy plik testu umieszczony przypadkiem w `src/main` dał błąd `package org.junit.jupiter.api does not exist`. Rozwiązaniem było przeniesienie testu, a nie dodawanie JUnit do kodu produkcyjnego.

Ścieżka `src/test/java/pl/stockpulse/status` i linia `package pl.stockpulse.status;` oznaczają coś innego: pierwsza mówi Mavenowi, że to kod testowy, druga określa pakiet Javy. Test i serwis mogą być w tym samym pakiecie, mimo różnych katalogów źródłowych.

### Co dzieje się w teście?

- `@Test` mówi JUnitowi, że metoda jest testem. Metoda ma `void`, bo nie zwraca wyniku — JUnit ocenia, czy wykonała się bez nieoczekiwanego wyjątku i czy asercje przeszły.
- `new StatusService()` tworzy serwis bez kontenera Springa; w tym teście nie potrzebujemy `@SpringBootTest`.
- `service.getStatus()` wykonuje badane zachowanie i zapisuje rezultat.
- `assertEquals(oczekiwane, rzeczywiste)` porównuje wartości. `result.application()` i `result.status()` to metody dostępu wygenerowane dla recordu.
- `import static ...assertEquals` pozwala wywołać `assertEquals` bez dopisywania nazwy klasy `Assertions`.

#### Asercja na konkretnym przykładzie

Jeżeli `getStatus()` zwróci rekord zawierający `"Stock Pulse"` i `"UP"`, obie asercje się zgadzają. Jeżeli zwróci `"DOWN"`, pierwsza może przejść, a druga zgłosi niezgodność między `"UP"` a `"DOWN"`. JUnit nie naprawi kodu — pokaże, że aktualny wynik nie odpowiada oczekiwaniu. Należy wtedy rozważyć, czy zmieniła się umowa i trzeba zmienić test, czy to kod zawiera błąd.

Układ testu to: **przygotuj** serwis → **wykonaj** metodę → **sprawdź** wynik. Jeśli zmienisz w serwisie `"UP"` na inną wartość bez zmiany oczekiwania, test powinien się nie powieść — to przykład do zrozumienia, nie zmiana wymagana w projekcie.

### Uruchomienie testów

Zatrzymaj backend przez `Ctrl+C`, jeśli korzystasz z tego samego terminala. W `backend/`:

```powershell
.\mvnw.cmd test
```

Oczekujemy, że testy zakończą się `BUILD SUCCESS`. Ten rozkaz uruchamia **również istniejący `BackendApplicationTests.contextLoads`** — ten drugi ładuje kontekst Springa i przy obecnej konfiguracji może wymagać działającego Oracle. Sam nowy test jednostkowy nie używa bazy.

Aby uruchomić tylko nowy test:

```powershell
.\mvnw.cmd '-Dtest=StatusServiceTest' test
```

Cudzysłowy pojedyncze sprawiają, że PowerShell przekaże argument `-Dtest=...` jako całość. Samodzielny test serwisu może przejść nawet wtedy, gdy baza jest wyłączona; **nie oznacza to, że cała aplikacja poprawnie łączy się z bazą**.

## 2.10. Powtórka, ćwiczenia i następny etap

### Podsumowanie przepływu

| Element | Odpowiedzialność | Czego nie robi |
|---|---|---|
| `StatusResponse` | Przechowuje pola odpowiedzi | Nie wykonuje HTTP ani zapytań SQL |
| `StatusService` | Przygotowuje obiekt odpowiedzi | Nie mapuje ścieżki URL |
| `StatusController` | Mapuje `GET` i wywołuje serwis | Nie łączy się w tym przykładzie z bazą |
| Spring Boot | Tworzy komponenty, obsługuje HTTP i serializację | Nie wymyśla reguł biznesowych za nas |
| JUnit | Uruchamia test i sprawdza asercje | Test jednostkowy sam nie potwierdza całego przepływu HTTP |

### Kryteria ukończenia

- [ ] Potrafię wyjaśnić, co różni klasę od obiektu oraz metodę od konstruktora.
- [ ] Rozumiem różnicę między `StatusResponse` a jego reprezentacją JSON.
- [ ] `GET /api/v1/status` zwraca HTTP 200 i oczekiwane dane.
- [ ] Rozumiem, dlaczego kontroler otrzymuje serwis przez konstruktor.
- [ ] Nowy test serwisu przechodzi, a pełne `mvnw.cmd test` przechodzi przy gotowej bazie.
- [ ] Wiem, że `UP` w tym przykładzie **nie jest** dowodem na aktualny stan Oracle lub dostawcy.

### Pytania do samodzielnej odpowiedzi

1. Co zmieniłoby się w odpowiedzi, gdyby serwis zwracał inny tekst w polu `status`?
2. Dlaczego `StatusResponse.java` znajduje się pod `pl/stockpulse/status`?
3. Czy `404` na `/` musi oznaczać, że `/api/v1/status` nie działa?
4. Dlaczego `StatusServiceTest` może przejść, a test kontekstu nie?
5. Co jest odpowiedzialne za przekształcenie obiektu odpowiedzi w JSON?

### Następny etap

W następnej notatce zajmiemy się **Oracle, migracjami i pierwszym modelem danych**. Ustalimy rzeczywisty kontrakt pól, dodamy Flyway z modułem Oracle zgodnym z używaną wersją Spring Boot, przygotujemy migrację tabeli i sprawdzimy mapowanie JPA na prawdziwej bazie. Dopiero po tym zbudujemy CRUD. Tailwind i shadcn/ui wdrożymy przy części frontendowej, nie w tej notatce.


---

## 2.11. Pełne pliki do spokojnego porównania

Poniższe bloki to **całe pliki rozwiązania omawianego w tej notatce**, nie nowe fragmenty do dopisywania do już istniejących plików. Można czytać je po objaśnieniach albo porównać z własnym kodem. Nie zawierają konfiguracji bazy ani sekretów.

### `backend/src/main/java/pl/stockpulse/status/StatusResponse.java`

```java
package pl.stockpulse.status;

public record StatusResponse(String application, String status) {
}
```

Ten typ opisuje dane. Samo jego zdefiniowanie nie tworzy żądania ani obiektu.

### `backend/src/main/java/pl/stockpulse/status/StatusService.java`

```java
package pl.stockpulse.status;

import org.springframework.stereotype.Service;

@Service
public class StatusService {

    public StatusResponse getStatus() {
        return new StatusResponse("Stock Pulse", "UP");
    }
}
```

Serwis tworzy obiekt odpowiedzi. `@Service` pozwala Springowi zarządzać instancją serwisu, ale nie zmienia stałej wartości `UP` w sprawdzenie bazy.

### `backend/src/main/java/pl/stockpulse/status/StatusController.java`

```java
package pl.stockpulse.status;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

Kontroler łączy żądanie z serwisem. Warto prześledzić ten plik dwa razy: podczas startu aplikacji działa konstruktor, a podczas żądania — metoda oznaczona `@GetMapping`.

### `backend/src/test/java/pl/stockpulse/status/StatusServiceTest.java`

```java
package pl.stockpulse.status;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatusServiceTest {

    @Test
    void returnsApplicationNameAndStatus() {
        StatusService service = new StatusService();

        StatusResponse result = service.getStatus();

        assertEquals("Stock Pulse", result.application());
        assertEquals("UP", result.status());
    }
}
```

Test tworzy serwis samodzielnie i porównuje wynik. Nie uruchamia Springa ani nie łączy się z Oracle. Istniejący test `BackendApplicationTests` ma odrębną rolę: sprawdza start kontekstu.