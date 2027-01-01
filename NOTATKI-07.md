# 07 — Frontend: lista i szczegóły akcji

## Charakter notatki

To instrukcja do spokojnego przejścia w VS Code, z miejscem na samodzielne pisanie kodu. Objaśnienia są po polsku, a kod, komunikaty aplikacji, komentarze i nazwy testów — po angielsku. Czytaj w kolejności: **potrzeba → rola pliku → plan pisania → kod → co dzieje się z danymi → sprawdzenie**. Nie musisz wszystkiego pamiętać za pierwszym razem.

Ta notatka opisuje proponowane rozwiązanie. **Nie zmieniałem Twojej aplikacji ani nie uruchamiałem jej na Twoim komputerze.** Przykłady kodu i testów sprawdziłem w osobnym środowisku na kopii szkieletu, z prostą atrapą przycisku zamiast kodu wygenerowanego przez shadcn/ui. Dziewięć testów, build i lint tam przeszły; rzeczywista integracja z Twoim presetem, backendem i Oracle wymaga osobnego sprawdzenia. Jeśli narzędzia zachowają się inaczej, zatrzymamy się na konkretnym komunikacie.

**Gdzie jesteśmy?** To notatka 07 po synchronizacji z notatki 06. W `plan.md` odpowiada etapowi **„frontend: lista i szczegóły”**, chociaż numer tamtego etapu jest inny. Formularze, edycja i usuwanie w UI to następna część, nie ta lekcja.

---

## 1. Po co w ogóle ten etap?

### Najpierw cały plan — zanim wpiszesz pierwszą linijkę

**Punkt wyjścia:** masz backend z endpointami listy i szczegółów oraz istniejący projekt React/Vite. **Potrzeba:** człowiekowi trudno korzystać z samego JSON-a, więc chcemy zbudować ekran do odczytu akcji. **Wynik:** lista, wybór akcji i panel szczegółów, z komunikatami ładowania i błędów. W tym etapie nie tworzymy jeszcze formularzy CRUD.

#### Jak samodzielnie przejść od potrzeby do planu?

Nie zaczynaj od pytania „jakiego hooka użyć?”. Najpierw opisz drogę i przeszkody, następnie wybierz części:

1. **Użytkownik chce dane.** Gdzie leżą? W Oracle, dostępne przez nasz backend. Najpierw sprawdź adresy i kształt JSON-a — bez kontraktu frontend nie wie, jakich pól oczekiwać.
2. **Przeglądarka musi wysłać żądanie.** Vite w development przekazuje względne `/api` do backendu. Potrzebujemy wspólnego miejsca na `fetch` oraz sprawdzanie statusu.
3. **Odpowiedź może być niepoprawna.** Sam typ TypeScript nie kontroluje danych podczas działania, więc potrzebujemy schematu Zod i decyzji, jak sygnalizować błąd.
4. **Żądanie trwa i może się nie udać.** Potrzebujemy stanów ładowania, błędu, pustej listy i danych — to decyzje o zachowaniu ekranu, nie ozdobniki.
5. **Użytkownik wybiera jedną akcję.** Rodzic przechowa ID, lista zgłosi wybór, a szczegóły pobiorą rekord. Trzeba zaplanować ochronę przed spóźnioną odpowiedzią.
6. **Chcemy czytelny wygląd i powtarzalność.** Przygotowujemy Tailwind oraz komponent shadcn/ui, ale stylowanie nie zastępuje logiki ani dostępnych elementów HTML.
7. **Chcemy wiedzieć, czy kod spełnia założenia.** Testujemy decyzje na atrapach, następnie oddzielnie sprawdzamy prawdziwe połączenie lokalne. Jeden zielony test nie dowodzi wszystkiego.

To są pytania, które możesz powtarzać przy nowej funkcji: *kto inicjuje, skąd dane, co może pójść źle, gdzie będzie stan, kto za co odpowiada i jak to sprawdzę?* Podział na pliki jest naszą decyzją projektową — w innym projekcie może wyglądać inaczej.

#### Kolejność pracy — mapa zależności

```text
KONTRAKT I ŚRODOWISKO
  backend + Oracle → sprawdzenie JSON → Vite/proxy i przygotowanie UI
                                            ↓
MODEL DANYCH                         Tailwind + Button
  StockSchema (Zod) → typ Stock              │
          ↓                                  │
DOSTĘP DO DANYCH                            │
  getJson → getStocks / getStock             │
          ↓                                  ↓
KOMPONENTY: StockList + StockDetails ←────────┘
          ↓
App łączy wybór listy ze szczegółami
          ↓
testy z atrapami → build/lint → osobna próba z lokalnym backendem
```

Strzałki przedstawiają uproszczone zależności, a nie koniecznie kolejność wykonania w przeglądarce. Na przykład `getJson` zostanie wywołane przez `getStocks`, chociaż przy pisaniu przygotujemy funkcję pomocniczą wcześniej. Narzędzia stylowania można skonfigurować niezależnie od klienta API; tutaj robimy to najpierw, aby późniejszy import przycisku miał dokąd wskazywać.

**Jak korzystać z każdej instrukcji:** przed kodem przeczytaj: co już jest, jakiego problemu jeszcze nie rozwiązaliśmy, co dokładnie dopisać i jaki będzie efekt. Potem porównaj pełny plik i sprawdź podany wynik. Jeśli pojawi się błąd, zatrzymaj się — nie musisz pisać całego etapu naraz.

### 1.1. Co już mamy?

Po poprzednich lekcjach backend w Javie potrafi przechowywać akcje w Oracle i udostępniać m.in.:

```text
GET /api/v1/stocks       → lista akcji
GET /api/v1/stocks/{id}  → szczegóły jednej akcji
```

Masz też projekt `frontend` w React + TypeScript + Vite. W sprawdzonym zdalnym stanie `origin/main` (`44edd63`) jest tam jeszcze ekran startowy Vite, a konfiguracja Vite zawiera proxy `/api` do backendu. React 18 jest już zależnością. **Twoje lokalne niezapisane zmiany mogą być inne**: przed nadpisaniem pliku porównaj jego zawartość.

Backend jest już w stanie zwrócić dane, ale potrzebujemy wygodnego sposobu ich oglądania. Zbudujemy więc ekran, na którym użytkownik zobaczy listę, a po kliknięciu przycisku — szczegóły wybranej akcji.

### 1.2. Jakie pytania kryją się w zdaniu „pokaż akcje”?

1. **Skąd dane?** Z naszego backendu, nie bezpośrednio z Alpha Vantage.
2. **Jak przeglądarka o nie poprosi?** Przez `fetch` i względny adres `/api/v1/stocks`.
3. **Jak opisać kształt danych?** Schematem Zod sprawdzającym odpowiedź w czasie wykonania oraz wyprowadzonym z niego typem TypeScript `Stock`.
4. **Jak pokazać różne sytuacje?** Oddzielnie: ładowanie, błąd, pusta lista i dane.
5. **Jak wybrać jedną akcję?** Zapamiętać jej `id` w stanie Reacta i pobrać szczegóły.
6. **Jak sprawdzić ekran bez bazy i zewnętrznej sieci?** W testach podstawić odpowiedzi funkcji klienta API.
7. **Jak nie pisać całego wyglądu w CSS?** Użyć Tailwind CSS i gotowego komponentu `Button` z shadcn/ui.

Z tych pytań wynikają pliki i kolejność. **To jeden czytelny podział, nie jedyna słuszna architektura Reacta.**

### 1.2a. Jak samodzielnie rozplanować taki ekran?

Nie zaczynamy od kopiowania `useEffect`. Najpierw wyobrażamy sobie zachowanie z punktu widzenia użytkownika:

1. Wchodzę na stronę — **nie mam jeszcze wyniku**, widzę ładowanie.
2. Serwer odpowiada pustą listą — widzę informację o braku akcji, a nie błąd.
3. Serwer odpowiada listą — widzę symbol, nazwę, cenę i przycisk.
4. Wybieram przycisk — oczekuję szczegółów wybranego ID, nie wszystkich naraz.
5. Połączenie lub dane zawodzą — chcę wiedzieć, że wystąpił problem, a nie widzieć wymyślone ceny.

Teraz rozdzielamy odpowiedzialności: **schema** rozpoznaje poprawne dane, **klient API** komunikuje się przez HTTP, **lista i szczegóły** pokazują odpowiedni stan, a **App** przechowuje wybór. Inny podział też jest możliwy; ten wybieramy, bo łatwiej zobaczyć, gdzie szukać problemu.

Przy każdym kroku zadaj sobie trzy pytania: **kto wywołuje ten plik, jakie dane do niego wpływają i co z niego wychodzi?** Poniższa mapa pozwoli te odpowiedzi połączyć.

### 1.3. Mapa całej drogi danych

```text
UŻYTKOWNIK otwiera stronę
         ↓
main.tsx uruchamia komponent App
         ↓
App / StockList uruchamia pobranie listy
         ↓
stocksApi.getStocks() → fetch('/api/v1/stocks')
         ↓
przeglądarka → serwer Vite → proxy /api → backend Spring
         ↓
StockController → StockService → StockRepository → Oracle
         ↓
JSON wraca do klienta → sprawdzenie danych → stan Reacta → ekran

UŻYTKOWNIK wybiera przycisk „Details”
         ↓
App zapamiętuje id → StockDetails → getStock(id)
         ↓
GET /api/v1/stocks/{id} → backend → JSON → widok szczegółów
```

**Ważne:** `StockQuoteClient` i klucz Alpha Vantage są po stronie backendu. Przeglądarka ich nie potrzebuje. Samo otwarcie naszej strony w tej lekcji wywołuje nasz backend, a nie bezpośrednio Alpha Vantage. Niezależnie od tego, **ponowny start backendu** może wywołać runner z etapu 06, jeśli synchronizacja jest włączona.

### 1.4. Plan i stan po każdej fazie

| Po fazie | Co mamy? | Czego nadal brakuje? |
|---|---|---|
| 2. Uruchomienie i kontrakt | Wiemy, jakie pliki mamy i jaki JSON zwraca backend | Nie ma jeszcze naszego widoku |
| 3. Tailwind i shadcn/ui | Narzędzia stylów i gotowy `Button` | Brak danych z API |
| 4. Schemat Zod i typ `Stock` | Reguły danych i wyprowadzony typ UI | Schemat sam niczego nie pobiera |
| 5. Klient API | Funkcje pobrania listy i szczegółów | Nikt jeszcze nie pokazuje wyniku |
| 6. Lista | Pobieranie i cztery stany listy | Brakuje osobnego widoku szczegółów |
| 7. Szczegóły | Pobieranie wybranego rekordu | Musimy połączyć elementy w `App` |
| 8. `App` | Kompletny ekran listy i szczegółów | Nie wiemy jeszcze, czy kod przechodzi testy |
| 9–10. Testy i próba ręczna | Sprawdzenie wybranych zachowań i wskazówki diagnostyczne | Formularze/edycja/usuwanie pozostają na kolejną notatkę |

Niektóre importy będą chwilowo czerwone podczas pisania częściowych plików. Porównaj pełny plik przed kompilacją i nie zostawiaj dwóch wersji tej samej klasy lub funkcji.

---

## 2. Przygotowanie: dwa procesy i prawdziwy kontrakt API

### 2.1. Co budujemy i czego NIE robimy?

**Cel tego kroku:** ustalić, skąd bierze się strona i skąd biorą się dane. **Mamy:** backend i projekt frontendu. **Robimy:** uruchamiamy je w osobnych terminalach i kontrolujemy przełącznik synchronizacji. **Po kroku:** potrafimy odróżnić problem uruchomienia backendu od problemu Vite; nie mamy jeszcze nowego ekranu akcji.

