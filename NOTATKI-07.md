# 07 — Frontend: lista i szczegóły akcji

## Charakter notatki

To instrukcja do spokojnego przejścia w VS Code, z miejscem na samodzielne pisanie kodu. Czytaj w kolejności: **potrzeba → rola pliku → plan pisania → kod → co dzieje się z danymi → sprawdzenie**. Nie musisz wszystkiego pamiętać za pierwszym razem.

Ta notatka opisuje proponowane rozwiązanie. **Nie zmieniałem Twojej aplikacji i nie uruchamiałem poniższego kodu ani testów.** Jeśli jakaś wersja narzędzia zachowa się inaczej, zatrzymamy się na konkretnym komunikacie.

**Gdzie jesteśmy?** To notatka 07 po synchronizacji z notatki 06. W `plan.md` odpowiada etapowi **„frontend: lista i szczegóły”**, chociaż numer tamtego etapu jest inny. Formularze, edycja i usuwanie w UI to następna część, nie ta lekcja.

---

## 1. Po co w ogóle ten etap?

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
3. **Jak opisać kształt danych?** Typem TypeScript `Stock` i sprawdzeniem odpowiedzi w czasie wykonania.
4. **Jak pokazać różne sytuacje?** Oddzielnie: ładowanie, błąd, pusta lista i dane.
5. **Jak wybrać jedną akcję?** Zapamiętać jej `id` w stanie Reacta i pobrać szczegóły.
6. **Jak sprawdzić ekran bez bazy i zewnętrznej sieci?** W testach podstawić odpowiedzi funkcji klienta API.
7. **Jak nie pisać całego wyglądu w CSS?** Użyć Tailwind CSS i gotowego komponentu `Button` z shadcn/ui.

Z tych pytań wynikają pliki i kolejność. **To jeden czytelny podział, nie jedyna słuszna architektura Reacta.**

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

UŻYTKOWNIK wybiera przycisk „Szczegóły”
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
| 4. Typ `Stock` | Opis danych używanych w UI | Typ sam niczego nie pobiera |
| 5. Klient API | Funkcje pobrania listy i szczegółów | Nikt jeszcze nie pokazuje wyniku |
| 6. Lista | Pobieranie i cztery stany listy | Brakuje osobnego widoku szczegółów |
| 7. Szczegóły | Pobieranie wybranego rekordu | Musimy połączyć elementy w `App` |
| 8. `App` | Kompletny ekran listy i szczegółów | Nie wiemy jeszcze, czy kod przechodzi testy |
| 9–10. Testy i próba ręczna | Sprawdzenie wybranych zachowań i wskazówki diagnostyczne | Formularze/edycja/usuwanie pozostają na kolejną notatkę |

Niektóre importy będą chwilowo czerwone podczas pisania częściowych plików. Porównaj pełny plik przed kompilacją i nie zostawiaj dwóch wersji tej samej klasy lub funkcji.

---

## 2. Przygotowanie: dwa procesy i prawdziwy kontrakt API

### 2.1. Co budujemy i czego NIE robimy?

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

**To ważny moment przed pisaniem typu.** W sprawdzonym zdalnym `StockResponse.java` nazwa pola waluty to **`currecny`**, czyli literówka. Jeśli jej jeszcze nie poprawiłeś, taka nazwa może pojawić się w odpowiedzi JSON. Jeśli poprawiłeś backend lokalnie, może być `currency`.

Przy działającym backendzie możesz otworzyć przez Vite `/api/v1/stocks` i obejrzeć odpowiedź. Dane z Twojej bazy są prywatne; nie musisz ich nigdzie wysyłać. Przykładowy kształt przy literówce:

```json
[
  { "id": 1, "symbol": "AAPL", "name": "Apple Inc.", "price": 180.25, "currecny": "USD" }
]
```

Pusta baza może zwrócić `[]`. `price` jest liczbą JSON, nie tekstem. `id` backendu jest `Long`, a JavaScript używa `number`: w tej lekcji akceptujemy tylko bezpieczne całkowite ID (`Number.isSafeInteger`). Dla bardzo dużych ID potrzebny byłby zmieniony kontrakt, np. tekst.

