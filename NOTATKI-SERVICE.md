# Service (Warstwa logiki biznesowej) — Instrukcja pisania

## 1. Po co tworzymy klasę `@Service`?

Adnotacja `@Service` informuje Springa, że dana klasa odpowiada za **logikę i reguły biznesowe aplikacji** oraz ma być zarządzana przez Springa (jako tzw. *Bean*), dzięki czemu można jej łatwo użyć w innych miejscach (np. w kontrolerach czy runnerach).

### Podział odpowiedzialności (Co tu jest, a czego nie ma):
*   **Co WCHODZI do serwisu:**
    *   Sprawdzanie reguł aplikacji (np. czy symbol już istnieje w bazie, czy cena nie jest ujemna).
    *   Koordynacja kilku źródeł naraz (np. pobranie ceny z `Client` ➔ sprawdzenie w `Repository` ➔ zapis).
    *   Rzucanie własnych wyjątków biznesowych (`StockNotFoundException`, `StockAlreadyExistsException`).
    *   Zarządzanie transakcjami bazy danych (`@Transactional`).
    *   Zamiana encji bazodanowych (`Stock`) na obiekty odpowiedzi (`StockResponse`).
*   **Czego w serwisie NIE MA:**
    *   Obsługi ścieżek HTTP (`@GetMapping`, `@PostMapping`) i kodów HTTP (`200`, `404`) — to rola **Kontrolera**.
    *   Zapytań SQL ani bezpośredniego łączenia się z bazą — to rola **Repository**.
    *   Wysyłania żądań HTTP w internet i parsowania surowego JSON-a — to rola **Klienta (`...Client`)**.

---

## 2. Po co w serwisie piszemy konstruktor i do czego on służy?

Serwis prawie nigdy nie działa w próżni — do wykonania swojego zadania potrzebuje innych gotowych narzędzi (np. `StockRepository` do zapisu w bazie oraz `StockQuoteClient` do pobrania ceny z sieci).

*   **Czym jest konstruktor?** To specjalna metoda startowa klasy (nazywa się identycznie jak klasa i nie ma typu zwracanego, nawet `void`), która wykonuje się **tylko jeden raz** — w momencie uruchamiania aplikacji, gdy Spring tworzy obiekt tego serwisu.
*   **Do czego służy?** Jest „drzwiami wejściowymi”, przez które Spring przekazuje serwisowi wszystkie potrzebne mu narzędzia (tzw. **Wstrzykiwanie Zależności / Dependency Injection**).
*   **Jak to działa krok po kroku?**
    1. Na górze klasy tworzysz puste pola `private final` (np. `private final StockRepository repository;`). Bez konstruktora byłyby puste (`null`), a program zakończyłby się błędem `NullPointerException`.
    2. W nawiasie konstruktora wpisujesz, jakich obiektów serwis wymaga (`public StockService(StockRepository repository)`).
    3. Spring przy starcie aplikacji widzi ten konstruktor, sam odnajduje gotowe obiekty w swojej pamięci i przekazuje je do środka.
    4. Wewnątrz konstruktora przypisujesz je do pól klasy (`this.repository = repository;`), dzięki czemu każda metoda w serwisie ma do nich stały dostęp.
    5. Słowo `final` gwarantuje, że raz wstrzykniętego narzędzia nikt przypadkiem nie podmieni ani nie wymaże w trakcie działania programu.

---

## 3. Uniwersalna instrukcja pisania serwisu (4 kroki)

### Krok 1: Szkielet klasy
*   Nazwij klasę rzeczownikiem opisującym obszar działania + końcówka `Service` (np. `StockService`, `StockSynchronizationService`).
*   Postaw nad klasą adnotację `@Service`.

### Krok 2: Zależności (Pola `private final` + Konstruktor)
*   Zastanów się, z kim ten serwis musi współpracować (repozytoria, klienci API, inne serwisy).
*   Zadeklaruj je na górze klasy jako `private final` i przekaż przez **konstruktor**.

### Krok 3: Definicja metody publicznej
*   Nadaj metodzie nazwę opisującą konkretną akcję biznesową (np. `getById`, `update`, `synchronize`, `delete`).
*   Określ parametry wejściowe oraz typ zwracany (`StockResponse` lub `void`, jeśli metoda nic nie oddaje).
*   *(Opcjonalnie)* Dodaj `@Transactional` nad metodą modyfikującą dane — w razie błędu w połowie pracy Spring automatycznie cofnie zmiany w bazie.

### Krok 4: Wnętrze metody (Stały schemat przepływu)
Każdą metodę w serwisie układaj zawsze w tej samej kolejności:
1.  **Odczyt i walidacja:** Pobierz potrzebne dane (z sieci lub bazy) i sprawdź warunki. Jeśli coś się nie zgadza — natychmiast przerwij działanie (`throw new ...Exception()`).
2.  **Przetworzenie / Modyfikacja:** Utwórz nowy obiekt lub zaktualizuj pola istniejącej encji (np. `stock.updateDetails(...)`).
3.  **Zapis i zwrot wyniku:** Zapisz zmiany w bazie (`repository.save(...)` / `saveAndFlush(...)`) i zwróć gotowy wynik (lub zakończ metodę, jeśli jest `void`).

---

## 4. Uniwersalny szablon kodu

```java
package pl.stockpulse.przyklad;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PrzykladService {

    // 1. Zależności (puste miejsca na narzędzia — zawsze private final)
    private final PrzykladRepository repository;
    private final ZewnetrznyClient client;

    // 2. Konstruktor (uruchamia się raz przy starcie — Spring wkłada tu gotowe narzędzia)
    public PrzykladService(PrzykladRepository repository, ZewnetrznyClient client) {
        this.repository = repository;
        this.client = client;
    }

    // 3. Metoda biznesowa
    @Transactional
    public void wykonajAkcje(String identyfikator) {
        // Etap A: Pobranie danych / Walidacja (jak błąd -> rzuca wyjątek i przerywa)
        var daneZSieci = client.pobierzDane(identyfikator);

        // Etap B: Wyszukanie w bazie lub przygotowanie nowego obiektu w pamięci
        var encja = repository.findByIdentyfikator(identyfikator)
                .orElseGet(() -> new Encja(identyfikator));

        // Etap C: Aktualizacja stanu i trwały zapis w bazie
        encja.aktualizuj(daneZSieci);
        repository.saveAndFlush(encja);
    }
}
```