Zanim wykonasz polecenie, sprawdź nazwę katalogu w terminalu: komenda Maven należy do `backend`, a npm do `frontend`. Każdy proces pozostaje uruchomiony w swoim terminalu. Zamknięcie terminala zwykle zatrzyma dany proces.

Uruchamiamy backend i frontend jako **dwa osobne procesy**. Backend obsługuje dane, a Vite serwuje frontend w trybie programistycznym i przekazuje żądania `/api` do backendu. Proxy Vite działa podczas `npm run dev`; samo `npm run build` nie tworzy serwera proxy na produkcji.

```text
Terminal 1: backend Spring (domyślnie port 8080) + dostępna Oracle
Terminal 2: Vite (adres podany w terminalu, często port 5173)
Przeglądarka: otwórz adres Vite, NIE adres backendu jako stronę UI
```

Przed uruchomieniem sprawdź, że Oracle i konfiguracja backendu są gotowe. Aby nie zużywać limitu Alpha Vantage przy kolejnych startach, na czas tej lekcji ustaw w lokalnej konfiguracji `STOCK_SYNC_ENABLED=false` i upewnij się, że nowy proces ją wczytał. Po wyłączeniu nadal możesz oglądać rekordy **już zapisane** w bazie. Pusta baza pokaże pusty stan, nie błąd.

W PowerShell, w katalogu `backend`:

```powershell
.\mvnw.cmd spring-boot:run
```

W osobnym terminalu, w katalogu `frontend`:

```powershell
npm install
npm run dev
```

Jeżeli jesteś w głównym katalogu projektu, najpierw przejdź odpowiednio `cd backend` albo `cd frontend`. `npm install` korzysta z `package.json` i aktualizuje zależności/lockfile w razie potrzeby. Jeśli PowerShell blokuje skrypt `npm.ps1`, można sprawdzić `npm.cmd`; nie zmieniaj zasad bezpieczeństwa systemu w ciemno.

Frontend jest już w repozytorium: **nie twórz drugiego projektu** poleceniem `npm create vite`. Vite 8 ma wymagania dotyczące wersji Node.js — jeżeli zobaczysz komunikat o zbyt starej wersji, sprawdź go przy użyciu `node -v` i zastosuj wymaganą wersję Node podaną przez Vite.

### 2.2. Co robi proxy i dlaczego nie wpisujemy `localhost` do Reacta?

**Cel:** połączyć ścieżkę widoczną przeglądarce z lokalnym backendem. **Mamy:** dwa procesy; **brakuje:** drogi, którą zapytanie z portu Vite dotrze do portu backendu. Sprawdzimy istniejącą konfigurację, a nie będziemy tworzyć kolejnego projektu. **Po kroku:** wiemy, czemu frontend użyje `/api/...` i gdzie zmienia się adres docelowy przy innym porcie.

Proxy nie jest pośrednikiem w całym internecie ani automatyczną funkcją produkcyjnej wersji aplikacji: w tej lekcji opisujemy konfigurację serwera developerskiego Vite.

W sprawdzonym `frontend/vite.config.ts` jest już:

```ts
server: {
  proxy: {
    '/api': 'http://localhost:8080',
  },
},
```

React wyśle `fetch('/api/v1/stocks')` do **tego samego adresu**, z którego otwarto stronę Vite. Dopiero proces Vite przekazuje `/api` do swojego backendu pod adresem skonfigurowanym po stronie serwera. Nie dodawaj `http://localhost:8080` do kodu działającego w przeglądarce. Jeżeli backend działa na innym porcie lub komputerze, dostosuj **target proxy** do swojego środowiska. Target jest konfiguracją Vite, nie tajnym kluczem.

### 2.3. Najpierw ustalamy prawdziwy kształt JSON-a

**Cel:** uzgodnić dane pomiędzy osobnymi programami. **Mamy:** endpointy i drogę przez proxy; **musimy sprawdzić:** czy lista jest tablicą oraz jakie nazwy i typy mają pola. Porównamy przykład z lokalną odpowiedzią bez ujawniania danych. Po kroku będziemy mogli świadomie zaprojektować schemat Zod; samo obejrzenie JSON-a nie tworzy jeszcze schematu.

**Co sprawdzamy i dlaczego?** Frontend i backend są oddzielnymi programami. Muszą uzgodnić nazwy pól oraz typy danych. Zakładamy zgłoszoną przez Ciebie poprawkę backendu: pole waluty nazywa się **`currency`**. Jeśli poprawka jest tylko w kodzie, uruchom ponownie backend, aby proces faktycznie korzystał z nowej wersji.

Przy działającym backendzie i Vite możesz otworzyć na adresie Vite ścieżkę `/api/v1/stocks` i obejrzeć odpowiedź. Nie udostępniaj prywatnych danych. Przykładowy wynik:

```json
[
  { "id": 1, "symbol": "AAPL", "name": "Apple Inc.", "price": 180.25, "currency": "USD" }
]
```

Lista może być pusta (`[]`). Szczegóły `/api/v1/stocks/1` zwracają **jeden obiekt**, nie tablicę, o ile rekord o tym ID istnieje. `price` to liczba JSON, `currency` to tekst. Schemat w dalszej części wymaga właśnie `currency`; nie rozpoznaje żadnej alternatywnej nazwy. Przy braku pola pokażemy błąd danych.

**Uwaga o liczbach:** Java `Long` może przechować ID spoza bezpiecznego zakresu JavaScript `number`. Na tym etapie odrzucimy niebezpieczne ID. Dla większych wartości potrzebny byłby uzgodniony kontrakt tekstowy. `BigDecimal` backendu po przesłaniu jako liczba JSON staje się `number`; frontend nie powinien na nim wykonywać dokładnych obliczeń finansowych.

---

## 3. Tailwind CSS + shadcn/ui — gotowe elementy bez pisania całego CSS

### Co budujemy i jaka jest rola tych plików?

- **Tailwind CSS** generuje style na podstawie klas takich jak `p-4` czy `text-sm` użytych w JSX.
- **shadcn/ui** przez CLI dodaje kod komponentu do Twojego projektu. Nie jest to czarna skrzynka: powstałe pliki znajdują się u Ciebie i będziesz je utrzymywać.
- `vite.config.ts` łączy plugin Tailwinda z Vite i zachowuje proxy API.
- `tsconfig.json` i `tsconfig.app.json` opisują TypeScriptowi alias `@/`, np. `@/components/...`.
- `src/index.css` dołącza Tailwind; CLI może dopisać tam motyw. `src/main.tsx` już importuje ten plik.

**Czego ta faza nie robi?** Nie pobiera akcji i nie tworzy logiki listy. Najpierw przygotowuje narzędzia, później zbudujemy widok.

### Plan fazy 3 — jak poznasz, że każda część działa?

**Przed startem:** masz istniejący frontend, a być może już wykonałeś część konfiguracji. Nie twórz go ponownie. Sprawdź, czy masz już `components.json` i wygenerowany `button.tsx` — wcześniejsza udana inicjalizacja oznacza, że nie trzeba jej powtarzać.

1. Pakiety Tailwinda dostarczają bibliotekę i plugin dla Vite.
2. Alias TypeScript tłumaczy `@/` w edytorze i podczas sprawdzania typów.
3. Alias Vite tłumaczy tę samą ścieżkę podczas uruchamiania i budowania aplikacji; zachowujemy proxy.
4. CSS importuje Tailwind; CLI shadcn może dodać motyw oraz gotowy przycisk.
5. Uruchomienie Vite i późniejszy build sprawdzają konfigurację. Dopiero po utworzeniu komponentów możemy sprawdzić pełne importy.

**Różnica:** shadcn/ui generuje pliki w Twoim projekcie, natomiast Tailwind przetwarza klasy CSS. Żaden z nich sam nie pobiera danych. Jeśli widzisz błąd `No Tailwind CSS configuration found`, sprawdź, czy w katalogu `frontend` są pakiety, plugin oraz `@import "tailwindcss";` w CSS. W Tailwind v4 nie trzeba z tego powodu na ślepo tworzyć `tailwind.config.js`.

### 3.1. Instalacja w istniejącym `frontend`

**Cel:** dostarczyć projektowi Tailwind i jego integrację z Vite. **Mamy:** istniejący frontend. **Robimy:** instalujemy brakujące pakiety w katalogu `frontend`, nie tworząc drugiego projektu. **Wynik:** pakiety są w zależnościach, ale Vite nadal trzeba skonfigurować w kolejnych krokach. Jeśli są już poprawnie zainstalowane, sprawdź je i nie powtarzaj instalacji bez potrzeby.

Zatrzymaj Vite na chwilę `Ctrl+C`. W terminalu **w katalogu `frontend`**:

```powershell
npm install tailwindcss @tailwindcss/vite
```

`@types/node` w sprawdzonym `package.json` już istnieje; nie instaluj go ponownie, jeśli masz go lokalnie. Sprawdź `package.json` oraz `package-lock.json` po instalacji. Nie wpisuj komend backendowych w tym terminalu.

### 3.2. Skonfiguruj alias TypeScript — zachowaj istniejące ustawienia

**Cel:** nauczyć TypeScript rozpoznawać importy `@/...`, których użyje generowany komponent. **Mamy:** projekt i pakiety stylów; **brakuje:** znaczenia skrótu `@` w konfiguracji sprawdzania typów. Dodajemy `paths`, nie usuwając pozostałych opcji. Po tym kroku sam TypeScript zna alias, ale Vite musi go jeszcze poznać osobno w 3.3.

Otwórz `frontend/tsconfig.json`. Zachowując istniejące `files` i `references`, dodaj `compilerOptions` z aliasem:

```json
{
  "files": [],
  "references": [
    { "path": "./tsconfig.app.json" },
    { "path": "./tsconfig.node.json" }
  ],
  "compilerOptions": {
    "paths": {
      "@/*": ["./src/*"]
    }
  }
}
```

W `frontend/tsconfig.app.json` dopisz **wewnątrz istniejącego** `compilerOptions`, nie usuwając pozostałych właściwości:

```json
"paths": {
  "@/*": ["./src/*"]
},
```

Na przykład wstaw przed `"target"`, pamiętając o przecinkach. Alias `@/components/ui/button` znaczy „szukaj w `src/components/ui/button`”. Sama konfiguracja TypeScriptu nie ustawia rozwiązywania aliasu przez Vite — to robimy osobno poniżej. W projekcie jest TypeScript 6; używamy `paths` bez `baseUrl`, aby nie dodawać niepotrzebnej przestarzałej opcji. Jeśli Twoje lokalne ustawienia odbiegają, porównaj je przed zmianą.

### 3.3. `vite.config.ts` — plugin, alias i istniejące proxy

**Cel:** przygotować Vite do obsługi stylów i importów bez zepsucia połączenia z backendem. **Mamy:** alias w TypeScript i istniejące proxy. **Robimy:** dodajemy plugin Tailwinda i alias Vite, zachowując proxy oraz lokalne ustawienia, których może tu nie być. Po kroku konfiguracja opisuje sposób budowania; nie zastępuje jeszcze importu CSS ani działania CLI.

Zastąp zawartość `frontend/vite.config.ts` poniższą wersją **tylko jeśli Twoja lokalna konfiguracja odpowiada sprawdzonemu plikowi**. Jeśli masz dodatkowe ustawienia, zachowaj je i scal zmiany:

```ts
import { fileURLToPath, URL } from 'node:url'
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'
import { defineConfig } from 'vite'

export default defineConfig({
  plugins: [react(), tailwindcss()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
```

**Co oznaczają części?** `plugins` uruchamia obsługę Reacta i Tailwinda, `resolve.alias` tłumaczy `@` na katalog `src`, a `server.proxy` pozostawia dotychczasową drogę do backendu. `import.meta.url` i `fileURLToPath` pozwalają wyznaczyć ścieżkę w konfiguracji modułu; nie jest to kod wykonywany w przeglądarce.

