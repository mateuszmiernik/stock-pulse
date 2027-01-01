1. Co to proxy - wyjasnienie

2. wyjasnienie kontroler, service itd. - ogolnie jak dziala java w backendzie z frontendem, spring itd. jakies schematy i wytlumaczenie krok po kroku z dokladnym opisem na podstawie jakiegos prostego przykladu. 
Tez pokazanie krok po kroku taka instrukcja napisana, najpierw musimy zrobic kontroler zeby moc cos tam itd. itd. odpowiednio bo ja nie wiem co trzeba itd. zebym tok myslenia zrozumial i niezbedny kroki - krok po kroku

3. bean


4. do czego maven sluzy?

5. brakuje w 01-setup-vscode - dobrego opisu np. pom.xml co to za plik co w nim jest itd.
6. JDBC
7. JPA
8. Flyway 


    1. Entity -> „Co przechowuję?” (struktura tabeli)
    2. Repository -> „Jak to wrzucić i wyjąć z bazy?” (SQL pod spodem)
    3. Service -> „Co ma się z tym stać?” (zasady i obliczenia)
    4. Controller -> „Pod jaki adres URL ma kliknąć frontend?” (HTTP GET/POST)


    ## Hibernate 
    to najważniejsze narzędzie w świecie Javy do obsługi baz danych (tzw. ORM – Object-Relational Mapping), które działa jako tłumacz między Twoim kodem w Javie a bazą danych (np. Oracle lub PostgreSQL).

    Co dokładnie robi Hibernate?

    Baza danych rozumie tylko tabele, wiersze i język SQL, natomiast Java operuje na obiektach i klasach (np. Stock). Hibernate automatycznie tłumaczy jedno na drugie w obie strony:
    • Z Javy do bazy: Gdy w kodzie wywołujesz stockRepository.save(stock), Hibernate sam pisze za Ciebie zapytanie INSERT INTO stocks (...) VALUES (...) i wysyła je do Oracle.
    • Z bazy do Javy: Gdy wywołujesz stockRepository.findAll(), Hibernate wykonuje SELECT * FROM stocks, bierze surowe wiersze z bazy i automatycznie pakuje je w gotowe obiekty List<Stock>.

    Co nam daje w praktyce?

    1. Brak ręcznego pisania prostego SQL-a: Nie musisz pisać dziesiątek zapytań INSERT, UPDATE, DELETE i ręcznie przepisywać każdej kolumny z wyniku zapytania do zmiennych w Javie.
    2. Niezależność od konkretnej bazy danych: Hibernate ma wbudowane tzw. dialekty (pamiętasz błąd „Unable to determine Dialect” z początku naszej rozmowy?). Dzięki nim piszesz dokładnie ten sam kod w Javie, a Hibernate sam dopasowuje składnię SQL-a pod Oracle, PostgreSQL, MySQL czy H2.
    3. Automatyczne tworzenie tabel (w trakcie nauki/dev): Jeśli w application.properties ustawisz spring.jpa.hibernate.ddl-auto=update, Hibernate sam przeczyta Twoje klasy @Entity (np. Stock.java) i utworzy lub zaktualizuje odpowiednie tabele w bazie danych przy starcie aplikacji.
    4. Ochrona przed atakami SQL Injection: Hibernate automatycznie zabezpiecza przekazywane parametry w zapytaniach, więc nikt nie włamie się do bazy przez wpisanie złośliwego tekstu w formularzu.

    Jak to się ma do Spring Data JPA, którego używasz?

    • JPA to ogólna specyfikacja (zbiór zasad i adnotacji w Javie, takich jak @Entity, @Table, @Id).
    • Hibernate to konkretny silnik („pracownik”), który realizuje te zasady pod spodem i rozmawia z bazą Oracle.
    • Spring Data JPA (JpaRepository) to wygodna nakładka na Hibernate'a, dzięki której nie musisz pisać nawet podstawowych metod zapisu czy wyszukiwania.


Inne:
-> orm co to?
-> postgres vs oracle sql
-> konstruktor bezargumentowy
-> interface vs klasa
-> obiekt DTO

DODAC DO WORDA:
-> Metoda from(Stock stock) to tzw. statyczna metoda fabrykująca (Static Factory Method),


----------------------------------------------
cd ..
docker compose up -d
docker compose ps
docker compose logs --tail 40 oracle


cd backend

.\mvnw.cmd spring-boot:run





CRUD

(tabelka)
Operacja	Adnotacja	Co przyjmuje?	Co zwraca i jaki kod HTTP?
Pobierz jeden	@GetMapping("/{id}")	@PathVariable Long id	Obiekt DTO (StockResponse) -> 200 OK
Stwórz nowy	@PostMapping	@Valid @RequestBody ...Request	Stworzony obiekt DTO -> 201 Created
Zaktualizuj	@PutMapping("/{id}")	@PathVariable + @RequestBody	Zaktualizowany obiekt DTO -> 200 OK
Usuń	@DeleteMapping("/{id}")	@PathVariable Long id	ResponseEntity<Void> (noContent().build()) -> 204 No Content




RÓŻNE (do przypomnienia):

    Browsers read URLs using the basic ASCII character set, where symbols like & or ? act as structural separators rather than plain text. encodeURIComponent() converts unsafe or non-ASCII characters (like spaces or Polish letters) into hexadecimal UTF-8 codes (e.g., & becomes %26), allowing the browser and server to safely transmit and reconstruct the exact text without breaking the URL.

    In TypeScript, | is the union type operator, which means "or" at the type level, allowing a value to be one of several specified types (such as string | number).