**Nasza decyzja na teraz:** w kliencie UI akceptujemy `currency` **albo** historyczną literówkę `currecny`, a dalej w React używamy już zawsze `currency`. Jeśli oba pola istnieją i nie są zgodne, odrzucamy odpowiedź zamiast zgadywać. To tymczasowa zgodność, nie powód do pozostawienia błędu na zawsze. Przy późniejszej poprawce backendu trzeba zsynchronizować testy i wszystkich klientów API.

---

## 3. Tailwind CSS + shadcn/ui — gotowe elementy bez pisania całego CSS

### Co budujemy i jaka jest rola tych plików?

- **Tailwind CSS** generuje style na podstawie klas takich jak `p-4` czy `text-sm` użytych w JSX.
- **shadcn/ui** przez CLI dodaje kod komponentu do Twojego projektu. Nie jest to czarna skrzynka: powstałe pliki znajdują się u Ciebie i będziesz je utrzymywać.
- `vite.config.ts` łączy plugin Tailwinda z Vite i zachowuje proxy API.
- `tsconfig.json` i `tsconfig.app.json` opisują TypeScriptowi alias `@/`, np. `@/components/...`.
- `src/index.css` dołącza Tailwind; CLI może dopisać tam motyw. `src/main.tsx` już importuje ten plik.

**Czego ta faza nie robi?** Nie pobiera akcji i nie tworzy logiki listy. Najpierw przygotowuje narzędzia, później zbudujemy widok.

### 3.1. Instalacja w istniejącym `frontend`

Zatrzymaj Vite na chwilę `Ctrl+C`. W terminalu **w katalogu `frontend`**:

```powershell
npm install tailwindcss @tailwindcss/vite
```

`@types/node` w sprawdzonym `package.json` już istnieje; nie instaluj go ponownie, jeśli masz go lokalnie. Sprawdź `package.json` oraz `package-lock.json` po instalacji. Nie wpisuj komend backendowych w tym terminalu.

### 3.2. Skonfiguruj alias TypeScript — zachowaj istniejące ustawienia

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

Przed zmianą spójrz na istniejący `frontend/src/index.css`: w szablonie Vite zawiera style demo. Jeśli chcesz je zachować, skopiuj je na bok. Na potrzeby tej lekcji **zastąp jego zawartość**:

```css
@import "tailwindcss";
```

Nie usuwaj importu `./index.css` z `src/main.tsx`. W nowym `App.tsx` nie będziemy importować starego `App.css`; nie musisz usuwać tego pliku.

Następnie w `frontend`:

```powershell
npx shadcn@latest init
npx shadcn@latest add button
```

CLI pobiera narzędzie i może zadawać pytania o konfigurację. Wybierz konfigurację odpowiednią dla **istniejącego Vite + React + TypeScript** oraz npm; akceptuj nadpisanie tylko po przeczytaniu, co się zmieni. Wersje i pytania CLI mogą się zmieniać. Jeśli CLI zgłosi problem z aliasem lub Reactem 18, zatrzymaj się i zachowaj komunikat zamiast zmieniać projekt na ślepo.

Po zakończeniu sprawdź, czy powstał m.in. `src/components/ui/button.tsx` oraz pliki/zmiany konfiguracyjne CLI (np. `components.json`, pomocnicze `src/lib/utils.ts`, motyw w `index.css`). **Nie zastępuj potem `index.css` ponownie jednym importem** — usunąłbyś zmiany motywu dodane przez CLI. Plik `button.tsx` jest generowany: nie musisz rozumieć dziś całego jego kodu.