### 3.4. CSS i inicjalizacja shadcn/ui

**Cel:** dołączyć style i uzyskać gotowy komponent przycisku. **Mamy:** pakiety oraz konfigurację aliasu/pluginu. **Sprawdzamy:** czy inicjalizacja nie została już zakończona, żeby nie nadpisać wygenerowanego motywu. Następnie, tylko jeśli potrzeba, inicjujemy shadcn/ui i dodajemy `Button`. Po kroku można go importować, ale sam przycisk nie ma jeszcze danych ani logiki akcji.

**Najpierw sprawdź, czy już skutecznie zakończyłeś `shadcn init`. Jeśli tak, zachowaj istniejący `index.css`, motyw i `components.json`; nie inicjalizuj drugi raz bez potrzeby i przejdź do sprawdzenia przycisku.**

Jeśli dopiero przygotowujesz konfigurację, przed zmianą spójrz na istniejący `frontend/src/index.css`: w szablonie Vite zawiera style demo. Jeśli chcesz je zachować, skopiuj je na bok. Na potrzeby tej lekcji **zastąp jego zawartość**:

```css
@import "tailwindcss";
```

Nie usuwaj importu `./index.css` z `src/main.tsx`. W nowym `App.tsx` nie będziemy importować starego `App.css`; nie musisz usuwać tego pliku.

Następnie w `frontend`:

```powershell
npx shadcn@latest init --preset b2q2da8Ei --template vite
npx shadcn@latest add button
```

Pierwsza komenda używa wybranego przez Ciebie presetu; druga dodaje przycisk. Jeśli inicjalizacja już się udała, pomiń pierwszą. CLI pobiera narzędzie i może zadawać pytania o konfigurację. Wybierz konfigurację odpowiednią dla **istniejącego Vite + React + TypeScript** oraz npm; akceptuj nadpisanie tylko po przeczytaniu, co się zmieni. Wersje i pytania CLI mogą się zmieniać. Jeśli CLI zgłosi problem z aliasem lub Reactem 18, zatrzymaj się i zachowaj komunikat zamiast zmieniać projekt na ślepo.

Po zakończeniu sprawdź, czy powstał m.in. `src/components/ui/button.tsx` oraz pliki/zmiany konfiguracyjne CLI (np. `components.json`, pomocnicze `src/lib/utils.ts`, motyw w `index.css`). **Nie zastępuj potem `index.css` ponownie jednym importem** — usunąłbyś zmiany motywu dodane przez CLI. Plik `button.tsx` jest generowany: nie musisz rozumieć dziś całego jego kodu.

Dokumentacja do sprawdzenia wersji: [shadcn/ui — istniejący projekt Vite](https://ui.shadcn.com/docs/installation/vite) oraz [Tailwind CSS — Vite](https://tailwindcss.com/docs/installation/using-vite).

### Kontrola fazy 3

**Dlaczego kontrola teraz?** Jeśli konfiguracja Vite jest błędna, późniejsze błędy importów mogą wyglądać jak problem kodu Reacta. Najpierw uruchom Vite i sprawdź konfigurację; pełną kompilację widoków wykonamy dopiero po ich napisaniu.

Uruchom `npm run dev` i sprawdź, czy Vite startuje bez błędu konfiguracji. Demo może nadal wyglądać inaczej, bo zmieniliśmy CSS. Kluczowy test całego projektu wykonamy po napisaniu widoków: `npm run build`. Jeśli CLI zmieniło aliasy lub proxy, sprawdź je przed przejściem dalej.

---

## 4. Schemat Zod i `Stock` — jak sprawdzamy odpowiedź?

### 4.0. Co tutaj budujemy i dlaczego?

Tworzymy `frontend/src/types/stock.ts`. Umieszczamy w nim **schemat Zod** określający poprawną odpowiedź jednej akcji oraz wyprowadzony ze schematu **typ TypeScript**. Dzięki temu klient API może sprawdzić dane, a komponenty wiedzą, jakich pól używać.

```text
Backend → JSON o nieznanym kształcie → StockSchema.safeParse(...)
   ├─ poprawne dane → Stock → stan Reacta → ekran
   └─ błędne dane   → błąd → komunikat zamiast udawania poprawnych danych
```

**Dlaczego nie wystarczy sam typ?** TypeScript analizuje kod podczas pisania i kompilacji, ale typy są usuwane z JavaScriptu. Samo `type Stock` nie sprawdzi danych, które przyszły później przez sieć. Zod istnieje także w działającym programie i wykonuje sprawdzenie wartości.

**Czego nie robi ten plik?** Nie pobiera danych, nie renderuje HTML i nie zapisuje do bazy. Nie zastępuje walidacji wejścia po stronie backendu. Opisuje tylko wybrane reguły odpowiedzi; nie jest pełnym formalnym kontraktem wszystkich endpointów.

### Plan tej fazy

1. Zainstaluj Zod 4 w projekcie frontendu.
2. Utwórz plik i import biblioteki.
3. Zdecyduj, jakie pola są wymagane i co uznajemy za poprawne.
4. Zbuduj schemat akcji i wyprowadź z niego typ `Stock`.
5. W następnym rozdziale klient API użyje schematu na odpowiedzi z sieci.

### 4.1. Zainstaluj bibliotekę

**Cel:** udostępnić Zod w kodzie działającego frontendu. **Mamy:** uzgodniony kształt JSON-a; **brakuje:** biblioteki wykonującej kontrolę danych. Instalacja przygotowuje zależność, ale nie utworzy schematu automatycznie — ten napiszemy w 4.2.

W terminalu, w katalogu **`frontend`**:

```powershell
npm install zod@^4
```

Zod jest potrzebny w działającej aplikacji, dlatego instalujemy go jako zwykłą zależność, nie tylko `-D`. npm zapisze go w `package.json` i zaktualizuje `package-lock.json`. Nie instalujemy go w backendzie. Jeśli Zod jest już zainstalowany, najpierw sprawdź wersję w `package.json`; kod poniżej jest dla **Zod 4**.

### 4.2. Zbuduj plik małymi krokami

**Cel:** zamienić ustalony kontrakt w reguły, które program może wykonać. **Mamy:** Zod i przykład JSON-a. **Robimy:** tworzymy jeden plik, importujemy `z`, definiujemy pola, a na końcu wyprowadzamy typ. **Po kroku:** mamy schemat i typ; żadne HTTP nie jest jeszcze wysyłane. Pełna wersja w 4.3 służy tylko do porównania, nie do ponownego dopisania.

**Krok 1 — plik i import.** W `frontend/src` utwórz folder `types`, jeśli go nie ma, a w nim `stock.ts`. Jeśli pisałeś kod na podstawie poprzedniej wersji notatki, porównaj go i zastąp stary schemat nowym; nie zostawiaj dwóch deklaracji o tej samej nazwie.

```ts
import { z } from 'zod'
```

`import` udostępnia narzędzie `z`, za pomocą którego tworzymy schematy. To import wartości potrzebnej podczas działania, nie tylko typu.

**Krok 2 — opisz oczekiwany obiekt.** Pod importem dopisz:

```ts
export const StockSchema = z.object({
  id: z.number().int().positive(),
  symbol: z.string(),
  name: z.string(),
  price: z.number().finite().nonnegative(),
  currency: z.string().regex(/^[A-Za-z]{3}$/),
})
```

Czytaj od zewnątrz do środka: `z.object({ ... })` opisuje obiekt, a każdy wpis opisuje jedno jego wymagane pole. `export` sprawia, że klient API będzie mógł zaimportować schemat.

| Fragment | Po co i jak działa? |
|---|---|
| `id: z.number().int().positive()` | ID ma być liczbą całkowitą dodatnią. W Zod 4 `int()` ogranicza ją do bezpiecznego zakresu całkowitego JavaScript. |
| `symbol: z.string()` | Symbol musi być tekstem. To nie powtarza wszystkich reguł walidacji backendu. |
| `name: z.string()` | Nazwa musi być tekstem. Na tym etapie schemat nie wymusza niepustego tekstu. |
| `price: z.number().finite().nonnegative()` | Cena musi być skończoną liczbą nieujemną; `"180.25"` jako tekst nie przejdzie. |
| `currency: z.string().regex(/^[A-Za-z]{3}$/)` | Wymagamy dokładnie trzech liter ASCII. Bez transformacji zachowujemy wielkość liter dostarczoną przez backend. |

W wyrażeniu regularnym `^` i `$` oznaczają początek i koniec tekstu, `[A-Za-z]` jedną literę ASCII, a `{3}` dokładnie trzy takie litery. Jeśli aplikacja ma wymagać wyłącznie wielkich liter lub rzeczywistych kodów ISO, trzeba dodać i przetestować taką regułę. **Tu jej nie dopisujemy po cichu.**

`z.object` domyślnie pomija nieznane pola w wyniku; wymagane pola muszą być jednak obecne i poprawne. `null` nie jest poprawną walutą. Schemat nie sprawdza, czy dana cena jest aktualna lub czy symbol istnieje na giełdzie.

**Krok 3 — wyprowadź typ.** Pod schematem dopisz:

```ts
export type Stock = z.infer<typeof StockSchema>
```

`typeof StockSchema` daje TypeScriptowi typ naszego obiektu schematu. `z.infer<...>` wyprowadza typ **wyniku** schematu: obiektu z `id`, `symbol`, `name`, `price` i `currency`. `export type` udostępnia go innym plikom do sprawdzania kodu. Nie tworzy osobnego schematu i nic nie sprawdza w sieci.

### 4.3. Pełny plik do porównania

**Cel:** sprawdzić, czy fragmenty z 4.2 znalazły się w tym samym pliku i we właściwej kolejności. Nie dopisuj tej kopii pod istniejącym kodem. Gdy wszystko się zgadza, w kolejnym rozdziale wykorzystamy schemat na prawdziwej odpowiedzi.

```ts
import { z } from 'zod'

export const StockSchema = z.object({
  id: z.number().int().positive(),
  symbol: z.string(),
  name: z.string(),
  price: z.number().finite().nonnegative(),
  currency: z.string().regex(/^[A-Za-z]{3}$/),
})

export type Stock = z.infer<typeof StockSchema>
```

**Po tej fazie:** mamy opis i typ, ale nie mamy pobranych danych. Dopiero `safeParse` w kliencie API uruchomi walidację. Jeśli `npm` nie może odnaleźć Zoda, sprawdź, czy polecenie instalacyjne wykonałeś w `frontend`.

**Pieniądze:** wyświetlenie liczby przez JavaScript `number` jest tu edukacyjnym uproszczeniem. `BigDecimal` i `number` mają różną precyzję; formatowanie ceny może zaokrąglić jej widok. Przy dokładnych obliczeniach potrzebny byłby osobny projekt kontraktu i typów.

---

## 5. `stocksApi.ts` — brama między Reactem a backendem

[Backend Spring Boot] 
       │  wysyła tekst JSON: '[{"id": 1, "symbol": "AAPL", ...}]'
       ▼
   [getJson] 
       │  sprawdza status 200 OK i parsuje tekst na JS (typ: unknown)
       ▼
  [getStocks] 
       │  sprawdza czy to tablica Array.isArray(data)
       ▼
  [parseStock] 
       │  weryfikuje pola i nadaje typ Stock
       ▼
 [Komponent UI] -> dostaje czystą tablicę Stock[] gotową do wyświetlenia

### Co budujemy i jaka jest rola pliku?

Tworzymy `frontend/src/api/stocksApi.ts`. Wysyła żądania do **naszego backendu**, sprawdza status HTTP i przekazuje otrzymany JSON do schematu Zod. Nie renderuje JSX, nie łączy się bezpośrednio z Oracle i nie zawiera klucza dostawcy.

```text
getStocks / getStock → getJson → fetch → JSON jako unknown
                                          ↓
                    parseStock → StockSchema.safeParse → Stock albo błąd
```

**Dlaczego osobny plik?** Widoki zajmują się stanem i prezentacją, a kod HTTP oraz granicę walidacji gromadzimy w jednym miejscu. Przy sukcesie funkcje zwracają `Promise<Stock[]>` lub `Promise<Stock>`; przy błędzie odrzucają obietnicę.

### Plan pisania

1. Importujemy schemat używany podczas działania oraz typ wyniku.
2. Piszemy `parseStock` wywołujące `safeParse` i tłumaczące błąd na czytelny komunikat.
3. Dopisujemy wspólne żądanie GET i kontrolę statusu.
4. Dodajemy operację listy i szczegółów; później skorzystają z nich komponenty.

### 5.1. Utwórz plik i importy

**Cel:** przygotować miejsce na komunikację z backendem. **Mamy:** `StockSchema` i typ `Stock` w `types/stock.ts`; **potrzebujemy:** użyć ich w nowym module. Importujemy schemat jako wartość uruchamianą w przeglądarce i typ do sprawdzania TypeScript. Po tym kroku plik jeszcze nie pobiera danych.

Utwórz `frontend/src/api/stocksApi.ts`. Jeżeli masz już poprzednią ręczną wersję tej notatki, w tym pliku **zastąp stary import i starą funkcję `parseStock`**, pozostawiając istniejące `getJson`, `getStocks` i `getStock` tylko wtedy, gdy odpowiadają wersjom niżej. Nie zostawiaj dwóch funkcji o tej samej nazwie.

```ts
import { StockSchema } from '../types/stock'
import type { Stock } from '../types/stock'
```

Pierwszy import to działający obiekt schematu, potrzebny w przeglądarce. Drugi to tylko typ, używany przez TypeScript. Przy `verbatimModuleSyntax` nie importujemy samego typu jak wartości.

### 5.2. Sprawdź jedną odpowiedź przez `safeParse`

**Cel:** określić, co zrobić z jednym nieznanym obiektem z sieci. **Mamy:** zaimportowany schemat; **nie mamy:** kodu wywołującego jego walidację. Dopiszemy funkcję przyjmującą `unknown`, sprawdzającą wynik i zwracającą `Stock` albo zgłaszającą błąd. Po kroku nadal nie ma HTTP: funkcja zacznie działać dopiero, gdy ktoś przekaże jej dane.

Dopisz pod importami:

```ts
function parseStock(value: unknown): Stock {
  const result = StockSchema.safeParse(value)

  if (!result.success) {
    throw new Error('Invalid stock data received from the server.')
  }

  return result.data
}
```

`unknown` oznacza „nie wiem jeszcze, co przyszło”. `safeParse` sprawdza wartość **w czasie działania** i zwraca wynik, zamiast sam zgłosić wyjątek:

- `result.success === true` — `result.data` zawiera sprawdzone dane typu `Stock`.
- `result.success === false` — `result.error.issues` opisuje wykryte problemy. W tej lekcji nie pokazujemy całej surowej odpowiedzi na ekranie.

Jeśli `result.success` jest `false`, odrzucamy dane ogólnym komunikatem. Szczegóły dostępne są w `result.error.issues`, ale celowo nie pokazujemy użytkownikowi surowej odpowiedzi serwera. Jeśli dane są poprawne, `return result.data` oddaje obiekt sprawdzony przez schemat. TypeScript rozumie, że po wyjściu z gałęzi błędu korzystamy z wariantu sukcesu.

`throw new Error(...)` oznacza, że **nasza** funkcja zgłasza błąd, mimo że `safeParse` sam go nie rzucił. Komponent przechwyci go w `catch` i pokaże stan błędu. Alternatywne `parse` samo zgłosiłoby `ZodError`; tutaj używamy `safeParse`, bo chcemy jawnie kontrolować komunikat UI.

#### Jak myśleć o `safeParse` na konkretnym przykładzie?

Dla `{ id: 1, symbol: 'AAPL', name: 'Apple', price: 180, currency: 'USD' }` schemat zwróci wynik sukcesu; nasza metoda zwróci `result.data`. Dla `{ id: 1, price: '180' }` brakuje kilku pól i cena jest tekstem: `result.success` będzie `false`, a `parseStock` zgłosi jeden ogólny błąd.

To nie klient API wymyśla cenę ani nie próbuje naprawiać niekompletnych danych. W komponencie `catch` otrzyma błąd i pokaże komunikat. Dzięki temu nie pomylimy niepoprawnej odpowiedzi z pustą listą `[]`.

### 5.3. Dodaj wspólną funkcję GET

#### Zanim napiszesz kod: co mamy i jakiej potrzeby jeszcze nie rozwiązaliśmy?

W 5.2 napisaliśmy `parseStock(value)`: **potrafi sprawdzić dane, które ktoś mu już przekaże**. Nie ma jednak możliwości samodzielnego wysłania żądania ani otrzymania JSON-a. Potrzebujemy teraz sposobu na pobranie odpowiedzi z naszego backendu.

Lista i szczegóły będą korzystać z dwóch różnych adresów, ale obie operacje muszą zrobić te same rzeczy: wysłać GET → sprawdzić status → odczytać JSON. Dlatego wydzielamy prywatną funkcję pomocniczą **`getJson`**. Nie jest to obowiązkowa nazwa ani reguła frameworka — wybieramy ją, żeby nie powtarzać tych samych instrukcji w dwóch miejscach.

```text
Co mamy: parseStock(unknown) → poprawny Stock albo wyjątek
Co teraz dopisujemy: getJson(path, signal) → JSON jako unknown albo wyjątek
Co będzie w 5.4: getStocks/getStock wywołają getJson, a wynik przekażą do parseStock
```

**Konkretny plan:**

1. W tym samym `stocksApi.ts` znajdź końcową klamrę funkcji `parseStock`.
2. **Za tą klamrą**, a nie wewnątrz `parseStock`, dopisz funkcję `getJson` z poniższego bloku.
3. Przyjmij jako argument `path`: funkcja nie powinna mieć na stałe tylko jednego adresu.
4. Przyjmij opcjonalny `signal`, żeby komponent mógł poprosić o anulowanie niepotrzebnej próby.
5. Wyślij `fetch`, sprawdź `response.ok`; przy błędzie statusu zgłoś wyjątek zamiast udawać sukces.
6. Przy sukcesie odczytaj body przez `response.json()` i przekaż wynik dalej jako `unknown`. Zod sprawdzi później poszczególne obiekty.

**Co będzie po tym kroku?** W pliku będą dwie osobne funkcje pomocnicze, ale **nikt jeszcze nie musi ich wywoływać**. Samo zapisanie pliku nie wysyła żądania. Funkcje dostępne dla komponentów dopiszemy dopiero w 5.4.

#### Prześledź nagłówek przed wklejeniem

`async function getJson(path: string, signal?: AbortSignal): Promise<unknown>` czytamy: „deklaruję asynchroniczną funkcję o nazwie `getJson`; otrzymuje tekstowy adres i opcjonalny sygnał; zwraca obietnicę nieznanego jeszcze wyniku”. `?` przy parametrze oznacza, że można go pominąć; `Promise<unknown>` nie oznacza, że wynik jest już poprawnym `Stock`.

**Podział obowiązków:** `getJson` sprawdza przede wszystkim powodzenie HTTP i odczytuje JSON. `parseStock` sprawdza strukturę pojedynczej akcji przez Zod. W ten sposób wiemy, gdzie diagnozować `404`, a gdzie niepoprawne pole danych.

Pod `parseStock` dopisz:

```ts
async function getJson(path: string, signal?: AbortSignal): Promise<unknown> {
  const response = await fetch(path, { signal })
  if (!response.ok) {
    throw new Error(`Server returned HTTP ${response.status}.`)
  }
  return response.json() as Promise<unknown>
}
```

#### Rozbiór `getJson` linia po linii — jak nauczyć się to zaplanować?

**Linia `const response = await fetch(path, { signal })`:** `fetch` to funkcja przeglądarki wykonująca żądanie HTTP. Przekazujemy jej adres i obiekt opcji. Zapis `{ signal }` jest skrótem `{ signal: signal }`: nazwa właściwości obiektu i nazwa zmiennej są takie same. Nie wpisaliśmy `method`, więc `fetch` domyślnie wykonuje GET. `await` zatrzymuje dalsze instrukcje **tej funkcji asynchronicznej** do czasu uzyskania wyniku lub błędu; nie zatrzymuje całej przeglądarki. `response` opisuje odpowiedź HTTP, a nie jest jeszcze gotowym `Stock`.

**Linia `if (!response.ok)`:** `response.ok` to informacja, czy status jest z zakresu 200–299; `!` odwraca wartość. Dlaczego w ogóle to sprawdzamy? Serwer może odpowiedzieć poprawnym technicznie HTTP, ale ze statusem `404` lub `500`. W takich sytuacjach `fetch` zwykle nadal zwraca `Response`, więc sam `try/catch` bez kontroli statusu nie wystarczy.

**Linia `throw new Error(...)`:** tworzymy i zgłaszamy własny wyjątek z ogólnym komunikatem i numerem statusu. Funkcja przerywa zwykły przebieg — nie odczytuje tej odpowiedzi jako udanej listy. Fragment w backtickach to template literal; `${response.status}` wstawia liczbę do tekstu. Wywołujący może obsłużyć odrzuconą obietnicę w `catch`.

**Linia `return response.json() as Promise<unknown>`:** prosimy przeglądarkę o odczyt i zinterpretowanie body jako JSON. To również operacja asynchroniczna, więc zwraca obietnicę. Możemy oddać ją przez `return` z funkcji `async` — wywołujący zaczeka na jej wynik. `as Promise<unknown>` jest wskazówką dla TypeScript, **nie** sprawdza odpowiedzi; dlatego po powrocie danych użyjemy Zoda. Odczyt też może się nie powieść, np. gdy body nie jest poprawnym JSON-em.

**Dwie drogi błędu:** błąd sieci lub anulowanie może odrzucić samo `fetch`; odpowiedź o statusie błędu przechodzi do `if`, który zgłasza nasz `Error`. Przy anulowaniu komponent sprawdzi swój `signal.aborted` i nie ustawi komunikatu z nieaktualnego żądania.

**Jak wpada się na tę funkcję w przyszłości?** Spisz powtarzalne czynności dla dwóch przypadków: lista i szczegóły. Obie potrzebują żądania, kontroli statusu i JSON-a; różnią się adresem i późniejszą kontrolą kształtu. Wspólne czynności można wydzielić do `getJson(path)`, a różnice zostawić w `getStocks` i `getStock`. Wydzielanie nie jest celem samym w sobie — ma sprawić, że łatwiej rozpoznać i przetestować odpowiedzialności.

`async` oznacza, że funkcja zwraca `Promise` — obietnicę wyniku w przyszłości. `await` czeka na zakończenie pobierania, nie blokując całej przeglądarki. `response.ok` jest `false` przy odpowiedziach spoza zakresu sukcesu; sam `fetch` zwykle **nie** zgłasza wyjątku tylko dlatego, że status to 404/500. `response.json()` też może się nie udać, np. dla niepoprawnego JSON-a.

`signal?: AbortSignal` to opcjonalny parametr. Komponent użyje go do anulowania żądania przy sprzątaniu efektu. `as Promise<unknown>` nie sprawdza JSON-a; walidacja Zod jest osobno w `parseStock`.

### 5.4. Dodaj publiczne operacje listy i szczegółów

**Cel:** udostępnić komponentom dwie operacje odpowiadające dwóm endpointom. **Mamy:** `getJson` do HTTP i `parseStock` do sprawdzania jednej akcji. **Robimy:** `getStocks` pobiera tablicę i sprawdza każdy element; `getStock` pobiera i sprawdza jeden obiekt. Dopisujemy obie funkcje poza poprzednimi funkcjami. **Po kroku:** lista i szczegóły mogą je importować, lecz komponentów jeszcze nie połączyliśmy.

Dlaczego nie wystarczy raz sprawdzić listy? Szczegóły są osobnym żądaniem i odpowiedź może być inna albo błędna — sprawdzamy ją niezależnie. Pusta tablica jest poprawnym wynikiem, natomiast obiekt zamiast tablicy jest błędem kontraktu.

Na końcu pliku dopisz:

```ts
export async function getStocks(signal?: AbortSignal): Promise<Stock[]> {
  const data = await getJson('/api/v1/stocks', signal)
  if (!Array.isArray(data)) {
    throw new Error('Server did not return a stock list.')
  }
  return data.map(parseStock)
}

export async function getStock(id: number, signal?: AbortSignal): Promise<Stock> {
  const data = await getJson(`/api/v1/stocks/${encodeURIComponent(id)}`, signal)
  return parseStock(data)
}
```

`Array.isArray` sprawdza, że odpowiedź listy jest tablicą; `map(parseStock)` sprawdza każdy element przez schemat Zod i tworzy nową tablicę. Pusta tablica pozostaje pusta. `getStock` buduje adres dla jednego ID. Znaki `` ` `` umożliwiają wstawienie `${...}` do tekstu; `encodeURIComponent` koduje część ścieżki.

**Po tej fazie:** funkcje istnieją, ale żądanie wykona się dopiero, gdy ktoś je wywoła. Nie dodawaj wywołania na samym końcu tego pliku.

### 5.5. Pełny plik kontrolny `frontend/src/api/stocksApi.ts`

**Cel:** połączyć fragmenty z 5.1–5.4 w obraz jednego modułu. Sprawdź importy, cztery funkcje i ich klamry. Jeśli przepisywałeś kod etapami, poniższy plik jest wzorem porównawczym, nie piątą funkcją do dopisania. Następna faza użyje `getStocks` z komponentu.

Porównaj z kodem z kroków 5.1–5.4. Nie dopisuj poniższej wersji po poprzednich fragmentach — to ten sam plik w całości.

```ts
import { StockSchema } from '../types/stock'
import type { Stock } from '../types/stock'

function parseStock(value: unknown): Stock {
  const result = StockSchema.safeParse(value)

  if (!result.success) {
    throw new Error('Invalid stock data received from the server.')
  }

  return result.data
}

async function getJson(path: string, signal?: AbortSignal): Promise<unknown> {
  const response = await fetch(path, { signal })
  if (!response.ok) {
    throw new Error(`Server returned HTTP ${response.status}.`)
  }
  return response.json() as Promise<unknown>
}

export async function getStocks(signal?: AbortSignal): Promise<Stock[]> {
  const data = await getJson('/api/v1/stocks', signal)
  if (!Array.isArray(data)) {
    throw new Error('Server did not return a stock list.')
  }
  return data.map(parseStock)
}

export async function getStock(id: number, signal?: AbortSignal): Promise<Stock> {
  const data = await getJson(`/api/v1/stocks/${encodeURIComponent(id)}`, signal)
  return parseStock(data)
}
```


---

## 6. `StockList.tsx` — lista, cztery stany i wybór akcji

### Co budujemy i dlaczego osobno?

`StockList` jest komponentem Reacta, który **pobiera i pokazuje listę**. Nie decyduje, jak wyglądają szczegóły. Gdy użytkownik wybierze akcję, przekazuje jej `id` rodzicowi przez funkcję w propsach.

```text
App przekazuje onSelect(id)
      ↓
StockList pobiera dane i wyświetla listę
      ↓ kliknięcie
onSelect(stock.id) → App zapamiętuje wybór
```

**Cztery możliwe stany:** ładowanie, błąd, pusta lista i dane. Nie próbujmy pokazywać pustej listy, zanim skończy się ładowanie — to dwie różne sytuacje.

### Plan pisania

1. Tworzymy typ propsów i typ stanu.
2. `useState` zapamiętuje aktualny stan, a `useEffect` rozpoczyna pobieranie.
3. Po sukcesie/błędzie aktualizujemy stan, a przy sprzątaniu anulujemy żądanie.
4. JSX wybiera właściwy widok; przycisk wywołuje `onSelect`.

### 6.0. Zanim napiszemy komponent: co jest stanem, a co jest propsem?

**Props** to dane przekazywane komponentowi przez rodzica. Tutaj rodzic przekaże funkcję `onSelect`. Lista nie musi wiedzieć, czy rodzic później otworzy panel, przejdzie na inną stronę czy zapisze wybór inaczej. Ma tylko wywołać tę funkcję z numerem ID.

**Stan** (`state`) to dane, które React zapamiętuje między renderowaniami danego komponentu. Tu to informacja o trwającym pobieraniu, błędzie albo otrzymanej liście. Zmiana stanu przez `setState` powoduje, że React ponownie wywołuje komponent i aktualizuje widok.

```text
1. Pierwszy render → state = loading → komunikat ładowania
2. Efekt startuje getStocks()
3a. Odpowiedź []    → success z pustą tablicą → komunikat o braku danych
3b. Odpowiedź [...] → success z danymi → elementy i przyciski
3c. Błąd            → error → komunikat błędu
4. Kliknięcie → onSelect(id) → rodzic zajmuje się wyborem
```

Nie wywołujemy `getStocks()` bezpośrednio w treści komponentu przy każdym renderze: po `setState` render może się powtórzyć, a wtedy powtarzalibyśmy wywołanie. `useEffect` opisuje synchronizację z zewnętrznym systemem i sposób sprzątania. W trybie developerskim `StrictMode` może dodatkowo uruchamiać efekt i jego sprzątanie — nie traktuj `[]` jako gwarancji pojedynczego żądania w każdej sytuacji.

### 6.1. Utwórz plik — szkielet i typy

**Cel:** nazwać wejście i możliwe stany listy, zanim napiszemy jej działanie. **Mamy:** funkcję `getStocks` oraz typ `Stock`. **Robimy:** tworzymy plik, importujemy narzędzia i opisujemy `Props` oraz `ListState`. Po kroku nie ma jeszcze renderującego komponentu — typy same nie wykonują żądania.

Utwórz folder `frontend/src/components` oraz plik `StockList.tsx`. Na początku wpisz:

```tsx
import { useEffect, useState } from 'react'
import { getStocks } from '../api/stocksApi'
import type { Stock } from '../types/stock'
import { Button } from '@/components/ui/button'

type Props = {
  onSelect: (id: number) => void
}

type ListState =
  | { status: 'loading' }
  | { status: 'error'; message: string }
  | { status: 'success'; stocks: Stock[] }
```

`Props` opisuje dane przekazywane komponentowi: `onSelect` jest funkcją, która przyjmuje `id` i niczego nie zwraca (`void`). Pionowa kreska `|` w `ListState` oznacza **jedną z kilku możliwości**. Dzięki polu `status` TypeScript wie, że np. `stocks` jest dostępne w gałęzi sukcesu.

### 6.2. Dodaj komponent, stan i efekt

**Cel:** uruchomić pobranie listy i zapamiętać jego wynik. **Mamy:** typy i klienta API. **Robimy:** dopisujemy funkcję komponentu, stan początkowy i efekt z obsługą sukcesu, błędu oraz sprzątania. Na końcu tej fazy komponent jest jeszcze celowo niepełny: w 6.3 zastąpimy komentarz przez `return` z JSX. Nie traktuj tej tymczasowej wersji jako gotowego pliku.

Dopisz pod typami:

```tsx
export function StockList({ onSelect }: Props) {
  const [state, setState] = useState<ListState>({ status: 'loading' })

  useEffect(() => {
    const controller = new AbortController()

    async function load() {
      try {
        const stocks = await getStocks(controller.signal)
        if (!controller.signal.aborted) {
          setState({ status: 'success', stocks })
        }
      } catch (error) {
        if (!controller.signal.aborted) {
          const message = error instanceof Error ? error.message : 'Unknown error.'
          setState({ status: 'error', message })
        }
      }
    }

    void load()
    return () => controller.abort()
  }, [])

  // The JSX return will be added here in the next step.
}
```

To **tymczasowy fragment**: komponent jeszcze nic nie zwraca. W następnym kroku zastąp komentarz przez `return (...)`.

- `useState<ListState>(...)` tworzy stan początkowy i funkcję jego zmiany. `state` jest aktualną wartością; `setState(...)` prosi React o ponowne renderowanie.
- `useEffect(..., [])` uruchamia efekt po renderze; pusta tablica oznacza brak zależności, nie „gwarantowane jedno żądanie w każdym trybie”. React `StrictMode` w trybie developerskim może dodatkowo uruchomić konfigurację i sprzątanie efektu.
- `AbortController` pozwala poprosić `fetch` o anulowanie. Funkcja zwrócona z efektu jest sprzątaniem; sprawdzanie `signal.aborted` powstrzymuje także spóźnioną zmianę stanu.
- `try/catch` rozdziela sukces i błąd. `error instanceof Error` sprawdza typ przed użyciem `.message`. `void load()` jawnie ignoruje obietnicę w tym miejscu, bo błąd jest obsłużony w `load`.

### 6.3. Dodaj JSX — w miejsce komentarza w komponencie

**Cel:** zamienić stan komponentu na widoczny ekran. **Mamy:** pobieranie i `state`; **brakuje:** tego, co React ma wyświetlić. Zastąp tymczasowy komentarz wewnątrz komponentu poniższym `return`. Oddzielamy cztery sytuacje, aby pusty wynik nie wyglądał jak awaria lub wciąż trwające ładowanie. Po kroku lista umie zgłosić wybór, ale rodzica połączymy później.

```tsx
return (
  <section aria-labelledby="stocks-heading" className="space-y-4">
    <h2 id="stocks-heading" className="text-xl font-semibold">Stock list</h2>

    {state.status === 'loading' && <p role="status">Loading stocks...</p>}
    {state.status === 'error' && <p role="alert">Failed to load stocks: {state.message}</p>}
    {state.status === 'success' && state.stocks.length === 0 && (
      <p>No stocks in the database.</p>
    )}
    {state.status === 'success' && state.stocks.length > 0 && (
      <ul className="space-y-2">
        {state.stocks.map((stock) => (
          <li key={stock.id} className="flex flex-wrap items-center justify-between gap-3 rounded border p-4">
            <div>
              <p className="font-semibold">{stock.symbol} — {stock.name}</p>
              <p>{stock.price.toLocaleString('en-US', { maximumFractionDigits: 4 })} {stock.currency}</p>
            </div>
            <Button type="button" onClick={() => onSelect(stock.id)}>
              Details {stock.symbol}
            </Button>
          </li>
        ))}
      </ul>
    )}
  </section>
)
```

JSX przypomina HTML, ale w pliku `.tsx` jest częścią kodu Reacta. W JSX używamy `className`, nie `class`. `{...}` wstawia wyrażenie JavaScript. `&&` renderuje prawą stronę, gdy warunek jest prawdziwy. `map` przekształca każdą akcję w element `<li>`; `key={stock.id}` pomaga Reactowi rozpoznawać elementy listy. Przycisk ma opis zawierający symbol — łatwiej odróżnić go również osobom korzystającym z technologii wspomagających.

`toLocaleString('en-US', { maximumFractionDigits: 4 })` formatuje **wyświetlenie**, a nie przelicza walut. Cena jako `number` nadal ma ograniczenia reprezentacji. `role="status"` i `role="alert"` pomagają komunikować stan ładowania i błąd.

### 6.4. Cały plik kontrolny

**Cel:** sprawdzić składanie kroków 6.1–6.3. Porównaj jedną deklarację komponentu, jeden efekt i jeden `return`. Nie kopiuj całego pliku za poprzednimi fragmentami. Następnie utworzymy oddzielny komponent szczegółów.

Porównaj swój plik. **Nie dopisuj tego jako drugiej kopii komponentu.**

```tsx
import { useEffect, useState } from 'react'
import { getStocks } from '../api/stocksApi'
import type { Stock } from '../types/stock'
import { Button } from '@/components/ui/button'

type Props = { onSelect: (id: number) => void }
type ListState =
  | { status: 'loading' }
  | { status: 'error'; message: string }
  | { status: 'success'; stocks: Stock[] }

export function StockList({ onSelect }: Props) {
  const [state, setState] = useState<ListState>({ status: 'loading' })

  useEffect(() => {
    const controller = new AbortController()
    async function load() {
      try {
        const stocks = await getStocks(controller.signal)
        if (!controller.signal.aborted) setState({ status: 'success', stocks })
      } catch (error) {
        if (!controller.signal.aborted) {
          const message = error instanceof Error ? error.message : 'Unknown error.'
          setState({ status: 'error', message })
        }
      }
    }
    void load()
    return () => controller.abort()
  }, [])

  return (
    <section aria-labelledby="stocks-heading" className="space-y-4">
      <h2 id="stocks-heading" className="text-xl font-semibold">Stock list</h2>
      {state.status === 'loading' && <p role="status">Loading stocks...</p>}
      {state.status === 'error' && <p role="alert">Failed to load stocks: {state.message}</p>}
      {state.status === 'success' && state.stocks.length === 0 && <p>No stocks in the database.</p>}
      {state.status === 'success' && state.stocks.length > 0 && (
        <ul className="space-y-2">
          {state.stocks.map((stock) => (
            <li key={stock.id} className="flex flex-wrap items-center justify-between gap-3 rounded border p-4">
              <div>
                <p className="font-semibold">{stock.symbol} — {stock.name}</p>
                <p>{stock.price.toLocaleString('en-US', { maximumFractionDigits: 4 })} {stock.currency}</p>
              </div>
              <Button type="button" onClick={() => onSelect(stock.id)}>
                Details {stock.symbol}
              </Button>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}
```

**Co mamy po kroku 6?** Komponent listy, którego ktoś musi użyć i przekazać mu `onSelect`. Nie działa on jeszcze jako kompletny ekran.

---

## 7. `StockDetails.tsx` — szczegóły jednego ID

### Co budujemy i czego NIE robi ten plik?

`StockDetails` otrzymuje od rodzica `id`, pobiera **jeden** rekord i wyświetla szczegóły albo informację o ładowaniu/błędzie. Nie zapisuje akcji i nie jest formularzem edycji. Osobne żądanie do `GET /{id}` pozwala ćwiczyć istniejący endpoint szczegółów.

```text
App → id → StockDetails → getStock(id) → backend → dane → ekran
```

Gdy użytkownik szybko wybiera kolejne akcje, stara odpowiedź nie powinna nadpisać nowego wyboru. Użyjemy sprzątania efektu; dodatkowo rodzic nada komponentowi `key={selectedId}`, więc przy zmianie wyboru React utworzy nową instancję z początkowym stanem ładowania.

### Plan pisania i granice odpowiedzialności

1. Stwórz plik i opisz wejście `id` w propsach.
2. Przygotuj stan ładowania, błędu i sukcesu dla jednej akcji.
3. W efekcie poproś `getStock(id)`; przy zmianie lub usunięciu komponentu posprzątaj stare żądanie.
4. Pokaż właściwy fragment JSX. Porównaj całość: importy i typy z kroku 1 znajdują się **nad** funkcją z kroku 2 w tym samym pliku.

`id` nie jest w tym komponencie pobierane z adresu strony ani nie jest adresem API. To liczba otrzymana od rodzica; ścieżkę dla backendu buduje `getStock`. Ten plik nie wybiera akcji i niczego nie zapisuje.

### Krok 1 — plik, importy i typy

**Cel:** opisać, czego potrzebuje panel jednego rekordu. **Mamy:** funkcję `getStock` i typ `Stock`; **brakuje:** komponentu, który przyjmie wybrane ID. Utworzymy plik z importami, `Props` i możliwymi stanami. Po kroku nie ma jeszcze funkcji komponentu ani wywołania API.

Utwórz `frontend/src/components/StockDetails.tsx`:

```tsx
import { useEffect, useState } from 'react'
import { getStock } from '../api/stocksApi'
import type { Stock } from '../types/stock'

type Props = { id: number }
type DetailState =
  | { status: 'loading' }
  | { status: 'error'; message: string }
  | { status: 'success'; stock: Stock }
```

### Krok 2 — komponent, efekt i widok

**Cel:** na podstawie otrzymanego ID pobrać i pokazać szczegóły. **Mamy:** importy i typy z kroku 1. **Robimy:** w tym samym pliku dopisujemy funkcję z `useState`, efektem, sprzątaniem i JSX. Po kroku komponent jest gotowy do użycia, ale nikt jeszcze nie przekazuje mu ID — zrobi to `App`. Przy zmianie wyboru nasz `App` użyje także `key`, aby uruchomić nową instancję ze stanem ładowania.

Dopisz poniższy kompletny komponent:

```tsx
export function StockDetails({ id }: Props) {
  const [state, setState] = useState<DetailState>({ status: 'loading' })

  useEffect(() => {
    const controller = new AbortController()
    async function load() {
      try {
        const stock = await getStock(id, controller.signal)
        if (!controller.signal.aborted) setState({ status: 'success', stock })
      } catch (error) {
        if (!controller.signal.aborted) {
          const message = error instanceof Error ? error.message : 'Unknown error.'
          setState({ status: 'error', message })
        }
      }
    }
    void load()
    return () => controller.abort()
  }, [id])

  return (
    <section aria-labelledby="details-heading" className="space-y-3 rounded border p-4">
      <h2 id="details-heading" className="text-xl font-semibold">Stock details</h2>
      {state.status === 'loading' && <p role="status">Loading stock details...</p>}
      {state.status === 'error' && <p role="alert">Failed to load stock details: {state.message}</p>}
      {state.status === 'success' && (
        <dl className="space-y-2">
          <div><dt className="font-semibold">Symbol</dt><dd>{state.stock.symbol}</dd></div>
          <div><dt className="font-semibold">Name</dt><dd>{state.stock.name}</dd></div>
          <div><dt className="font-semibold">Price</dt><dd>{state.stock.price.toLocaleString('en-US', { maximumFractionDigits: 4 })} {state.stock.currency}</dd></div>
          <div><dt className="font-semibold">ID</dt><dd>{state.stock.id}</dd></div>
        </dl>
      )}
    </section>
  )
}
```

`{ id }` pobiera właściwość `id` z propsów. `[id]` mówi Reactowi, że efekt zależy od ID. W naszym `App` zmiana `key` dodatkowo tworzy nowy komponent, co resetuje jego stan do `loading`; nie polegamy na tym, że sam `useState` automatycznie zresetuje się po zmianie propsa. `dl`, `dt`, `dd` to semantyczna lista nazw i wartości.

---

### Cały plik `frontend/src/components/StockDetails.tsx` do porównania

**Cel:** sprawdzić, czy importy, typy i funkcja tworzą jeden kompletny plik. Porównaj klamry i zależność efektu od `id`; nie dopisuj kodu drugi raz. W następnym rozdziale rodzic przekaże wartość `id`.

Poniżej te same fragmenty w jednym miejscu. Nie dopisuj ich jako drugiej kopii do istniejącego pliku.

```tsx
import { useEffect, useState } from 'react'
import { getStock } from '../api/stocksApi'
import type { Stock } from '../types/stock'

type Props = { id: number }
type DetailState =
  | { status: 'loading' }
  | { status: 'error'; message: string }
  | { status: 'success'; stock: Stock }

export function StockDetails({ id }: Props) {
  const [state, setState] = useState<DetailState>({ status: 'loading' })

  useEffect(() => {
    const controller = new AbortController()
    async function load() {
      try {
        const stock = await getStock(id, controller.signal)
        if (!controller.signal.aborted) setState({ status: 'success', stock })
      } catch (error) {
        if (!controller.signal.aborted) {
          const message = error instanceof Error ? error.message : 'Unknown error.'
          setState({ status: 'error', message })
        }
      }
    }
    void load()
    return () => controller.abort()
  }, [id])

  return (
    <section aria-labelledby="details-heading" className="space-y-3 rounded border p-4">
      <h2 id="details-heading" className="text-xl font-semibold">Stock details</h2>
      {state.status === 'loading' && <p role="status">Loading stock details...</p>}
      {state.status === 'error' && <p role="alert">Failed to load stock details: {state.message}</p>}
      {state.status === 'success' && (
        <dl className="space-y-2">
          <div><dt className="font-semibold">Symbol</dt><dd>{state.stock.symbol}</dd></div>
          <div><dt className="font-semibold">Name</dt><dd>{state.stock.name}</dd></div>
          <div><dt className="font-semibold">Price</dt><dd>{state.stock.price.toLocaleString('en-US', { maximumFractionDigits: 4 })} {state.stock.currency}</dd></div>
          <div><dt className="font-semibold">ID</dt><dd>{state.stock.id}</dd></div>
        </dl>
      )}
    </section>
  )
}
```

---

## 8. `App.tsx` — składamy ekran

### Rola pliku i plan

`App` jest rodzicem: łączy listę i szczegóły. Przechowuje tylko wybrane ID; nie robi sam zapytania do bazy. Na początku wyboru nie ma (`null`). Kliknięcie w liście zmienia ID, a React pokazuje szczegóły.

```text
StockList --onSelect(id)--> App.selectedId --id--> StockDetails
```

### Co istnieje przed tą fazą, a co po niej?

Przed tą fazą `StockList` umie przekazać ID, a `StockDetails` umie je przyjąć, ale komponenty nie są jeszcze połączone. `App` jest wspólnym rodzicem: przechowa `selectedId` i przekaże odpowiednie propsy. Po tej fazie powstanie ekran, ale jeszcze nie mamy dowodu poprawności bez testów i ręcznej próby.

**Dlaczego `key`?** Ustawiamy `key={selectedId}` na szczegółach. Przy zmianie ID React odmontuje starą instancję i zamontuje nową z początkowym stanem ładowania; sprzątanie starego efektu poprosi o anulowanie żądania. `key` jest wskazówką dla Reacta, nie propsem, który odczytujemy w `StockDetails`.

**Skąd `setSelectedId` w `onSelect`?** `StockList` oczekuje funkcji przyjmującej liczbę. Funkcja ustawiająca stan może przyjąć liczbę, więc rodzic przekazuje ją jako `onSelect`. Po kliknięciu dziecko wywołuje ją z ID, a React aktualizuje stan rodzica.

### Krok 1 — porównaj istniejący plik

**Cel:** uniknąć przypadkowego utracenia lokalnego kodu. **Mamy:** gotowe fragmenty listy i szczegółów; `App` jest miejscem ich składania. Sprawdź swoją aktualną zawartość i ewentualnie ją zachowaj. Po tym kroku nadal niczego nie nadpisujemy.

W sprawdzonym projekcie `App.tsx` jest ekranem demo Vite. Jeśli masz tam własny kod, zachowaj go przed zastąpieniem. `App.css` nie jest tu potrzebny; po prostu nie importujemy go w nowym pliku.

### Krok 2 — zastąp `frontend/src/App.tsx`

**Cel:** złożyć ekran i przenieść informację o wyborze z listy do szczegółów. **Mamy:** oba komponenty i plan przechowywania `selectedId`. Po porównaniu poprzedniego pliku wpisz poniższy kod jako zawartość `App.tsx`. Po kroku ekran jest złożony, ale jego poprawność sprawdzimy w testach i próbie ręcznej; samo napisanie kodu nie daje gwarancji połączenia z bazą.

```tsx
import { useState } from 'react'
import { StockList } from './components/StockList'
import { StockDetails } from './components/StockDetails'

function App() {
  const [selectedId, setSelectedId] = useState<number | null>(null)

  return (
    <main className="mx-auto max-w-4xl space-y-8 p-6">
      <header className="space-y-2">
        <h1 className="text-3xl font-bold">Stock Pulse</h1>
        <p>Last prices saved in the application. Data may be delayed.</p>
      </header>

      <StockList onSelect={setSelectedId} />

      {selectedId === null ? (
        <p>Select a stock to view its details.</p>
      ) : (
        <StockDetails key={selectedId} id={selectedId} />
      )}
    </main>
  )
}

export default App
```

`number | null` oznacza „liczba albo brak wyboru”. `useState(...null)` ustawia brak na początku. `setSelectedId` jest funkcją przekazywaną jako `onSelect`; lista wywoła ją z liczbą. `warunek ? A : B` wybiera jeden z dwóch fragmentów JSX. `export default` pozwala istniejącemu `main.tsx` importować `App`.

**Co już działa w zamierzeniu?** Strona pobiera listę i pozwala pobrać szczegóły. **Czego nie ma?** Tworzenia/edycji/usuwania w UI, historii i automatycznego odświeżania. Nie obiecujemy czasu rzeczywistego.

---

## 9. Testy — bez prawdziwego backendu

### Co testujemy i czego nie testujemy?

Wprowadzamy Vitest + JSDOM + React Testing Library. Testy komponentów **zastępują moduł klienta API atrapą**. Dzięki temu sprawdzają ekran i interakcje bez Oracle, backendu i Alpha Vantage. Osobne testy klienta podmieniają `fetch` — sprawdzają status i parsowanie, ale nadal nie testują prawdziwej sieci ani proxy Vite.

Schemat testu: **przygotuj → wykonaj → sprawdź**. Nie piszemy wszystkich możliwych testów, tylko podstawowe ścieżki.

### Plan testów — jakie pytanie zadaje każdy plik?

| Plik | Przygotowujemy | Wywołujemy | Sprawdzamy | Czego nie dowodzi? |
|---|---|---|---|---|
| `stocksApi.test.ts` | Atrapę `fetch` i JSON | `getStocks` / `getStock` | Adres, sukces, status oraz odrzucenie niepoprawnych danych przez Zod | Prawdziwego HTTP i Oracle |
| `App.test.tsx` | Atrapy funkcji API | Render i kliknięcie | Widoczne stany i wybranie szczegółów | Faktycznego parsera JSON i proxy |
| Próba ręczna później | Działające lokalne procesy | Stronę przez Vite | Czy połączenie elementów działa dla lokalnych danych | Wszystkich możliwych przypadków awarii |

Najpierw ustawiamy narzędzia i środowisko, potem tworzymy pierwszy i drugi plik, a dopiero na końcu uruchamiamy testy. Testy jednostkowe nie powinny wysyłać klucza ani zużywać limitu. Próba ręczna to osobny krok, nie jest automatycznie wykonana przez `npm test`.

### 9.1. Instalacja

**Cel:** przygotować narzędzia do testów frontendu. **Mamy:** kod aplikacji; **brakuje:** uruchamiacza testów, środowiska DOM i narzędzi do interakcji. Zainstalujemy zależności deweloperskie i dodamy skrypty npm. Po kroku testy można skonfigurować, ale same pliki testowe jeszcze nie powstały.

Zatrzymaj Vite, w `frontend`:

```powershell
npm install -D vitest jsdom @testing-library/react @testing-library/jest-dom @testing-library/user-event
```

Wersje narzędzi są dobierane przez npm; sprawdź wymagania Node i zgodność z istniejącym React 18. Zapisz zmiany `package-lock.json` razem z `package.json`. Nie instalujemy drugiego Reacta.

W `frontend/package.json` w istniejącym obiekcie `scripts` dopisz, zachowując pozostałe skrypty:

```json
"test": "vitest run",
"test:watch": "vitest"
```

Pamiętaj o przecinkach pomiędzy właściwościami JSON. `npm test` uruchomi testy raz; `npm run test:watch` pozostaje aktywny i obserwuje zmiany.

### 9.2. Konfiguracja środowiska

**Cel:** zapewnić testom środowisko podobne do przeglądarki i dostęp do aliasów projektu. **Mamy:** zainstalowane narzędzia; **brakuje:** ustawień Vitest oraz sprzątania DOM. Utworzymy dwa osobne pliki: konfigurację i setup. Po kroku możemy pisać testy, ale JSDOM nadal nie jest pełną przeglądarką ani backendem.

Utwórz `frontend/vitest.config.ts`:

```ts
import { mergeConfig } from 'vite'
import { defineConfig } from 'vitest/config'
import viteConfig from './vite.config'

export default mergeConfig(
  viteConfig,
  defineConfig({
    test: {
      environment: 'jsdom',
      setupFiles: ['./src/test/setup.ts'],
      clearMocks: true,
      restoreMocks: true,
    },
  }),
)
```

Łączymy konfigurację testów z konfiguracją Vite, aby zachować plugin Reacta i alias `@`. `jsdom` symuluje podstawowe środowisko przeglądarki w Node; to nie pełna przeglądarka.

Utwórz `frontend/src/test/setup.ts`:

```ts
import '@testing-library/jest-dom/vitest'
import { cleanup } from '@testing-library/react'
import { afterEach } from 'vitest'

afterEach(() => cleanup())
```

Pierwszy import dodaje czytelne asercje DOM; `cleanup` sprząta zamontowane komponenty po każdym teście. Nie uruchamia backendu.

### 9.3. Test klienta API — sprawdzamy HTTP i schemat bez sieci

**Cel:** sprawdzić, jak moduł API reaguje na kontrolowane odpowiedzi. **Mamy:** `stocksApi.ts`, schemat i środowisko testowe. **Robimy:** osobny plik testowy w `src`, podmieniamy `fetch`, wywołujemy publiczne funkcje i porównujemy wyniki. Po kroku mamy kod testu; wynik poznamy dopiero po jego uruchomieniu.

**Po co osobny plik?** Komponenty nie powinny musieć wiedzieć, jak wygląda surowy JSON. Tu testujemy granicę `fetch` → status → dane → Zod, ale bez prawdziwego backendu. Atrapę `fetch` kontrolujemy sami, więc wynik nie dowodzi działania Vite, Oracle ani internetu.

**Plan:** utwórz plik → przygotuj przykładowy obiekt → podmień `fetch` → wywołaj funkcję API → porównaj wynik lub błąd → posprzątaj atrapę. Utwórz `frontend/src/api/stocksApi.test.ts`:

```ts
import { afterEach, describe, expect, it, vi } from 'vitest'
import { getStock, getStocks } from './stocksApi'

const rawStock = {
  id: 1,
  symbol: 'AAPL',
  name: 'Apple Inc.',
  price: 180.25,
  currency: 'USD',
}

afterEach(() => vi.unstubAllGlobals())

describe('stocksApi', () => {
  it('reads a valid list', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({
      ok: true,
      json: async () => [rawStock],
    }))

    const stocks = await getStocks()

    expect(stocks).toEqual([rawStock])
    expect(fetch).toHaveBeenCalledWith('/api/v1/stocks', { signal: undefined })
  })

  it('reads stock details', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({
      ok: true,
      json: async () => rawStock,
    }))

    expect(await getStock(1)).toEqual(rawStock)
    expect(fetch).toHaveBeenCalledWith('/api/v1/stocks/1', { signal: undefined })
  })

  it('throws an error for HTTP 404', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: false, status: 404 }))
    await expect(getStock(99)).rejects.toThrow('HTTP 404')
  })

  it('rejects a list response that is not an array', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({
      ok: true,
      json: async () => rawStock,
    }))
    await expect(getStocks()).rejects.toThrow('Server did not return a stock list')
  })

  it('rejects invalid stock data', async () => {
    for (const stock of [
      { ...rawStock, price: '180.25' },
      { ...rawStock, currency: null },
      { ...rawStock, currency: 'US' },
      { ...rawStock, id: Number.MAX_SAFE_INTEGER + 1 },
      { id: 1, symbol: 'AAPL', name: 'Apple', price: 10 },
    ]) {
      vi.stubGlobal('fetch', vi.fn().mockResolvedValue({
        ok: true,
        json: async () => [stock],
      }))
      await expect(getStocks()).rejects.toThrow('Invalid stock data')
    }
  })
})
```

**Rozbiór pierwszego testu:** `vi.stubGlobal('fetch', ...)` zastępuje globalną funkcję atrapą; `mockResolvedValue` podaje symulowaną odpowiedź. `await getStocks()` wykonuje badany kod. `expect(stocks).toEqual(...)` porównuje dane, a `toHaveBeenCalledWith` kontroluje argumenty wysłane do atrapy. `afterEach` przywraca globalne wartości po każdym teście.

**Rozbiór błędów:** `rejects.toThrow` sprawdza odrzuconą obietnicę. Pętla przygotowuje niezależne niepoprawne warianty, m.in. tekst zamiast ceny, `null`, zły format, niebezpieczne ID i brak waluty. Te przykłady pokazują działanie Zoda; nie obejmują wszystkich możliwych błędów.

### Co osiągnęliśmy po teście klienta?

Mamy zestaw przykładów sprawdzających funkcje API. Nie mamy jeszcze testu pokazującego, co zobaczy człowiek. W kolejnym pliku celowo **podmieniamy cały moduł API**, żeby sprawdzać widok niezależnie od implementacji Zoda i `fetch`. Dzięki temu przy awarii łatwiej oddzielić problem klienta od problemu renderowania.

### 9.4. Test ekranu

**Cel:** sprawdzić, co użytkownik widzi przy ładowaniu, błędzie, pustej liście i wyborze akcji. **Mamy:** ekran i narzędzia testowe. **Robimy:** tworzymy test renderujący `App`, ale podmieniamy klienta API, by nie uruchamiać prawdziwej sieci. Po kroku mamy scenariusze interakcji, a nie dowód działania proxy ani Oracle.

Utwórz `frontend/src/App.test.tsx`:

```tsx
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import App from './App'
import { getStock, getStocks } from './api/stocksApi'