Dokumentacja do sprawdzenia wersji: [shadcn/ui — istniejący projekt Vite](https://ui.shadcn.com/docs/installation/vite) oraz [Tailwind CSS — Vite](https://tailwindcss.com/docs/installation/using-vite).

### Kontrola fazy 3

Uruchom `npm run dev` i sprawdź, czy Vite startuje bez błędu konfiguracji. Demo może nadal wyglądać inaczej, bo zmieniliśmy CSS. Kluczowy test całego projektu wykonamy po napisaniu widoków: `npm run build`. Jeśli CLI zmieniło aliasy lub proxy, sprawdź je przed przejściem dalej.

---

## 4. `Stock` — jak frontend opisuje akcję?

### Co tu budujemy i dlaczego?

Tworzymy **typ TypeScript** używany we frontendzie. Jest podobny do DTO z Javy, ale znajduje się w innym programie: TypeScript opisuje, jakich pól oczekuje kod Reacta. Sam typ nie pobiera danych ani nie sprawdza JSON-a po uruchomieniu strony.

```text
JSON od backendu → klient API sprawdza i normalizuje → Stock w kodzie Reacta
```

### Krok po kroku

1. W `frontend/src` utwórz folder `types`.
2. W nim utwórz `stock.ts`.
3. Wpisz:

```ts
export type Stock = {
  id: number
  symbol: string
  name: string
  price: number
  currency: string
}
```

`export` pozwala użyć typu w innych plikach. `type Stock` nadaje nazwę kształtowi obiektu. `string` oznacza tekst, `number` liczbę JavaScript. Średniki na końcach pól nie są wymagane. `currency` to **wewnętrzna nazwa UI**, niezależna od tymczasowej literówki w odpowiedzi backendu.

**Cena i dokładność:** Java `BigDecimal` oraz liczba JavaScript to różne reprezentacje. Tutaj tylko wyświetlamy cenę; nie używamy `number` do obliczeń finansowych. Formatowanie może zaokrąglać widok, dlatego pokażemy maksymalnie cztery miejsca po przecinku, zgodnie z obecną skalą bazy.

---

## 5. `stocksApi.ts` — brama między Reactem a backendem

### Co budujemy i jaka jest rola pliku?

Tworzymy `frontend/src/api/stocksApi.ts`. To moduł, który wie, pod jaki **względny** adres wysłać HTTP, jak sprawdzić status, odczytać JSON i zamienić poprawną odpowiedź na obiekt używany w UI.

- **Dlaczego osobny plik?** Komponent ma zajmować się stanem i ekranem, a szczegóły `fetch` oraz zgodność `currency`/`currecny` zbieramy w jednym miejscu.
- **Czego nie robi?** Nie renderuje JSX, nie łączy się bezpośrednio z Oracle i nie zawiera klucza dostawcy.
- **Co zwraca?** Obietnicę (`Promise`) listy `Stock[]` albo jednego `Stock`; przy problemie zgłasza błąd.

### Plan pisania

1. Opisujemy i sprawdzamy **jedną** akcję z nieznanego JSON-a.
2. Budujemy pomocnicze żądanie GET i sprawdzamy status HTTP.
3. Dodajemy `getStocks` dla listy oraz `getStock` dla szczegółów.
4. Dopiero później wywołamy te funkcje z komponentów.

### 5.1. Utwórz plik i import

Utwórz `frontend/src/api/stocksApi.ts`:

```ts
import type { Stock } from '../types/stock'
```

`import type` importuje wyłącznie typ do sprawdzania przez TypeScript. To ważne przy ustawieniu `verbatimModuleSyntax`; w przeglądarce ten import typu nie jest działającym obiektem.

### 5.2. Dodaj sprawdzenie pojedynczej odpowiedzi

Dopisz poniżej importu:

```ts
function parseStock(value: unknown): Stock {
  if (typeof value !== 'object' || value === null || Array.isArray(value)) {
    throw new Error('Nieprawidłowe dane akcji z serwera.')
  }

  const data = value as Record<string, unknown>
  const currentCurrency = data.currency
  const legacyCurrency = data.currecny

  if (
    currentCurrency !== undefined &&
    legacyCurrency !== undefined &&
    currentCurrency !== legacyCurrency
  ) {
    throw new Error('Niezgodne pola waluty w odpowiedzi serwera.')
  }

  const currency = currentCurrency ?? legacyCurrency
  if (
    typeof data.id !== 'number' ||
    !Number.isSafeInteger(data.id) ||
    data.id <= 0 ||
    typeof data.symbol !== 'string' ||
    typeof data.name !== 'string' ||
    typeof data.price !== 'number' ||
    !Number.isFinite(data.price) ||
    data.price < 0 ||
    typeof currency !== 'string' ||
    !/^[A-Za-z]{3}$/.test(currency)
  ) {
    throw new Error('Nieprawidłowe dane akcji z serwera.')
  }

  return {
    id: data.id,
    symbol: data.symbol,
    name: data.name,
    price: data.price,
    currency: currency.toUpperCase(),
  }
}
```

**Czytamy powoli:** `unknown` oznacza „nie wiemy, co otrzymaliśmy”. Najpierw odrzucamy `null`, tablicę i wartości niebędące obiektem. `Record<string, unknown>` pozwala sprawdzić wartości pól po nazwach; samo `as` **nie waliduje danych**, dlatego następują kolejne `typeof` i warunki. `??` wybiera prawą wartość, gdy lewa jest `null` lub `undefined`. `||` w warunku oznacza „lub”: dowolny niepoprawny element przerywa konwersję przez `throw`.

To walidacja na potrzeby tej lekcji, nie dowód zgodności całego API z formalnym schematem. W szczególności nie realizuje wszystkich reguł walidacji backendu. Jeśli oba pola waluty są obecne i różne, celowo nie wybieramy jednego po cichu.

### 5.3. Dodaj wspólną funkcję GET

Pod `parseStock` dopisz:

```ts
async function getJson(path: string, signal?: AbortSignal): Promise<unknown> {
  const response = await fetch(path, { signal })
  if (!response.ok) {
    throw new Error(`Serwer zwrócił błąd HTTP ${response.status}.`)
  }
  return response.json() as Promise<unknown>
}
```

`async` oznacza, że funkcja zwraca `Promise` — obietnicę wyniku w przyszłości. `await` czeka na zakończenie pobierania, nie blokując całej przeglądarki. `response.ok` jest `false` przy odpowiedziach spoza zakresu sukcesu; sam `fetch` zwykle **nie** zgłasza wyjątku tylko dlatego, że status to 404/500. `response.json()` też może się nie udać, np. dla niepoprawnego JSON-a.

`signal?: AbortSignal` to opcjonalny parametr. Komponent użyje go do anulowania żądania przy sprzątaniu efektu. `as Promise<unknown>` nie sprawdza JSON-a; walidacja jest osobno w `parseStock`.

### 5.4. Dodaj publiczne operacje listy i szczegółów

Na końcu pliku dopisz:

```ts
export async function getStocks(signal?: AbortSignal): Promise<Stock[]> {
  const data = await getJson('/api/v1/stocks', signal)
  if (!Array.isArray(data)) {
    throw new Error('Serwer nie zwrócił listy akcji.')
  }
  return data.map(parseStock)
}

export async function getStock(id: number, signal?: AbortSignal): Promise<Stock> {
  const data = await getJson(`/api/v1/stocks/${encodeURIComponent(id)}`, signal)
  return parseStock(data)
}
```

`Array.isArray` sprawdza, że odpowiedź listy jest tablicą; `map(parseStock)` tworzy nową tablicę po sprawdzeniu każdego elementu. Pusta tablica pozostaje pusta. `getStock` buduje adres dla jednego ID. Znaki `` ` `` umożliwiają wstawienie `${...}` do tekstu; `encodeURIComponent` koduje część ścieżki.

**Po tej fazie:** funkcje istnieją, ale żądanie wykona się dopiero, gdy ktoś je wywoła. Nie dodawaj wywołania na samym końcu tego pliku.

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

### 6.1. Utwórz plik — szkielet i typy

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
          const message = error instanceof Error ? error.message : 'Nieznany błąd.'
          setState({ status: 'error', message })
        }
      }
    }

    void load()
    return () => controller.abort()
  }, [])

  // Tutaj za chwilę dodamy return z JSX.
}
```

To **tymczasowy fragment**: komponent jeszcze nic nie zwraca. W następnym kroku zastąp komentarz przez `return (...)`.

- `useState<ListState>(...)` tworzy stan początkowy i funkcję jego zmiany. `state` jest aktualną wartością; `setState(...)` prosi React o ponowne renderowanie.
- `useEffect(..., [])` uruchamia efekt po renderze; pusta tablica oznacza brak zależności, nie „gwarantowane jedno żądanie w każdym trybie”. React `StrictMode` w trybie developerskim może dodatkowo uruchomić konfigurację i sprzątanie efektu.
- `AbortController` pozwala poprosić `fetch` o anulowanie. Funkcja zwrócona z efektu jest sprzątaniem; sprawdzanie `signal.aborted` powstrzymuje także spóźnioną zmianę stanu.
- `try/catch` rozdziela sukces i błąd. `error instanceof Error` sprawdza typ przed użyciem `.message`. `void load()` jawnie ignoruje obietnicę w tym miejscu, bo błąd jest obsłużony w `load`.

### 6.3. Dodaj JSX — w miejsce komentarza w komponencie

```tsx
return (
  <section aria-labelledby="stocks-heading" className="space-y-4">
    <h2 id="stocks-heading" className="text-xl font-semibold">Lista akcji</h2>

    {state.status === 'loading' && <p role="status">Ładowanie akcji...</p>}
    {state.status === 'error' && <p role="alert">Nie udało się pobrać akcji: {state.message}</p>}
    {state.status === 'success' && state.stocks.length === 0 && (
      <p>Brak akcji w bazie.</p>
    )}
    {state.status === 'success' && state.stocks.length > 0 && (
      <ul className="space-y-2">
        {state.stocks.map((stock) => (
          <li key={stock.id} className="flex flex-wrap items-center justify-between gap-3 rounded border p-4">
            <div>
              <p className="font-semibold">{stock.symbol} — {stock.name}</p>
              <p>{stock.price.toLocaleString('pl-PL', { maximumFractionDigits: 4 })} {stock.currency}</p>
            </div>
            <Button type="button" onClick={() => onSelect(stock.id)}>
              Szczegóły {stock.symbol}
            </Button>
          </li>
        ))}
      </ul>
    )}
  </section>
)
```

JSX przypomina HTML, ale w pliku `.tsx` jest częścią kodu Reacta. W JSX używamy `className`, nie `class`. `{...}` wstawia wyrażenie JavaScript. `&&` renderuje prawą stronę, gdy warunek jest prawdziwy. `map` przekształca każdą akcję w element `<li>`; `key={stock.id}` pomaga Reactowi rozpoznawać elementy listy. Przycisk ma opis zawierający symbol — łatwiej odróżnić go również osobom korzystającym z technologii wspomagających.

`toLocaleString('pl-PL', { maximumFractionDigits: 4 })` formatuje **wyświetlenie**, a nie przelicza walut. Cena jako `number` nadal ma ograniczenia reprezentacji. `role="status"` i `role="alert"` pomagają komunikować stan ładowania i błąd.

### 6.4. Cały plik kontrolny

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
          const message = error instanceof Error ? error.message : 'Nieznany błąd.'
          setState({ status: 'error', message })
        }
      }
    }
    void load()
    return () => controller.abort()
  }, [])

  return (
    <section aria-labelledby="stocks-heading" className="space-y-4">
      <h2 id="stocks-heading" className="text-xl font-semibold">Lista akcji</h2>
      {state.status === 'loading' && <p role="status">Ładowanie akcji...</p>}
      {state.status === 'error' && <p role="alert">Nie udało się pobrać akcji: {state.message}</p>}
      {state.status === 'success' && state.stocks.length === 0 && <p>Brak akcji w bazie.</p>}
      {state.status === 'success' && state.stocks.length > 0 && (
        <ul className="space-y-2">
          {state.stocks.map((stock) => (
            <li key={stock.id} className="flex flex-wrap items-center justify-between gap-3 rounded border p-4">
              <div>
                <p className="font-semibold">{stock.symbol} — {stock.name}</p>
                <p>{stock.price.toLocaleString('pl-PL', { maximumFractionDigits: 4 })} {stock.currency}</p>
              </div>
              <Button type="button" onClick={() => onSelect(stock.id)}>
                Szczegóły {stock.symbol}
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

### Krok 1 — plik, importy i typy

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
          const message = error instanceof Error ? error.message : 'Nieznany błąd.'
          setState({ status: 'error', message })
        }
      }
    }
    void load()
    return () => controller.abort()
  }, [id])

  return (
    <section aria-labelledby="details-heading" className="space-y-3 rounded border p-4">
      <h2 id="details-heading" className="text-xl font-semibold">Szczegóły akcji</h2>
      {state.status === 'loading' && <p role="status">Ładowanie szczegółów...</p>}
      {state.status === 'error' && <p role="alert">Nie udało się pobrać szczegółów: {state.message}</p>}
      {state.status === 'success' && (
        <dl className="space-y-2">
          <div><dt className="font-semibold">Symbol</dt><dd>{state.stock.symbol}</dd></div>
          <div><dt className="font-semibold">Nazwa</dt><dd>{state.stock.name}</dd></div>
          <div><dt className="font-semibold">Cena</dt><dd>{state.stock.price.toLocaleString('pl-PL', { maximumFractionDigits: 4 })} {state.stock.currency}</dd></div>
          <div><dt className="font-semibold">ID</dt><dd>{state.stock.id}</dd></div>
        </dl>
      )}
    </section>
  )
}
```

`{ id }` pobiera właściwość `id` z propsów. `[id]` mówi Reactowi, że efekt zależy od ID. W naszym `App` zmiana `key` dodatkowo tworzy nowy komponent, co resetuje jego stan do `loading`; nie polegamy na tym, że sam `useState` automatycznie zresetuje się po zmianie propsa. `dl`, `dt`, `dd` to semantyczna lista nazw i wartości.

---

## 8. `App.tsx` — składamy ekran

### Rola pliku i plan

`App` jest rodzicem: łączy listę i szczegóły. Przechowuje tylko wybrane ID; nie robi sam zapytania do bazy. Na początku wyboru nie ma (`null`). Kliknięcie w liście zmienia ID, a React pokazuje szczegóły.

```text
StockList --onSelect(id)--> App.selectedId --id--> StockDetails
```

### Krok 1 — porównaj istniejący plik

W sprawdzonym projekcie `App.tsx` jest ekranem demo Vite. Jeśli masz tam własny kod, zachowaj go przed zastąpieniem. `App.css` nie jest tu potrzebny; po prostu nie importujemy go w nowym pliku.

### Krok 2 — zastąp `frontend/src/App.tsx`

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
        <p>Ostatnie ceny zapisane w aplikacji. Dane mogą być opóźnione.</p>
      </header>

      <StockList onSelect={setSelectedId} />

      {selectedId === null ? (
        <p>Wybierz akcję, aby zobaczyć szczegóły.</p>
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

### 9.1. Instalacja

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

### 9.3. Test klienta API

Utwórz `frontend/src/api/stocksApi.test.ts`:

```ts
import { afterEach, describe, expect, it, vi } from 'vitest'
import { getStock, getStocks } from './stocksApi'