vi.mock('./api/stocksApi', () => ({
  getStocks: vi.fn(),
  getStock: vi.fn(),
}))

const apple = { id: 1, symbol: 'AAPL', name: 'Apple Inc.', price: 180.25, currency: 'USD' }

beforeEach(() => {
  vi.mocked(getStocks).mockReset()
  vi.mocked(getStock).mockReset()
})

describe('stock screen', () => {
  it('shows loading while the response is pending', () => {
    vi.mocked(getStocks).mockReturnValue(new Promise(() => {}))
    render(<App />)
    expect(screen.getByRole('status')).toHaveTextContent('Loading stocks')
  })

  it('shows the empty state', async () => {
    vi.mocked(getStocks).mockResolvedValue([])
    render(<App />)
    expect(await screen.findByText('No stocks in the database.')).toBeInTheDocument()
  })

  it('shows a list loading error', async () => {
    vi.mocked(getStocks).mockRejectedValue(new Error('Connection unavailable'))
    render(<App />)
    expect(await screen.findByRole('alert')).toHaveTextContent('Connection unavailable')
  })

  it('shows details after selecting a stock', async () => {
    vi.mocked(getStocks).mockResolvedValue([apple])
    vi.mocked(getStock).mockResolvedValue(apple)
    const user = userEvent.setup()
    render(<App />)

    await user.click(await screen.findByRole('button', { name: 'Details AAPL' }))

    expect(await screen.findByRole('heading', { name: 'Stock details' })).toBeInTheDocument()
    expect(await screen.findByText('1')).toBeInTheDocument()
    expect(getStock).toHaveBeenCalledWith(1, expect.any(AbortSignal))
  })
})
```

`vi.mock` zastępuje moduł funkcjami testowymi. `findBy...` czeka na pojawienie się elementu po pracy asynchronicznej. `userEvent` symuluje kliknięcie bardziej jak użytkownik niż bezpośrednie wywołanie funkcji. `beforeEach` czyści zachowanie atrap; testy nie powinny zależeć od kolejności.

Ten zestaw sprawdza ładowanie, pusty stan, błąd i wybór szczegółów. **Nie sprawdza jeszcze wszystkich sytuacji**, np. wyścigu przy szybkim wyborze czy rzeczywistego działania proxy. Rozszerzymy go później, jeśli będzie potrzeba.

### Jak przeczytać test kliknięcia krok po kroku?

1. `mockResolvedValue([apple])` ustala, co atrapa zwróci liście; drugi mock określa wynik szczegółów. To przygotowanie.
2. `render(<App />)` tworzy ekran w JSDOM; to nie uruchamia prawdziwego backendu.
3. `await screen.findByRole(...)` czeka na przycisk, który może pojawić się po zakończeniu asynchronicznego efektu.
4. `user.click(...)` symuluje interakcję. Powinna ona przekazać ID do rodzica i uruchomić szczegóły.
5. Oczekujemy nagłówka i ID oraz sprawdzamy wywołanie atrapy `getStock` z ID i sygnałem anulowania. Obecność nagłówka sama nie dowodzi jeszcze załadowania szczegółów, dlatego test czeka także na wartość ID.

`screen.getBy...` szuka natychmiast, a `findBy...` zwraca obietnicę i czeka. `queryBy...` przydaje się do sprawdzenia nieobecności. Wybieraj sposób zgodny z tym, co naprawdę chcesz sprawdzić.

### 9.5. Uruchomienie

**Cel:** wykonać trzy różne rodzaje sprawdzenia. **Mamy:** testy i kod. **Robimy:** w terminalu `frontend` uruchamiamy najpierw testy, potem build i lint. Odczytaj wynik każdego polecenia osobno: sukces jednego nie oznacza, że kolejne już przeszło. Po tym kroku nadal pozostaje próba z prawdziwym lokalnym backendem.

W `frontend`:

```powershell
npm test
npm run build
npm run lint
```

`npm test` uruchamia testy, `build` sprawdza TypeScript i buduje aplikację, `lint` sprawdza reguły jakości kodu. Każde polecenie sprawdza coś innego. Gdy któreś zwróci błąd, zacznij od **pierwszego** komunikatu i nie zakładaj, że kolejne testy zdążyły się uruchomić.

---

## 10. Pierwsze ręczne sprawdzenie — bez zgadywania

**Cel:** sprawdzić połączenie elementów, których testy z atrapami nie dotykały. **Mamy:** kod i, jeśli zostały uruchomione, wyniki testów. **Robimy:** uruchamiamy lokalne procesy, obserwujemy pustą lub pełną listę oraz szczegóły, a także świadomie sprawdzamy błąd połączenia. To zmiana wyłącznie w sposobie testowania — nie włączamy automatycznie dostawcy notowań.

### Plan fazy

**Mamy** kod i testy z atrapami. **Nie wiemy jeszcze**, czy lokalny frontend potrafi przez Vite porozumieć się z Twoim backendem i Oracle. Dlatego sprawdzamy to oddzielnie. Nie jest potrzebny nowy klucz ani włączenie synchronizacji cen.

1. Potwierdź, że `STOCK_SYNC_ENABLED=false` jest wczytywane przez uruchamiany backend.
2. Uruchom Oracle oraz backend. Zwróć uwagę, czy backend faktycznie wystartował bez błędu połączenia z bazą.
3. Uruchom `npm run dev` w `frontend`. Otwórz adres wyświetlony przez Vite.
4. Przy pustej tabeli powinien pojawić się komunikat „No stocks in the database.”. Jeśli masz zapisane rekordy — zobaczysz listę.
5. Wybierz „Details” przy rekordzie. Powinien pojawić się panel z danymi. Jeśli rekord został usunięty w międzyczasie, backend może zwrócić 404 i zobaczysz błąd szczegółów.
6. W osobnej próbie zatrzymaj backend i odśwież stronę: sprawdź, czy pojawia się komunikat o błędzie, a nie fałszywa pusta lista. Następnie uruchom backend ponownie, nadal pilnując przełącznika.
7. Jeśli nie masz żadnego rekordu, możesz użyć wcześniej poznanego CRUD API do dodania danych testowych, ale pamiętaj, że zmieniasz prawdziwą lokalną bazę. Nie wysyłaj prywatnych danych ani sekretów do czatu.

`StrictMode` podczas developmentu może wywołać dodatkową konfigurację/sprzątanie efektów; nie interpretuj każdego zdublowanego wpisu w konsoli jako działania produkcyjnego. Nasze pobrania są tylko odczytem z backendu. Ponowny **start backendu** z włączoną synchronizacją to inna operacja i może zużyć limit dostawcy.

---

## 11. Typowe problemy i gdzie patrzeć

**Cel:** zacząć diagnozę od miejsca odpowiadającego objawowi. Nie zmieniaj kilku wersji i plików jednocześnie. Najpierw odczytaj pierwszy błąd, nazwę pliku oraz linię, sprawdź właściwy terminal, a potem porównaj z poniższą tabelą.

| Objaw | Co sprawdzić? |
|---|---|
| `Cannot find module '@/components/ui/button'` | Czy CLI dodało komponent? Czy alias jest w obu konfiguracjach TypeScript i w Vite? Czy ponownie uruchomiłeś Vite? |
| Brak stylów | Czy `main.tsx` importuje `index.css`, plugin Tailwinda jest w Vite i CLI nie zgłosiło błędu? Nie usuwaj wygenerowanego motywu |
| `Failed to fetch` / błąd proxy | Czy backend działa na porcie z `vite.config.ts`? Czy Vite uruchomiono po zmianach? Sprawdź logi obu terminali |
| Komunikat o niepoprawnych danych | Porównaj bezpiecznie kształt odpowiedzi z punktem 2.3: `id`, `price`, `currency`. Nie wklejaj danych prywatnych |
| Pusta lista | To poprawny stan, jeśli tabela nie ma rekordów. Sprawdź dane, zanim uznasz to za awarię |
| Błąd 404 szczegółów | Czy rekord nadal istnieje? Czy ID przekazane w ścieżce jest poprawne? |
| `npm test` nie znajduje testów | Sprawdź katalog `frontend`, nazwy `*.test.ts(x)` i skrypt `test` |
| Node/Vite zgłasza niezgodność wersji | Sprawdź `node -v` oraz aktualne wymagania konkretnej wersji narzędzia |
| Błędy TypeScript po instalacji CLI | Przeczytaj pierwszy komunikat; sprawdź wygenerowane zależności i alias. Nie zmieniaj wersji wielu bibliotek jednocześnie |

---

## 12. Mapa plików po etapie

**Cel:** po wykonaniu pracy zobaczyć całość, a nie tylko ostatni plik. Drzewo pokazuje stan docelowy według tej instrukcji, nie dowodzi, że wszystkie pliki już u Ciebie istnieją. Użyj listy kontrolnej, aby osobno zaznaczyć napisanie kodu, uruchomienie testów i próbę integracji.

```text
frontend/
├── package.json / package-lock.json   # zależności (m.in. Zod) i skrypty
├── vite.config.ts                     # React, Tailwind, alias, proxy dev
├── vitest.config.ts                   # testy i JSDOM
├── tsconfig.json / tsconfig.app.json  # m.in. alias dla TypeScript
├── components.json                    # konfiguracja CLI shadcn/ui
└── src/
    ├── main.tsx                       # uruchamia App; importuje index.css
    ├── index.css                      # Tailwind i motyw wygenerowany przez CLI
    ├── App.tsx                        # wybór ID i składanie widoków
    ├── App.test.tsx                   # test zachowania ekranu z atrapami
    ├── types/stock.ts                 # schemat Zod i wyprowadzony typ danych UI
    ├── api/stocksApi.ts               # HTTP i wywołanie schematu Zod
    ├── api/stocksApi.test.ts          # test klienta z atrapą fetch
    ├── components/StockList.tsx       # lista, stany i wybór
    ├── components/StockDetails.tsx    # szczegóły jednego ID
    ├── components/ui/button.tsx       # komponent wygenerowany przez shadcn/ui
    ├── lib/utils.ts                   # pomocniczy plik generowany przez CLI
    └── test/setup.ts                  # przygotowanie/sprzątanie testów