const rawStock = {
  id: 1,
  symbol: 'AAPL',
  name: 'Apple Inc.',
  price: 180.25,
  currecny: 'USD',
}

afterEach(() => vi.unstubAllGlobals())

describe('stocksApi', () => {
  it('odczytuje listę i normalizuje historyczną nazwę waluty', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({
      ok: true,
      json: async () => [rawStock],
    }))

    const stocks = await getStocks()

    expect(stocks).toEqual([{ id: 1, symbol: 'AAPL', name: 'Apple Inc.', price: 180.25, currency: 'USD' }])
    expect(fetch).toHaveBeenCalledWith('/api/v1/stocks', { signal: undefined })
  })

  it('odczytuje szczegóły z poprawionym polem currency', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({
      ok: true,
      json: async () => ({ id: 1, symbol: 'AAPL', name: 'Apple Inc.', price: 180.25, currency: 'USD' }),
    }))
    expect((await getStock(1)).currency).toBe('USD')
    expect(fetch).toHaveBeenCalledWith('/api/v1/stocks/1', { signal: undefined })
  })

  it('zgłasza błąd dla statusu 404', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: false, status: 404 }))
    await expect(getStock(99)).rejects.toThrow('HTTP 404')
  })

  it('odrzuca sprzeczne pola waluty', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({
      ok: true,
      json: async () => [{ ...rawStock, currency: 'EUR' }],
    }))
    await expect(getStocks()).rejects.toThrow('Niezgodne pola waluty')
  })
})
```

`vi.stubGlobal` podmienia `fetch` na czas testu. `mockResolvedValue` symuluje zakończone powodzeniem wywołanie; `rejects.toThrow` sprawdza odrzuconą obietnicę. Sprzątamy atrapę po każdym teście. To nie test rzeczywistego URL poza sprawdzeniem argumentu, który nasz kod przekazuje do `fetch`.

### 9.4. Test ekranu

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

describe('ekran akcji', () => {
  it('pokazuje ładowanie, gdy odpowiedź jeszcze nie nadeszła', () => {
    vi.mocked(getStocks).mockReturnValue(new Promise(() => {}))
    render(<App />)
    expect(screen.getByRole('status')).toHaveTextContent('Ładowanie akcji')
  })

  it('pokazuje pustą listę', async () => {
    vi.mocked(getStocks).mockResolvedValue([])
    render(<App />)
    expect(await screen.findByText('Brak akcji w bazie.')).toBeInTheDocument()
  })

  it('pokazuje błąd pobrania listy', async () => {
    vi.mocked(getStocks).mockRejectedValue(new Error('Brak połączenia'))
    render(<App />)
    expect(await screen.findByRole('alert')).toHaveTextContent('Brak połączenia')
  })

  it('wyświetla szczegóły po wybraniu akcji', async () => {
    vi.mocked(getStocks).mockResolvedValue([apple])
    vi.mocked(getStock).mockResolvedValue(apple)
    const user = userEvent.setup()
    render(<App />)

    await user.click(await screen.findByRole('button', { name: 'Szczegóły AAPL' }))

    expect(await screen.findByRole('heading', { name: 'Szczegóły akcji' })).toBeInTheDocument()
    expect(await screen.findByText('1')).toBeInTheDocument()
    expect(getStock).toHaveBeenCalledWith(1, expect.any(AbortSignal))
  })
})
```

`vi.mock` zastępuje moduł funkcjami testowymi. `findBy...` czeka na pojawienie się elementu po pracy asynchronicznej. `userEvent` symuluje kliknięcie bardziej jak użytkownik niż bezpośrednie wywołanie funkcji. `beforeEach` czyści zachowanie atrap; testy nie powinny zależeć od kolejności.

Ten zestaw sprawdza ładowanie, pusty stan, błąd i wybór szczegółów. **Nie sprawdza jeszcze wszystkich sytuacji**, np. wyścigu przy szybkim wyborze czy rzeczywistego działania proxy. Rozszerzymy go później, jeśli będzie potrzeba.

### 9.5. Uruchomienie

W `frontend`:

```powershell
npm test
npm run build
npm run lint
```

`npm test` uruchamia testy, `build` sprawdza TypeScript i buduje aplikację, `lint` sprawdza reguły jakości kodu. Każde polecenie sprawdza coś innego. Gdy któreś zwróci błąd, zacznij od **pierwszego** komunikatu i nie zakładaj, że kolejne testy zdążyły się uruchomić.

---

## 10. Pierwsze ręczne sprawdzenie — bez zgadywania

### Plan fazy

**Mamy** kod i testy z atrapami. **Nie wiemy jeszcze**, czy lokalny frontend potrafi przez Vite porozumieć się z Twoim backendem i Oracle. Dlatego sprawdzamy to oddzielnie. Nie jest potrzebny nowy klucz ani włączenie synchronizacji cen.