```

CLI może wygenerować również inne pliki i zależności; zobacz jego wynik i `git status`. Nie dodawaj do Git `node_modules` ani sekretów. Nie musisz usuwać pozostałych plików demo, których nowy `App` nie importuje.

### Lista kontrolna

- [ ] Rozumiem, dlaczego React rozmawia z backendem, a nie z Alpha Vantage.
- [ ] Zainstalowałem Zod 4 i rozumiem `safeParse`, schemat `z.object` oraz typ wyniku `z.infer`.
- [ ] Sprawdziłem rzeczywisty kontrakt z wymaganym polem `currency`.
- [ ] Proxy `/api` pozostało w konfiguracji Vite; na czas pracy kontroluję synchronizację backendu.
- [ ] Tailwind i wygenerowany `Button` działają; nie nadpisałem motywu po `init`.
- [ ] Lista rozróżnia ładowanie, błąd, brak danych i dane.
- [ ] Kliknięcie pobiera szczegóły. Wiem, że ochrona przed starym wynikiem jest zaplanowana w kodzie; jeśli chcę ją potwierdzić, dodam osobny test szybkiego wyboru.
- [ ] Uruchomiłem `npm test`, `npm run build`, `npm run lint` i wiem, co sprawdza każde polecenie.
- [ ] Osobno sprawdziłem lokalną komunikację z backendem; jeśli nie, zanotowałem to.
- [ ] Wiem, że formularze, edycja i usuwanie w UI będą następnym etapem.

### Pytania do powtórki

1. Czym różni się typ `Stock` wyprowadzony przez `z.infer` od sprawdzenia JSON-a przez `StockSchema.safeParse` w czasie działania?
2. Dlaczego `fetch` wymaga sprawdzenia `response.ok`?
3. Jak `onSelect` przenosi ID z dziecka do rodzica?
4. Czym różni się ładowanie od pustej listy?
5. Co robi funkcja sprzątająca `useEffect` i dlaczego `key` zmienia instancję szczegółów?
6. Dlaczego test z atrapą `fetch` nie dowodzi działania Oracle ani prawdziwego proxy?
7. Dlaczego ponowny start backendu może zużyć limit API, mimo że strona pobiera dane tylko z backendu?
8. Dlaczego wyświetlenie kwoty przez `number` nie jest tym samym co precyzyjne obliczenia finansowe?

Kiedy dojdziesz do końca, możemy wspólnie zaktualizować osobny schemat aplikacji o nowe pliki frontendu. Nie przechodzimy automatycznie do formularzy — najpierw sprawdzimy, czy ten etap jest dla Ciebie zrozumiały.