1. Potwierdź, że `STOCK_SYNC_ENABLED=false` jest wczytywane przez uruchamiany backend.
2. Uruchom Oracle oraz backend. Zwróć uwagę, czy backend faktycznie wystartował bez błędu połączenia z bazą.
3. Uruchom `npm run dev` w `frontend`. Otwórz adres wyświetlony przez Vite.
4. Przy pustej tabeli powinien pojawić się komunikat „Brak akcji w bazie”. Jeśli masz zapisane rekordy — zobaczysz listę.
5. Wybierz „Szczegóły” przy rekordzie. Powinien pojawić się panel z danymi. Jeśli rekord został usunięty w międzyczasie, backend może zwrócić 404 i zobaczysz błąd szczegółów.
6. W osobnej próbie zatrzymaj backend i odśwież stronę: sprawdź, czy pojawia się komunikat o błędzie, a nie fałszywa pusta lista. Następnie uruchom backend ponownie, nadal pilnując przełącznika.
7. Jeśli nie masz żadnego rekordu, możesz użyć wcześniej poznanego CRUD API do dodania danych testowych, ale pamiętaj, że zmieniasz prawdziwą lokalną bazę. Nie wysyłaj prywatnych danych ani sekretów do czatu.

`StrictMode` podczas developmentu może wywołać dodatkową konfigurację/sprzątanie efektów; nie interpretuj każdego zdublowanego wpisu w konsoli jako działania produkcyjnego. Nasze pobrania są tylko odczytem z backendu. Ponowny **start backendu** z włączoną synchronizacją to inna operacja i może zużyć limit dostawcy.

---

## 11. Typowe problemy i gdzie patrzeć

| Objaw | Co sprawdzić? |
|---|---|
| `Cannot find module '@/components/ui/button'` | Czy CLI dodało komponent? Czy alias jest w obu konfiguracjach TypeScript i w Vite? Czy ponownie uruchomiłeś Vite? |
| Brak stylów | Czy `main.tsx` importuje `index.css`, plugin Tailwinda jest w Vite i CLI nie zgłosiło błędu? Nie usuwaj wygenerowanego motywu |
| `Failed to fetch` / błąd proxy | Czy backend działa na porcie z `vite.config.ts`? Czy Vite uruchomiono po zmianach? Sprawdź logi obu terminali |
| Komunikat o niepoprawnych danych | Porównaj bezpiecznie kształt odpowiedzi z punktem 2.3: `id`, `price`, `currency`/`currecny`. Nie wklejaj danych prywatnych |
| Pusta lista | To poprawny stan, jeśli tabela nie ma rekordów. Sprawdź dane, zanim uznasz to za awarię |
| Błąd 404 szczegółów | Czy rekord nadal istnieje? Czy ID przekazane w ścieżce jest poprawne? |
| `npm test` nie znajduje testów | Sprawdź katalog `frontend`, nazwy `*.test.ts(x)` i skrypt `test` |
| Node/Vite zgłasza niezgodność wersji | Sprawdź `node -v` oraz aktualne wymagania konkretnej wersji narzędzia |
| Błędy TypeScript po instalacji CLI | Przeczytaj pierwszy komunikat; sprawdź wygenerowane zależności i alias. Nie zmieniaj wersji wielu bibliotek jednocześnie |

---

## 12. Mapa plików po etapie

```text
frontend/
├── package.json / package-lock.json   # zależności i skrypty
├── vite.config.ts                     # React, Tailwind, alias, proxy dev
├── vitest.config.ts                   # testy i JSDOM
├── tsconfig.json / tsconfig.app.json  # m.in. alias dla TypeScript
├── components.json                    # konfiguracja CLI shadcn/ui
└── src/
    ├── main.tsx                       # uruchamia App; importuje index.css
    ├── index.css                      # Tailwind i motyw wygenerowany przez CLI
    ├── App.tsx                        # wybór ID i składanie widoków
    ├── App.test.tsx                   # test zachowania ekranu z atrapami
    ├── types/stock.ts                 # wewnętrzny typ danych UI
    ├── api/stocksApi.ts               # HTTP, sprawdzenie JSON i normalizacja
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
- [ ] Sprawdziłem rzeczywisty kontrakt `currency` / `currecny` i rozumiem tymczasową normalizację.
- [ ] Proxy `/api` pozostało w konfiguracji Vite; na czas pracy kontroluję synchronizację backendu.
- [ ] Tailwind i wygenerowany `Button` działają; nie nadpisałem motywu po `init`.
- [ ] Lista rozróżnia ładowanie, błąd, brak danych i dane.
- [ ] Kliknięcie pobiera szczegóły, a anulowana poprzednia odpowiedź nie nadpisuje nowego widoku.
- [ ] Uruchomiłem `npm test`, `npm run build`, `npm run lint` i wiem, co sprawdza każde polecenie.
- [ ] Osobno sprawdziłem lokalną komunikację z backendem; jeśli nie, zanotowałem to.
- [ ] Wiem, że formularze, edycja i usuwanie w UI będą następnym etapem.

### Pytania do powtórki

1. Co jest różnicą pomiędzy typem `Stock` w TypeScript a sprawdzeniem JSON-a w `parseStock`?
2. Dlaczego `fetch` wymaga sprawdzenia `response.ok`?
3. Jak `onSelect` przenosi ID z dziecka do rodzica?
4. Czym różni się ładowanie od pustej listy?
5. Co robi funkcja sprzątająca `useEffect` i dlaczego `key` zmienia instancję szczegółów?
6. Dlaczego test z atrapą `fetch` nie dowodzi działania Oracle ani prawdziwego proxy?
7. Dlaczego ponowny start backendu może zużyć limit API, mimo że strona pobiera dane tylko z backendu?
8. Dlaczego wyświetlenie kwoty przez `number` nie jest tym samym co precyzyjne obliczenia finansowe?

Kiedy dojdziesz do końca, możemy wspólnie zaktualizować osobny schemat aplikacji o nowe pliki frontendu. Nie przechodzimy automatycznie do formularzy — najpierw sprawdzimy, czy ten etap jest dla Ciebie zrozumiały.