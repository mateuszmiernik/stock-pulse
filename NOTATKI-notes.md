JAVA + SPRING BOOT 
SPIS TREŚCI
ROZDZIAŁ II – PODSTAWY JAVY PO PĘTLACH
•	SEKCJA 1 – Sterowanie przebiegiem programu
•	SEKCJA 2 – Metody: parametry, wynik i ponowne użycie
•	SEKCJA 3 – Klasy, obiekty i konstruktory
•	SEKCJA 4 – static i final
•	SEKCJA 5 – OOP: dziedziczenie, nadpisywanie, polimorfizm i interfejsy
•	SEKCJA 5.1 – Typy proste i referencyjne, klasy opakowujące
•	SEKCJA 5.2 – String, porównywanie i hashCode
•	SEKCJA 5.3 – Kolekcje i generics
•	SEKCJA 5.4 – Wyjątki i zamykanie zasobów
•	SEKCJA 5.5 – Optional: jak obsłużyć brak wyniku
•	SEKCJA 5.6 – BigDecimal, daty i enumy
ROZDZIAŁ III – BUDOWANIE I TESTOWANIE PROJEKTU JAVA
•	SEKCJA 6 – Maven i struktura projektu
•	SEKCJA 7 – Testy jednostkowe i JUnit
ROZDZIAŁ IV – PODSTAWY SPRING BOOT
•	SEKCJA 8 – IoC, DI i beany
•	SEKCJA 9 – Spring Boot, konfiguracja i warstwy
ROZDZIAŁ V – REST API W SPRING WEB
•	SEKCJA 10 – HTTP i projektowanie endpointów
•	SEKCJA 11 – Controller, DTO, walidacja i obsługa błędów
o	11.13 – Jak Controller obsługuje żądanie HTTP – analiza krok po kroku
ROZDZIAŁ VI – SPRING DATA JPA, HIBERNATE I ORACLE
•	SEKCJA 12 – Encje i repozytoria
o	12.6 – Repository w Spring Data JPA – jak pisać i rozumieć repozytorium?
	12.6.1 – Czym jest Repository i za co odpowiada?
	12.6.2 – Jak czytać deklarację CustomerRepository?
	12.6.3 – Gotowe metody z JpaRepository
	12.6.4 – Metody tworzone na podstawie nazw
	12.6.5 – Jak korzystać z Repository w Service?
	12.6.6 – Optional i obsługa braku rekordu
	12.6.7 – Zapisywanie danych przez save()
	12.6.8 – Własne zapytania przez @Query
	12.6.9 – Najważniejsze rzeczy do zapamiętania
	12.6.10 – Repository musi pasować do Entity
•	SEKCJA 13 – Transakcje, relacje i wydajność
•	SEKCJA 14 – Oracle, SQL i bezpieczeństwo danych
ROZDZIAŁ VII – JEDNO ŻĄDANIE OD HTTP DO ORACLE
WARSZTAT – Budujemy endpoint POST od requestu do response
•	Przepływ żądania od React przez Controller i Service do Repository oraz Oracle
•	Dodatkowe wyjaśnienie – co dokładnie dzieje się pomiędzy warstwami?
ROZDZIAŁ VIII – LAMBDY I STREAM API
•	SEKCJA 15 – Lambda: zachowanie przekazywane jako argument
•	SEKCJA 15.1 – Dane przykładowe i cały pipeline
•	SEKCJA 15.2 – Przejście przez kolejne operacje
•	SEKCJA 15.3 – Operacje pośrednie, terminalne i leniwe
•	SEKCJA 15.4 – Przydatne operacje i pułapki
ROZDZIAŁ IX – MAPA NAUKI I PRIORYTETY
•	SEKCJA 16 – Co opanować najpierw?
•	SEKCJA 17 – Lista kontrolna: czy mam podstawy?
ROZDZIAŁ II - PODSTAWY JAVY CD.
Ten rozdział porządkuje podstawowe konstrukcje języka. Celem nie jest tylko rozpoznawanie słów kluczowych, ale rozumienie, jak program wykonuje instrukcje, przekazuje dane i organizuje kod.
SEKCJA 1 - Sterowanie przebiegiem programu
Jak rozumieć sterowanie przepływem programu?
Sterowanie przepływem (control flow) to mechanizmy określające, które instrukcje zostaną wykonane i w jakiej kolejności. Bez nich program wykonywałby instrukcje wyłącznie od góry do dołu. if wybiera gałąź na podstawie warunku boolean, switch wybiera jedną z możliwości, a pętle powtarzają blok kodu.
int age = 20;
if (age >= 18) {
    System.out.println("Pełnoletni");
} else {
    System.out.println("Niepełnoletni");
}

Warunek age >= 18 jest obliczany do true albo false. Dla true wykona się pierwszy blok, dla false – else. Nawiasy klamrowe wyznaczają blok instrukcji. Pętli używaj, gdy operację trzeba powtórzyć; pilnuj warunku zakończenia, aby nie stworzyć pętli nieskończonej.
Program wykonuje instrukcje w określonej kolejności. Domyślnie przechodzi od góry do dołu, ale instrukcje sterujące pozwalają wybierać różne ścieżki lub powtarzać fragmenty kodu.
Trzy podstawowe mechanizmy to:
•	warunki - wybierają, który blok kodu wykonać (if, switch);
•	pętle - powtarzają kod (for, while, do-while);
•	instrukcje skoku - zmieniają normalny przebieg (break, continue, return).
1.1 if, else if i else
if wykonuje blok tylko wtedy, gdy warunek ma wartość true. Warunek w Javie musi być typu boolean.
int score = 72;
 
if (score >= 50) {
    System.out.println("Zaliczono");
} else {
    System.out.println("Spróbuj ponownie");
}
 
Jak czytać przykład:
1. score >= 50 jest wyrażeniem porównującym liczbę z wartością 50.
2. Wynik porównania ma typ boolean - true albo false.
3. Gdy wynik jest true, wykonuje się pierwszy blok. W przeciwnym razie wykonywany jest blok else.
else if pozwala sprawdzić kolejne warunki. Java sprawdza je od góry; wykona się pierwszy pasujący blok, a pozostałe warunki zostaną pominięte.

int score = 82;
 
if (score >= 90) {
    System.out.println("Bardzo dobry");
} else if (score >= 70) {
    System.out.println("Dobry");
} else if (score >= 50) {
    System.out.println("Zaliczono");
} else {
    System.out.println("Nie zaliczono");
}
 
Wynik to Dobry, ponieważ pierwszy warunek jest fałszywy, a drugi prawdziwy. Kolejne warunki nie są już sprawdzane.
Operatory logiczne:
•	&& - logiczne „i”; obie strony muszą być prawdziwe;
•	|| - logiczne „lub”; wystarczy, że jedna strona jest prawdziwa;
•	! - negacja, czyli odwrócenie wartości logicznej.
int age = 25;
boolean hasId = true;
 
if (age >= 18 && hasId) {
    System.out.println("Możesz wejść");
}
 
&& i || stosują krótkie spięcie (short-circuit): Java może nie sprawdzać prawej strony, jeśli wynik jest już przesądzony. Dla false && ... prawa strona nie jest potrzebna; dla true || ... również.
Częsty błąd: porównywanie tekstu operatorem ==. Dla String treść porównuj przez equals():
String role = "ADMIN";
 
if (role.equals("ADMIN")) {
    System.out.println("Administrator");
}
 
Jeżeli role może być null, bezpieczniejszy zapis to "ADMIN".equals(role), bo nie wywołujesz metody na potencjalnym null.
1.2 switch
switch jest czytelny, gdy jedna wartość może odpowiadać jednemu z kilku znanych wariantów. Współczesna Java obsługuje zapis ze strzałkami:
String day = "MONDAY";
 
switch (day) {
    case "MONDAY" -> System.out.println("Początek tygodnia");
    case "FRIDAY" -> System.out.println("Prawie weekend");
    default -> System.out.println("Inny dzień");
}
 
•	switch (day) - wartość, którą sprawdzamy;
•	case - konkretny wariant;
•	-> - wskazuje instrukcję lub blok przypisany do wariantu;
•	default - wariant używany, gdy żaden case nie pasuje.

W starszym kodzie można spotkać zapis z dwukropkiem i break:
switch (day) {
    case "MONDAY":
        System.out.println("Początek tygodnia");
        break;
    default:
        System.out.println("Inny dzień");
}
 
W tradycyjnym zapisie break zapobiega przejściu do kolejnego przypadku (fall-through). W zapisie ze strzałkami nie jest potrzebny.
switch może być też wyrażeniem, czyli zwracać wartość:
String type = switch (day) {
    case "SATURDAY", "SUNDAY" -> "WEEKEND";
    default -> "WORKDAY";
};
 
Zwróć uwagę na średnik po całym przypisaniu. Wyrażenie switch dostarcza wynik, który przypisujemy do zmiennej type.
1.3 Pętle for, for-each, while i do-while
Pętla wykonuje ten sam fragment kodu wielokrotnie. Różne rodzaje pętli sprawdzają się w różnych sytuacjach.
Pętla `for` - gdy zwykle znamy liczbę powtórzeń lub potrzebujemy indeksu:
String[] names = {"Ada", "Linus"};
 
for (int i = 0; i < names.length; i++) {
    System.out.println(names[i]);
}
 
Nagłówek for ma trzy części:
for (inicjalizacja; warunek; aktualizacja) {
    // ciało pętli
}
 
•	int i = 0 - uruchamia się raz przed pierwszym obiegiem;
•	i < names.length - sprawdza, czy pętla ma wykonać kolejny obieg;
•	i++ - zwiększa indeks po wykonaniu ciała pętli.
Tablice indeksuje się od zera. Dla tablicy zawierającej dwa elementy poprawne indeksy to 0 i 1, dlatego warunek ma postać i < names.length, a nie i <= names.length.
Pętla `for-each` - gdy chcemy przejść po elementach, a indeks nie jest potrzebny:
String[] names = {"Ada", "Linus"};
 
for (String name : names) {
    System.out.println(name);
}
 
Czytaj for (String name : names) jako „dla każdego elementu typu String z tablicy names przypisz go kolejno do zmiennej name”. W każdym obiegu name reprezentuje aktualny element.
Pętla `while` - gdy liczba powtórzeń nie jest z góry znana:
int attempts = 0;
 
while (attempts < 3) {
    System.out.println("Próba " + attempts);
    attempts++;
}
 
while sprawdza warunek przed wykonaniem bloku. Jeśli warunek od początku jest fałszywy, pętla wykona się zero razy. Wewnątrz pętli musi zmieniać się wartość wpływająca na warunek, inaczej łatwo stworzyć pętlę nieskończoną.
Pętla `do-while` - gdy kod ma wykonać się przynajmniej raz:
int number = 1;
 
do {
    System.out.println(number);
    number++;
} while (number <= 3);
 
W do-while warunek jest sprawdzany po wykonaniu bloku. Dlatego ciało zawsze wykona się co najmniej jeden raz.


Pętla	Kiedy wybrać
for	Znamy zakres lub potrzebujemy indeksu
for-each	Chcemy odwiedzić każdy element bez indeksu
while	Powtarzamy do momentu zmiany warunku
do-while	Blok ma wykonać się co najmniej raz

1.4 break, continue, return i błąd granicy
•	break - kończy najbliższą pętlę lub instrukcję switch;
•	continue - pomija resztę bieżącego obiegu pętli i przechodzi do następnego;
•	return - kończy całą metodę, a jeśli metoda zwraca wartość, przekazuje tę wartość do miejsca wywołania.

for (int i = 0; i < 5; i++) {
    if (i == 2) {
        continue; // pomiń wypisanie 2
    }
    if (i == 4) {
        break; // zakończ pętlę przed wypisaniem 4
    }
    System.out.println(i);
}
 
Wynik: 0, 1, 3.
Off-by-one to błąd granicy: pętla wykonuje się o jeden raz za dużo albo za mało. Przy tablicach pamiętaj, że ostatni indeks to length - 1.
for (int i = 0; i < names.length; i++) { // poprawnie
    System.out.println(names[i]);
}
 
Nie używaj i <= names.length, bo w ostatnim obiegu spróbujesz odczytać indeks równy długości tablicy, który nie istnieje.
Po tej sekcji powinieneś umieć: napisać warunek, dobrać rodzaj pętli, wyjaśnić różnicę między break, continue i return oraz rozpoznać ryzyko pętli nieskończonej i błędu indeksu.

SEKCJA 2 - Metody: parametry, wynik i ponowne użycie
Metoda – definicja i sposób czytania
Metoda (method) to nazwana część klasy zawierająca instrukcje wykonujące określoną operację. Może przyjmować dane wejściowe (parametry), wykonać obliczenia lub zmienić stan obiektu, a następnie zwrócić wynik. Po co? Aby dzielić program na mniejsze, nazwane operacje, unikać powtarzania kodu i łatwiej testować zachowanie.
public BigDecimal calculateGross(BigDecimal net, BigDecimal taxRate) {
    return net.multiply(BigDecimal.ONE.add(taxRate));
}

public oznacza widoczność metody. BigDecimal przed nazwą to typ zwracany. calculateGross to nazwa. net i taxRate to parametry, czyli zmienne dostępne wewnątrz metody. return przekazuje wynik do miejsca wywołania. Parametry są danymi wejściowymi metody; argumenty to konkretne wartości przekazane podczas jej wywołania.
Metoda to nazwana część klasy, która wykonuje określone zadanie. Metoda może przyjmować dane wejściowe (parametry), wykonywać instrukcje i zwrócić wynik.
public static int add(int first, int second) {
    return first + second;
}
 
int total = add(3, 4); // total = 7
 
Jak czytać deklarację:
public static int add(int first, int second)
 
•	public - modyfikator dostępu; metoda może być wywołana z kodu, który ma do niej dostęp;
•	static - metoda należy do klasy, a nie do konkretnej instancji;
•	int - typ zwracany przez metodę;
•	add - nazwa metody;
•	int first, int second - parametry, każdy z typem i nazwą.

W wywołaniu add(3, 4) liczby 3 i 4 są argumentami. Trafiają odpowiednio do parametrów first i second.
return first + second; oblicza sumę, zwraca ją do miejsca wywołania i kończy metodę. Jeśli metoda ma typ zwracany inny niż void, każda normalna ścieżka jej wykonania musi dostarczyć wartość zgodną z deklarowanym typem.
2.1 Typ zwracany void
void oznacza, że metoda nie zwraca wartości. Może jednak wykonać działanie, np. wypisać tekst, zmienić stan obiektu lub zapisać dane.
public void printMessage(String message) {
    System.out.println(message);
}
 
Nie przypiszesz wyniku tej metody do zmiennej, ponieważ nie ma wartości do zwrócenia:
printMessage("Hello"); // poprawnie
// String result = printMessage("Hello"); // błąd
 
2.2 Metoda krok po kroku - przykład z BigDecimal
public static BigDecimal calculateTotal(BigDecimal unitPrice, int quantity) {
    return unitPrice.multiply(BigDecimal.valueOf(quantity));
}
 
•	BigDecimal przed nazwą metody to typ wyniku;
•	unitPrice ma typ BigDecimal;
•	quantity ma typ int;
•	BigDecimal.valueOf(quantity) tworzy BigDecimal z liczby całkowitej;
•	multiply(...) mnoży dwie wartości i zwraca nowy obiekt BigDecimal;
•	return przekazuje wynik wywołującemu.

Przykładowe wywołanie:
BigDecimal total = calculateTotal(new BigDecimal("19.99"), 3);
 
Argumenty zostają przekazane do parametrów. Wynik metody zostaje przypisany do zmiennej total.
 
2.3 Przeciążanie metod (Overloading)
Przeciążanie oznacza kilka metod o tej samej nazwie, ale z różnymi listami parametrów. Lista jest różna, gdy różni się liczba parametrów, ich typ lub kolejność typów.
public int add(int a, int b) {
    return a + b;
}
 
public int add(int a, int b, int c) {
    return a + b + c;
}
 
public double add(double a, double b) {
    return a + b;
}
 
Java wybiera odpowiednią wersję podczas kompilacji, analizując argumenty przekazane w wywołaniu. Sama zmiana typu zwracanego nie wystarczy do przeciążenia.
2.4 Jak Java przekazuje argumenty?
Java zawsze przekazuje argumenty przez wartość (pass-by-value).
•	Dla typu prostego kopiowana jest jego wartość.
•	Dla obiektu kopiowana jest wartość referencji, czyli kopia odniesienia do tego samego obiektu.
Dlatego metoda może zmienić stan obiektu przez otrzymaną referencję, ale przypisanie parametrowi innego obiektu nie podmieni zmiennej u wywołującego.
class Person {
    String name;
    Person(String name) { this.name = name; }
}
 
static void changeName(Person person) {
    person.name = "Marek"; // zmienia ten sam obiekt
}
 
static void replacePerson(Person person) {
    person = new Person("Ola"); // zmienia tylko lokalny parametr
}
 
Person p = new Person("Ada");
changeName(p);     // p.name == "Marek"
replacePerson(p);  // p nadal wskazuje na osobę "Marek"
 
Po tej sekcji powinieneś umieć: rozłożyć sygnaturę metody na elementy, odróżnić parametr od argumentu, wyjaśnić return i void, rozpoznać przeciążenie oraz wyjaśnić, że Java przekazuje argumenty przez wartość.
SEKCJA 3 - Klasy, obiekty i konstruktory
Klasa (class) to definicja typu obiektów. Opisuje, jakie pola będą przechowywać obiekty tej klasy oraz jakie metody będą udostępniać. Sama deklaracja klasy nie tworzy jeszcze konkretnego obiektu.
Obiekt (object), nazywany też instancją (instance) klasy, to konkretny egzemplarz utworzony na podstawie tej definicji. Każdy obiekt ma własny stan, czyli aktualne wartości swoich pól. Dwa obiekty tej samej klasy mają ten sam rodzaj pól i metod, ale mogą przechowywać różne wartości.
Najprostsze rozróżnienie: klasa opisuje, jaki obiekt ma być; obiekt jest konkretnym egzemplarzem, z którego program faktycznie korzysta. Klasa Customer może opisywać klientów, a obiekty Customer reprezentują Annę, Marka itd.
Pole (field) to zmienna zadeklarowana bezpośrednio w klasie, poza metodami i konstruktorami. Pole przechowuje dane obiektu. Metoda (method) to fragment kodu z nazwą, który opisuje operację wykonywaną przez obiekt lub klasę. Aktualne wartości pól instancji tworzą stan (state) obiektu.
Konstruktor (constructor) to specjalny element klasy uruchamiany podczas tworzenia obiektu. Ma taką samą nazwę jak klasa i nie ma typu zwracanego — nawet void. Najczęściej ustawia początkowe wartości pól i pilnuje, aby obiekt od początku był poprawnie przygotowany.
Operator new tworzy nowy obiekt, a następnie uruchamia odpowiedni konstruktor. Zmienna po lewej stronie, np. counter, jest zmienną referencyjną: przechowuje referencję umożliwiającą odwołanie się do obiektu, a nie cały obiekt „w środku” zmiennej.
Ważne: przypisanie jednej zmiennej referencyjnej do drugiej nie tworzy nowego obiektu. Obie zmienne mogą wtedy odwoływać się do tego samego obiektu. Wartość null oznacza, że zmienna nie odwołuje się aktualnie do żadnego obiektu; wywołanie na niej metody spowoduje NullPointerException.

public class Counter {
    private int value;
 
    public Counter(int startingValue) {
        value = startingValue;
    }
 
    public void increment() {
        value++;
    }
 
    public int getValue() {
        return value;
    }
}
 
Użycie:
Counter counter = new Counter(0); tworzy nowy obiekt klasy Counter. Typ Counter mówi, jakiego rodzaju obiekt będzie dostępny przez zmienną counter; new Counter(0) tworzy obiekt i przekazuje 0 do konstruktora.
counter.increment() wywołuje metodę na obiekcie, do którego odwołuje się zmienna counter. Metoda zmienia pole value tego konkretnego obiektu. counter.getValue() odczytuje jego aktualną wartość.
Możesz utworzyć drugi, niezależny obiekt: Counter another = new Counter(10);. Ma on własne pole value, więc zmiana counter nie zmieni another.
Natomiast Counter same = counter; nie tworzy nowego obiektu. Zmienne same i counter odwołują się do tego samego obiektu. Zmiana wykonana przez same.increment() będzie widoczna również przez counter.
Counter counter = new Counter(0);
counter.increment();
System.out.println(counter.getValue()); // 1
 
Jak czytać:
1. Counter to nazwa klasy.
2. private int value to pole przechowujące stan konkretnego obiektu.
3. new Counter(0) tworzy obiekt i wywołuje konstruktor z argumentem 0.
4. counter jest zmienną referencyjną, przez którą korzystamy z obiektu.
5. counter.increment() wywołuje metodę na tym obiekcie.
6. getValue() zwraca aktualną wartość pola.

Dwa obiekty Counter mają niezależne pola value. Zmiana stanu jednego nie zmienia automatycznie drugiego.
3.1 Konstruktor i this
Konstruktor to specjalny blok kodu w klasie, który służy do inicjalizacji nowego obiektu (nadania mu wartości początkowych). Uruchamia się automatycznie podczas tworzenia obiektu za pomocą słowa kluczowego new. Ma taką samą nazwę jak klasa (łącznie z wielkością liter) i nie ma typu zwracanego - nawet void.
public class Person {
    private String name;
 
    public Person(String name) {
        this.name = name;
    }
}
 
this oznacza aktualny obiekt. W this.name = name:
•	this.name - pole aktualnego obiektu;
•	name po prawej stronie - parametr konstruktora;
•	= - przypisuje wartość parametru do pola.

Jeżeli nie zdefiniujesz żadnego konstruktora, kompilator automatycznie dostarczy domyślny konstruktor bezargumentowy (public Person() {}). Jeśli zdefiniujesz własny konstruktor, Java nie doda automatycznie konstruktora bezargumentowego (trzeba go wtedy dopisać ręcznie, jeśli jest potrzebny).
3.2 Modyfikatory dostępu i enkapsulacja
Modyfikatory określają, z jakiego kodu można używać klasy, pola lub metody.
Modyfikator	Dostęp
private	Tylko wewnątrz tej klasy
brak modyfikatora (package-private)	W obrębie tego samego pakietu
protected	W obrębie pakietu oraz w klasach potomnych zgodnie z regułami Javy
public	Wszędzie tam, gdzie klasa jest dostępna

Enkapsulacja (hermetyzacja) to mechanizm programowania obiektowego polegający na ukrywaniu wewnętrznego stanu obiektu (np. za pomocą modyfikatora private) i udostępnianiu kontrolowanych metod do pracy z tymi danymi. Dzięki temu obiekt sam pilnuje, aby nie dało się wprowadzić go w niepoprawny stan.
public class BankAccount {
    private double balance;

    public BankAccount(double initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Saldo początkowe nie może być ujemne");
        }
        this.balance = initialBalance;
    }

    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Kwota wpłaty musi być dodatnia");
        }
        balance += amount;
    }
}

Wyjaśnienie kodu krok po kroku:
•	private double balance; – ukrywa saldo konta wewnątrz klasy. Żadna inna klasa nie może odczytać ani zmienić tej zmiennej bezpośrednio.
•	Konstruktor BankAccount(double initialBalance) – tworzy nowe konto z podanym saldem początkowym. Najpierw sprawdza, czy kwota nie jest ujemna – jeśli jest, blokuje utworzenie błędnego obiektu i rzuca wyjątek IllegalArgumentException.
•	public double getBalance() – getter, który pozwala bezpiecznie podejrzeć aktualny stan konta z zewnątrz, ale bez możliwości jego zmiany.
•	public void deposit(double amount) – kontrolowana operacja wpłaty pieniędzy. Sprawdza, czy wpłacana kwota jest większa od zera, i dopiero wtedy powiększa saldo (balance += amount).

Pole balance jest private, więc inna klasa nie zmieni go bezpośrednio (np. wpisując account.balance = -500). Zmiana odbywa się wyłącznie przez metodę deposit(), która sprawdza poprawność kwoty.
Nie dodawaj automatycznie getterów i setterów do każdego pola – udostępniaj tylko sensowne operacje potrzebne użytkownikom klasy (np. deposit() zamiast zwykłego setBalance()).
3.3 Konstruktor, metoda i obiekt - przykład rachunku
public class BankAccount {
    private final String owner;
    private BigDecimal balance;
 
    public BankAccount(String owner, BigDecimal openingBalance) {
        this.owner = owner;
        this.balance = openingBalance;
    }
 
    public BigDecimal getBalance() {
        return balance;
    }
 
    public void deposit(BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Kwota musi być dodatnia");
        }
        balance = balance.add(amount);
    }
}
 
•	owner jest polem final: przypisujemy je raz, np. w konstruktorze.
•	balance może się zmieniać, bo wpłata aktualizuje saldo.
•	konstruktor przyjmuje dwa parametry i inicjalizuje stan obiektu.
•	getBalance() zwraca BigDecimal i nie przyjmuje parametrów.
•	deposit(BigDecimal amount) przyjmuje kwotę, ma void, więc nie zwraca wartości; zmienia stan obiektu.
•	amount.signum() zwraca -1, 0 lub 1, zależnie od znaku liczby.
•	balance.add(amount) zwraca nowy BigDecimal; dlatego wynik przypisujemy z powrotem do balance.

Po tej sekcji powinieneś umieć: utworzyć klasę i obiekt, wyjaśnić różnicę między polem a zmienną lokalną, napisać konstruktor, rozumieć this, dobrać modyfikator dostępu i wyjaśnić enkapsulację.
SEKCJA 4 - static i final
static i final – dwa różne znaczenia
static oznacza, że element należy do klasy, a nie do konkretnej instancji. final oznacza, że zmiennej nie można ponownie przypisać po jej inicjalizacji. To nie są pojęcia zamienne: static odpowiada na pytanie „do kogo należy?”, a final – „czy można przypisać ponownie?”.
class User {
    static int userCount = 0;
    final String email;

    User(String email) {
        this.email = email;
        userCount++;
    }
}

userCount jest wspólne dla klasy User, więc kolejne obiekty zwiększają tę samą wartość. email należy do konkretnego obiektu, ale po przypisaniu w konstruktorze nie można przypisać mu innej referencji. Uwaga: final przy referencji do obiektu nie zamraża wnętrza obiektu – może on nadal być modyfikowalny.
4.1 static - element należący do klasy
Pole bez static należy do konkretnej instancji. Każdy obiekt ma własną wartość pola. Pole static należy do klasy i jest współdzielone przez jej obiekty.
public class User {
    static int userCount = 0;
    private final String name;
 
    public User(String name) {
        this.name = name;
        userCount++;
    }
}
 
Każdy użytkownik ma własne name, ale userCount jest wspólne dla klasy. Utworzenie kolejnego obiektu zwiększa wspólny licznik.
Pole statyczne najlepiej odwoływać przez nazwę klasy:
System.out.println(User.userCount);
 
Metoda static również należy do klasy. Można ją wywołać bez tworzenia instancji. Metoda statyczna nie ma this, bo nie jest wywoływana na konkretnym obiekcie.
4.2 final - brak ponownego przypisania
final oznacza, że zmienna lub pole może zostać przypisane tylko raz.
public static final int MAX_RETRIES = 3;
 
To typowy zapis stałej:
•	public - dostępna z innych klas;
•	static - należy do klasy;
•	final - nie można przypisać jej innej wartości;
•	int - typ;
•	MAX_RETRIES - nazwa stałej, zwyczajowo zapisywana wielkimi literami.
Pole final może być inicjalizowane bezpośrednio przy deklaracji albo w konstruktorze:
public class RetryPolicy {
    private final String operationName;
 
    public RetryPolicy(String operationName) {
        this.operationName = operationName;
    }
}
 
4.3 final a obiekty - ważne rozróżnienie
Finalna referencja nie oznacza automatycznie, że wskazywany obiekt jest niemodyfikowalny.
private final List<String> names = new ArrayList<>();
 
names.add("Ada"); // można zmienić zawartość listy
// names = new ArrayList<>(); // nie można przypisać innej listy
 
final blokuje przypisanie innej referencji do names, ale nie blokuje operacji na samej liście. Dlatego rozróżniaj: stała referencja i niemodyfikowalny obiekt to nie to samo.
Unikaj niepotrzebnego, współdzielonego i modyfikowalnego stanu static. Utrudnia testowanie i może powodować błędy przy równoczesnym dostępie wielu wątków.
Po tej sekcji powinieneś umieć: odróżnić pole statyczne od pola instancji, wyjaśnić metodę static, opisać final dla zmiennej prostej i referencji oraz rozumieć zapis public static final.

SEKCJA 5 - OOP: dziedziczenie, nadpisywanie, polimorfizm i interfejsy
1. Przegląd: czym jest OOP i cztery filary
OOP (Object-Oriented Programming, programowanie obiektowe) to sposób organizowania programu wokół obiektów. Obiekt łączy stan (pola, czyli dane) z zachowaniem (metody, czyli operacje na tych danych). Klasa to wzorzec, a obiekt to jego konkretny egzemplarz utworzony przez new.
Po co istnieje. Żeby duży program podzielić na małe elementy o jasnych odpowiedzialnościach. Takie elementy łatwiej zrozumieć, zmienić i przetestować niż jedną długą listę instrukcji.
Zwykle mówi się o czterech filarach. Nie są to cztery obowiązkowe elementy każdej klasy, tylko idee pomagające projektować czytelny i łatwy w rozwoju kod.
Filar	Krótko	Problem, który rozwiązuje
Enkapsulacja	Ukrywamy stan, udostępniamy kontrolowane operacje	Obiekt nie powinien dać się wprowadzić w niepoprawny stan
Abstrakcja	Pokazujemy, co obiekt potrafi, ukrywamy jak	Użytkownik kodu nie powinien znać szczegółów wykonania
Dziedziczenie	Klasa potomna przejmuje cechy klasy bazowej	Nie chcemy kopiować wspólnego kodu
Polimorfizm	Różne obiekty używane przez wspólny typ	Kod ma działać z różnymi implementacjami bez sprawdzania ich klas

Analogia: pilot do telewizora. Przycisk „głośniej” (abstrakcja) działa tak samo, choć w środku jest elektronika, której nie widzisz (enkapsulacja: obudowa chroni układ przed przypadkowym uszkodzeniem). Ten sam przycisk obsługuje telewizor różnych producentów (polimorfizm), a nowy model pilota często różni się od starego tylko kilkoma dodatkami (dziedziczenie).
Dalej omawiamy każdy filar w osobnym podrozdziale, w stałym układzie: definicja, po co, przykład, wyjaśnienie przykładu.
2. Enkapsulacja (hermetyzacja)
Enkapsulacja - mechanizm polegający na:
•	ukryciu wewnętrznego stanu obiektu (pól klasy) przed bezpośrednim dostępem z zewnątrz; 
•	udostępnieniu kontrolowanych metod (interfejsu klasy), przez które inne części programu mogą ten stan odczytywać lub modyfikować. 
Celem enkapsulacji jest ochrona spójności danych i zagwarantowanie, że obiekt nigdy nie znajdzie się w niepoprawnym stanie (np. konto bankowe z ujemnym saldem bez zgody debetowej lub akcja giełdowa z ujemną ceną).
Niezmiennik (invariant) to reguła, która ma być prawdziwa zawsze, np. „saldo nie jest ujemne", „e-mail nie jest pusty". Enkapsulacja służy do obrony niezmienników: obiekt sam pilnuje swoich reguł, zamiast liczyć na to, że zrobią to wszyscy, którzy go używają.
Po co istnieje.
•	Bezpieczeństwo danych: masz pełną kontrolę nad tym, jakie wartości trafiają do obiektu (blokujesz ujemny wiek, ujemną kwotę).
•	Jedno miejsce na reguły: walidacja jest w klasie, a nie rozsiana po programie.
•	Łatwiejsze zmiany: możesz zmienić wnętrze klasy bez psucia reszty programu, o ile publiczne metody zostają takie same.
•	Łatwiejsze szukanie błędów: gdy saldo jest błędne, szukasz winnego tylko w metodach jednej klasy.
Analogia: bankomat. Nie wchodzisz do sejfu po pieniądze. Używasz bankomatu z kilkoma operacjami, który sam pilnuje reguł (nie wypłaci więcej, niż masz). Sejf to pole ‹private›, bankomat to publiczne metody. Bank może wymienić sejf, a klienci tego nie zauważą.
Problem: klasa bez enkapsulacji
// 1. KLASA Z PUBLICZNYM POLEM (zły pomysł)
class BadAccount {
    public double balance;
}

// 2. DOWOLNA ZMIANA Z ZEWNĄTRZ
BadAccount account = new BadAccount();
account.balance = -1000000;   // nic nie pilnuje poprawności, ujemne saldo przechodzi

Klasa nie ma żadnej kontroli nad własnym stanem, a zepsuć go może dowolny plik w projekcie. Gdy saldo jest błędne, nie wiadomo, kto je zmienił.
Rozwiązanie: dwa kroki
Krok 1. Oznacz pola jako ‹private›. Inne klasy dostają wtedy błąd kompilacji przy próbie dostępu.
Krok 2. Udostępnij publiczne metody: 
•	getter (zwraca wartość pola, np. ‹getBalance()›), 
•	setter (ustawia wartość po walidacji, np. ‹setAge(int)›) 
•	metodę z sensem biznesowym (‹deposit()›, ‹withdraw()›, ‹changeEmail()›). Ta ostatnia jest zwykle najlepsza.
Gettery i settery to publiczne metody w klasie, które służą do kontrolowanego odczytywania i zmieniania wartości jej prywatnych (private) pól.
•	Getter (metoda dostępu): Metoda służąca do odczytu wartości prywatnego pola z zewnątrz klasy. Zawsze zaczyna się od przedrostka get (lub is dla typu boolean), nie przyjmuje parametrów i zwraca wartość pola (np. public String getSymbol() { return this.symbol; }).
•	Setter (metoda modyfikacji): Metoda służąca do ustawienia lub zmiany wartości prywatnego pola. Zawsze zaczyna się od przedrostka set, przyjmuje nową wartość jako parametr, zazwyczaj nic nie zwraca (void) i pozwala dodać walidację przed zapisem (np. public void setPrice(BigDecimal price) { this.price = price; }).

Przykład: konto bankowe
§KOD§
public class BankAccount {

    // 1. POLA PRYWATNE (krok 1: ukrywamy dane przed światem)
    private final String owner;     // final: ustawiane raz, w konstruktorze
    private double balance;

    // 2. KONSTRUKTOR: sprawdza dane już przy tworzeniu obiektu
    public BankAccount(String owner, double initialBalance) {
        if (owner == null || owner.isBlank()) {
            throw new IllegalArgumentException("Owner is required");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }
        this.owner = owner;
        this.balance = initialBalance;
    }

    // 3. GETTERY (krok 2: kontrolowany dostęp, tylko odczyt; brak setterów)
    public String getOwner() {
        return owner;
    }

    public double getBalance() {
        return balance;
    }

    // 4. METODY BIZNESOWE (krok 2: zmiana stanu tylko przez reguły)
    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        balance += amount;
    }

    public void withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (amount > balance) {
            throw new IllegalStateException("Insufficient funds");
        }
        balance -= amount;
    }
}
§/KOD§

Użycie:
§KOD§
BankAccount account = new BankAccount("Anna", 100);
account.deposit(50);
System.out.println(account.getBalance());   // 150.0

// account.balance = -500;   // błąd kompilacji: balance has private access
account.withdraw(500);       // IllegalStateException: Brak wystarczających środków
§/KOD§

Jak to działa:
•	‹private final String owner›: właściciel jest ukryty i ‹final›, więc ustawia się go raz, w konstruktorze.
•	‹private double balance›: saldo jest ukryte i zmienne, ale tylko przez metody klasy.
•	Konstruktor sprawdza dane, zanim cokolwiek zapisze. Przy błędnych rzuca wyjątek, więc niepoprawny obiekt w ogóle nie powstaje. ‹this.balance› odróżnia pole od parametru.
•	Gettery dają odczyt, ale nie zapis. Nie ma ‹setBalance()› celowo: saldo ma się zmieniać tylko przez wpłatę i wypłatę.
•	‹deposit()› i ‹withdraw()› sprawdzają reguły (kwota dodatnia, środki wystarczają).
•	Dwa różne wyjątki: ‹IllegalArgumentException› to błędny argument (kwota ‹-5›), a ‹IllegalStateException› to poprawny argument, ale stan obiektu nie pozwala na operację (wypłata 500 przy saldzie 100).
•	‹double› jest tu dla prostoty. Pieniądze w prawdziwych aplikacjach przechowuje się jako ‹BigDecimal›.
Gettery i settery: rozsądnie
•	Konwencja nazw: ‹getX()›, ‹setX(...)›, a dla ‹boolean› zwykle ‹isX()›.
•	Setter może sprawdzić i znormalizować dane, nie tylko przypisać:
text
§KOD§
public void setName(String name) {
    if (name == null || name.isBlank()) {
        throw new IllegalArgumentException("Imię jest wymagane");
    }
    this.name = name.trim();
}
§/KOD§


•	Nie generuj getterów i setterów automatycznie dla wszystkich pól. Dla każdego pytaj: czy świat zewnętrzny musi to odczytać? Zmienić? Jeśli zmiana ma sens biznesowy, użyj metody o znaczącej nazwie: ‹deposit(amount)› zamiast ‹setBalance(...)›, ‹markAsPaid()› zamiast ‹setStatus("PAID")›.
•	Jeśli walidujesz w setterze, waliduj te same reguły także w konstruktorze (najlepiej wspólną prywatną metodą), bo inaczej obiekt może powstać niepoprawny.
Pułapka 1: pseudo-enkapsulacja
§KOD§
class WeakAccount {
    private double balance;
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }  // bez kontroli
}

account.setBalance(-500);   // działa; ta sama luka co przy polu publicznym
§/KOD§

Pole jest formalnie ‹private›, ale setter bez walidacji robi to samo, co pole publiczne. Prawdziwa enkapsulacja to metody, które faktycznie pilnują reguł. Pomaga zasada „Tell, don't ask" („mów, nie pytaj"):
§KOD§
// źle: pytamy o dane i sami decydujemy (logika poza klasą)
if (account.getBalance() >= 500) {
    account.setBalance(account.getBalance() - 500);
}

// dobrze: mówimy obiektowi, co ma zrobić; on pilnuje reguł
account.withdraw(500);
§/KOD§

Pułapka 2: wyciek przez getter zwracający obiekt zmienny
§KOD§
public class Order {

    private final List<String> items = new ArrayList<>();

    public void addItem(String item) {
        if (item == null || item.isBlank()) {
            throw new IllegalArgumentException("Nazwa produktu jest wymagana");
        }
        items.add(item);
    }

    public List<String> getItems() {
        return items;                  // zwracamy WEWNĘTRZNĄ listę
    }
}

order.getItems().add("");              // omija walidację z addItem!
§/KOD§

Getter zwraca referencję do tej samej listy. ‹final› chroni tylko referencję (nie przypiszesz innej listy), a nie zawartość. Poprawka: zwróć niemodyfikowalną kopię lub widok.
§KOD§
public List<String> getItems() {
    return List.copyOf(items);                       // niezależna, niemodyfikowalna kopia
    // alternatywa: Collections.unmodifiableList(items)  (widok tylko do odczytu)
}
§/KOD§
Próba ‹getItems().add(...)› da wtedy ‹UnsupportedOperationException›. Obiekty niezmienne (‹String›, ‹LocalDate›, ‹BigDecimal›) można bezpiecznie zwracać bez kopiowania.
Obiekty niezmienne (immutable) i ‹record›
Najsilniejsza enkapsulacja to obiekt, którego nie da się zmienić po utworzeniu: pola ‹private final›, wartości ustawiane tylko w konstruktorze, brak setterów.
§KOD§
public class Customer {

    private final String name;
    private final String email;

    public Customer(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
}

// nowoczesna skrócona forma (Java 16+):
public record CustomerView(String name, String email) { }
// view.name()  <- akcesor bez "get"
§/KOD§

‹record› sam tworzy pola ‹private final›, konstruktor i akcesory, bez setterów. Świetnie nadaje się na DTO. (Encje JPA wymagają konstruktora bezargumentowego i zwykle zwykłych pól, ale zasada kontrolowanego dostępu pozostaje.)
Modyfikatory dostępu: narzędzia enkapsulacji
Modyfikator	Kto ma dostęp	Typowe użycie
‹private›	tylko ta sama klasa	pola, metody pomocnicze
brak (package-private)	klasy w tym samym pakiecie	elementy wewnętrzne modułu
‹protected›	ten sam pakiet i klasy potomne	elementy dla klas dziedziczących
‹public›	wszyscy	„oficjalny interfejs" klasy

Reguła: zaczynaj od najwęższego dostępu i poszerzaj tylko w razie potrzeby. Odsłonić łatwo, cofnąć trudno, gdy ktoś już od tego zależy. Prywatne powinny być też metody pomocnicze (szczegóły, które możesz zmieniać do woli).
Korzyść: zmiana wnętrza bez zmiany reszty programu
text
§KOD§
// wersja 1
public class Timeout {
    private final int seconds;
    public Timeout(int seconds) { this.seconds = seconds; }
    public int getMinutes() { return seconds / 60; }
}

// wersja 2: zmieniamy WEWNĘTRZNE pole, publiczne metody bez zmian
public class Timeout {
    private final long millis;
    public Timeout(int seconds) { this.millis = seconds * 1000L; }
    public int getMinutes() { return (int) (millis / 1000 / 60); }
}

// kod używający klasy nie zmienia się wcale
new Timeout(90).getMinutes();   // 1
§/KOD§

Reszta programu zna tylko publiczne metody. Gdyby pole było publiczne, wszystkie miejsca odwołujące się do niego trzeba by poprawiać.
Enkapsulacja w Springu
•	‹private final CustomerRepository repository;› to ukryta, niezmienna zależność, ustawiana tylko przez konstruktor (zob. 8.3).
•	Serwis ukrywa walidację, zapis i komunikację z bazą za metodą ‹createCustomer(...)›. Kontroler nie zna tych szczegółów.
•	W API zwracamy klientowi DTO z wybranymi polami, a nie całą encję. To też ukrywanie szczegółów.
3. Dziedziczenie (extends)
Dziedziczenie to mechanizm, który pozwala utworzyć nową klasę (klasę potomną / subclass) na bazie już istniejącej klasy (klasy bazowej / superclass). 
Klasa potomna automatycznie przejmuje wszystkie nieprywatne pola i metody klasy bazowej, dzięki czemu nie trzeba ich pisać ponownie, a dodatkowo może dopisać własne pola, własne metody lub zmodyfikować działanie metod odziedziczonych. Zapisujemy je słowem ‹extends›.
Po co to stosować?
•	Wspólny kod trzymasz w jednym miejscu (klasa bazowa), zamiast kopiować go do wielu klas.
•	Tworzysz hierarchię typów („pies jest zwierzęciem"), która jest podstawą polimorfizmu (5.4).
Jak to działa w Javie?
•	Klasa bazowa (rodzic / superklasa): Zawiera cechy i zachowania wspólne dla całej grupy (np. Zwierze ma wiek i potrafi jeść).
•	Klasa pochodna (dziecko / podklasa / potomna): Używa słowa kluczowego extends, aby przejąć wszystko z klasy bazowej, i dodaje własne, unikalne elementy (np. Pies dziedziczy po Zwierze, ale dodatkowo potrafi szczekać).
•	Ważna zasada: W Javie klasa może dziedziczyć bezpośrednio tylko po jednej klasie (nie ma wielodziedziczenia klas).

Przykład:
§KOD§
class Animal {

    private final String name;

    Animal(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void eat() {
        System.out.println(name + " je");
    }

    public void makeSound() {
        System.out.println("Jakiś dźwięk");
    }
}

class Dog extends Animal {

    Dog(String name) {
        super(name);        // wywołanie konstruktora klasy bazowej (zob. 5.5)
    }

    public void wagTail() {
        System.out.println(getName() + " merda ogonem");
    }
}
§/KOD§

Użycie:
§KOD§
Dog dog = new Dog("Burek");
dog.eat();        // Burek je          (odziedziczona)
dog.makeSound();  // Jakiś dźwięk      (odziedziczona)
dog.wagTail();    // Burek merda ogonem (własna)
§/KOD§

Jak to działa:
•	‹Dog extends Animal› oznacza „pies jest zwierzęciem". ‹Dog› ma wszystkie dostępne metody ‹Animal› (‹eat›, ‹makeSound›, ‹getName›) plus własną ‹wagTail›.
•	Obiekt ‹Dog› zawiera także pole ‹name›, ale jest ‹private›, więc kod w ‹Dog› nie użyje go bezpośrednio. Dlatego ‹wagTail()› korzysta z ‹getName()›.
•	Dziedziczenie nie kopiuje kodu tekstowo. Klasa potomna korzysta z kodu klasy bazowej.
Co klasa potomna może używać:
Modyfikator w klasie bazowej	Dostęp w klasie potomnej	Uwaga
‹private›	nie	pole istnieje w obiekcie, ale jest niedostępne bezpośrednio
brak (package-private)	tak, jeśli ten sam pakiet	
‹protected› / ‹public›	tak	‹protected› także w innym pakiecie, w kodzie klasy potomnej

Ważne reguły:
•	Klasa dziedziczy bezpośrednio tylko po jednej klasie. Wiele interfejsów można implementować (zob. 5.8).
•	Konstruktory nie są dziedziczone.
•	Każda klasa dziedziczy pośrednio po ‹java.lang.Object›, stąd każda ma ‹toString()›, ‹equals()› i ‹hashCode()›.
•	Klasy ‹final› nie można dziedziczyć (np. ‹String›).
•	Nie dziedzicz tylko po to, by „pożyczyć" metodę. Relacja musi mieć sens. W przeciwnym razie użyj kompozycji (zob. 5.9).
4. Nadpisywanie (overriding) i przeciążanie (overloading)
Overriding (nadpisywanie) to sytuacja, gdy klasa potomna dostarcza własną implementację odziedziczonej metody instancyjnej o tej samej nazwie i tych samych parametrach.
Po co istnieje. Klasa bazowa opisuje zachowanie ogólne, a potomna dostosowuje je do swojej specyfiki: pies szczeka, kot miauczy, choć oba „wydają dźwięk".
§KOD§
class Animal {
    public void makeSound() {
        System.out.println("Jakiś dźwięk");
    }
}

class Dog extends Animal {
    @Override
    public void makeSound() {
        System.out.println("Hau");
    }
}
§/KOD§

Jak to działa: ‹Dog› deklaruje metodę o identycznej sygnaturze (nazwa i parametry), więc zastępuje wersję z ‹Animal›. ‹@Override› mówi kompilatorowi: „zamierzam nadpisać". Przy literówce (‹makeSond›) kompilator zgłosi błąd. Bez adnotacji powstałaby po cichu nowa metoda i nadpisanie by nie zadziałało. Zawsze używaj ‹@Override›, także przy metodach z interfejsów.
Reguły nadpisywania:
Reguła	Wyjaśnienie
Ta sama nazwa i typy parametrów	inaczej to przeciążenie, a nie nadpisanie
Typ zwracany ten sam lub kowariantny	może być podtypem (bazowa zwraca ‹Animal›, potomna ‹Dog›)
Dostęp nie węższy	‹public› nie można nadpisać jako ‹private› (kod na typie bazowym wywołałby niedostępną metodę)
Metody ‹final› nie można nadpisać	oznacza „ostateczna wersja"
Metody ‹private› i ‹static›	nie są nadpisywane (‹static› jest co najwyżej ukrywane)

Pułapka z ‹equals›. W klasie ‹Object› jest ‹equals(Object o)›. Jeśli napiszesz w ‹Customer› metodę ‹equals(Customer c)›, to jej nie nadpisujesz, tylko przeciążasz. ‹@Override› wychwyciłby ten błąd.
Pola i metody ‹static› nie są polimorficzne:
§KOD§
class A { static void hello() { System.out.println("A"); } String label = "A"; }
class B extends A { static void hello() { System.out.println("B"); } String label = "B"; }

A obj = new B();
obj.hello();                    // A  (decyduje typ zmiennej)
System.out.println(obj.label);  // A
§/KOD§

Wniosek: polimorficzne są tylko metody instancyjne.
Overloading
Overloading to kilka metod o tej samej nazwie, ale różnych listach parametrów (inna liczba lub typy).
Po co istnieje. Żeby jedną ideę („dodaj") wywoływać pod jedną nazwą.
text
§KOD§
class Calculator {
    int add(int a, int b)         { return a + b; }
    int add(int a, int b, int c)  { return a + b + c; }
    double add(double a, double b) { return a + b; }
}

Calculator calc = new Calculator();
calc.add(2, 3);       // 5    (dwa int)
calc.add(2, 3, 4);    // 9    (trzy int)
calc.add(2.5, 1.5);   // 4.0  (dwa double)
§/KOD§
Kompilator wybiera wersję po liczbie i typach argumentów. Sama różnica typu zwracanego nie wystarcza (błąd kompilacji). Wybór następuje w czasie kompilacji, według typów zmiennych:
text
§KOD§
void print(Object o) { System.out.println("Object"); }
void print(String s) { System.out.println("String"); }

Object text = "abc";
print("abc");   // String
print(text);    // Object  (zmienna ma typ Object, choć wskazuje na String)
§/KOD§

Overriding a overloading
Cecha	Overriding	Overloading
Znaczenie	nowa implementacja odziedziczonej metody	kilka metod o tej samej nazwie
Parametry	takie same	różne
Wybór wersji	w czasie działania, według obiektu	w czasie kompilacji, według typów argumentów

5. Polimorfizm
Polimorfizm to mechanizm pozwalający traktować obiekty różnych klas w jednolity sposób, pod warunkiem że dziedziczą one po wspólnej klasie bazowej lub implementują ten sam interfejs. 

W praktyce oznacza to, że pod zmienną referencyjną typu Animal możesz podstawić różne konkretne obiekty (Dog, Cat), a maszyna wirtualna Javy (JVM) w trakcie działania programu sama uruchomi właściwą wersję metody makeSound() dla danego obiektu.
Po co istnieje. Żeby kod współpracował z wieloma implementacjami bez sprawdzania ich klas (żadnego „jeśli pies, to ..., jeśli kot, to ..."). Dodanie nowej implementacji nie wymusza zmian w istniejącym kodzie.
Przykład:
// 1. KLASA BAZOWA (Typ nadrzędny)
class Animal {
    public void makeSound() { 
        System.out.println("Jakiś dźwięk"); 
    }
}

// 2. KLASA POTOMNA A (Dziedziczy po Animal i nadpisuje metodę)
class Dog extends Animal {
    @Override
    public void makeSound() { 
        System.out.println("Hau"); 
    }
}

// 3. KLASA POTOMNA B (Dziedziczy po Animal i nadpisuje metodę)
class Cat extends Animal {
    @Override
    public void makeSound() { 
        System.out.println("Miau"); 
    }
}

// 4. WYKORZYSTANIE POLIMORFIZMU W PRAKTYCE
Animal animal1 = new Dog();
Animal animal2 = new Cat();

animal1.makeSound();   // Wypisze: Hau
animal2.makeSound();   // Wypisze: Miau

Szczegółowe wyjaśnienie mechanizmów (co dzieje się w pamięci i podczas kompilacji)
1. Rozdzielenie typu referencji od typu obiektu na stercie JVM
•	Spójrz na linijkę: Animal animal1 = new Dog();.
•	Lewa strona (Animal animal1): Tworzy zmienną referencyjną na stosie (Stack) o typie klasy bazowej Animal. Dla kompilatora (javac) ten typ działa jak filtr widoczności – kompilator sprawdza wyłącznie, czy wywoływana metoda (np. makeSound()) istnieje w klasie Animal.
•	Prawa strona (new Dog()): Rezerwuje pamięć na stercie (Heap) i tworzy faktyczną, pełną instancję klasy Dog. To ten obiekt w pamięci RAM przechowuje prawdziwy kod metody wypisującej "Hau".
2. Późne wiązanie (Dynamic / Late Binding) – co się dzieje przy animal1.makeSound()
•	Na etapie kompilacji kompilator widzi tylko, że animal1 ma typ Animal i upewnia się, że klasa Animal posiada metodę makeSound(). Na tym etapie program jeszcze nie uruchamia żadnego kodu.
•	Dopiero w trakcie działania programu (Runtime), gdy procesor dochodzi do instrukcji animal1.makeSound(), maszyna wirtualna Javy podąża za referencją animal1 na stertę RAM, odczytuje nagłówek faktycznego obiektu (Dog) i uruchamia nadpisaną (@Override) wersję metody z klasy Dog (wypisując "Hau").
•	Analogicznie przy animal2.makeSound() – JVM sprawdza, że pod referencją animal2 na stercie leży obiekt Cat, więc uruchamia kod z klasy Cat (wypisując "Miau").
3. Praktyczna korzyść: wspólne kolekcje i metody (zasada Open/Closed)
•	Dzięki temu, że zarówno Dog, jak i Cat są traktowane jako Animal, możesz wrzucić je do jednej wspólnej listy i obsłużyć jedną pętlą:
List<Animal> animals = List.of(new Dog(), new Cat());
for (Animal animal : animals) {
    animal.makeSound(); // Za pierwszym razem wypisze "Hau", za drugim "Miau"
}

•	Jeśli jutro dopiszesz nową klasę class Cow extends Animal, powyższa pętla obsłuży ją automatycznie bez zmiany ani jednej linijki kodu.
4. Polimorfizm dynamiczny (Overriding) vs Polimorfizm statyczny (Overloading)
•	Polimorfizm dynamiczny (Overriding – nadpisywanie): Występuje w powyższym kodzie (@Override makeSound()). Metody w klasie bazowej i klasach potomnych mają identyczną nazwę i identyczne parametry, a decyzja o tym, którą uruchomić, zapada dopiero w trakcie działania programu (Runtime) na podstawie obiektu na stercie.
•	Polimorfizm statyczny (Overloading – przeciążanie): Zachodzi wewnątrz tej samej klasy, gdy definiujesz kilka metod o tej samej nazwie, ale z inną liczbą lub typem parametrów (np. makeSound() oraz makeSound(int volume)). Tutaj decyzja zapada już podczas kompilacji (Compile-time) na podstawie argumentów wpisanych w nawiasie.
________________________________________
Najważniejsze pułapki i zasady architektoniczne
1.	Ograniczenie widoczności przez typ referencji (lewa strona):
o	Jeśli klasa Dog ma swoją własną, dodatkową metodę fetchBall(), której nie ma w klasie Animal, to po zapisie Animal animal1 = new Dog(); nie możesz wywołać animal1.fetchBall().
o	Kompilator zgłosi błąd kompilacji, ponieważ widzi zmienną animal1 wyłącznie przez pryzmat klasy bazowej Animal.
2.	Wyjątek ClassCastException przy nieprawidłowym rzutowaniu w dół (Downcasting):
o	Jeśli spróbujesz ręcznie rzutować animal2 (który na stercie jest kotem Cat) na psa Dog:
Animal animal2 = new Cat();
Dog dog = (Dog) animal2; // BŁĄD W RUNTIME: ClassCastException!

o	Kod skompiluje się (bo Dog dziedziczy po Animal), ale program wybuchnie podczas działania z wyjątkiem ClassCastException. Bezpieczne rzutowanie wymaga wcześniejszego sprawdzenia: if (animal2 instanceof Dog dog) { dog.fetchBall(); }.
3.	Brak polimorfizmu dla pól klasy oraz metod static, private i final:
o	Polimorfizm dynamiczny (wybór wersji z Dog lub Cat w Runtime) działa wyłącznie dla zwykłych metod instancji.
o	Jeśli Animal i Dog mają pole o tej samej nazwie (np. String type = "Animal" i String type = "Dog") lub metodę static, to zapis animal1.type zawsze odczyta wartość z typu referencji po lewej stronie ("Animal"), a nie z obiektu na stercie.

6. Konstruktory w dziedziczeniu: this(...), super(...),super.metoda()
Definicja. W dziedziczeniu obiekt ma dwie części: odziedziczoną i własną. Obie trzeba zainicjalizować, a konstruktor klasy potomnej odpowiada za wywołanie konstruktora klasy bazowej.
Obiekt klasy potomnej składa się w pamięci z dwóch warstw: części odziedziczonej po klasie bazowej (rodzicu) oraz części własnej (dziecka). Konstruktory nie są dziedziczone, dlatego klasa potomna musi zdefiniować własne konstruktory i zagwarantować, że najpierw zainicjalizuje się część bazowa obiektu, a dopiero potem jego pola własne.

Zapis	Znaczenie
‹this(...)›	wywołanie innego konstruktora tej samej klasy
‹super(...)›	wywołanie konstruktora klasy bazowej
‹super.metoda()›	wywołanie implementacji metody z klasy bazowej

Przykład:
// 1. KLASA BAZOWA (Rodzic)
class Animal {
    private final String name;

    // Jedyny konstruktor w Animal – brak pustego konstruktora Animal()
    Animal(String name) { 
        this.name = name; 
    }

    public void makeSound() { 
        System.out.println("Jakiś dźwięk"); 
    }
}

// 2. KLASA POTOMNA (Dziecko)
class Dog extends Animal {
    private final String breed;

    // Konstruktor główny (2 parametry)
    Dog(String name, String breed) {
        super(name);               // 1. Najpierw budujemy część bazową (Animal)
        this.breed = breed;        // 2. Potem ustawiamy własne pole (Dog)
    }

    // Konstruktor pomocniczy (1 parametr) – przeciążony
    Dog(String name) {
        this(name, "nieznana");    // Deleguje pracę do konstruktora głównego tej samej klasy
    }

    @Override
    public void makeSound() {
        super.makeSound();         // Uruchamia oryginalny kod z klasy Animal
        System.out.println("Hau"); // Dokłada własne zachowanie klasy Dog
    }
}

Szczegółowe wyjaśnienie mechanizmów (co dzieje się w pamięci i na stosie wywołań)
1. Rola trzech kluczowych zapisów: this(...), super(...), super.metoda()
•	this(...) – wywołanie innego konstruktora tej samej klasy. Służy do unikania powielania kodu inicjalizującego pola, gdy klasa ma kilka przeciążonych konstruktorów (tzw. Constructor Chaining – łańcuchowanie konstruktorów).
•	super(...) – wywołanie konstruktora klasy bazowej (rodzica). Przekazuje argumenty piętro wyżej, aby zainicjalizować pola zdefiniowane w klasie nadrzędnej (szczególnie ważne, gdy są oznaczone jako private final, jak name w Animal).
•	super.metoda() – wywołanie oryginalnej implementacji metody z klasy bazowej wewnątrz klasy potomnej. Pozwala rozszerzyć działanie metody rodzica zamiast całkowicie je zastępować.
2. Dokładny przebieg wywołania Dog dog = new Dog("Burek"); (sekunda po sekundzie)
Gdy uruchamiasz instrukcję new Dog("Burek"), maszyna wirtualna Javy (JVM) rezerwuje na stercie (Heap) miejsce na pełny obiekt Dog (mieszczący zarówno name, jak i breed), a następnie wykonuje dokładnie 4 kroki:
1.	Wejście do Dog(String name): JVM uruchamia konstruktor jednoargumentowy, przekazując "Burek".
2.	Skok przez this(name, "nieznana"): Pierwsza linijka konstruktora przekierowuje sterowanie do dwuargumentowego konstruktora Dog(String name, String breed) w tej samej klasie, dopisując domyślną wartość "nieznana".
3.	Skok piętro wyżej przez super(name): Pierwsza linijka konstruktora Dog(String, String) przekazuje sterowanie do konstruktora Animal(String name). W tym momencie pole this.name otrzymuje wartość "Burek". Część bazowa obiektu jest gotowa.
4.	Powrót do Dog(String, String) i finalizacja: Sterowanie wraca do konstruktora klasy Dog. Wykonywana jest linijka this.breed = "nieznana". Obiekt na stercie jest w 100% zainicjalizowany i jego referencja zostaje przypisana do zmiennej dog.
Złota zasada kolejności: Inicjalizacja zawsze przebiega z góry na dół hierarchii dziedziczenia – od Object, przez Animal, aż po Dog.
3. Rozszerzanie zachowania przez super.makeSound()
•	Kiedy wywołasz dog.makeSound(), JVM uruchamia nadpisaną metodę w klasie Dog.
•	Instrukcja super.makeSound() wymusza skok do kodu z klasy Animal (wypisuje "Jakiś dźwięk"), po czym program wraca do klasy Dog i wykonuje kolejną linijkę (wypisuje "Hau").
•	Gdybyś wewnątrz Dog.makeSound() napisał samo makeSound() (bez przedrostka super.), metoda wywołałaby samą siebie w nieskończoność, co błyskawicznie zapełniłoby stos wywołań i wyrzuciło błąd StackOverflowError.
________________________________________
Najważniejsze reguły kompilatora i pułapki
1.	Pierwsza linijka konstruktora (brak możliwości użycia this() i super() razem):
o	Wywołanie this(...) lub super(...) musi być absolutnie pierwszą instrukcją wewnątrz konstruktora (w klasycznej składni Javy).
o	Z tego powodu w jednym konstruktorze nie możesz użyć jednocześnie this(...) i super(...) – jedno wyklucza drugie (konstruktor wywołany przez this(...) sam wywoła na końcu super(...)).
2.	Niejawne super() dopisywane przez kompilator:
o	Jeśli w konstruktorze klasy potomnej nie napiszesz ani this(...), ani super(...), kompilator javac automatycznie wstawia w pierwszej linijce bezargumentowe super().
o	Pułapka: Jeśli klasa bazowa (Animal) zdefiniowała własny konstruktor z parametrami (Animal(String name)), to Java nie generuje już dla niej pustego konstruktora Animal(). Wtedy brak ręcznego super(name) w klasie Dog kończy się błędem kompilacji: There is no default constructor available in Animal.
3.	Zakaz wywoływania metod nadpisywalnych wewnątrz konstruktora:
o	Jeśli konstruktor klasy Animal wywoła metodę makeSound(), która jest nadpisana (@Override) w klasie Dog, to dzięki polimorfizmowi JVM uruchomi metodę Dog.makeSound() w kroku 3 – zanim jeszcze wykona się krok 4 (inicjalizacja pól w Dog).
o	Jeśli metoda Dog.makeSound() korzystałaby z pola breed (np. breed.toUpperCase()), pole breed miałoby w tym ułamku sekundy wartość null, co wywołałoby błąd NullPointerException już w trakcie tworzenia obiektu.

7. Abstrakcja: klasy abstrakcyjne i interfejsy
Abstrakcja polega na oddzieleniu tego, co obiekt potrafi zrobić (publiczny zestaw operacji), od tego, jak dokładnie jest to zaimplementowane w środku. Pozwala pisać kod, który operuje na ogólnych pojęciach (np. Vehicle lub PaymentMethod), ukrywając niskopoziomowe szczegóły techniczne wewnątrz konkretnych klas.
(Różnica względem enkapsulacji: Enkapsulacja ukrywa dane/stan przez private, aby chronić je przed zepsuciem; Abstrakcja ukrywa złożoność wykonania metod, aby uprościć korzystanie z kodu i ułatwić jego rozbudowę).
Jak to działa w Javie
Abstrakcję osiąga się głównie na dwa sposoby:
Narzędzie	Rola	Kiedy
Klasa abstrakcyjna (‹abstract class›)	Szablon dla klas ściśle spokrewnionych	wspólne pola i gotowy kod, część zachowań osobno
Interfejs (‹interface›)	Kontrakt: metody, które klasa musi zrealizować	różne, nawet niezwiązane klasy mają umieć to samo

________________________________________
Sposób 1: Klasa abstrakcyjna (abstract class) – wspólny szablon i stan
Klasa abstrakcyjna to niekompletny szablon dla klas ściśle ze sobą spokrewnionych (relacja "JEST"). Łączy w sobie gotowy kod i pola (jak zwykła klasa) z metodami bez ciała, które klasy potomne muszą uzupełnić.
Kod z analizą krok po kroku
// 1. SZABLON BAZOWY (Nie można zrobić: new Vehicle(...))
abstract class Vehicle {

    private final String brand; // Wspólny stan (pole) dla wszystkich pojazdów

    // Konstruktor chroniony – wywoływany tylko przez klasy potomne przez super(...)
    protected Vehicle(String brand) {
        this.brand = brand;
    }

    public String getBrand() {
        return brand;
    }

    // Metoda szablonowa (Template Method) – gotowy algorytm używający metody abstrakcyjnej
    public void describe() {
        System.out.println(brand + ": " + startEngine());
    }

    // Metoda abstrakcyjna – brak ciała { ... }, wymusza implementację w klasach dzieci
    public abstract String startEngine();
}

// 2. KONKRETNA KLASA POTOMNA A
class Car extends Vehicle {
    Car(String brand) {
        super(brand);
    }

    @Override
    public String startEngine() {
        return "przekręcam kluczyk, silnik pracuje";
    }
}

// 3. KONKRETNA KLASA POTOMNA B
class Motorcycle extends Vehicle {
    Motorcycle(String brand) {
        super(brand);
    }

    @Override
    public String startEngine() {
        return "naciskam rozrusznik, silnik ryczy";
    }
}

Szczegółowe wyjaśnienie mechanizmów (Klasa abstrakcyjna)
•	Blokada operatora new: Instrukcja new Vehicle("X") kończy się błędem kompilacji (Vehicle is abstract; cannot be instantiated), ponieważ klasa jest niekompletna (brakuje jej kodu metody startEngine).
•	Sens konstruktora w klasie abstrakcyjnej: Mimo że nie zrobisz new Vehicle(), konstruktor jest potrzebny – uruchamia się automatycznie przez super(brand) podczas tworzenia new Car("Toyota"), aby zainicjalizować prywatne pole brand.
•	Współpraca metod (Wzorzec Template Method): Metoda describe() zawiera gotowy kod napisany tylko raz w klasie bazowej. Wywołuje ona w środku metodę startEngine(). W trakcie działania programu (Runtime) JVM za pomocą polimorfizmu uruchomi wersję startEngine() z klasy Car lub Motorcycle.
•	Reguły kompilatora dla abstract:
1.	Jeśli klasa zawiera choć jedną metodę abstract, cała klasa musi być oznaczona jako abstract.
2.	Klasa dziedzicząca (extends) po klasie abstrakcyjnej musi nadpisać (@Override) wszystkie jej metody abstrakcyjne, albo sama musi zostać oznaczona jako abstract.
3.	Metoda abstrakcyjna nie może być private, final ani static (te modyfikatory uniemożliwiają nadpisanie metody w klasie potomnej).
________________________________________
Sposób 2: Interfejs (interface) – czysty kontrakt
Interfejs definiuje zestaw umiejętności (kontrakt), który mogą realizować zupełnie niezwiązane ze sobą klasy (np. CardPayment, BlikPayment, CryptoPayment). Interfejs nie przechowuje stanu obiektu (nie ma zwykłych pól instancji ani konstruktorów).
Kod z analizą krok po kroku
// 1. KONTRAKT (Mówi CO trzeba umieć, nie mówi JAK)
public interface PaymentMethod {

    void pay(double amount); // Domyślnie jest to: public abstract void pay(double amount);

    // Metoda domyślna (od Javy 8) – gotowa implementacja w interfejsie
    default void payAll(double... amounts) {
        for (double amount : amounts) {
            pay(amount);
        }
    }
}

// 2. IMPLEMENTACJA A (Zobowiązuje się spełnić kontrakt)
public class CardPayment implements PaymentMethod {

    @Override
    public void pay(double amount) {
        connectToBank();
        authorizeCard();
        System.out.println("Płacę kartą: " + amount);
    }

    // Prywatne metody pomocnicze – ukryte szczegóły wykonania (abstrakcja + enkapsulacja)
    private void connectToBank() { /* połączenie z bankiem */ }
    private void authorizeCard() { /* weryfikacja karty */ }
}

// 3. KLASA KORZYSTAJĄCA Z KONTRAKTU
public class CheckoutService {
    private final PaymentMethod paymentMethod;

    // Zależność od abstrakcji (interfejsu), a nie od konkretnej klasy
    public CheckoutService(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public void checkout(double amount) {
        paymentMethod.pay(amount);
    }
}

Szczegółowe wyjaśnienie mechanizmów (Interfejs)
•	Wielokrotna implementacja (implements): W Javie klasa może dziedziczyć tylko po jednej klasie (extends), ale może implementować dowolnie wiele interfejsów jednocześnie: class ExpressDelivery extends BaseDelivery implements PaymentMethod, Trackable. To daje ogromną elastyczność w projektowaniu systemu.
•	Domyślne modyfikatory w interfejsie:
o	Każda zwykła metoda jest automatycznie public abstract – dlatego w klasie implementującej musisz napisać przed nią public (nie możesz zawęzić widoczności).
o	Każde pole zadeklarowane w interfejsie (np. int MAX_AMOUNT = 1000;) jest automatycznie stałą public static final (należy do interfejsu, a nie do konkretnego obiektu).
•	Metody default, static i private (Java 8+ / 9+):
o	default pozwala dopisać nową metodę z gotowym ciałem do istniejącego interfejsu bez psucia dziesiątek klas, które ten interfejs już implementują (np. metoda stream() w interfejsie Collection dodana w Javie 8).
o	private w interfejsie pozwala wydzielić wspólny fragment kodu dla kilku metod default, bez wystawiania go na zewnątrz.
•	Interfejsy w standardowej Javie i Springu: Zapis List<String> names = new ArrayList<>(); to czysta abstrakcja – zmienna ma typ interfejsu List, dzięki czemu w jednej linijce możesz podmienić implementację na new LinkedList<>() bez zmiany reszty programu. Dokładnie tak samo działa wstrzykiwanie zależności w Springu (private final StockRepository repository;).
________________________________________
Zestawienie porównawcze: Klasa abstrakcyjna vs Interfejs
Cecha	Klasa abstrakcyjna (abstract class)	Interfejs (interface)
Główne zastosowanie	Wspólny szablon i kod dla klas ściśle spokrewnionych (relacja JEST).	Kontrakt umiejętności dla dowolnych klas (nawet niezwiązanych ze sobą).
Wielokrotność	Klasa może dziedziczyć tylko po jednej klasie (extends).	Klasa może implementować wiele interfejsów (implements A, B).
Pola (Stan obiektu)	Może posiadać zwykłe pola instancji (private, protected, mutowalne).	Brak pól instancji – wyłącznie stałe (public static final).
Konstruktory	Posiada konstruktory (wywoływane przez super(...)).	Nie posiada konstruktorów.
Modyfikatory metod	public, protected, default (package-private), private.	Domyślnie public (plus metody default, static i private).
________________________________________
Najważniejsze pułapki i zasady architektoniczne
1.	Konflikt dwóch metod default (Diamond Problem w interfejsach):
o	Jeśli klasa implementuje dwa interfejsy (implements InterfaceA, InterfaceB) i oba posiadają metodę default void log() o identycznej sygnaturze, kompilator zatrzyma budowanie projektu z błędem kompilacji.
o	Rozwiązanie: Klasa musi sama nadpisać metodę log() i jawnie wskazać, z której wersji chce skorzystać (np. InterfaceA.super.log();) lub napisać własną logikę.
2.	Zasada Odwrócenia Zależności (Dependency Inversion Principle):
o	W nowoczesnej Javie i Springu zawsze staraj się opierać pola, parametry metod i konstruktory na interfejsach (List, Map, PaymentMethod, StockRepository), a nie na konkretnych klasach (ArrayList, HashMap, CardPayment). Dzięki temu kod jest luźno powiązany i gotowy na zmiany wymagań.

8. Interfejs czy klasa abstrakcyjna?
Zarówno interfejs (interface), jak i klasa abstrakcyjna (abstract class) służą do definiowania abstrakcji, ale mają inne zadanie w strukturze kodu. Wybór między nimi decyduje o tym, czy klasy w Twoim projekcie będą powiązane wspólną bazą danych i stanem, czy jedynie wspólnym zestawem metod do wykonania.
Cecha	Interfejs	Klasa abstrakcyjna
Stan (pola instancyjne)	nie (tylko stałe)	tak
Konstruktory	nie	tak
Ile można użyć naraz	wiele interfejsów	jedną klasę
Rodzaj relacji	„potrafi" (kontrakt)	„jest rodzajem" (wspólna baza)

Kiedy wybrać które rozwiązanie?
•	Wybierz klasę abstrakcyjną (abstract class), gdy:
o	Tworzysz grupę klas ściśle ze sobą spokrewnionych (relacja "JEST" – np. Car i Motorcycle to rodzaje Vehicle).
o	Klasy te muszą współdzielić wspólne pola (stan obiektu) oraz gotowy kod pomocniczy (np. metody protected), z którego będą korzystać wszystkie klasy potomne.
•	Wybierz interfejs (interface), gdy:
o	Chcesz narzucić wspólne zachowanie klasom, które nie mają ze sobą nic wspólnego (np. Invoice i StockReport potrafią być Exportable).
o	Nie chcesz blokować klasie jedynego miejsca na dziedziczenie (extends), bo w Javie można implementować dowolnie wiele interfejsów naraz.
•	Zasada startowa: W razie wątpliwości zawsze zaczynaj od interfejsu. Jest lżejszy, nie wymusza dziedziczenia i w każdej chwili można go połączyć z klasą abstrakcyjną (klasa abstrakcyjna może implementować interfejs i dostarczać część wspólnego kodu dla klas potomnych).
Praktyka w Spring Boot: Czy tworzyć interfejs dla każdego serwisu (StockService vs StockServiceImpl)?
W starszych projektach w Javie często spotyka się parę dwóch plików zamiast jednego:
1.	Interfejs StockService.java (same nazwy metod, bez kodu).
2.	Klasę StockServiceImpl.java (Impl to skrót od Implementation), w której znajduje się właściwy kod.
•	Kiedy to zbędne: Jeśli serwis realizuje logikę biznesową aplikacji i w całym systemie istnieje tylko jedna jego wersja działania, tworzenie osobnego interfejsu jest zbędne – przy każdej zmianie parametrów metody musisz edytować dwa pliki zamiast jednego. W nowoczesnym Spring Boot piszesz wtedy samą klasę @Service.
•	Kiedy interfejs się opłaca: Tylko wtedy, gdy realnie masz (lub planujesz) kilka różnych wersji wykonania tego samego mechanizmu (np. interfejs StockDataProvider, a pod nim dwie klasy: YahooFinanceProvider oraz BloombergProvider, które łatwo podmienić) oraz przy repozytoriach Spring Data (JpaRepository).
8. Dziedziczenie a kompozycja
Dziedziczenie i kompozycja to dwa mechanizmy pozwalające ponownie wykorzystywać kod napisany w innych klasach. Podstawowa zasada projektowania w Javie i Springu brzmi: preferuj kompozycję nad dziedziczeniem (Favor composition over inheritance).
Różnica w modelowaniu relacji
•	Dziedziczenie (extends) – relacja „jest rodzajem” (IS-A): Klasa potomna jest wyspecjalizowaną wersją klasy bazowej (np. Dog jest Animal, Manager jest Employee). Tworzy najmocniejsze możliwe powiązanie (Tight Coupling) – każda zmiana w klasie rodzica wpływa bezpośrednio na wszystkie klasy potomne.
•	Kompozycja (pole + konstruktor) – relacja „posiada” (HAS-A): Klasa nie dziedziczy po innej klasie, tylko przechowuje jej obiekt w prywatnym polu (private final) i zleca jej wykonanie konkretnego zadania (delegacja).
Przykład: silnik w samochodzie.
// 1. Interfejs określający część składową
interface Engine {
    void start();
}

class PetrolEngine implements Engine {
    @Override
    public void start() { System.out.println("Silnik benzynowy: start"); }
}

class ElectricEngine implements Engine {
    @Override
    public void start() { System.out.println("Silnik elektryczny: start"); }
}

// 2. ZŁE PODEJŚCIE (Dziedziczenie użyte tylko do "pożyczenia" metody start)
// BŁĄD LOGICZNY: Samochód NIE JEST silnikiem!
class BadCar extends PetrolEngine {
    void startCar() {
        start(); // Samochód na stałe zabetonowany z silnikiem benzynowym
    }
}

// 3. DOBRE PODEJŚCIE (Kompozycja + Wstrzykiwanie przez konstruktor)
// POPRAWNIE: Samochód POSIADA silnik
class Car {

    private final Engine engine; // Pole przechowujące zależność

    Car(Engine engine) {
        this.engine = engine;    // Silnik dostarczony z zewnątrz
    }

    void startCar() {
        engine.start();          // Delegacja zadania do obiektu w polu
    }
}

Szczegółowe wyjaśnienie mechanizmów (co dzieje się w pamięci i podczas działania)
1.	Rozbicie Car petrolCar = new Car(new PetrolEngine());:
o	Najpierw na stercie (Heap) tworzony jest niezależny obiekt PetrolEngine.
o	Następnie tworzony jest obiekt Car, a jego prywatne pole this.engine otrzymuje referencję (adres w pamięci) do tego silnika.
o	Gdy wywołujesz petrolCar.startCar(), obiekt Car nie wykonuje operacji sam, tylko deleguje ją do obiektu wskazywanego przez pole engine (engine.start()).
2.	Elastyczność w trakcie działania programu (Runtime):
o	Ta sama klasa Car obsłuży zarówno new PetrolEngine(), jak i new ElectricEngine() bez konieczności tworzenia osobnych klas PetrolCar i ElectricCar. W dziedziczeniu (extends) nie da się zmienić klasy bazowej obiektu po jego utworzeniu.
3.	Fundament Spring Framework:
o	Cała architektura warstwowa w Spring Boot (Controller → Service → Repository) to czysta kompozycja.
o	StockService posiada StockRepository (nigdy nie piszemy class StockService extends OracleStockRepository), dzięki czemu Spring może wstrzyknąć repozytorium przez konstruktor, a w testach jednostkowych można łatwo podstawić tam fałszywą implementację.

9. Typowe błędy w programowaniu obiektowym
Błąd	Przyczyna techniczna	Rozwiązanie
Pola public lub private + setter bez walidacji	Brak ochrony spójności danych (pseudo-enkapsulacja) – każda klasa z zewnątrz może wpisać błędną wartość (np. null lub -100).	Ukryj pola (private), usuń ślepe settery i wystawiaj metody pilnujące reguł (np. deposit(), updatePrice()) z walidacją.
Getter zwraca wewnętrzną listę (return this.items;)	Wyciek referencji ze sterty JVM – kod z zewnątrz może zrobić obiekt.getItems().clear() i wyczyścić prywatne pole.	Zwracaj kopię lub widok niemodyfikowalny: return List.copyOf(this.items); albo Collections.unmodifiableList(...).
Cichy if zamiast wyjątku przy błędzie	Program ignoruje niepoprawną operację, a wywołujący nie wie, że operacja się nie udała (ukryte błędy w danych).	Rzucaj wyjątek z jasnym komunikatem: IllegalArgumentException (zły argument) lub IllegalStateException (zły stan obiektu).
Nadpisanie „nie działa” po literówce	Brak adnotacji @Override – kompilator traktuje metodę z literówką jako zupełnie nową, niezależną metodę.	Zawsze dodawaj @Override nad nadpisywaną metodą – kompilator natychmiast wykryje literówkę.
equals(Customer c) zamiast equals(Object o)	Zamiast nadpisać metodę z klasy Object, tworzysz metodę przeciążoną (overloading). Kolekcje (List, Set) ją zignorują.	Używaj dokładnej sygnatury z klasy Object: @Override public boolean equals(Object o).
new na klasie abstrakcyjnej lub interfejsie	Klasa abstrakcyjna i interfejs to niekompletne szablony bez pełnego kodu – nie da się utworzyć ich instancji.	Twórz obiekty konkretnych klas potomnych/implementujących (np. Payment p = new CardPayment();).
Wyjątek ClassCastException w Runtime	Ręczne rzutowanie w dół (downcasting) na typ, którym obiekt na stercie w rzeczywistości nie jest.	Unikaj rzutowania w dół lub sprawdzaj typ przed rzutowaniem: if (animal instanceof Dog dog) { ... }.
Brak pasującego konstruktora w klasie potomnej	Klasa bazowa zdefiniowała konstruktor z parametrami (więc nie ma domyślnego pustego super()).	W pierwszej linijce konstruktora dziecka jawnie wywołaj konstruktor rodzica: super(...).
Oczekiwanie polimorfizmu dla pól i static	Polimorfizm dynamiczny (Runtime) działa wyłącznie dla zwykłych metod instancji. Pola i static wiązane są na etapie kompilacji.	Nie nadpisuj nazw pól ani metod static w hierarchii; dostęp do danych realizuj przez metody instancyjne (gettery).
Dziedziczenie tylko dla „pożyczenia” kodu	Użycie extends bez relacji „jest rodzajem” (IS-A) – np. Car extends Engine – betonuje klasy na sztywno.	Użyj kompozycji: przekaż obiekt jako pole private final w konstruktorze (Car posiada Engine).
Klasa abstrakcyjna dla niespokrewnionych klas	Użycie abstract class zużywa jedyne miejsce na dziedziczenie (extends) i sztucznie wiąże niezwiązane klasy.	Użyj interfejsu (interface) – klasa może implementować wiele interfejsów jednocześnie.
Wywołanie metody nadpisywalnej w konstruktorze	Metoda z klasy potomnej uruchomi się w trakcie działania konstruktora rodzica, zanim pola dziecka zostaną zainicjalizowane (null/0).	W konstruktorach wywołuj wyłącznie metody private lub final (których nie da się nadpisać).
________________________________________
10. Podsumowanie rozdziału
Słowniczek kluczowych pojęć
Pojęcie	Znaczenie techniczne
extends / implements	Dziedziczenie po jednej klasie bazowej / implementowanie jednego lub wielu interfejsów.
@Override	Adnotacja informująca kompilator, że metoda nadpisuje metodę z klasy nadrzędnej lub interfejsu.
Overriding / Overloading	Nadpisanie odziedziczonej metody (decyzja w Runtime) / przeciążenie nazwy metody innymi parametrami (decyzja w Compile-time).
Dynamic dispatch	Mechanizm JVM wybierający w trakcie działania programu wersję metody na podstawie rzeczywistego obiektu na stercie (Heap).
super / this	Odwołanie do klasy bazowej lub jej konstruktora (super(...)) / odwołanie do bieżącego obiektu lub innego konstruktora tej samej klasy (this(...)).
abstract	Oznaczenie klasy (nie można zrobić new) lub metody bez ciała (musi zostać zaimplementowana w klasie potomnej).
Upcasting / Downcasting	Rzutowanie w górę hierarchii do typu ogólniejszego (niejawne, zawsze bezpieczne) / rzutowanie w dół do typu szczegółowego (jawne, ryzyko ClassCastException).
Kompozycja	Budowanie klasy poprzez przechowywanie obiektów innych klas w polach (private final) i delegowanie im zadań (relacja HAS-A).
________________________________________
10 najważniejszych zasad do zapamiętania
1.	Enkapsulacja: Pola oznaczaj jako private, a dostęp wystawiaj przez metody pilnujące reguł biznesowych. Setter bez walidacji to pseudo-enkapsulacja.
2.	Walidacja stanu: Sprawdzaj poprawność danych w konstruktorze i metodach modyfikujących. Błędy zgłaszaj wyjątkami: IllegalArgumentException (zły argument) lub IllegalStateException (niedozwolony stan obiektu).
3.	Ochrona przed wyciekiem: Getter zwracający mutowalny obiekt (np. List) pozwala obejść reguły klasy. Zwracaj kopie (List.copyOf(...)), a dla obiektów czysto danych używaj niemutowalnych klas record.
4.	Dziedziczenie (extends): Wyraża relację „jest rodzajem” (IS-A). Klasa dziedziczy tylko po jednej klasie, a konstruktorów nie dziedziczy.
5.	Overriding vs Overloading: Overriding zmienia zachowanie odziedziczonej metody (zawsze z @Override) i jest wybierany w czasie działania programu (Runtime). Overloading to metody o tej samej nazwie i różnych parametrach, wybierane w czasie kompilacji.
6.	Polimorfizm: Typ zmiennej referencyjnej (lewa strona) decyduje, jakie metody wolno wywołać, a rzeczywisty obiekt na stercie (prawa strona) decyduje, która wersja metody się wykona. Pola i static nie są polimorficzne.
7.	Bezpieczny downcasting: Rzutowanie w dół niesie ryzyko ClassCastException
– zawsze poprzedzaj je sprawdzeniem instanceof.
8.	Kolejność konstruktorów: Konstruktor klasy potomnej zawsze jako pierwszą instrukcję wywołuje konstruktor klasy bazowej (super(...)) lub inny własny konstruktor (this(...)).
9.	Abstrakcja: Klasa abstrakcyjna to szablon dla klas ściśle spokrewnionych (wspólny stan i kod), a interfejs to kontrakt umiejętności dla dowolnych klas (można implementować wiele naraz).
10.	Kompozycja nad dziedziczeniem: Zależności przekazuj przez konstruktor i typuj je interfejsami. To fundament luźnego powiązania i wstrzykiwania zależności (DI) w Spring Framework.
________________________________________
Odpowiedzi na pytania kontrolne
1.	Co to jest enkapsulacja i na czym polegają jej dwa kroki? Czym jest niezmiennik?
Enkapsulacja to ukrycie wewnętrznego stanu obiektu przed bezpośrednim dostępem z zewnątrz. Dwa kroki to: (1) oznaczenie pól jako private oraz (2) wystawienie metod public kontrolujących odczyt i zmianę tych pól. Niezmiennik (invariant) to reguła biznesowa, która musi być spełniona przez cały czas życia obiektu (np. saldo konta nigdy nie spada poniżej zera).
2.	Dlaczego private pole z publicznym setBalance(double) bez walidacji nie daje prawdziwej enkapsulacji?
Ponieważ taki setter pozwala dowolnej klasie wpisać w pole błędną wartość (np. liczbę ujemną lub NaN), niszcząc niezmiennik obiektu. Ukrywa tylko nazwę pola, ale nie chroni logiki biznesowej.
3.	Jak getter może wyciec stan obiektu mimo private final? Jak to naprawić?
Modyfikator final blokuje tylko zmianę samej referencji (adresu w pamięci), ale nie blokuje modyfikacji zawartości obiektu (np. ArrayList). Gdy getter zwraca return this.list;, kod z zewnątrz może zrobić obiekt.getList().clear(). Naprawia się to przez zwrócenie kopii niemodyfikowalnej: return List.copyOf(this.list);.
4.	Czym różni się IllegalArgumentException od IllegalStateException?
IllegalArgumentException oznacza, że parametr przekazany do metody jest niepoprawny (np. ujemna kwota wpłaty). IllegalStateException oznacza, że argument jest poprawny, ale obiekt znajduje się w stanie uniemożliwiającym wykonanie operacji (np. próba wysyłki już anulowanego zamówienia).
5.	Co dziedziczy klasa potomna? Dlaczego pole private klasy bazowej jest w obiekcie, a mimo to niedostępne?
Klasa potomna dziedziczy wszystkie nieprywatne pola i metody (public, protected, pakietowe). Nie dziedziczy konstruktorów ani elementów private. Pole private rodzica fizycznie znajduje się w pamięci obiektu dziecka na stercie JVM (bo jest potrzebne metodom rodzica), ale kompilator blokuje bezpośredni dostęp do niego w kodzie dziecka, aby chronić enkapsulację klasy bazowej.
6.	Czym różni się overriding od overloadingu? Kiedy wybierana jest wersja metody w każdym z nich?
Overriding to nadpisanie metody z klasy bazowej/interfejsu (identyczna sygnatura) – wersję wybiera JVM w czasie działania programu (Runtime). Overloading to przeciążenie nazwy metody w tej samej klasie innymi parametrami – wersję wybiera kompilator w czasie kompilacji (Compile-time).
7.	Do czego służy @Override i co się stanie przy literówce w nazwie metody?
Informuje kompilator o zamiarze nadpisania metody z typu nadrzędnego. Przy literówce w nazwie kompilator zgłosi błąd i zatrzyma kompilację, chroniąc przed utworzeniem nowej, niepowiązanej metody.
8.	Co wypisze Animal a = new Dog(); a.makeSound();, jeśli Dog nadpisuje metodę? Kto i kiedy wybiera wersję?
Wypisze dźwięk z klasy Dog (np. "Hau"). Decyzję podejmuje JVM w trakcie działania programu (Runtime) (mechanizm dynamic dispatch), sprawdzając rzeczywisty typ obiektu na stercie (Dog), a nie typ referencji (Animal).
9.	Dlaczego animal.wagTail() się nie skompiluje przy zmiennej typu Animal? Jak to bezpiecznie naprawić?
Kompilator sprawdza dostępność metod wyłącznie w typie referencji (Animal), gdzie metoda wagTail() nie istnieje. Bezpieczna naprawa to sprawdzenie typu przed rzutowaniem: if (animal instanceof Dog dog) { dog.wagTail(); }.
10.	Co robi super(name) i dlaczego musi być pierwszą instrukcją konstruktora?
Wywołuje konstruktor klasy bazowej, aby zainicjalizować jej pola. Musi być pierwszą instrukcją, ponieważ część bazowa obiektu musi być w pełni gotowa, zanim kod konstruktora klasy potomnej zacznie się do niej odwoływać.
11.	Dlaczego w Vehicle metoda describe() może wywołać startEngine(), skoro ta nie ma ciała?
Ponieważ Vehicle jest klasą abstrakcyjną (abstract) i nie można utworzyć jej instancji przez new. Metodę describe() wywołasz wyłącznie na obiekcie konkretnej klasy potomnej (np. Car), która musi mieć zaimplementowane ciało metody startEngine().
12.	Podaj trzy różnice między interfejsem a klasą abstrakcyjną i powiedz, kiedy wybierzesz które.
(1) Klasa abstrakcyjna może mieć pola instancji (stan), interfejs tylko stałe; (2) klasa abstrakcyjna ma konstruktory, interfejs nie; (3) można implementować wiele interfejsów, ale dziedziczyć tylko po jednej klasie. Klasę abstrakcyjną wybierasz dla spokrewnionych klas ze wspólnym stanem/kodem; interfejs jako kontrakt umiejętności dla dowolnych klas.
13.	Dlaczego CheckoutService nie zmienia się po dodaniu nowego sposobu płatności?
Ponieważ zależy wyłącznie od interfejsu PaymentMethod (przekazanego przez konstruktor), a nie od konkretnych klas płatności. Nowa klasa implementująca PaymentMethod spełnia ten sam kontrakt i jest obsługiwana polimorficznie bez edycji serwisu.
14.	Dlaczego Car extends Engine jest błędnym projektem? Jak powinna wyglądać zależność?
Dziedziczenie oznacza relację „jest rodzajem” (IS-A), a samochód nie jest silnikiem – posiada go (HAS-A). Prawidłowa zależność to kompozycja: pole private final Engine engine; w klasie Car oraz przekazanie silnika przez konstruktor.
15.	Dlaczego w Springu wstrzykujemy interfejs CustomerRepository, a nie OracleCustomerRepository?
Zapewnia to luźne powiązanie (możliwość zmiany bazy danych bez edycji serwisu), ułatwia testy jednostkowe (podstawienie mocka w konstruktorze) oraz pozwala Spring Data JPA automatycznie wygenerować implementację repozytorium podczas startu aplikacji.


SEKCJA 5.1 - Typy proste i referencyjne, klasy opakowujące
5.1. Typy proste i referencyjne, klasy opakowujące (Wrappers)
Rola w języku: Java jest językiem statycznie typowanym – każda zmienna musi mieć z góry określony typ znany kompilatorowi (javac) jeszcze przed uruchomieniem programu. Pozwala to wykryć błędy niezgodności danych na etapie kompilacji (np. próbę wpisania tekstu do liczby) oraz decyduje o tym, gdzie i jak dane są zapisywane w pamięci maszyny wirtualnej Javy (JVM).
________________________________________
1. Dwa światy w pamięci JVM: Typy proste vs Typy referencyjne
Cecha	Typy proste (Primitive Types)	Typy referencyjne (Reference Types)
Co siedzi w zmiennej	Bezpośrednia wartość (np. liczba 5, znak 'A').	Adres (referencja / wskaźnik) do prawdziwego obiektu.
Gdzie leży w pamięci	Bezpośrednio na stosie (Stack) w ramce metody (lub wewnątrz obiektu).	Zmienna na stosie (Stack), ale sam obiekt leży na stercie (Heap).
Wartość null	Niemożliwa (zmienna musi mieć zawsze jakąś wartość).	Dozwolona (null oznacza pusty adres – brak obiektu na stercie).
Metody	Brak (nie wywołasz 5.toString()).	Posiadają metody i pola (np. text.length(), stock.getPrice()).
Zapis w kodzie	Zawsze z małej litery (8 typów wbudowanych w język).	Z wielkiej litery (klasy, interfejsy, rekordy, tablice).

Zestawienie typów prostych w Javie (8 typów)
•	Liczby całkowite: byte (1 bajt), short (2 bajty), int (4 bajty – domyślny typ dla liczb całkowitych, np. int quantity = 5;), long (8 bajtów – duże liczby i klucze główne @Id w bazach danych, wymaga sufiksu L, np. long id = 42L;).
•	Liczby zmiennoprzecinkowe: float (4 bajty, sufiks f), double (8 bajtów – domyślny typ ułamkowy, np. double rate = 0.15;). (Uwaga: do pieniędzy w Javie nigdy nie używamy double ani float z powodu błędów zaokrągleń binarnych – stosujemy klasę BigDecimal).
•	Logiczny i znakowy: boolean (true lub false), char (pojedynczy znak w pojedynczych apostrofach, np. char initial = 'A';).
________________________________________
2. Klasy opakowujące (Wrapper Classes), Autoboxing i Unboxing
Ponieważ typy proste (int, long, double, boolean) nie są obiektami, nie można ich włożyć do kolekcji generycznych (np. List<int> nie skompiluje się) ani przypisać im wartości null (co jest niezbędne np. w encjach bazodanowych, gdy rekord nie ma jeszcze nadanego id).
Rozwiązaniem są klasy opakowujące (Wrappers) – zwykłe klasy reprezentujące typy proste jako pełnoprawne obiekty na stercie JVM:
•	int ➡ Integer
•	long ➡ Long
•	double ➡ Double
•	boolean ➡ Boolean
•	char ➡ Character (oraz Byte, Short, Float).
Kod z analizą krok po kroku (Co robi kompilator w tle)
// 1. Typ prosty vs Typ referencyjny
int primitiveCount = 3;                 // Wartość 3 zapisana bezpośrednio na stosie (Stack)
String productName = "Keyboard";        // Na stosie leży adres; obiekt "Keyboard" leży na stercie (Heap)

// 2. AUTOBOXING (Automatyczne pakowanie: typ prosty -> obiekt Wrapper)
Integer boxedCount = primitiveCount;    // Kompilator zamienia to w tle na: Integer.valueOf(primitiveCount)

// 3. UNBOXING (Automatyczne rozpakowanie: obiekt Wrapper -> typ prosty)
int unboxedCount = boxedCount;          // Kompilator zamienia to w tle na: boxedCount.intValue()

// 4. Kolekcje generyczne – wymagają wyłącznie typów referencyjnych (Wrapperów)
List<Integer> prices = List.of(10, 20); // Liczby 10 i 20 są automatycznie pakowane przez autoboxing

// 5. PUŁAPKA: Unboxing wartości null
Integer emptyValue = null;              // Poprawne – referencja może wskazywać na null
int crash = emptyValue;                 // BŁĄD W RUNTIME: NullPointerException!

Szczegółowe wyjaśnienie mechanizmów (co dzieje się w pamięci)
1.	Autoboxing (Integer boxed = count;): Programista nie musi ręcznie tworzyć obiektu. Kompilator javac podczas kompilacji dopisuje wywołanie fabrycznej metody Integer.valueOf(count), która tworzy (lub pobiera z pamięci podręcznej) obiekt Integer na stercie (Heap).
2.	Unboxing (int again = boxed;): Kiedy przypisujesz obiekt Integer do zmiennej typu prostego int, kompilator wstawia wywołanie metody boxed.intValue(), która wchodzi na stertę i wyciąga surową liczbę z wnętrza obiektu.
3.	Skąd bierze się NullPointerException w linijce 5? Skoro w tle wykonywany jest kod emptyValue.intValue(), a zmienna emptyValue ma wartość null (nie wskazuje na żaden obiekt w pamięci), próba wywołania metody .intValue() na null natychmiast rzuca wyjątek NullPointerException.
________________________________________
Najważniejsze pułapki i zasady praktyczne
1.	Encje JPA / Spring Boot (Long zamiast long):
o	W klasach @Entity (np. Stock) klucz główny @Id zawsze deklarujemy jako typ referencyjny private Long id;, a nie typ prosty long.
o	Dlaczego: Nowo utworzony obiekt przed zapisem do bazy nie ma jeszcze numeru id – jego wartość musi wynosić null, żeby Hibernate wiedział, że ma wykonać INSERT (dodanie nowego rekordu), a nie UPDATE. Typ prosty long przyjąłby domyślnie wartość 0.
2.	Porównywanie obiektów Wrapperów (== vs .equals()):
o	Typy proste porównujemy znakiem == (porównuje wartości, np. 5 == 5 to true).
o	Obiekty Wrapperów (Integer, Long) porównujemy zawsze metodą .equals() (np. a.equals(b)). Operator == porównuje adresy w pamięci RAM! (Pułapka rekrutacyjna: Java przechowuje w cache liczby Integer z zakresu od -128 do 127, więc dla 100 == 100 zwróci true, ale dla 200 == 200 zwróci false, bo na stercie powstaną dwa różne obiekty).
3.	Wydajność w pętlach (Unikaj niepotrzebnego autoboxingu):
o	Sumowanie milionów liczb w zmiennej Long sum = 0L; (zamiast long sum = 0L;) w pętli powoduje, że przy każdym obrocie pętli Java rozpakowuje obiekt, dodaje liczbę i tworzy na stercie nowy obiekt Long, co drastycznie spowalnia program i obciąża Garbage Collector.

SEKCJA 5.2 - String, porównywanie i hashCode
5.2. String, porównywanie (== vs equals) i hashCode
Rola w języku: Klasa String w Javie nie jest typem prostym, lecz pełnoprawnym obiektem o specjalnych właściwościach – jest niemodyfikowalna (immutable) i posiada dedykowany obszar pamięci (String Pool). Prawidłowe rozumienie jej działania oraz kontraktu equals() i hashCode() jest kluczowe dla wydajności aplikacji oraz poprawnego działania kolekcji (HashMap, HashSet).
________________________________________
1. Niemodyfikowalność (Immutability) klasy String i String Pool
Obiekt niemodyfikowalny (immutable) to taki, którego wewnętrznego stanu (tablicy bajtów z literami) nie da się zmienić po jego utworzeniu na stercie JVM. Każda metoda, która pozornie modyfikuje napis (np. toUpperCase(), replace(), concat()), w rzeczywistości tworzy w pamięci nowy obiekt String, a stary pozostawia nietknięty.
Kod z analizą krok po kroku (Pamięć JVM i String Pool)
// 1. Niemodyfikowalność (Immutability)
String original = "Ada";
String upper = original.toUpperCase(); 

System.out.println(original); // Wypisze: Ada (stary obiekt na stercie nie uległ zmianie)
System.out.println(upper);    // Wypisze: ADA (powstał zupełnie nowy obiekt na stercie)

// 2. String Pool vs operator 'new'
String s1 = "Java";             // Trafia do String Pool (pamięć współdzielona na stercie)
String s2 = "Java";             // JVM znajduje "Java" w String Pool i zwraca ten sam adres!
String s3 = new String("Java"); // Operator 'new' wymusza utworzenie nowego obiektu poza String Pool

System.out.println(s1 == s2);      // true  (ten sam adres w String Pool)
System.out.println(s1 == s3);      // false (różne adresy w pamięci RAM)
System.out.println(s1.equals(s3)); // true  (identyczna zawartość znaków)

Szczegółowe wyjaśnienie mechanizmów (co dzieje się w pamięci)
•	String Pool (Pula napisów): Ponieważ String jest najczęściej używanym obiektem w aplikacjach, JVM wydziela na stercie (Heap) specjalny obszar zwany String Pool. Gdy tworzysz napis w cudzysłowie (String s1 = "Java";), JVM sprawdza, czy taki tekst już tam istnieje. Jeśli tak (s2), nie tworzy kopii, tylko podpina obie zmienne pod ten sam adres w pamięci. Jest to bezpieczne wyłącznie dlatego, że String jest immutable (zmiana s1 nie zepsuje nagle napisu w s2).
•	final referencji vs immutable obiektu (częsty błąd myślowy):
o	final String text = "Ada"; oznacza, że zmiennej text nie można przypisać innego obiektu (text = "Jan" da błąd kompilacji).
o	immutable oznacza, że sam obiekt w pamięci RAM nie ma metod pozwalających zmienić jego zawartość. (Np. final List<String> list = new ArrayList<>(); ma final na referencji, ale obiekt listy jest mutowalny – można robić list.add("x")).
________________________________________
2. Porównywanie: Operator == a metoda .equals()
Mechanizm	Co dokładnie porównuje?	Kiedy używać?
Operator ==	Wartości bitowe na stosie (Stack): dla typów prostych (int, boolean) porównuje liczby/wartości; dla obiektów porównuje adresy w pamięci RAM (czy obie zmienne wskazują na dokładnie ten sam obiekt na stercie).	Wyłącznie dla typów prostych (a == b), typów wyliczeniowych enum oraz sprawdzania obj == null.
Metoda .equals()	Równość logiczną (treść obiektu) zdefiniowaną przez programistę wewnątrz klasy (np. porównuje litera po literze w String lub pole id/email w Customer).	Zawsze dla obiektów (String, Integer, BigDecimal, własne klasy domenowe).
(Uwaga: Jeśli stworzysz własną klasę Customer i nie nadpiszesz w niej metody equals(), odziedziczy ona domyślną wersję z klasy java.lang.Object, która pod spodem używa operatora == – czyli porównuje adresy w pamięci).
________________________________________
3. Kontrakt equals() i hashCode()
Metoda hashCode() zwraca liczbę całkowitą (int), będącą liczbowym skrótem (identyfikatorem "kubełka" / bucket) obiektu. Jest niezbędna do błyskawicznego działania kolekcji opartych na tablicach mieszających, takich jak HashMap oraz HashSet.
Żelazny kontrakt w Javie (3 zasady)
1.	Spójność: Dopóki pola obiektu używane w equals() nie ulegną zmianie, wielokrotne wywołanie hashCode() musi zawsze zwracać tę samą liczbę int.
2.	Równość oznacza ten sam hash: Jeśli a.equals(b) == true, to musi zachodzić a.hashCode() == b.hashCode().
3.	Kolizje są dopuszczalne: Jeśli a.hashCode() == b.hashCode(), obiekty nie muszą być równe (a.equals(b) może zwrócić false – tzw. kolizja hashy). Wtedy HashMap przeszukuje małą listę obiektów wewnątrz tego samego kubełka za pomocą metody equals().
Jak HashMap / HashSet szuka obiektu (krok po kroku)?
1.	Wylicza hashCode() szukanego obiektu, aby w czasie stałym \(O(1)\) od razu trafić do odpowiedniego kubełka w pamięci (zamiast przeszukiwać tysiące elementów po kolei).
2.	Jeśli w kubełku są obiekty, porównuje je z szukanym obiektem za pomocą metody equals().
•	Konsekwencja: Jeśli nadpiszesz w klasie tylko equals(), a zapomnisz o hashCode(), dwa logicznie równe obiekty wylądują w różnych kubełkach i HashSet.contains(obiekt) zwróci false!
________________________________________
4. Wydajne budowanie napisów: StringBuilder
Ponieważ String jest niemodyfikowalny, łączenie napisów znakiem + wewnątrz pętli drastycznie obciąża pamięć RAM i Garbage Collector.
Kod z analizą krok po kroku
// ZŁE PODEJŚCIE (łączenie Stringów w pętli operatorem '+')
String badResult = "";
for (int i = 0; i < 1000; i++) {
    badResult += i; // W każdym obrocie pętli JVM tworzy NOWY obiekt String na stercie! (1000 śmieci w RAM)
}

// DOBRE PODEJŚCIE (StringBuilder – mutowalny bufor znaków)
StringBuilder builder = new StringBuilder();
for (int i = 0; i < 1000; i++) {
    builder.append(i); // Dopisuje znaki do TEJ SAMEJ wewnętrznej tablicy w pamięci
}
String goodResult = builder.toString(); // Tworzy docelowy obiekt String tylko RAZ na samym końcu

// Łańcuchowanie metod (Fluent API) – ponieważ append() zwraca 'this'
String formatted = new StringBuilder()
        .append("Klient: ")
        .append("Ada")
        .toString();


•	Kiedy używać +, a kiedy StringBuilder: Do prostego połączenia kilku zmiennych w jednej linijce ("Cześć " + name + "!") spokojnie używaj znaku + (kompilator sam zamieni to na StringBuilder lub StringConcatFactory). StringBuilder jest obowiązkowy zawsze wtedy, gdy składasz tekst w pętli lub warunkowo w wielu krokach.
________________________________________
Najważniejsze pułapki i zasady praktyczne
1.	Pułapka NullPointerException przy wywołaniu .equals():
o	Zapis userInput.equals("ADMIN") wyrzuci NullPointerException, jeśli zmienna userInput ma wartość null.
o	Rozwiązanie (Yoda condition / Objects.equals): Wywołuj metodę na stałej, która nigdy nie jest null: "ADMIN".equals(userInput) albo użyj bezpiecznej metody Objects.equals(userInput, "ADMIN") (zwróci false bez błędu).
2.	Mutowalne klucze w HashMap / HashSet (zgubione obiekty w pamięci):
o	Nigdy nie zmieniaj wartości pól klasy (np. email), które biorą udział w obliczaniu hashCode(), gdy obiekt jest już wrzucony do HashSet lub jest kluczem w HashMap. Obiekt zmieni swój hash, ale pozostanie w starym kubełku – mapa nigdy go już nie odnajdzie (contains zwróci false). W klasach @Entity (Hibernate) generowanie equals/hashCode po polach mutowalnych lub kluczach generowanych przez bazę wymaga szczególnej ostrożności (często stosuje się unikalny klucz biznesowy lub record dla obiektów wartości).


SEKCJA 5.3 - Kolekcje i generics
Rola w języku: Kolekcje (Java Collections Framework) to gotowy zestaw struktur danych do przechowywania i przetwarzania grup obiektów w pamięci RAM (zastępujący sztywne tablice [], których rozmiaru nie da się zmienić po utworzeniu). 
Generics (typy generyczne) to mechanizm kompilatora, który pozwala sparametryzować klasy i metody typem danych, gwarantując bezpieczeństwo typów jeszcze przed uruchomieniem aplikacji.
________________________________________
1. Generics (Typy generyczne) – jak działają w kompilatorze i JVM?
Przed wprowadzeniem typów generycznych (przed Javą 5) każda lista przechowywała ogólny typ Object. Wymuszało to ręczne rzutowanie przy każdym odczycie i prowadziło do wybuchów aplikacji w trakcie działania (ClassCastException), gdy ktoś przez pomyłkę wrzucił do listy obiekt innego typu.
Kod z analizą krok po kroku
// 1. Bezpieczna lista typowana generycznie + operator diamentu (<>)
List<String> names = new ArrayList<>(); // Kompilator sam wnioskuje <String> z lewej strony
names.add("Ada");
// names.add(42); // BŁĄD KOMPILACJI: niezgodność typów wykryta przed uruchomieniem programu

String first = names.get(0); // Brak potrzeby ręcznego rzutowania (String)

// 2. Własna klasa generyczna (T = Type)
public class ApiResponse<T> {
    private final T data;

    public ApiResponse(T data) {
        this.data = data;
    }

    public T getData() {
        return data;
    }
}

Szczegółowe wyjaśnienie mechanizmów (Compile-time vs Runtime)
•	Kontrola w czasie kompilacji: Zapis List<String> instruuje kompilator javac, aby zablokował dodanie czegokolwiek, co nie jest typu String.
•	Wymazywanie typów (Type Erasure): Mechanizm generyków istnieje wyłącznie na etapie kompilacji. Podczas generowania kodu bajtowego (.class) kompilator usuwa informacje o typach generycznych (zamienia <T> na Object) i sam wstawia w odpowiednich miejscach bezpieczne rzutowania. Dzięki temu maszyna wirtualna JVM w trakcie działania programu widzi zwykłą listę obiektów, zachowując wsteczną kompatybilność ze starszym kodem Javy.
•	Zakaz typów prostych: Ponieważ po wymazaniu typów wszystko staje się obiektem (Object), argumentem typu generycznego nie może być typ prosty. Zapis List<int> nie skompiluje się – musisz użyć klasy opakowującej: List<Integer>.
•	Konwencja nazewnicza parametrów typu: Pojedyncze wielkie litery są umowne (kompilator traktuje je identycznie): E (Element – w kolekcjach), T (Type – ogólny typ), K (Key – klucz w mapie), V (Value – wartość w mapie).
________________________________________
2. Główne interfejsy kolekcji (List, Set, Map)
(Uwaga architektoniczna: List i Set dziedziczą po wspólnym interfejsie Collection, natomiast Map jest osobną hierarchią – nie dziedziczy po Collection, ponieważ przechowuje pary zamiast pojedynczych elementów).
Interfejs	Gwarancje i cechy	Najpopularniejsze implementacje	Kiedy używać?
List<E>	Zachowuje kolejność dodawania, pozwala na duplikaty, umożliwia dostęp po indeksie (get(0)).	ArrayList (oparta na dynamicznej tablicy – szybki odczyt po indeksie O(1), wolniejsze wstawianie w środku).
LinkedList (lista dwukierunkowa).	Gdy kolejność ma znaczenie lub elementy mogą się powtarzać (np. lista transakcji, wyniki z bazy danych).
Set<E>	Gwarantuje unikalność elementów (brak duplikatów według equals i hashCode). Brak indeksów (get(0) nie istnieje).	HashSet (brak gwarancji kolejności, najszybszy – czas O(1)).
LinkedHashSet (pamięta kolejność dodawania).
TreeSet (sortuje elementy).	Gdy chcesz odfiltrować duplikaty lub błyskawicznie sprawdzać obecność elementu (contains()).
Map<K, V>	Przechowuje pary Klucz–Wartość. Klucze muszą być unikalne (nadpisanie klucza podmienia wartość), wartości mogą się powtarzać.	HashMap (brak kolejności kluczy, najszybsza – czas O(1)).
LinkedHashMap (pamięta kolejność dodawania kluczy).
TreeMap (sortuje po kluczach).	Gdy chcesz błyskawicznie wyszukiwać obiekty po unikalnym identyfikatorze (np. Map<String, Stock> po symbolu spółki).

Kod z analizą zachowania w pamięci
// 1. LIST – przechowuje duplikaty i zachowuje kolejność
List<String> names = new ArrayList<>();
names.add("Ada");
names.add("Ada"); // Rozmiar listy = 2 (indeks 0: "Ada", indeks 1: "Ada")

// 2. SET – odrzuca duplikaty przy użyciu hashCode() i equals()
Set<String> roles = new HashSet<>();
roles.add("ADMIN");
boolean added = roles.add("ADMIN"); // Zwróci false! Rozmiar zbioru nadal = 1

// 3. MAP – błyskawiczne wyszukiwanie po kluczu
Map<Long, String> customers = new HashMap<>();
customers.put(42L, "Ada");
customers.put(42L, "Ewa"); // Klucz 42L już istnieje -> stara wartość "Ada" zostaje nadpisana przez "Ewa"
String customer = customers.get(42L); // Zwróci "Ewa"
________________________________________
3. Jak pod spodem działa HashMap (i HashSet)?
(Wiedza obowiązkowa na niemal każdej rozmowie rekrutacyjnej Java Developer).
Wewnątrz HashMap znajduje się zwykła tablica tzw. kubełków (buckets): Node<K, V>[] table (domyślnie o rozmiarze 16).
Przebieg operacji map.put(klucz, wartość) krok po kroku:
1.	Obliczenie hasha: HashMap wywołuje klucz.hashCode() i na jego podstawie wylicza konkretny indeks w tablicy (np. kubełek nr 5). Dzięki temu nie musi przeszukiwać całej mapy – skacze w pamięci od razu pod indeks 5 (złożoność czasowa O(1)).
2.	Przypadek A (Kubełek nr 5 jest pusty): Mapa tworzy nowy węzeł (Node) zawierający klucz, wartość oraz hash i zapisuje go pod indeksem 5.
3.	Przypadek B (Kolizja – w kubełku nr 5 leży już inny element):
o	HashMap porównuje klucze metodą klucz.equals(istniejacyKlucz).
o	Jeśli equals() zwróci true (ten sam klucz) ➡️ stara wartość zostaje nadpisana nową.
o	Jeśli equals() zwróci false (różne klucze miały ten sam indeks – kolizja) ➡️ nowy element jest dopinany na końcu listy jednokierunkowej wewnątrz tego samego kubełka.
o	(Optymalizacja z Javy 8+: Jeśli w jednym kubełku zgromadzi się 8 lub więcej elementów, a tablica ma rozmiar minimum 64, lista jednokierunkowa zamienia się w drzewo czerwono-czarne, co przyspiesza wyszukiwanie przy kolizjach z O(n) do \(O(\log n)\)).
(Ciekawostka: HashSet pod spodem jest po prostu opakowaniem na HashMap – elementy dodawane do HashSet trafiają jako klucze do wewnętrznej HashMap, a jako wartość wstawiany jest pusty obiekt-atrapa PRESENT).
________________________________________
Najważniejsze pułapki i zasady praktyczne
1.	Programowanie przez interfejs (List zamiast ArrayList po lewej stronie):
o	Zawsze pisz List<String> list = new ArrayList<>();, a nie ArrayList<String> list = new ArrayList<>();. Jeśli w przyszłości zmienisz implementację na LinkedList lub CopyOnWriteArrayList, zmieniasz tylko jedną linijkę (polimorfizm).
2.	Wyjątek UnsupportedOperationException na kolekcjach z List.of() / Set.of() / Map.of():
o	Metody fabryczne wprowadzone w Javie 9 (List<String> list = List.of("A", "B");) tworzą kolekcje całkowicie niemodyfikowalne (immutable) oraz nie przyjmują wartości null. Próba wywołania list.add("C") lub list.remove(0) zakończy się w trakcie działania programu wyjątkiem UnsupportedOperationException. Jeśli chcesz modyfikować listę, owiń ją: new ArrayList<>(List.of("A", "B")).
3.	Niejednoznaczność Map.get(key) przy wartościach null:
o	Metoda customers.get(99L) zwraca null, gdy klucza 99L nie ma w mapie, ale także wtedy, gdy klucz istnieje i ma przypisaną wartość null. Bezpieczniejszym rozwiązaniem jest użycie customers.getOrDefault(99L, "Nieznany") lub sprawdzenie customers.containsKey(99L).
4.	Wyjątek ConcurrentModificationException przy usuwaniu w pętli:
o	Nigdy nie usuwaj elementów z listy podczas przechodzenia po niej zwykłą pętlą for (String s : names) { names.remove(s); } – wyrzuci to wyjątek ConcurrentModificationException. Używaj metody names.removeIf(s -> s.equals("Ada")) lub klasy Iterator.

SEKCJA 5.4 - Wyjątki i zamykanie zasobów
Wyjątek – definicja i po co go obsługujemy
Wyjątek (exception) to obiekt opisujący sytuację, która zakłóca normalny przebieg programu. Metoda może zgłosić wyjątek, a kod wyżej może go obsłużyć albo przekazać dalej. Po co? Aby oddzielić normalną ścieżkę działania od obsługi błędów, np. niepoprawnych danych, braku pliku lub problemu z bazą.
try {
    int result = Integer.parseInt("abc");
} catch (NumberFormatException exception) {
    System.out.println("Podano niepoprawną liczbę");
}

try zawiera kod, który może zgłosić wyjątek. catch określa typ wyjątku, który obsłużymy, i blok reakcji. Nie łap ogólnego Exception bez powodu i nie ukrywaj błędu pustym catch – obsługa powinna coś sensownego zrobić albo przekazać błąd dalej.
Wyjątek (exception) sygnalizuje, że operacja nie przebiegła normalnie. Wyjątek przerywa zwykły przebieg metody, chyba że zostanie obsłużony.
try, catch i finally
try {
    int result = 10 / 0;
} catch (ArithmeticException ex) {
    System.out.println("Nie można dzielić przez zero");
} finally {
    System.out.println("Ten blok wykonuje się przy wychodzeniu z try/catch");
}
 
•	try - kod, w którym może wystąpić wyjątek;
•	catch - obsługa określonego rodzaju wyjątku;
•	finally - blok wykonywany podczas opuszczania konstrukcji, zwykle wykorzystywany do sprzątania zasobów.
Checked i unchecked exceptions
•	Checked exceptions muszą być obsłużone przez try/catch albo zadeklarowane w sygnaturze przez throws. Przykład: IOException.
•	Unchecked exceptions dziedziczą po RuntimeException (lub Error w odrębnej gałęzi) i nie mają wymogu deklarowania w sygnaturze. Przykłady: NullPointerException, IllegalArgumentException.
Nie łap ogólnego Exception bez konkretnego powodu i nie zostawiaj pustego catch. Obsługuj błąd tam, gdzie możesz na niego sensownie zareagować; w przeciwnym razie przekaż go wyżej albo opakuj w wyjątek domenowy.
Własny wyjątek
public class CustomerNotFoundException extends RuntimeException {
    public CustomerNotFoundException(Long id) {
        super("Customer not found: " + id);
    }
}
 
extends RuntimeException oznacza, że tworzymy własny wyjątek unchecked. super(...) przekazuje komunikat do konstruktora klasy bazowej.
try-with-resources
Konstrukcja try-with-resources automatycznie zamyka zasób implementujący AutoCloseable, np. reader pliku.
try (BufferedReader reader = Files.newBufferedReader(path)) {
    String firstLine = reader.readLine();
    System.out.println(firstLine);
}
 
Po wyjściu z bloku reader jest zamykany również wtedy, gdy wystąpi wyjątek. To ogranicza ryzyko wycieku zasobów. Files.newBufferedReader(path) może zgłosić IOException, dlatego otoczenie kodu musi obsłużyć lub zadeklarować ten wyjątek.

SEKCJA 5.5 - Optional: jak obsłużyć brak wyniku
Optional – czym jest i kiedy go używać?
Optional<T> to wbudowana klasa w Javie (java.util.Optional), pełniąca rolę obiektu przechowującego wynik wyszukiwania. Może zawierać wartość typu T (np. Customer) albo być całkowicie pusta (Optional.empty()).
Po co go używamy?
Aby jawnie wymusić na programiście obsługę sytuacji, w której szukany obiekt nie istnieje. Zamiast zwracać niebezpieczne null (które prowadzi do błędu NullPointerException), metoda zwraca Optional<T>, co zmusza do rozpakowania wyniku przed użyciem.
Przykład użycia w praktyce (Spring Data)
Optional<Customer> found = repository.findById(id);

Customer customer = found.orElseThrow(
        () -> new CustomerNotFoundException(id)
);

Jak to działa linijka po linijce?
•	Optional<Customer> – wynik zapytania do bazy; przechowuje obiekt Customer albo jest pusty, jeśli nie ma rekordu o takim id.
•	.orElseThrow(...) – rozpakowuje Optional: zwraca obiekt Customer, jeśli istnieje, a jeśli jest pusty – zgłasza podany wyjątek.
•	() -> new CustomerNotFoundException(id) – wyrażenie lambda (lub referencja CustomerNotFoundException::new), które tworzy obiekt błędu dopiero w momencie, gdy wynik faktycznie okaże się pusty.
(W praktyce często łączy się to w jeden ciąg: return repository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));)
Inne przydatne metody Optional
•	found.isPresent() – zwraca true, jeśli w środku jest obiekt, lub false, jeśli jest pusty.
•	found.ifPresent(System.out::println) – wykonuje podaną akcję tylko wtedy, gdy wartość istnieje.
•	found.orElse(defaultCustomer) – zwraca znaleziony obiekt, a jeśli go nie ma, zwraca podaną wartość domyślną.
________________________________________
Dobre praktyki (czego unikać)
•	Nie używaj .get() bez sprawdzenia – wywołanie found.get() na pustym Optional rzuci wyjątek NoSuchElementException. Zawsze preferuj .orElseThrow() lub .orElse().
•	Stosuj głównie jako typ zwracany – Optional świetnie sprawdza się jako wynik metod szukających (np. w repozytoriach). Nie używaj go jako typu pól w klasach encji ani jako parametrów metod.

SEKCJA 5.6 - BigDecimal, daty i enumy
BigDecimal - liczby dziesiętne i pieniądze
float i double przechowują liczby zmiennoprzecinkowe w formacie binarnym. Wiele ułamków dziesiętnych nie ma dokładnej reprezentacji binarnej, dlatego obliczenia mogą dawać zaskakujące wyniki.
double result = 0.1 + 0.2;
System.out.println(result); // może wyświetlić 0.30000000000000004
 
Do pieniędzy zwykle używamy BigDecimal, który pozwala kontrolować precyzję, skalę i zaokrąglanie.
BigDecimal price = new BigDecimal("19.99");
BigDecimal quantity = BigDecimal.valueOf(3);
 
BigDecimal total = price.multiply(quantity)
        .setScale(2, RoundingMode.HALF_UP);
 
Twórz wartości przez tekst albo BigDecimal.valueOf(...), a nie przez przypadkowy konstruktor z double. BigDecimal jest niemodyfikowalny: multiply, add i setScale zwracają nowy obiekt. Jeśli wynik ma być zachowany, przypisz go do zmiennej.
java.time - daty i czas
Preferuj nowoczesne API java.time:
Typ	Znaczenie
LocalDate	Data bez czasu, np. 2026-11-05
LocalTime	Godzina bez daty
LocalDateTime	Data i czas bez strefy czasowej
Instant	Konkretny punkt na osi czasu (UTC)
ZonedDateTime	Data i czas z identyfikatorem strefy

Nie zakładaj, że LocalDateTime automatycznie oznacza czas UTC albo czas użytkownika. W systemach rozproszonych wybór typu i strefy trzeba uzgodnić z wymaganiami aplikacji.
enum
enum modeluje zamknięty zestaw wartości. Jest lepszy niż dowolne napisy, gdy lista dopuszczalnych wariantów jest znana.
public enum CustomerStatus {
    NEW,
    ACTIVE,
    CLOSED
}
 
CustomerStatus status = CustomerStatus.ACTIVE;
 
Kompilator może wtedy wykryć nieprawidłową wartość wcześniej niż w przypadku dowolnego tekstu, np. "ACTVE".
ROZDZIAŁ III - BUDOWANIE I TESTOWANIE PROJEKTU JAVA
SEKCJA 6 - Maven i struktura projektu
Maven – definicja, cel i podstawowe pojęcia
Maven to narzędzie do budowania projektu Java i zarządzania jego zależnościami. Na podstawie pliku pom.xml pobiera biblioteki, kompiluje kod, uruchamia testy i może przygotować artefakt, np. plik JAR. Po co? Aby cały zespół budował projekt w powtarzalny sposób, korzystając z tych samych wersji bibliotek i poleceń.
Zależność (dependency) to zewnętrzna biblioteka, której kod wykorzystuje projekt. Repozytorium Maven to miejsce, z którego Maven pobiera artefakty. Plugin rozszerza proces budowania o zadania, np. kompilację lub uruchamianie testów.
mvn clean test

clean usuwa poprzednie pliki wynikowe z katalogu target, a test kompiluje kod i uruchamia testy. W projekcie używaj Maven Wrapper (mvnw), jeśli repozytorium go zawiera – pozwala uruchomić uzgodnioną wersję Mavena bez polegania na globalnej instalacji.
Maven jest narzędziem do budowania projektu Java. Pomaga zarządzać bibliotekami (zależnościami), kompilować kod, uruchamiać testy i pakować aplikację.
6.1 pom.xml
Konfiguracja projektu znajduje się zwykle w pliku pom.xml.
W pliku pom.xml spisujesz wszystko, czego potrzebuje Twój projekt. Najważniejsza jego część to sekcja <dependencies> (lista bibliotek):
Przykładowa zależność:
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
 
•	groupId - identyfikuje grupę/wydawcę;
•	artifactId - identyfikuje konkretną bibliotekę lub starter;
•	version - określa wersję, jeśli nie jest zarządzana przez parent/BOM;
•	scope - określa, na jakim etapie zależność jest potrzebna.

<dependencies>
    <!-- Starter Springa: jedna pozycja pobiera cały zestaw kompatybilnych bibliotek -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <!-- Zależność potrzebna tylko do testów (nie trafi do gotowej aplikacji) -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>

Zależność (dependency) to biblioteka, której kod wykorzystuje projekt. Starter Spring Boot grupuje zestaw bibliotek potrzebnych do konkretnego rodzaju aplikacji. Nie dodawaj przypadkowych wersji - Spring Boot zarządza kompatybilnymi wersjami wielu zależności.
Co musisz z tego zapamiętać?
•	groupId i artifactId – to po prostu nazwa firmy/organizacji oraz nazwa konkretnej biblioteki (jej unikalny adres).
•	Dlaczego nie wpisujemy <version> przy bibliotekach Springa? Na samej górze pom.xml jest sekcja <parent> (spring-boot-starter-parent), która sama pilnuje, żeby wszystkie biblioteki Springa pasowały do siebie wersjami. Nie wpisuj wersji ręcznie, bo zepsujesz kompatybilność.
•	Startery (spring-boot-starter-...) – gotowe paczki bibliotek. Zamiast dodawać 15 osobnych bibliotek do tworzenia REST API, dodajesz jeden starter spring-boot-starter-web, a Maven sam ściąga resztę w tle.
________________________________________
6.2 Zakresy zależności
•	compile - biblioteka działa wszędzie – podczas pisania kodu, w testach i po uruchomieniu gotowej aplikacji (np. spring-boot-starter-web).
•	test - dostępna w testach, nie w zwykłym kodzie aplikacji;
•	runtime - biblioteka nie jest potrzebna podczas pisania kodu w Javie, ale jest niezbędna po jego uruchomieniu (np. sterownik do bazy danych Oracle ojdbc11 lub PostgreSQL – w kodzie piszesz tylko ogólne JPA, a sterownik włącza się przy starcie aplikacji).
•	provided - dostarczana przez środowisko uruchomieniowe lub kontener w określonych scenariuszach.
6.3 Struktura projektu Maven
Typowy układ:
 

6.4 Maven Wrapper i najważniejsze polecenia
Maven Wrapper (mvnw lub mvnw.cmd) uruchamia wersję Mavena ustaloną dla projektu. Dzięki temu każdy członek zespołu może korzystać z tej samej wersji bez ręcznej instalacji globalnej.
W projekcie nie używamy globalnego polecenia mvn, tylko skryptu ./mvnw (Linux/Mac) lub mvnw.cmd (Windows) leżącego w głównym folderze projektu. Dzięki temu każdy uruchamia dokładnie tę wersję Mavena, która jest przypisana do tego projektu (nawet jeśli nie ma Mavena zainstalowanego na komputerze).
4 komendy do zapamiętania:
1.	./mvnw test – kompiluje kod i uruchamia wszystkie testy.
2.	./mvnw clean package – usuwa stary folder target/, kompiluje kod od zera, odpala testy i pakuje gotową aplikację do pliku .jar (który można potem wrzucić na serwer lub do Dockera).
3.	./mvnw spring-boot:run – uruchamia Twoją aplikację Spring Boot z poziomu terminala.
________________________________________
Praktyka: po dodaniu lub zmianie zależności sprawdź, czy pasuje ona do wersji Javy i Spring Boota, uruchom testy i sprawdź, czy projekt się buduje. Nie wprowadzaj zmian w pom.xml bez zrozumienia ich wpływu.
SEKCJA 7 - Testy jednostkowe i JUnit
Test jednostkowy – co sprawdza?
Test jednostkowy (unit test) sprawdza mały fragment kodu, najczęściej pojedynczą metodę lub klasę, w izolacji od zewnętrznych systemów. 
JUnit to biblioteka i framework używany do definiowania oraz uruchamiania testów w Javie. Po co? Aby szybko wykrywać regresje i sprawdzać zachowanie kodu dla różnych danych.
@Test
void shouldAddTwoNumbers() {
    int result = calculator.add(2, 3);
    assertEquals(5, result);
}

@Test oznacza metodę testową. Test wywołuje operację i sprawdza wynik asercją. Test integracyjny różni się tym, że sprawdza współpracę kilku elementów, np. Service, Spring Context i bazę danych – jest zwykle wolniejszy i obejmuje więcej niż jedną klasę.
Test automatyczny sprawdza, czy kod zachowuje się zgodnie z oczekiwaniami. Test jednostkowy koncentruje się na małej jednostce logiki, np. metodzie klasy, zwykle w izolacji od bazy i sieci.
7.1 Układ Arrange - Act - Assert
1. Układ AAA (Arrange – Act – Assert)
Każdy czytelny test jednostkowy dzieli się na 3 logiczne etapy:
1.	Arrange (Przygotuj): Tworzysz testowany obiekt i przygotowujesz dane wejściowe.
2.	Act (Działaj): Wywołujesz dokładnie tę jedną metodę, którą testujesz, i zapisujesz jej wynik.
3.	Assert (Sprawdź): Porównujesz otrzymany wynik z tym, czego oczekiwałeś. Jeśli się nie zgadza – test świeci się na czerwono.
Kod z analizą krok po kroku (JUnit 5)
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DiscountCalculatorTest {

    @Test
    void shouldCalculateTenPercentDiscount() {
        // 1. ARRANGE – przygotowanie obiektu i danych
        DiscountCalculator calculator = new DiscountCalculator();
        double price = 200.0;

        // 2. ACT – wywołanie badanej metody
        double actual = calculator.calculateDiscount(price);

        // 3. ASSERT – weryfikacja wyniku (najpierw wartość OCZEKIWANA, potem RZECZYWISTA)
        assertEquals(20.0, actual);
    }

    @Test
    void shouldThrowExceptionWhenPriceIsNegative() {
        // Arrange
        DiscountCalculator calculator = new DiscountCalculator();

        // Act & Assert – sprawdzamy, czy wywołanie metody rzuci konkretny wyjątek
        assertThrows(IllegalArgumentException.class, () -> {
            calculator.calculateDiscount(-50.0);
        });
    }
}
Co musisz zapamiętać o składni JUnit 5?
•	@Test – adnotacja informująca JUnit, że ma uruchomić tę metodę jako test.
•	Sygnatura metody testowej: W JUnit 5 metoda testowa nie musi być public (wystarczy domyślny dostęp pakietowy void nazwaTestu()), zawsze zwraca void i nie przyjmuje parametrów.
•	Kolejność w assertEquals(expected, actual): Pierwszy parametr to Twoje oczekiwanie, a drugi to wynik z programu. Pomylenie kolejności nie zepsuje testu, ale w razie błędu wypisze odwrotny, mylący komunikat w konsoli.
•	Najważniejsze asercje JUnit:
o	assertEquals(expected, actual) – sprawdza równość (używa .equals()).
o	assertTrue(warunek) / assertFalse(warunek) – sprawdza wynik logiczny boolean.
o	assertNull(obiekt) / assertNotNull(obiekt) – sprawdza obecność wartości null.
o	assertThrows(Wyjatek.class, () -> kod()) – sprawdza, czy kod poprawnie rzuca wyjątek dla błędnych danych.
________________________________________
2. Co testować w każdej metodzie? (Nie tylko "szczęśliwą ścieżkę")
Pisanie testu tylko dla idealnych danych (Happy Path) to za mało. Dla każdej metody biznesowej sprawdzaj:
1.	Typowy przypadek (np. poprawna kwota 200.0).
2.	Wartości brzegowe (Edge Cases) (np. 0.0, pusta lista List.of(), granica rabatu 99.99 vs 100.00).
3.	Błędne dane wejściowe (np. liczba ujemna -10.0, wartość null) – upewniasz się przez assertThrows, że metoda blokuje błędne dane wyjątkiem.
________________________________________
3. Mock (Atrapa) i Testowanie Serwisu w izolacji (Mockito)
Gdy testujesz StockService, serwis ten potrzebuje StockRepository. W teście jednostkowym nie łączysz się z prawdziwą bazą Oracle w Dockerze (byłoby to zbyt wolne). Zamiast tego podstawiasz Mock (atrapę) za pomocą biblioteki Mockito i programujesz jej zachowanie ("udawaj, że w bazie istnieje spółka AAPL").
@ExtendWith(MockitoExtension.class) // Włącza obsługę Mockito w JUnit 5
class StockServiceTest {

    @Mock
    private StockRepository stockRepository; // Fałszywe repozytorium (atrapa)

    @InjectMocks
    private StockService stockService;       // Prawdziwy serwis z wstrzykniętym mockiem

    @Test
    void shouldThrowExceptionWhenSymbolAlreadyExists() {
        // Arrange – programujemy zachowanie atrapy repozytorium
        when(stockRepository.existsBySymbol("AAPL")).thenReturn(true);

        // Act & Assert – sprawdzamy, czy serwis zareaguje wyjątkiem
        assertThrows(IllegalArgumentException.class, () -> {
            stockService.createStock("AAPL", "Apple");
        });

        // Opcjonalnie: upewniamy się, że metoda save() nigdy nie została wywołana
        verify(stockRepository, never()).save(any());
    }
}
________________________________________
4. Test Jednostkowy vs Test Integracyjny (Kluczowe rozróżnienie)
Cecha	Test Jednostkowy (Unit Test)	Test Integracyjny (Integration Test)
Co sprawdza	Jedną klasę/metodę w całkowitej izolacji.	Współpracę wielu warstw (Kontroler + Serwis + Baza danych + Spring Context).
Zależności (Baza, API)	Zastąpione Mockami (atrapami w pamięci).	Prawdziwe komponenty Springa, testowa baza w pamięci (H2) lub kontener Docker (Testcontainers).
Szybkość wykonania	Błyskawiczny (milisekundy – setki testów w 2 sekundy).	Wolniejszy (kilka–kilkanaście sekund, bo uruchamia Springa).
Adnotacje	Czysty JUnit (@Test) + Mockito (@ExtendWith(MockitoExtension.class)).	Adnotacje Spring Boota (patrz tabela poniżej).

Adnotacje testowe w Spring Boot (Wybieraj najmniejszy potrzebny zakres):
•	@WebMvcTest(StockController.class) – uruchamia tylko warstwę webową (Kontroler, walidację JSON, @ExceptionHandler). Nie ładuje serwisów ani bazy danych (serwisy musisz zamockować przez @MockitoBean).
•	@DataJpaTest – uruchamia tylko warstwę bazy danych (Encje @Entity, StockRepository, Hibernate) i podpina bazę testową. Nie ładuje kontrolerów ani serwisów.
•	@SpringBootTest – uruchamia całą aplikację Spring Boot od góry do dołu (wszystkie Beany). Najcięższy i najwolniejszy test – używany tylko do kluczowych testów przepływu całego systemu (End-to-End).
________________________________________
Podsumowanie – 4 najważniejsze rzeczy do zapamiętania z całej sekcji:
1.	Testy piszemy w układzie Arrange – Act – Assert i oprócz poprawnych danych zawsze sprawdzamy wartości brzegowe oraz wyjątki (assertThrows).
2.	Test jednostkowy testuje jedną klasę bez uruchamiania Springa i bazy (zależności zastępujemy Mockami z Mockito).
3.	Test integracyjny sprawdza współpracę wielu klas ze sobą oraz z Springiem i bazą danych.
4.	W testach Springa zawsze wybieraj najmniejszą potrzebną adnotację (@WebMvcTest lub @DataJpaTest zamiast ciężkiego @SpringBootTest), żeby testy wykonywały się szybko.


 
ROZDZIAŁ IV - FUNDAMENTY SPRING BOOT
Sekcja 8 - IoC, DI i beany
8.0. Przegląd pojęć
Rola w rozdziale: Zanim rozpiszemy konkretne klasy i adnotacje, musisz mieć w głowie jasny podział ról między trzema pojęciami, które tworzą fundament całego Spring Framework. Nie są to synonimy – każde z nich opisuje inny element tego samego mechanizmu.
________________________________________
Zestawienie trzech pojęć
Pojęcie	Definicja techniczna	Na jakie pytanie odpowiada?
IoC (Inversion of Control – Odwrócenie sterowania)	Zasada architektoniczna polegająca na odebraniu Twoim klasom kontroli nad tworzeniem obiektów i przekazaniu jej frameworkowi (Kontenerowi Springa).	Kto decyduje o momencie utworzenia obiektów, ich konfiguracji i czasie życia w pamięci?
DI (Dependency Injection – Wstrzykiwanie zależności)	Konkretny wzorzec projektowy realizujący zasadę IoC: obiekt otrzymuje gotowe zależności z zewnątrz (np. przez konstruktor), zamiast tworzyć je samodzielnie operatorem new.	W jaki sposób obiekt otrzymuje narzędzia (inne obiekty), których potrzebuje do działania?
Bean	Zwykły obiekt Javy, który został utworzony, skonfigurowany i jest przechowywany w pamięci przez Kontener IoC Springa (ApplicationContext).	Które obiekty w aplikacji są zarządzane przez Springa (a które tworzysz sam)?
________________________________________
Jak te trzy mechanizmy współpracują w pamięci? (Krok po kroku)
1.	Zasada IoC: W zwykłej Javie to Twój kod steruje programem (CustomerService wywołuje new CustomerRepository()). W Springu następuje odwrócenie – to Kontener IoC Springa przejmuje stery przy uruchomieniu aplikacji.
2.	Tworzenie Beanów: Kontener skanuje klasy w projekcie, sam wywołuje w tle konstruktory (tworząc w pamięci RAM obiekty zwane Beanami) i przechowuje je u siebie.
3.	Realizacja przez DI: Gdy Kontener tworzy Beana CustomerService i widzi, że jego konstruktor wymaga CustomerRepository, bierze ze swojej pamięci gotowego Beana repozytorium i wstrzykuje go (przekazuje jako argument) do konstruktora serwisu.
Kluczowa zależność do zapamiętania: IoC to ogólna idea (zasada), DI to konkretny sposób jej wykonania w kodzie, a Bean to obiekt, który w tym procesie powstaje i jest przekazywany.

PRZYKŁAD: Wyobraź sobie, że masz w programie dwa pliki:
1.	StockRepository (łączy się z bazą danych).
2.	StockService (liczy ceny akcji, ale potrzebuje StockRepository, żeby pobrać dane z bazy).
________________________________________
Jak to wygląda w zwykłej Javie (BEZ Springa)?
W zwykłej Javie, żeby StockService mógł użyć StockRepository, musi sam stworzyć sobie ten obiekt za pomocą słowa kluczowego new:
public class StockService {
    // StockService SAM tworzy obiekt repozytorium
    private StockRepository repository = new StockRepository();
}

Tutaj Ty (Twój kod) rządzisz. Sam wpisujesz new StockRepository(), sam decydujesz, kiedy obiekt powstaje i sam go łączysz z serwisem.
WYJAŚNIENIE KODU:
Krok 1: "Potrzebuję miejsca na logikę i chcę, żeby Spring sam stworzył ten obiekt"
Zaczynasz od pustego pliku. Tworzysz zwykłą klasę, w której będziesz pisać logikę dla akcji giełdowych. Ponieważ nie chcesz w przyszłości ręcznie pisać new StockService(), musisz dać znać Springowi, że ma przejąć kontrolę nad tą klasą i utworzyć jej obiekt przy starcie programu.
Więc piszesz:
@Service
public class StockService {

}
________________________________________
Krok 2: "Czego ta klasa potrzebuje, żeby wykonać swoją pracę?"
Zastanawiasz się: "Co będzie robił StockService? Będzie pobierał i zapisywał akcje w bazie. Sam tego nie potrafi – potrzebuje do tego StockRepository".
Skoro obiekt StockService musi mieć dostęp do StockRepository w każdej swojej metodzie, musisz zarezerwować dla niego miejsce (pole) wewnątrz tej klasy.
•	Dajesz private, żeby żadna inna klasa nie grzebała w tym polu.
•	Dajesz final, żeby mieć pewność, że to pole musi zostać wypełnione przy tworzeniu obiektu i nikt go później nie wyzeruje (null).
Więc dopisujesz w środku:
@Service
public class StockService {

    private final StockRepository repository;

}
________________________________________
Krok 3: "Skąd wezmę to repozytorium? Muszę poprosić o nie Springa w konstruktorze"
Wiesz już, że nie wolno Ci napisać = new StockRepository(). Skoro to Spring tworzy obiekt StockService (bo dałeś @Service w Kroku 1), to jedynym momentem, w którym Spring może Ci podać gotowe repozytorium, jest chwila tworzenia obiektu – czyli konstruktor.
Tworzysz więc konstruktor (metoda o nazwie identycznej jak klasa, bez typu zwracanego) i w nawiasie wpisujesz to, czego potrzebujesz.
Więc dopisujesz konstruktor:
@Service
public class StockService {

    private final StockRepository repository;

    public StockService(StockRepository repository) {
        
    }
}
________________________________________
Krok 4: "Muszę zapisać to, co wpadło do nawiasu, w moim polu klasy"
Zmienna repository w nawiasie konstruktora istnieje tylko przez ułamek sekundy (dopóki wykonuje się konstruktor). Żeby inne metody w klasie (np. getAllStocks()) mogły z niej korzystać później, musisz przepisać ją do swojego trwałego pola this.repository z Kroku 2.
Więc dopisujesz przypisanie:
@Service
public class StockService {

    private final StockRepository repository;

    public StockService(StockRepository repository) {
        this.repository = repository;
    }
}
________________________________________
Ściągawka do zapamiętania (Schemat myślowy dla każdej klasy w Springu)
Za każdym razem, gdy tworzysz nową klasę (Service lub Controller), powtarzasz w głowie ten sam 4-stopniowy schemat:
1.	Kim jestem? ➡ Piszę @Service + public class Nazwa.
2.	Czego potrzebuję? ➡ Piszę private final TypNarzedzia nazwa;.
3.	Jak to dostanę? ➡Piszę konstruktor public Nazwa(TypNarzedzia nazwa).
4.	Jak to zachowam? ➡W środku konstruktora piszę this.nazwa = nazwa;.

________________________________________
Co się zmienia, gdy włączasz Springa? (IoC, DI, Bean)
Kiedy używasz Springa, zakazujesz sobie pisania new StockRepository() i new StockService(). Oddajesz tę robotę Springowi.
I teraz te 3 trudne nazwy to po prostu 3 etapy tego, co robi za Ciebie Spring, gdy klikasz przycisk Run:
1. IoC (Inversion of Control – Odwrócenie sterowania) = "Nie Ty tworzysz obiekty, tylko Spring"
•	Normalnie: To Twój kod robi new (Ty masz kontrolę).
•	Z IoC: Kontrola jest odwrócona – to Spring po włączeniu programu skanuje Twoje pliki, widzi @Service i @Repository i sam w tle robi new za Ciebie.
2. Bean = "Obiekt, który stworzył Spring"
•	Jak w zwykłej Javie napiszesz StockRepository repo = new StockRepository();, to mówisz na to po prostu obiekt.
•	Jak ten sam obiekt stworzy za Ciebie Spring i trzyma go u siebie w pamięci, to w świecie Springa mówimy na niego Bean.
•	Czyli: Bean to zwykły obiekt Javy, ale stworzony przez Springa, a nie przez Ciebie.
3. DI (Dependency Injection – Wstrzykiwanie zależności) = "Spring wkłada jeden obiekt do drugiego"
•	Skoro Spring stworzył w pamięci dwa obiekty (Beany): StockRepository oraz StockService, to teraz musi je połączyć, bo serwis potrzebuje repozytorium.
•	Ty piszesz w StockService konstruktor:

@Service
public class StockService {
    
private final StockRepository repository;

    // Mówisz Springowi: "Daj mi tu repozytorium"
    public StockService(StockRepository repository) {
        this.repository = repository;
    }
}


•	Spring widzi ten konstruktor, bierze ze swojej pamięci gotowy obiekt StockRepository i wkłada go (wstrzykuje) do StockService. To jest właśnie Dependency Injection.
________________________________________
Podsumowanie w 3 krótkich zdaniach (bez żargonu):
1.	IoC – zasada, że to Spring tworzy obiekty, a nie Ty słowem new.
2.	Bean – obiekt, który został stworzony przez Springa i siedzi w jego pamięci.
3.	DI – moment, w którym Spring podaje jeden obiekt (Bean) do konstruktora drugiego obiektu.

8.1. Problem: tworzenie zależności przez new
Cel tego podrozdziału
Chcemy zobaczyć, jak wygląda kod bez Springa i dlaczego takie podejście sprawia kłopoty. Dzięki temu rozwiązanie ze Springa będzie miało uzasadnienie, a nie będzie „magią”.
Scenariusz: aplikacja ma zapisywać klientów. Zapis ma obsługiwać osobna klasa (repozytorium), a logikę tworzenia klienta ma obsługiwać CustomerService.
Ważne: w tym rozdziale CustomerRepository to nasz własny, prosty interfejs, napisany ręcznie do celów nauki. W dalszych rozdziałach (JPA) pojawi się inny CustomerRepository, rozszerzający JpaRepository. To dwie różne rzeczy i nie wolno ich mieć w jednym projekcie jednocześnie (obie miałyby tę samą nazwę i pakiet).
Krok 1. Interfejs CustomerRepository
Definicja. Interfejs w Javie to „umowa”: lista metod, które klasa implementująca musi dostarczyć, bez opisu, jak działają. Szczegóły (interface, implements, polimorfizm) są w rozdziale o OOP. Tu wystarczy: interfejs mówi CO, klasa mówi JAK.
Po co tworzymy go jako pierwszy. Najpierw ustalamy, czego potrzebuje reszta aplikacji (zapisać klienta), a dopiero potem, jak to zrobić (Oracle, pamięć, plik). Reszta kodu będzie zależeć od umowy, a nie od konkretnej technologii.
Przykład:
package com.example.demo.customer;

public interface CustomerRepository {

    Customer save(Customer customer);
}

Jak to działa:
•	public interface CustomerRepository: deklaracja interfejsu. Zamiast class jest interface.
•	Customer save(Customer customer);: metoda bez ciała (kończy się średnikiem). Mówi: „każdy, kto chce być repozytorium klientów, musi umieć przyjąć Customer i zwrócić Customer”.
•	Nie ma tu ani słowa o Oracle. To celowe.
Krok 2. Implementacja OracleCustomerRepository
Po co osobna klasa. Interfejs sam nic nie robi. Potrzebujemy klasy, która spełni umowę. Trzymamy ją osobno, bo kiedyś może pojawić się druga (np. InMemoryCustomerRepository do testów), a reszta kodu nie powinna o tym wiedzieć.
Przykład (uproszczona atrapa: zamiast prawdziwej bazy wypisuje tekst):
package com.example.demo.customer;

public class OracleCustomerRepository implements CustomerRepository {

    @Override
    public Customer save(Customer customer) {
        System.out.println("Zapis do Oracle: " + customer.getEmail());
        return customer;
    }
}

Jak to działa:
•	implements CustomerRepository: klasa deklaruje, że spełnia umowę. Kompilator sprawdzi, czy ma wszystkie metody interfejsu.
•	@Override: adnotacja informująca kompilator, że metoda nadpisuje metodę z interfejsu. Jeśli się pomylimy w nazwie lub parametrach, dostaniemy błąd kompilacji zamiast cichej pomyłki.
•	Ciało metody: wypisanie informacji i zwrócenie tego samego obiektu. Prawdziwa wersja wykonałaby INSERT w Oracle.
Krok 3. CustomerService tworzący zależność samodzielnie
Przykład:
package com.example.demo.customer;

public class CustomerService {

    private final CustomerRepository repository = new OracleCustomerRepository();

    public Customer createCustomer(String name, String email) {
        Customer customer = new Customer(name, email);
        return repository.save(customer);
    }
}

Jak to działa, linia po linii:
•	private final CustomerRepository repository: pole. Jego typ (lewa strona) to interfejs, więc serwis „widzi” tylko umowę. private ukrywa je przed światem, final oznacza, że po przypisaniu nie można go zmienić.
•	= new OracleCustomerRepository();: wartość (prawa strona) to konkretna klasa. Tu serwis sam wybiera implementację.
•	Pole jest inicjalizowane przed wykonaniem konstruktora, więc w każdej metodzie repository jest już ustawione.
•	createCustomer(...) tworzy obiekt Customer, przekazuje go do repozytorium i zwraca wynik zapisu.
Przebieg krok po kroku po wywołaniu new CustomerService(): powstaje CustomerService, w ramach jego inicjalizacji powstaje OracleCustomerRepository, a potem można wywołać createCustomer("Anna", "anna@example.com"), co kończy się wypisaniem „Zapis do Oracle: anna@example.com”.
Trzy problemy takiego podejścia
Problem	Dlaczego boli
Sztywne powiązanie	CustomerService zna konkretną klasę OracleCustomerRepository. Zmiana bazy lub implementacji wymaga edycji serwisu. Interfejs po lewej stronie niewiele daje, bo new po prawej i tak wiąże kod.
Trudne testowanie	W teście jednostkowym nie da się podstawić atrapy, bo serwis zawsze tworzy „prawdziwe” repozytorium (czyli łączyłby się z Oracle).
Rozproszona odpowiedzialność	Każda klasa sama decyduje, kogo i jak tworzy. W dużej aplikacji nikt nie ma całościowego obrazu, a zmiana sposobu tworzenia obiektu oznacza szukanie new po całym projekcie.

Często podaje się też argument „oszczędność pamięci” (jedna instancja zamiast wielu). To prawda, ale najmniej ważna korzyść. O sile Springa decydują: luźne powiązania, testowalność i centralna konfiguracja.
Analogia: kelner, który sam buduje sobie kuchnię. Albo urządzenie przylutowane do ściany zamiast podłączone wtyczką do gniazdka: działa, ale nie wymienisz go bez remontu. Interfejs to gniazdko, implementacja to wtyczka.
8.2. IoC: Inversion of Control
IoC (odwrócenie sterowania) to zasada projektowa, w której kontrolę nad tworzeniem obiektów i ich łączeniem przejmuje zewnętrzny mechanizm (framework), a nie sam kod aplikacji. Tradycyjnie to my wywołujemy new. W IoC deklarujemy, czego potrzebujemy, a framework to dostarcza.
Na czym dokładnie polega "odwrócenie" sterowania?
Żeby rozwiązać problemy z 8.1: oddzielić „co robi klasa” od „skąd bierze zależności”. Klasa skupia się na swojej logice, a składanie obiektów dzieje się w jednym, przewidywalnym miejscu.
•	Tradycyjny przepływ (Bez IoC): Twój kod steruje programem. Gdy CustomerService potrzebuje repozytorium, sam wywołuje new OracleCustomerRepository(), sam decyduje o momencie utworzenia obiektu i sam zarządza jego czasem życia.
•	Odwrócony przepływ (Z IoC – zasada „Don't call us, we'll call you”): Twoje klasy nie szukają ani nie tworzą swoich zależności. Zamiast tego deklarują, czego potrzebują (np. w parametrach konstruktora), a to framework podczas startu aplikacji wywołuje Twoje konstruktory, tworzy obiekty w pamięci RAM i przekazuje im gotowe zależności.
Rola w rozdziale: W punkcie 8.1 widzieliśmy, że ręczne wpisywanie new wewnątrz klas prowadzi do sztywnego powiązania i problemów z testowaniem. IoC (Inversion of Control – odwrócenie sterowania) to zasada projektowa, która rozwiązuje ten problem: zabieramy Twoim klasom odpowiedzialność za tworzenie innych obiektów i odda

Porównanie w kodzie: Ręczne składanie vs Kontener Springa
Podejście A: Ręczne składanie aplikacji (Ty sterujesz kolejnością)
// Musisz ręcznie pilnować kolejności tworzenia obiektów (najpierw repozytorium, potem serwis)
CustomerRepository repository = new OracleCustomerRepository();
CustomerService service = new CustomerService(repository);

(W małym programie na 2 klasy to działa, ale przy 200 klasach w projekcie ręczne wiązanie wszystkiego w metodzie main staje się nie do utrzymania).
Podejście B: Sterowanie przez Spring Boot (Kontener IoC przejmuje kontrolę)
@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
W całym projekcie nie piszesz ani jednego new CustomerService(...) ani new OracleCustomerRepository(). Jedna linijka SpringApplication.run(...) uruchamia maszynę Springa, która sama składa całą aplikację.
________________________________________
2. Co dzieje się pod spodem w DemoApplication? (Analiza krok po kroku)
Adnotacja @SpringBootApplication umieszczona nad główną klasą to w rzeczywistości trzy osobne adnotacje połączone w jedną:
1.	@ComponentScan (Skanowanie projektu):
o	Instruuje Springa: "Przeszukaj pakiet, w którym leży klasa DemoApplication (np. com.example.demo), oraz wszystkie jego podpakiety (.customer, .order, .stock), i znajdź wszystkie klasy oznaczone adnotacjami @Component, @Service, @Repository, @RestController".
o	(Ważna pułapka: Jeśli utworzysz pakiet obok com.example.demo, np. com.other, domyślne skanowanie go pominie i Spring nie zobaczy tamtych klas).
2.	@EnableAutoConfiguration (Automatyczna konfiguracja):
o	Spring Boot zagląda do pliku pom.xml, sprawdza, jakie biblioteki dodałeś (np. spring-boot-starter-web lub sterownik bazy danych) i sam tworzy w pamięci niezbędne obiekty techniczne (np. wbudowany serwer Tomcat, konwerter JSON ObjectMapper, pulę połączeń do bazy danych).
3.	@Configuration (Źródło definicji Beanów):
o	Oznacza, że sama klasa DemoApplication może zawierać metody z adnotacją @Bean definiujące dodatkowe obiekty dla kontenera.
Przebieg sekunda po sekundzie po wywołaniu SpringApplication.run(...):
1.	Start Kontenera IoC: Spring tworzy w pamięci RAM obiekt kontenera (ApplicationContext), który działa jak centralny rejestr wszystkich obiektów aplikacji.
2.	Wykrycie klas: Mechanizm @ComponentScan odnajduje klasy OracleCustomerRepository oraz CustomerService.
3.	Analiza zależności i tworzenie obiektów: Spring sprawdza konstruktory znalezionych klas. Widzi, że CustomerService potrzebuje CustomerRepository, więc najpierw tworzy w pamięci instancję OracleCustomerRepository, a następnie wywołuje konstruktor CustomerService, przekazując mu to repozytorium.
4.	Gotowość do pracy: Wszystkie obiekty (Beany) są połączone w pamięci i czekają na obsługę zapytań (np. HTTP z sieci).
________________________________________
3. Podsumowanie zależności: IoC a DI
•	IoC (Inversion of Control) to ogólna zasada (idea oddania kontroli nad cyklem życia obiektów frameworkowi).
•	DI (Dependency Injection) – omawiane w kolejnym podrozdziale – to konkretny mechanizm (technika), za pomocą którego Spring realizuje zasadę IoC (czyli przekazywanie gotowych obiektów przez konstruktor).


8.3. DI: Dependency Injection
Dependency Injection to wzorzec, w którym obiekt nie tworzy swoich zależności, tylko otrzymuje je z zewnątrz (przez konstruktor, setter lub pole). Zależność to inny obiekt, którego klasa potrzebuje do pracy (CustomerService zależy od CustomerRepository).
Rola w rozdziale: W punkcie 8.2 ustaliliśmy, że to Kontener Springa przejmuje kontrolę nad tworzeniem obiektów (IoC). Dependency Injection (DI) to konkretna technika, za pomocą której Spring łączy te obiekty w całość: klasa nie tworzy potrzebnych jej narzędzi operatorem new, lecz otrzymuje gotowe obiekty (Beany) z zewnątrz.
Po co istnieje. Dzięki DI klasa zależy od interfejsu, a nie od konkretnej implementacji, więc łatwo ją przetestować z atrapą i łatwo wymienić implementację bez zmiany klasy.
Trzy formy wstrzykiwania
1. Trzy formy wstrzykiwania zależności
Forma wstrzykiwania	Mechanizm działania	Kiedy stosować?
1. Przez konstruktor (Constructor Injection)	Zależności przekazywane jako parametry konstruktora przy tworzeniu obiektu.	Domyślny wybór (99% przypadków) dla wszystkich wymaganych zależności.
2. Przez setter (Setter Injection)	Zależność przekazywana przez metodę set...(...) po utworzeniu obiektu.	Wyłącznie dla zależności opcjonalnych (gdy aplikacja ma działać również bez nich).
3. Przez pole (Field Injection)	Adnotacja @Autowired postawiona bezpośrednio nad polem private.	Unikać w kodzie produkcyjnym (dopuszczalne jedynie w klasach testowych).

Wstrzykiwanie przez konstruktor
Przykład, ręcznie, bez Springa:
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    public Customer createCustomer(String name, String email) {
        Customer customer = new Customer(name, email);
        return repository.save(customer);
    }
}

Użycie:
CustomerRepository repository = new OracleCustomerRepository();
CustomerService service = new CustomerService(repository);

Jak to działa:
•	Z pola zniknęło = new OracleCustomerRepository(). Serwis nie wie, jaka to implementacja.
•	Konstruktor przyjmuje CustomerRepository (interfejs) i zapisuje go w polu (this.repository = repository). this. odróżnia pole od parametru o tej samej nazwie.
•	Kto tworzy repozytorium i wybiera implementację? Kod zewnętrzny: tu main, a w aplikacji Spring kontener.
2. Wstrzykiwanie przez konstruktor (Constructor Injection) – analiza krok po kroku
@Repository
public class OracleCustomerRepository implements CustomerRepository {
    @Override
    public Customer save(Customer customer) { /* zapis do Oracle */ }
}

@Service
public class CustomerService {

    private final CustomerRepository repository;

    // Brak @Autowired – przy jednym konstruktorze Spring używa go automatycznie
    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    public Customer createCustomer(String name, String email) {
        Customer customer = new Customer(name, email);
        return repository.save(customer);
    }
}

Co dzieje się w pamięci RAM podczas startu aplikacji?
1.	Spring widzi @Repository oraz @Service i rejestruje obie klasy jako Beany.
2.	Gdy Kontener Springa przystępuje do utworzenia instancji CustomerService, analizuje parametry jego konstruktora. Widzi typ interfejsu CustomerRepository.
3.	Kontener przeszukuje swoją pamięć, odnajduje obiekt OracleCustomerRepository (ponieważ implementuje ten interfejs) i wywołuje konstruktor new CustomerService(oracleCustomerRepository).
4.	Wewnątrz konstruktora instrukcja this.repository = repository; przypisuje adres repozytorium do prywatnego pola na stercie JVM.
5.	Adnotacja @Autowired: Od wersji Spring 4.3, jeśli klasa posiada tylko jeden konstruktor, Spring wstrzykuje zależności automatycznie bez @Autowired. Adnotacja ta jest wymagana tylko wtedy, gdy klasa ma kilka konstruktorów i trzeba wskazać, którego ma użyć Spring.
Dlaczego wstrzykiwanie przez konstruktor jest jedynym zalecanym standardem?
1.	Niezmienność (final): Pola mogą być oznaczone jako private final. Po utworzeniu obiektu referencji nie da się nadpisać ani wyzerować (null), co zapewnia bezpieczeństwo w środowisku wielowątkowym.
2.	Brak niekompletnych obiektów: W Javie nie da się wywołać new CustomerService() bez podania argumentu. Kontener Springa gwarantuje, że jeśli nie znajdzie pasującego Beana w pamięci, zatrzyma start aplikacji błędem (NoSuchBeanDefinitionException), zamiast wstawić null.
3.	Jawność zależności i kontrola architektury: Sygnatura konstruktora od razu pokazuje, czego klasa potrzebuje. Jeśli konstruktor ma 7–8 parametrów, jest to wyraźny sygnał, że klasa łamie zasadę jednej odpowiedzialności (SRP) i należy ją podzielić.
4.	Testowalność bez Springa: W teście jednostkowym tworzysz obiekt zwykłym wywołaniem new CustomerService(atrapa) – bez uruchamiania ciężkiego kontenera Springa i bez używania refleksji.

3. Wstrzykiwanie przez setter vs Wstrzykiwanie przez pole
A. Wstrzykiwanie przez setter (tylko dla zależności opcjonalnych)
@Service
public class CustomerService {

    private final CustomerRepository repository; // Wymagane -> konstruktor + final
    private NotificationSender notificationSender; // Opcjonalne -> setter, brak final

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    @Autowired(required = false) // Jeśli brak Beana w projekcie, Spring nie wyrzuci błędu przy starcie
    public void setNotificationSender(NotificationSender notificationSender) {
        this.notificationSender = notificationSender;
    }

    public Customer createCustomer(String name, String email) {
        Customer customer = repository.save(new Customer(name, email));
        if (notificationSender != null) { // Obowiązkowe zabezpieczenie przed NullPointerException
            notificationSender.send(email, "Witaj, " + name);
        }
        return customer;
    }
}

•	Mechanizm: Parametr required = false instruuje Springa, aby wstrzyknął NotificationSender tylko wtedy, gdy taki Bean istnieje w kontenerze. Ponieważ pole nie jest ustawiane w konstruktorze, nie może mieć modyfikatora final, a przed jego użyciem trzeba sprawdzać != null.
B. Wstrzykiwanie przez pole (@Autowired nad polem) – dlaczego go unikamy?
@Service
public class CustomerService {
    @Autowired

    private CustomerRepository repository; // ANTYWZORZEC w kodzie produkcyjnym
}

•	Wady tego podejścia:
1.	Brak final: Pole musi być mutowalne.
2.	Utrudnione testy jednostkowe: Ponieważ pole jest private, a nie ma konstruktora ani settera, w czystym teście JUnit nie da się przekazać atrapy repozytorium bez użycia mechanizmu refleksji Javy (np. ReflectionTestUtils).
3.	Ukryte zależności: Z zewnątrz (patrząc na API klasy) nie widać, od ilu innych klas zależy ten serwis, co sprzyja tworzeniu przerośniętych klas ("Boskich obiektów").
________________________________________
4. Test jednostkowy bez Springa dzięki DI (Praktyka)
Dzięki temu, że CustomerService przyjmuje interfejs CustomerRepository w konstruktorze, w teście JUnit możesz podstawić własną, lekką implementację działającą wyłącznie na liście w pamięci RAM:
// 1. Lekka atrapa repozytorium (działa w RAM, bez bazy Oracle)
class FakeCustomerRepository implements CustomerRepository {
    private final List<Customer> saved = new ArrayList<>();

    @Override
    public Customer save(Customer customer) {
        saved.add(customer);
        return customer;
    }

    public List<Customer> getSaved() { return saved; }
}

// 2. Błyskawiczny test jednostkowy (zero Springa, czas wykonania ~2 ms)
class CustomerServiceTest {

    @Test
    void shouldCreateCustomerAndSaveIt() {
        // Arrange
        FakeCustomerRepository fake = new FakeCustomerRepository();
        CustomerService service = new CustomerService(fake); // Wstrzykujemy atrapę ręcznie

        // Act
        Customer result = service.createCustomer("Anna", "anna@example.com");

        // Assert
        assertEquals("anna@example.com", result.getEmail());
        assertEquals(1, fake.getSaved().size());
    }
}
________________________________________
8.4. Bean i kontener Springa
Bean to obiekt, którego cyklem życia (tworzeniem, wstrzykiwaniem zależności, usunięciem) zarządza kontener Springa. Nie każdy obiekt w aplikacji jest beanem: Customer tworzony przez new w serwisie to zwykły obiekt. Kontener (ApplicationContext) to „fabryka i magazyn” beanów.
Po co istnieje. Żeby ktoś centralnie wiedział, jakie obiekty istnieją, jak je utworzyć i komu je przekazać. Bez tego wracamy do rozproszonego new.
Jak klasa staje się beanem
Są dwa sposoby:
Sposób	Gdzie stoi	Kiedy
@Component, @Service, @Repository, @Controller	na klasie	klasy, które sami piszemy
@Bean	na metodzie w klasie @Configuration	klasy z bibliotek lub obiekty wymagające własnej konfiguracji (zob. 8.7)
Skanowanie komponentów
Spring szuka klas z adnotacjami w pakiecie klasy startowej i jego podpakietach. Jeśli DemoApplication leży w com.example.demo, to klasa w com.example.demo.customer zostanie znaleziona, a klasa w com.other.app już nie. To częste źródło błędu „brak beana”.
Singleton: domyślny zasięg
Domyślnie na każdy bean przypada jedna instancja w obrębie kontenera (zasięg singleton). Wszyscy, którzy proszą o CustomerService, dostają ten sam obiekt.
Uwagi:
•	To nie jest wzorzec Singleton z książki GoF (z prywatnym konstruktorem i statycznym getInstance()). To po prostu „jedna instancja na kontener”.
•	Skoro obiekt jest współdzielony przez wiele żądań naraz, nie przechowujemy w polach beana danych konkretnego żądania (np. aktualnie obsługiwanego klienta). Dane żądania przekazujemy parametrami metod.
•	Istnieją inne zasięgi (prototype: nowa instancja przy każdym pobraniu; request, session: w aplikacjach webowych), ale rzadko ich potrzebujemy.
Cykl życia beana
1.	Spring wywołuje konstruktor (tworzy obiekt).
2.	Wstrzykuje zależności.
3.	Wywołuje metodę z @PostConstruct (inicjalizacja).
4.	Bean jest gotowy i używany.
5.	Przy zamykaniu aplikacji wywołuje metodę z @PreDestroy (sprzątanie).
Przykład:
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

@Component
public class StartupLogger {

    @PostConstruct
    public void onStart() {
        System.out.println("Bean StartupLogger jest gotowy");
    }

    @PreDestroy
    public void onStop() {
        System.out.println("Aplikacja się zamyka");
    }
}

Jak to działa:
•	@Component czyni z klasy bean. Spring utworzy go przy starcie.
•	@PostConstruct (z pakietu jakarta.annotation) oznacza metodę wywoływaną po wstrzyknięciu zależności, więc można w niej bezpiecznie z nich korzystać (czego nie można w konstruktorze, jeśli polegamy na wstrzyknięciu przez setter lub pole).
•	@PreDestroy oznacza metodę wywoływaną przed usunięciem beana, np. do zamknięcia zasobów.
Podgląd beanów w kontenerze
@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context =
                SpringApplication.run(DemoApplication.class, args);

        CustomerService service = context.getBean(CustomerService.class);
        boolean exists = context.containsBean("customerService");

        System.out.println(service != null);
        System.out.println(exists);
    }
}

Jak to działa:
•	SpringApplication.run(...) zwraca kontener (ConfigurableApplicationContext).
•	getBean(CustomerService.class) prosi o bean po typie.
•	containsBean("customerService") pyta o bean po nazwie. Domyślna nazwa beana to nazwa klasy zaczynająca się małą literą.
•	Tak ręcznie pobiera się beany tylko w celach demonstracyjnych lub diagnostycznych. W normalnym kodzie używamy wstrzykiwania.
8.5. Co dzieje się podczas startu aplikacji
Poniżej uproszczony przebieg dla naszego przykładu (OracleCustomerRepository + CustomerService).
1.	Uruchamia się SpringApplication.run(...), powstaje pusty kontener.
2.	Spring skanuje pakiety i zbiera definicje beanów (informacje o tym, jakie klasy są beanami). Na tym etapie obiekty jeszcze nie powstają.
3.	Spring ustala kolejność tworzenia na podstawie zależności. CustomerService potrzebuje repozytorium, więc repozytorium musi powstać pierwsze.
4.	Przy tworzeniu CustomerService Spring odczytuje parametry jego konstruktora: potrzebny CustomerRepository.
5.	Szuka beanów tego typu. Są trzy możliwości: 0 (błąd: brak beana), 1 (używa go), więcej niż 1 (błąd niejednoznaczności, o ile nie rozstrzygnie go @Primary lub @Qualifier; zob. 8.9).
6.	Znajduje OracleCustomerRepository i tworzy go (wywołanie konstruktora).
7.	Tworzy CustomerService, przekazując mu repozytorium.
8.	Dla beanów wymagających tego (np. z @Transactional) tworzy proxy opakowujące obiekt. Wywołuje metody @PostConstruct.
9.	Kontener jest gotowy, aplikacja przyjmuje żądania.
Schemat:
ApplicationContext (kontener)
 ├── oracleCustomerRepository  (OracleCustomerRepository)
 └── customerService           (CustomerService)
        └── ma wstrzyknięty: oracleCustomerRepository
8.6. Adnotacje oznaczające komponenty
Definicja. Adnotacje komponentów to „stereotypy”: oznaczają klasę jako bean i jednocześnie mówią, jaką rolę pełni w architekturze.
Adnotacja	Gdzie stoi	Znaczenie
@Component	dowolna klasa	ogólny bean, gdy żadna inna rola nie pasuje
@Service	klasa warstwy usług	logika biznesowa
@Repository	klasa dostępu do danych	operacje na bazie, plus tłumaczenie wyjątków
@Controller	klasa warstwy webowej	obsługa żądań HTTP (widoki)
@RestController	klasa warstwy webowej	obsługa żądań HTTP, odpowiedzi jako dane (JSON)

Po co tyle adnotacji, skoro działają podobnie
•	Czytelność: nazwa mówi, jaką rolę pełni klasa.
•	Dodatkowe zachowania: @Repository włącza tłumaczenie wyjątków (wyjątki specyficzne dla technologii bazy są zamieniane na jednolity DataAccessException ze Springa).
•	@RestController to @Controller + @ResponseBody: wartość zwracana z metody trafia do ciała odpowiedzi HTTP (jako JSON), a nie jest nazwą widoku.
•	Interfejsy Spring Data JPA (rozszerzające JpaRepository) nie potrzebują @Repository: Spring Data sam tworzy dla nich implementację i rejestruje ją jako bean.
Przykład: łańcuch Repository → Service → Controller
@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // metody obsługujące endpointy: w rozdziale o Controllerze
}

Jak to działa:
•	@RestController czyni klasę beanem i oznacza, że obsługuje żądania HTTP.
•	@RequestMapping("/customers") ustala wspólny początek adresów endpointów tej klasy.
•	Konstruktor prosi o CustomerService. Spring wstrzykuje bean serwisu, który wcześniej dostał repozytorium.
•	Powstaje łańcuch: Repository → Service → Controller. Każde ogniwo dostaje w konstruktorze to, na czym polega, a Spring tworzy je w odpowiedniej kolejności.
8.7. @Configuration i @Bean
Definicja. Klasa oznaczona @Configuration zawiera metody oznaczone @Bean. Wartość zwrócona z takiej metody staje się beanem w kontenerze.
Po co istnieje. Nie zawsze możemy dodać @Component do klasy: np. klasa pochodzi z biblioteki, której kodu nie edytujemy. Czasem obiekt wymaga też specjalnej konfiguracji przy tworzeniu.
Przykład: bean Clock
Clock (z java.time) to źródło aktualnego czasu. Wstrzykiwanie go zamiast wołania Instant.now() ułatwia testowanie.
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}

Jak to działa:
•	@Configuration mówi Springowi, że ta klasa zawiera definicje beanów.
•	@Bean na metodzie clock() oznacza: „wynik tej metody zarejestruj jako bean”.
•	Typ beana to typ zwracany (Clock), a nazwa to nazwa metody (clock).
•	Clock.systemUTC() zwraca zegar pokazujący rzeczywisty czas w UTC.
Użycie (rozszerzona wersja serwisu, wyłącznie na potrzeby tego przykładu; w dalszych rozdziałach CustomerService jej nie ma):
@Service
public class CustomerService {

    private final CustomerRepository repository;
    private final Clock clock;

    public CustomerService(CustomerRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public Customer createCustomer(String name, String email) {
        System.out.println("Tworzenie klienta o czasie: " + Instant.now(clock));
        return repository.save(new Customer(name, email));
    }
}

Test z zegarem „zamrożonym”:
Clock fixedClock = Clock.fixed(
        Instant.parse("2025-01-01T10:00:00Z"), ZoneOffset.UTC);

CustomerService service =
        new CustomerService(new FakeCustomerRepository(), fixedClock);

Jak to działa: w produkcji Spring wstrzykuje zegar systemowy, a w teście podajemy zegar, który zawsze pokazuje 1 stycznia 2025, 10:00 UTC. Wynik jest powtarzalny, bo nie zależy od chwili uruchomienia testu.
Przykład: PasswordEncoder
@Configuration
public class SecurityBeans {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

Uwagi:
•	BCryptPasswordEncoder haszuje hasła algorytmem BCrypt (hasła nigdy nie przechowuje się jawnie).
•	Samo BCryptPasswordEncoder wymaga biblioteki spring-security-crypto.
•	Uwaga: dodanie spring-boot-starter-security powoduje, że domyślnie wszystkie endpointy są zabezpieczone (wymagane logowanie). To zachowanie omawiamy w rozdziale o bezpieczeństwie.
Autokonfiguracja
Wiele beanów powstaje bez naszego udziału. Przykład: Spring Boot po wykryciu biblioteki Jackson sam tworzy bean ObjectMapper (zamiana obiektów na JSON i odwrotnie). Możemy go wstrzyknąć do własnej klasy bez żadnej konfiguracji. To działanie @EnableAutoConfiguration.
@Service czy @Bean?
Sytuacja	Wybór
Własna klasa, którą możemy edytować	@Component / @Service / @Repository
Klasa z cudzej biblioteki	@Bean
Obiekt wymagający złożonej konfiguracji przy tworzeniu	@Bean
Wybór implementacji zależnie od ustawień	@Bean
8.8. Interfejs i implementacja w DI
Definicja. W DI zależymy od interfejsu, a Spring dostarcza implementację. Klasa zna tylko typ interfejsu.
Po co. Możemy zmienić implementację (inny sposób wysyłania powiadomień, inna baza), nie zmieniając klas, które z niej korzystają.
Przykład: powiadomienia
public interface NotificationSender {

    void send(String to, String message);
}
Java
@Component
public class EmailNotificationSender implements NotificationSender {

    @Override
    public void send(String to, String message) {
        System.out.println("E-mail do " + to + ": " + message);
    }
}

@Service
public class AlertService {

    private final NotificationSender sender;

    public AlertService(NotificationSender sender) {
        this.sender = sender;
    }

    public void alert(String email) {
        sender.send(email, "Uwaga! Zdarzyło się coś ważnego.");
    }
}
Jak to działa:
•	NotificationSender to umowa: umiemy wysłać komunikat do adresata.
•	EmailNotificationSender to jedyna implementacja i bean (@Component).
•	AlertService w konstruktorze prosi o NotificationSender. Spring znajduje jedyny bean tego typu (EmailNotificationSender) i go wstrzykuje.
•	Gdy zechcemy wysyłać SMS-y, dodamy nową implementację, a AlertService zostanie bez zmian.
Interfejsy Spring Data JPA
W rozdziałach o bazach danych użyjemy:
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    boolean existsByEmail(String email);
}
Nie piszemy tu żadnej klasy. Spring Data generuje implementację (obiekt typu proxy) i rejestruje ją jako bean, więc można ją wstrzyknąć do serwisu tak samo jak zwykłe repozytorium.
Ostrzeżenie: to inny CustomerRepository niż w 8.1. W jednym projekcie może istnieć tylko jeden typ o tej nazwie w tym pakiecie. Przerabiając rozdział na wersję z JPA, usuń własny interfejs i klasę OracleCustomerRepository.
8.9. Wiele beanów tego samego typu
Problem. Gdy kontener ma kilka beanów pasujących do wymaganego typu, Spring nie wie, którego wybrać, i aplikacja się nie uruchomi (NoUniqueBeanDefinitionException).
Przykład, druga implementacja:
@Component
public class SmsNotificationSender implements NotificationSender {

    @Override
    public void send(String to, String message) {
        System.out.println("SMS do " + to + ": " + message);
    }
}

Teraz AlertService prosi o NotificationSender, a są dwa takie beany (emailNotificationSender i smsNotificationSender). Start aplikacji kończy się błędem niejednoznaczności.
Rozwiązanie 1: @Primary
Oznacza „bean domyślny”, wybierany, gdy nie podano nic innego.
@Component
@Primary
public class EmailNotificationSender implements NotificationSender { ... }
Rozwiązanie 2: @Qualifier
Wskazuje konkretny bean po nazwie, w miejscu wstrzykiwania.
@Service
public class AlertService {

    private final NotificationSender sender;

    public AlertService(@Qualifier("smsNotificationSender") NotificationSender sender) {
        this.sender = sender;
    }
}

Jak to działa:
•	Nazwa beana domyślnie to nazwa klasy z małej litery: SmsNotificationSender daje smsNotificationSender.
•	@Qualifier ma pierwszeństwo przed @Primary: jeśli oba są obecne, wygrywa jawne wskazanie.
•	Nie polegaj na tym, że Spring dopasuje bean po nazwie parametru (to działa jako ostatnia deska ratunku, ale jest kruche przy refaktoryzacji).
Rozwiązanie 3: wszystkie naraz
@Service
public class AlertService {

    private final List<NotificationSender> senders;

    public AlertService(List<NotificationSender> senders) {
        this.senders = senders;
    }

    public void alert(String email) {
        for (NotificationSender sender : senders) {
            sender.send(email, "Uwaga!");
        }
    }
}

Spring wstrzykuje listę wszystkich beanów danego typu. Serwis wysyła powiadomienie każdym kanałem.
8.10. Typowe błędy
Błąd	Przyczyna	Rozwiązanie
Brak beana (NoSuchBeanDefinitionException)	klasa bez adnotacji albo poza skanowanym pakietem	dodać @Service/@Component albo przenieść klasę pod pakiet klasy startowej
NoUniqueBeanDefinitionException	kilka beanów tego samego typu	@Primary, @Qualifier albo wstrzyknięcie List<...>
NullPointerException na zależności	obiekt utworzony przez new zamiast przez Springa, więc nikt nic nie wstrzyknął	pobierać obiekt z kontenera (wstrzykiwanie), nie tworzyć przez new
Cykl zależności	A potrzebuje B, a B potrzebuje A	przeprojektować (wydzielić trzecią klasę); nie ratować się wstrzykiwaniem przez pole
Stan w singletonie	dane żądania w polu beana współdzielonego przez wszystkie wątki	przekazywać dane parametrami metod

Przykładowy komunikat o braku beana
APPLICATION FAILED TO START

Description:
Parameter 0 of constructor in com.example.demo.customer.CustomerService
required a bean of type 'com.example.demo.customer.CustomerRepository'
that could not be found.

Action:
Consider defining a bean of type
'com.example.demo.customer.CustomerRepository' in your configuration.
Jak go czytać:
•	„Parameter 0 of constructor in … CustomerService” mówi, że chodzi o pierwszy parametr konstruktora serwisu.
•	„required a bean of type … CustomerRepository that could not be found” to sedno: Spring nie znalazł beana tego typu.
•	Sekcja „Action” podpowiada rozwiązanie. Najczęściej brakuje @Repository na implementacji albo klasa leży poza skanowanym pakietem.
Przykład NPE przez new
Java
CustomerService service = new CustomerService(null);
service.createCustomer("Anna", "anna@example.com"); // NullPointerException
Serwis stworzony „ręcznie” z null nie ma repozytorium, więc repository.save(...) rzuca wyjątek. Podobnie dzieje się, gdy w aplikacji Spring zrobimy new CustomerController() zamiast pozwolić Springowi go utworzyć: zależności nie zostaną wstrzyknięte.
Najważniejsze do zapamiętania
1.	IoC to zasada: obiekty tworzy i łączy framework, nie nasz kod.
2.	DI to technika realizująca IoC: obiekt dostaje zależności z zewnątrz.
3.	Bean to obiekt zarządzany przez kontener Springa (ApplicationContext).
4.	Domyślny sposób wstrzykiwania to konstruktor (dla zależności wymaganych), z polami final.
5.	Przy jednym konstruktorze @Autowired nie jest potrzebne.
6.	Zależymy od interfejsów, Spring dostarcza implementację.
7.	Spring skanuje pakiet klasy startowej i podpakiety.
8.	Domyślnie bean jest singletonem na kontener, więc nie trzymamy w nim stanu żądania.
9.	@Component/@Service/@Repository stawiamy na własnych klasach, @Bean na metodach w @Configuration.
10.	Kilka beanów tego samego typu rozstrzygamy przez @Primary, @Qualifier albo List<...>.
Pytania kontrolne
1.	Jaka jest różnica między IoC a DI?
2.	Czym jest bean i czym różni się od zwykłego obiektu?
3.	Jakie są trzy formy wstrzykiwania zależności? Którą wybieramy domyślnie i dlaczego?
4.	Dlaczego final na polu nie gwarantuje, że zależność nie będzie null? Kto daje tę gwarancję w aplikacji Spring?
5.	Co robi @SpringBootApplication? Z jakich adnotacji się składa?
6.	Dlaczego klasa poza pakietem klasy startowej może nie zostać znaleziona?
7.	Co oznacza, że bean jest singletonem? Czym to się różni od wzorca Singleton?
8.	Kiedy użyjesz @Bean, a kiedy @Service?
9.	Co się stanie, gdy dwa beany implementują ten sam interfejs, a serwis prosi o ten interfejs? Podaj dwa sposoby rozwiązania.
10.	Dlaczego wstrzykiwanie przez konstruktor ułatwia testy jednostkowe?
Ćwiczenia
1.	Napisz klasy Customer, CustomerRepository (interfejs z save), OracleCustomerRepository i CustomerService w wersji z new wewnątrz serwisu. Wskaż w kodzie trzy problemy z 8.1.
2.	Przepisz CustomerService tak, aby przyjmował repozytorium przez konstruktor. Złóż obiekty ręcznie w main.
3.	Dodaj adnotacje @Repository i @Service i uruchom aplikację Spring Boot. Pobierz CustomerService z kontenera przez getBean i wywołaj createCustomer.
4.	Napisz test JUnit 5 z FakeCustomerRepository, który sprawdza, że createCustomer zapisuje dokładnie jednego klienta.
5.	Dodaj NotificationSender z dwiema implementacjami. Wywołaj błąd NoUniqueBeanDefinitionException, a potem napraw go najpierw przez @Primary, potem przez @Qualifier.
6.	Przenieś klasę OracleCustomerRepository do pakietu poza com.example.demo. Zaobserwuj komunikat błędu przy starcie i wyjaśnij jego przyczynę własnymi słowami.
SEKCJA 9 - Spring Boot, konfiguracja i warstwy
9.1. Klasa startowa (@SpringBootApplication)
Każda aplikacja Spring Boot posiada jeden główny punkt wejścia, od którego maszyna wirtualna Javy (JVM) rozpoczyna wykonywanie programu.
package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}

Szczegółowe wyjaśnienie mechanizmów (co dzieje się podczas uruchamiania)
•	Sygnatura metody startowej:
o	public – metoda musi być widoczna z zewnątrz, aby proces JVM mógł ją wywołać przy starcie.
o	static – metoda należy bezpośrednio do klasy Application, a nie do jej instancji; JVM uruchamia ją zanim w pamięci powstanie jakikolwiek obiekt.
o	void – metoda nie zwraca żadnej wartości po zakończeniu pracy.
o	main(String[] args) – jedyna nazwa i sygnatura rozpoznawana przez JVM jako punkt startowy programu; tablica args przechwytuje parametry przekazane z linii poleceń (np. --server.port=9090).
•	Instrukcja SpringApplication.run(Application.class, args): Uruchamia cały ekosystem Spring Boot: tworzy w pamięci Kontener IoC (ApplicationContext), skanuje klasy projektu, rejestruje Beany, nawiązuje połączenie z bazą danych oraz uruchamia wbudowany serwer HTTP (domyślnie Apache Tomcat na porcie 8080), który utrzymuje aplikację przy życiu i nasłuchuje na żądania z sieci.
•	Adnotacja @SpringBootApplication (3 w 1):
1.	@Configuration – pozwala definiować w tej klasie metody fabrykujące @Bean.
2.	@EnableAutoConfiguration – skanuje plik pom.xml (Classpath) i automatycznie konfiguruje potrzebne komponenty (np. serwer webowy, Hibernate, konwerter JSON Jackson).
3.	@ComponentScan – przeszukuje pakiet klasy Application (com.example.demo) oraz wszystkie jego podpakiety w poszukiwaniu klas oznaczonych @Component, @Service, 
@Repository, @RestController.
o	(Pułapka: Klasa startowa musi leżeć w głównym pakiecie projektu. Jeśli utworzysz pakiet obok niego, np. com.example.other, skanowanie go pominie i Spring zignoruje wszystkie klasy w tym pakiecie).
________________________________________

9.2 Podział na warstwy
9.2. Podział na warstwy (Architektura warstwowa)
Aplikacje w Spring Boot dzieli się na odizolowane warstwy, z których każda ma ściśle określoną odpowiedzialność (zasada Separation of Concerns).
Warstwa	Adnotacja / Typ	Odpowiedzialność w systemie	Czego NIE powinna robić?
Controller	@RestController	Obsługa warstwy sieciowej (HTTP): odbieranie żądań (GET, POST, PUT, DELETE), walidacja danych wejściowych, wywoływanie Serwisu i budowanie odpowiedzi HTTP (statusy 200, 201, 404 + JSON).	Nie powinna zawierać reguł biznesowych, obliczeń ani bezpośrednich odwołań do Repository.
Service	@Service	Warstwa logiki biznesowej: sprawdzanie reguł aplikacji (np. unikalność danych, uprawnienia, kalkulacje), zarządzanie transakcjami (@Transactional) i koordynacja operacji.	Nie powinna znać pojęć HTTP (ResponseEntity, HttpStatus) ani pisać zapytań SQL.
Repository	interface extends JpaRepository	Warstwa dostępu do danych: komunikacja z bazą danych (zapis, odczyt, usuwanie rekordów).	Nie powinna podejmować decyzji biznesowych ani ustawiać statusów HTTP.
Entity	@Entity	Klasa odwzorowująca tabelę w bazie danych (pola klasy = kolumny tabeli). Zarządzana przez Hibernate.	Nie powinna być wysyłana bezpośrednio w odpowiedziach API na zewnątrz (ryzyko wycieku wrażliwych pól lub błędów serializacji).
DTO	record / class	Data Transfer Object – obiekt określający dokładny kształt danych przyjmowanych w żądaniu HTTP (Request DTO) oraz odsyłanych do klienta (Response DTO).	

 


9.3 Service - logika biznesowa na praktycznym przykładzie
Service to klasa, w której umieszczamy logikę biznesową aplikacji. Odpowiada za podjęcie decyzji, co należy zrobić z otrzymanymi danymi, może sprawdzać reguły biznesowe i korzysta z Repository, gdy potrzebuje odczytać lub zapisać dane.
Najprościej: Controller przyjmuje żądanie HTTP, Service decyduje i koordynuje wykonanie operacji, a Repository komunikuje się z bazą danych. Service nie powinien zajmować się szczegółami HTTP ani samodzielnie pisać SQL.
9.3.1 Dlaczego nie umieszczać całej logiki w Controllerze?
Wyobraź sobie rejestrację klienta. Trzeba sprawdzić, czy e-mail nie jest już zajęty, utworzyć obiekt klienta i zapisać go w bazie. To są reguły aplikacji, a nie zadania związane z obsługą HTTP.
Gdyby cała logika znalazła się w Controllerze, kontroler szybko stałby się duży i trudny do testowania. Umieszczenie jej w Service pozwala używać tej samej logiki z różnych miejsc, np. z kilku endpointów, zadań cyklicznych lub innych części aplikacji.
9.3.2 Przykład – CustomerService
Załóżmy, że mamy już encję Customer z polami name i email oraz CustomerRepository, który udostępnia metody existsByEmail(...) i save(...). Service wykorzysta repozytorium do sprawdzenia i zapisania klienta.
Plik: CustomerService.java
package com.example.demo.customer;

import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer createCustomer(String name, String email) {
        if (customerRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Ten e-mail jest już zajęty");
        }

        Customer customer = new Customer(name, email);

        return customerRepository.save(customer);
    }
}

9.3.3 Szczegółowe wyjaśnienie mechanizmów (co dzieje się w pamięci i bazie)
1. @Service – zarządzanie cyklem życia obiektu (Spring Bean)
•	W standardowej Javie obiekty tworzy się ręcznie operatorem new. W Springu zarządza nimi kontener aplikacji (IoC Container).
•	Adnotacja @Service instruuje Springa, aby podczas startu aplikacji automatycznie utworzył jedną instancję klasy CustomerService (tzw. Bean, domyślnie wzorzec Singleton) i przechowywał ją w pamięci.
•	Gdy inne klasy (np. CustomerController) poproszą o ten serwis, Spring przekaże im dokładnie tę gotową instancję.
2. private final CustomerRepository + Konstruktor (Constructor Injection)
•	Klasa CustomerService potrzebuje dostępu do bazy danych, więc jej zależnością jest CustomerRepository.
•	Brak operatora new: CustomerRepository jest interfejsem, więc nie da się utworzyć jego instancji przez new CustomerRepository(). Podczas uruchamiania aplikacji Spring Data JPA generuje w pamięci klasę implementującą ten interfejs (Dynamic Proxy).
•	Wstrzykiwanie przez konstruktor: Gdy Spring tworzy obiekt CustomerService, analizuje parametry jego konstruktora, znajduje w pamięci wygenerowane CustomerRepository i automatycznie przekazuje je jako argument.
•	Modyfikator final: Wymusza przypisanie wartości do pola customerRepository podczas tworzenia obiektu i blokuje możliwość jej nadpisania lub wyzerowania (null) w trakcie działania aplikacji.
3. public Customer createCustomer(String name, String email) – sygnatura metody
•	public – metoda stanowi publiczne API serwisu, dzięki czemu może zostać wywołana z warstwy wyższej (np. z CustomerController).
•	Customer – typ zwracany. Metoda zobowiązuje się zwrócić obiekt encji Customer (w tym przypadku zaktualizowany o dane nadane przez bazę, takie jak klucz główny id).
•	(String name, String email) – parametry wejściowe przekazane z warstwy wyższej.
4. if (customerRepository.existsByEmail(email)) – zapytanie walidacyjne
•	Zanim nastąpi zapis do bazy, serwis wykonuje sprawdzenie reguły biznesowej (unikalność adresu e-mail).
•	Spring Data JPA tłumaczy nazwę metody existsByEmail na zoptymalizowane zapytanie SQL (np. SELECT count(*) > 0 FROM customers WHERE email = ?), które zwraca typ logiczny boolean (true lub false).
5. throw new IllegalArgumentException(...) – przerwanie wykonania i obsługa błędu
•	Jeśli metoda existsByEmail zwróci true, warunek if jest spełniony.
•	Instrukcja throw natychmiast przerywa wykonywanie metody createCustomer – kolejne linijki kodu (tworzenie obiektu i save) nie zostaną wykonane.
•	Rzucony wyjątek przerywa transakcję i propaguje w górę stosu wywołań (do kontrolera), gdzie przechwytuje go globalny @ExceptionHandler i mapuje na odpowiedź HTTP z kodem błędu (np. 409 Conflict lub 400 Bad Request).
6. Customer customer = new Customer(name, email); – instancjonowanie encji
•	Jeśli e-mail nie istnieje w bazie (false), tworzony jest nowy obiekt klasy @Entity (Customer).
•	Na tym etapie obiekt istnieje wyłącznie w pamięci RAM maszyny wirtualnej Javy (JVM). Nie jest jeszcze powiązany z sesją Hibernate'a (stan Transient), a jego pole @Id ma wartość null.
7. return customerRepository.save(customer); – utrwalenie w bazie (Persistence)
•	Obiekt customer zostaje przekazany do metody save() z interfejsu JpaRepository.
•	Pod spodem Hibernate otwiera transakcję, generuje zapytanie SQL INSERT INTO customers (name, email) VALUES (?, ?) i wykonuje je na bazie danych.
•	Baza danych zapisuje rekord i generuje klucz główny (id).
•	Metoda save() zwraca zarządzaną przez Hibernate'a instancję encji Customer (już z uzupełnionym polem id), a instrukcja return oddaje ten obiekt do miejsca wywołania (np. do kontrolera).



9.3.4 Co dokładnie dzieje się po wywołaniu metody?
Customer saved = customerService.createCustomer("Jan Kowalski", "jan@example.com");
1. Inna klasa, np. Controller, wywołuje metodę createCustomer(...) i przekazuje jej dwa argumenty.
2. Service otrzymuje je w parametrach name i email.
3. Service pyta Repository, czy e-mail już istnieje.
4. Jeśli istnieje – zgłasza wyjątek i nie przechodzi do zapisu.
5. Jeśli nie istnieje – tworzy obiekt Customer.
6. Wywołuje customerRepository.save(customer).
7. Repository i mechanizmy JPA/Hibernate zapisują dane w bazie.
8. Zapisany obiekt wraca do Service, a następnie do miejsca wywołania.
9.3.5 Jak Controller korzysta z Service?
Controller nie wykonuje sam sprawdzania e-maila ani zapisu. Wywołuje gotową metodę Service i zajmuje się odpowiedzią HTTP. Przykładowy fragment:
Customer created = customerService.createCustomer(request.name(), request.email());
return ResponseEntity.status(HttpStatus.CREATED).body(created);
Pierwsza linia wywołuje logikę biznesową i odbiera wynik. Druga buduje odpowiedź HTTP 201 Created. W rzeczywistym API zwykle zwracamy DTO odpowiedzi zamiast bezpośrednio encję – temat DTO jest omówiony w sekcji 11.
9.3.6 Najważniejsze zasady dotyczące Service
• Service jest zwykłą klasą Java oznaczoną najczęściej adnotacją @Service.
• Zawiera logikę biznesową, czyli reguły i decyzje aplikacji.
• Może korzystać z jednego lub kilku Repository.
• Zależności przekazujemy zwykle przez konstruktor; nie tworzymy ich ręcznie przez new.
• Service nie powinien zależeć od szczegółów HTTP ani wykonywać ręcznie SQL.
• Metody Service przyjmują i zwracają typy Javy, np. DTO lub encje, a nie statusy HTTP.
Do zapamiętania: Controller mówi „kto i o co prosi”, Service decyduje „co aplikacja ma zrobić”, a Repository wykonuje operacje na danych.
9.4. Konfiguracja i profile (application.yml / .properties)
Konfigurację techniczną aplikacji (port serwera, adres bazy danych, poziom logowania) oddziela się od kodu Javy, umieszczając ją w folderze src/main/resources w jednym z dwóch równoważnych formatów:
•	application.properties (zapis płaski klucz=wartość):
properties
server.port=8080
spring.application.name=customer-api
spring.datasource.url=jdbc:oracle:thin:@//localhost:1521/FREEPDB1

application.yml (zapis hierarchiczny YAML – czytelniejszy przy rozbudowanej konfiguracji):
yaml
server:
  port: 8080

spring:
  application:
    name: customer-api
  datasource:
    url: jdbc:oracle:thin:@//localhost:1521/FREEPDB1

Profile środowiskowe (dev, test, prod)
Aplikacja działa w różnych warunkach (lokalny komputer programisty, środowisko testowe, serwer produkcyjny). Zamiast ręcznie edytować pliki przed każdym uruchomieniem, tworzy się osobne pliki profili:
•	application-dev.yml – konfiguracja deweloperska (np. lokalna baza w Dockerze, pokazywanie zapytań SQL show-sql: true).
•	application-prod.yml – konfiguracja produkcyjna (np. prawdziwy serwer bazodanowy, wyłączone logowanie szczegółów).
•	Aktywny profil ustawia się w głównym pliku (spring.profiles.active=dev) lub przy uruchamianiu aplikacji flagą --spring.profiles.active=prod.
Bezpieczeństwo sekretów (Zmienne środowiskowe)
•	Zakaz commitowania haseł do repozytorium Git: W plikach application.yml nigdy nie wpisuje się na sztywno prawdziwych haseł do baz danych ani kluczy API.
•	Zamiast tego odwołujemy się do zmiennych środowiskowych systemu operacyjnego (lub pliku .env ignorowanego przez .gitignore) za pomocą składni ${NAZWA_ZMIENNEJ}:
yaml
spring:
  datasource:
    username: ${DB_USERNAME}
    
password: ${DB_PASSWORD}

 (Można też podać wartość domyślną na wypadek braku zmiennej w systemie: ${SERVER_PORT:8080} – jeśli zmienna nie istnieje, Spring użyje 8080).


ROZDZIAŁ V - REST API W SPRING WEB
SEKCJA 10 - HTTP i projektowanie endpointów
HTTP – request i response jako umowa klient–serwer
HTTP (Hypertext Transfer Protocol) to protokół komunikacji klienta z serwerem. Request (żądanie) to wiadomość wysyłana przez klienta; response (odpowiedź) to wiadomość zwracana przez serwer. API określa, jakie żądania są dostępne, jakie dane przyjmują i jakie odpowiedzi zwracają.
POST /api/customers HTTP/1.1
Content-Type: application/json

{
  "name": "Anna",
  "email": "anna@example.com"
}
POST wskazuje metodę, /api/customers ścieżkę zasobu, a Content-Type informuje, że body jest JSON-em. Body zawiera dane klienta. Serwer może zwrócić np. status 201 Created i JSON z identyfikatorem nowego klienta. Request i response są kontraktem między frontendem a backendem – obie strony muszą zgadzać się co do nazw pól i formatów danych.
10.1 Czym jest HTTP?
HTTP (Hypertext Transfer Protocol) to protokół komunikacji pomiędzy klientem a serwerem. W aplikacji full-stack:
•	frontend (np. React) wyświetla interfejs i wysyła żądania;
•	backend (Java + Spring Boot) odbiera je, wykonuje logikę i komunikuje się z bazą;
•	HTTP jest sposobem wymiany żądań i odpowiedzi.
React nie komunikuje się bezpośrednio z bazą danych. Zwykle wysyła żądanie do API backendu.
10.2 API, REST API i endpoint
API (Application Programming Interface) to interfejs umożliwiający komunikację pomiędzy częściami oprogramowania.
REST API udostępnia zasoby przez HTTP według zasad stylu REST. Zasobem może być np. klient, użytkownik, projekt lub zamówienie.
Endpoint to punkt API identyfikowany przez metodę HTTP i ścieżkę. Określa operację na zasobie.
Przykład:
GET /api/customers/42
•	GET - metoda HTTP;
•	/api/customers/42 - ścieżka;
•	42 - identyfikator klienta.
10.3 Podstawowe metody HTTP
Metoda	Zastosowanie	Przykład
GET	Pobranie danych	GET /customers/42
POST	Utworzenie zasobu lub wykonanie operacji	POST /customers
PUT	Zastąpienie reprezentacji zasobu	PUT /customers/42
PATCH	Częściowa aktualizacja zasobu	PATCH /customers/42
DELETE	Usunięcie zasobu	DELETE /customers/42

GET służy do odczytu. Nie powinien zmieniać stanu zasobu na serwerze.
POST zwykle tworzy nowy zasób w kolekcji. Może też służyć do operacji, które nie pasują naturalnie do odczytu lub aktualizacji.
PUT zastępuje reprezentację zasobu przekazanymi danymi. W projekcie trzeba ustalić, czy wszystkie pola muszą być podane i co oznacza brak pola. Nie traktuj PUT jako automatycznego „zmień tylko to, co przysłano” - to rola PATCH.
PATCH służy do częściowej aktualizacji. Dokładny format zmian zależy od kontraktu API, np. może to być prosty DTO z polami do zmiany lub format JSON Patch/Merge Patch.
DELETE usuwa zasób lub oznacza go jako usunięty, jeśli tak działa system.
10.4 Idempotentność
Idempotentność oznacza, że wielokrotne wykonanie tego samego żądania prowadzi do takiego samego stanu końcowego na serwerze jak wykonanie go jeden raz.
•	GET - idempotentny;
•	PUT - idempotentny;
•	DELETE - idempotentny;
•	POST - nie musi być idempotentny.

Przykład: wysłanie pięć razy tego samego PUT /customers/42 z tymi samymi danymi powinno pozostawić klienta w tym samym stanie. Wysłanie kilka razy POST /customers może utworzyć kilka rekordów, jeśli API nie ma mechanizmu deduplikacji.
Przy DELETE kolejne odpowiedzi mogą być różne (np. 204, a następnie 404), ale stan zasobu pozostaje usunięty.
10.5 Jak wygląda żądanie HTTP (Request)?
Żądanie HTTP to wiadomość wysyłana przez klienta do serwera. Najważniejsze elementy:
1. Metoda i ścieżka - określają rodzaj operacji i zasób, np. GET /api/customers/42.
2. Headers (nagłówki) - dodatkowe informacje o żądaniu.
3. Body (treść) - opcjonalne dane przesyłane do backendu.
4. Parametry URL - wartości w ścieżce lub po znaku ?.
Typowe nagłówki:
•	Content-Type: application/json - format wysyłanego body;
•	Accept: application/json - format odpowiedzi, którego klient oczekuje;
•	Authorization: Bearer ... - dane uwierzytelniające, np. token.
Przykładowe body żądania POST:
{
  "name": "Jan Kowalski",
  "email": "jan@example.com"
}
10.6 Path Variable a Query Parameter
Path Variable jest częścią ścieżki i zwykle identyfikuje konkretny zasób:
GET /api/customers/42
Query Parameter występuje po ? i zwykle doprecyzowuje pobieranie danych:
GET /api/customers?page=1&size=20

Tutaj page=1 i size=20 są parametrami zapytania. Mogą służyć do stronicowania, filtrowania i sortowania.
10.7 Jak wygląda odpowiedź HTTP (Response)?
Odpowiedź zawiera:
•	status code - wynik żądania;
•	headers - metadane odpowiedzi;
•	body - zwracane dane, najczęściej JSON.
Przykład:
HTTP/1.1 200 OK
Content-Type: application/json
 
{
  "id": 42,
  "name": "Jan Kowalski",
  "email": "jan@example.com"
}
 
Nie każda odpowiedź musi mieć body. 204 No Content oznacza sukces bez treści.
10.8 Najważniejsze statusy HTTP
Status	Znaczenie	Typowa sytuacja
200 OK	Sukces z treścią	Odczyt lub aktualizacja
201 Created	Utworzenie zasobu	Nowy klient
204 No Content	Sukces bez treści	Usunięcie lub operacja bez wyniku
400 Bad Request	Błędne żądanie	Niepoprawne dane wejściowe
401 Unauthorized	Brak prawidłowego uwierzytelnienia	Brak lub nieprawidłowy token
403 Forbidden	Brak uprawnień	Zalogowany użytkownik nie ma dostępu
404 Not Found	Nie znaleziono zasobu	Brak klienta o danym ID
409 Conflict	Konflikt ze stanem zasobu	E-mail jest już zajęty
500 Internal Server Error	Nieoczekiwany błąd serwera	Nieobsłużona awaria

401 vs 403: 401 mówi, że serwer nie potwierdził tożsamości użytkownika. 403 oznacza, że tożsamość jest znana, ale użytkownik nie ma prawa wykonać operacji.
10.9 Projektowanie adresów REST
Adresy powinny opisywać zasoby, najczęściej rzeczownikami w liczbie mnogiej:
•	/customers;
•	/customers/42;
•	/projects;
•	/projects/10/feedback.
Czynność wynika z metody HTTP, a ścieżka opisuje zasób. Unikaj nazw typu /getCustomers, /createCustomer i /deleteCustomer/42.
Nie ujawniaj w odpowiedzi danych wewnętrznych, takich jak hasła, tokeny, pełne stack trace czy szczegóły infrastruktury.
Po tej sekcji powinieneś umieć: wyjaśnić request i response, odróżnić headers/body/path/query, dobrać metodę HTTP i status, opisać idempotentność oraz zaprojektować proste adresy REST.
SEKCJA 11 - Controller, DTO, walidacja i obsługa błędów
11.0. Wprowadzenie: DTO – dlaczego nie przesyłamy bezpośrednio encji?
DTO (Data Transfer Object) to prosty, niemutowalny obiekt służący wyłącznie do przenoszenia danych na granicy aplikacji (między frontendem a backendem). Dzielimy je zawsze na dwa osobne typy:
•	Request DTO (np. CreateCustomerRequest) – opisuje dane przychodzące od klienta w żądaniu HTTP.
•	Response DTO (np. CustomerResponse) – opisuje dane odsyłane klientowi w odpowiedzi HTTP.
Dlaczego NIE używamy encji @Entity w kontrolerze?
1.	Bezpieczeństwo danych: Encja bazodanowa może zawierać poufne kolumny (np. passwordHash, pesel, wewnętrzne flagi administracyjne), które przez przypadek wyciekłyby w JSON-ie do przeglądarki.
2.	Ochrona przed wstrzyknięciem pól: Gdyby kontroler przyjmował encję Customer, użytkownik mógłby wysłać w JSON-ie "id": 5 i nadpisać dane innego klienta w bazie.
3.	Niezależność API od bazy: Zmiana nazwy kolumny w bazie Oracle nie psuje kontraktu z frontendem – poprawiasz tylko mapowanie na DTO.
________________________________________
Jak to wygląda w praktyce? (Od tekstu JSON do obiektu Javy i z powrotem)
1. Co przychodzi z sieci (Frontend ➔ Backend):
Frontend wysyła żądanie HTTP z surowym tekstem w formacie JSON:
POST /api/customers
Content-Type: application/json

{
  "name": "Jan Kowalski",
  "email": "jan@example.com"
}

2. Jak budujemy Request DTO (CreateCustomerRequest.java):
Używamy słowa kluczowego record (Java 16+). Kompilator automatycznie tworzy prywatne pola final, konstruktor oraz metody odczytu (request.name(), request.email()). Nad polami stawiamy adnotacje walidujące:
package com.example.demo.customer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCustomerRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email @Size(max = 150) String email
) {}

•	Jak tego użyć i po co: Gdy w kontrolerze dopiszesz @Valid @RequestBody CreateCustomerRequest request, biblioteka Jackson zamieni powyższy JSON na obiekt CreateCustomerRequest, a Spring automatycznie sprawdzi wszystkie adnotacje (@NotBlank, @Email) zanim wejdzie do Twojego kodu.
3. Jak budujemy Response DTO (CustomerResponse.java):
Tworzymy osobny rekord dla odpowiedzi – tutaj dodajemy już pole Long id, ponieważ baza danych nadała klientowi unikalny numer podczas zapisu:
package com.example.demo.customer;

public record CustomerResponse(
        Long id,
        String name,
        String email
) {
    // Statyczna metoda pomocnicza zamieniająca Encję z bazy na bezpieczne DTO odpowiedzi
    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail()
        );
    }
}

•	Jak tego użyć i po co: W serwisie po zapisaniu encji (Customer saved = repository.save(customer);) wywołujesz return CustomerResponse.from(saved);. Kontroler oddaje ten obiekt, a Jackson zamienia go na JSON odsyłany do klienta:
HTTP/1.1 201 Created
Content-Type: application/json

{
  "id": 42,
  "name": "Jan Kowalski",
  "email": "jan@example.com"
}
________________________________________
Rola Kontrolera w tym przepływie
Controller jest zwykłą klasą Javy, której adnotacje Spring Web nadają rolę bramy sieciowej. Powinien być maksymalnie cienką warstwą:
1.	Odebrać żądanie HTTP i uruchomić walidację DTO (@Valid).
2.	Wywołać odpowiednią metodę z Service (nie zawierać logiki biznesowej ani zapytań SQL).
3.	Zwrócić odpowiedź HTTP z właściwym kodem statusu (200 OK, 201 Created, 204 No Content).
11.1 Czym jest Controller?
Controller jest warstwą webową, która:
1. odbiera żądanie HTTP;
2. odczytuje ścieżkę, parametry, nagłówki i body;
3. przekazuje pracę do Service;
4. odbiera wynik;
5. zwraca odpowiedź HTTP.
Controller nie powinien zawierać całej logiki biznesowej ani wykonywać bezpośrednich zapytań SQL.
11.2 Zanim napiszemy Controller - składnia klasy Java
public class CustomerController {
    private final CustomerService service;
 
    public CustomerController(CustomerService service) {
        this.service = service;
    }
 
    public String hello() {
        return "Hello";
    }
}
 
Rozłóżmy kod:
`public class CustomerController`
•	public - modyfikator dostępu;
•	class - słowo kluczowe deklarujące klasę;
•	CustomerController - nazwa klasy.
Publiczna klasa najwyższego poziomu powinna znajdować się w pliku CustomerController.java.
`private final CustomerService service;`
•	private - bezpośredni dostęp do pola jest ograniczony do tej klasy;
•	final - po przypisaniu nie można przypisać do pola innej referencji;
•	CustomerService - typ pola;
•	service - nazwa pola.
Pole przechowuje referencję do obiektu Service, aby metody kontrolera mogły korzystać z jego funkcjonalności.
Konstruktor:
public CustomerController(CustomerService service) {
    this.service = service;
}
 
Konstruktor ma nazwę klasy i nie ma typu zwracanego. Parametr CustomerService service jest obiektem przekazywanym podczas tworzenia kontrolera. this.service oznacza pole bieżącego obiektu, a service po prawej stronie oznacza parametr. Przypisujemy parametr do pola.
W Springu konstruktor służy często do Dependency Injection: Spring tworzy i przekazuje wymagane beany. Przy jednym konstruktorze @Autowired jest zazwyczaj zbędne.
Metoda:
public String hello() {
    return "Hello";
}
 
•	public - dostęp;
•	String - typ zwracany;
•	hello - nazwa;
•	() - lista parametrów, tutaj pusta;
•	{} - ciało metody;
•	return - zwraca wynik i kończy metodę.
Ogólna postać:
[modyfikator] TypZwracany nazwaMetody(Typ parametr) {
    // instrukcje
    return wynik;
}
 
Jeśli metoda nie zwraca wartości, typem jest void:
public void printMessage() {
    System.out.println("Hello");
}
 
Znaki składni: {} wyznaczają bloki; () zawierają parametry lub argumenty; ; kończy instrukcję; . pozwala odwołać się do pola lub metody obiektu, np. service.getById(id).
11.3 Adnotacje Spring Web
Adnotacje zaczynające się od @ są metadanymi odczytywanymi przez Springa. Nie są zwykłymi instrukcjami Java, takimi jak przypisanie czy return.
Adnotacja	Rola
@RestController	Deklaruje kontroler REST; wynik metod jest domyślnie traktowany jako body odpowiedzi
@RequestMapping	Ustawia wspólną ścieżkę lub mapowanie żądań
@GetMapping	Mapuje metodę HTTP GET
@PostMapping	Mapuje metodę HTTP POST
@PutMapping	Mapuje metodę HTTP PUT
@PatchMapping	Mapuje metodę HTTP PATCH
@DeleteMapping	Mapuje metodę HTTP DELETE
@PathVariable	Pobiera wartość ze ścieżki URL
@RequestParam	Pobiera parametr z query string
@RequestHeader	Pobiera wartość nagłówka HTTP
@RequestBody	Deserializuje body, np. JSON, do obiektu Java
@Valid	Uruchamia walidację obiektu według ograniczeń

11.4 Budujemy kontroler od zera
Załóżmy, że obsługujemy zasób customers. Potrzebujemy:
•	CustomerController - obsługa HTTP;
•	CustomerService - logika biznesowa;
•	CustomerResponse - DTO odpowiedzi;
•	CreateCustomerRequest - DTO wejściowe.

Przykładowa lokalizacja:
src/main/java/com/example/demo/customer/CustomerController.java
 
Na początku pliku może znajdować się deklaracja pakietu:
package com.example.demo.customer;
 
package określa, do którego pakietu należy klasa. Pakiety porządkują kod i wpływają na widoczność package-private.
Następnie importy:
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
 
import pozwala używać klas i adnotacji z innych pakietów bez wpisywania ich pełnych nazw za każdym razem.
11.5 Deklaracja kontrolera i ścieżki bazowej
@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    // endpointy
}
 
•	@RestController - Spring wykrywa klasę jako kontroler REST. Wartości zwracane przez metody są zapisywane jako body odpowiedzi, zwykle w JSON.
•	@RequestMapping("/api/customers") - ustawia wspólny początek ścieżek dla metod tej klasy.
•	public class CustomerController - zwykła deklaracja klasy Java.

Adnotacja na klasie i adnotacja na metodzie łączą się. Jeśli klasa ma /api/customers, a metoda @GetMapping("/{id}"), pełna ścieżka to /api/customers/{id}.
11.6 Wstrzyknięcie Service przez konstruktor
Do klasy dodajemy pole i konstruktor:
private final CustomerService service;
 
public CustomerController(CustomerService service) {
    this.service = service;
}
 
Kontroler potrzebuje Service, aby delegować mu pracę. Pole service przechowuje referencję do zależności. Spring dostarcza bean pasujący do parametru konstruktora. CustomerService musi być dostępny jako bean, np. przez @Service na klasie implementującej.
11.7 Pierwszy endpoint - GET
Chcemy pobrać klienta o wskazanym ID:
@GetMapping("/{id}")
public ResponseEntity<CustomerResponse> getById(
        @PathVariable Long id) {
 
    CustomerResponse customer = service.getById(id);
    return ResponseEntity.ok(customer);
}
 
Rozbicie sygnatury:
public ResponseEntity<CustomerResponse> getById(@PathVariable Long id)

•	public - metoda jest dostępna;
•	ResponseEntity<CustomerResponse> - typ zwracany; metoda zwraca odpowiedź HTTP, której body ma typ CustomerResponse;
•	getById - nazwa metody Java;
•	@PathVariable - źródło parametru to ścieżka URL;
•	Long - typ parametru;
•	id - nazwa parametru.

Zapis ResponseEntity<CustomerResponse> wykorzystuje generics. ResponseEntity jest klasą generyczną, a CustomerResponse określa typ danych umieszczanych w body. Podobnie List<String> oznacza listę tekstów.
Dla żądania GET /api/customers/42 Spring pobiera wartość 42, konwertuje ją do Long i przekazuje do metody jako id.
Wiersz:
CustomerResponse customer = service.getById(id);
 
jest zwykłym kodem Java:
•	CustomerResponse - typ zmiennej;
•	customer - nazwa zmiennej;
•	= - operator przypisania;
•	service.getById(id) - wywołanie metody na obiekcie Service.

Na końcu:
return ResponseEntity.ok(customer);
 
ResponseEntity.ok(...) tworzy odpowiedź 200 OK i umieszcza obiekt customer w body. Spring konwertuje DTO na JSON.
Jeśli Service nie znajdzie klienta, powinien zgłosić kontrolowany wyjątek, który zostanie obsłużony jako 404 - nie należy udawać sukcesu przez zwracanie pustego obiektu.
11.8. POST – przyjmowanie JSON i walidacja (@RequestBody, @Valid)
Frontend wysyła żądanie utworzenia klienta z danymi w formacie JSON:
POST /api/customers
Content-Type: application/json

{
  "name": "Jan Kowalski",
  "email": "jan@example.com"
}

DTO z regułami walidacji (CreateCustomerRequest.java):
package com.example.demo.customer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCustomerRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email @Size(max = 150) String email
) {}

•	@NotBlank – odrzuca null, pusty tekst "" oraz same spacje " ".
•	@Email – sprawdza format adresu e-mail (nie zastępuje @NotBlank, bo null przechodzi przez @Email).
•	@Size(max = ...) – pilnuje, aby tekst nie przekroczył długości kolumny w bazie danych.

Endpoint obsługujący żądanie POST:
@PostMapping
public ResponseEntity<CustomerResponse> create(
        @Valid @RequestBody CreateCustomerRequest request) {

    CustomerResponse created = service.create(request);

    return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(created);
}

1.	@PostMapping – przypisuje metodę do żądania POST /api/customers.
2.	@RequestBody – biblioteka Jackson deserializuje treść JSON z body żądania do rekordu CreateCustomerRequest.
3.	@Valid – uruchamia walidację adnotacji z DTO. Jeśli dane są błędne, Spring automatycznie przerywa wykonanie i zwraca status 400 Bad Request (metoda create nie wykona się).
4.	ResponseEntity.status(HttpStatus.CREATED).body(created) – buduje odpowiedź ze statusem 201 Created oraz zamienia obiekt CustomerResponse na JSON w body odpowiedzi.
11.9. Sterowanie odpowiedzią HTTP (ResponseEntity<T>)
Klasa generyczna ResponseEntity<T> pozwala ustawić dowolny status HTTP, nagłówki oraz typ danych T umieszczanych w treści odpowiedzi:
return ResponseEntity.ok(customer);                         // 200 OK + body
return ResponseEntity.status(HttpStatus.CREATED).body(dto); // 201 Created + body
return ResponseEntity.noContent().build();                  // 204 No Content (brak body, np. 

11.10. Globalna obsługa błędów (@RestControllerAdvice i @ExceptionHandler)
Aby nie duplikować bloków try-catch w każdym kontrolerze i nie wysyłać klientowi technicznych błędów serwera (500), tworzymy centralny komponent przechwytujący wyjątki z całej aplikacji:
@RestControllerAdvice // Nasłuchuje na wyjątki ze wszystkich kontrolerów
public class GlobalExceptionHandler {
    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(CustomerNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND) // Status 404 Not Found
                .body(new ApiError("CUSTOMER_NOT_FOUND", ex.getMessage()));
    }
}

•	Gdy CustomerService rzuci CustomerNotFoundException, Spring natychmiast przerywa wykonywanie endpointu i przekazuje wyjątek do metody handleNotFound, odsyłając czysty status 404 oraz obiekt ApiError zamieniony na JSON.
11.11 Jak Controller obsługuje żądanie HTTP – analiza krok po kroku
Controller jest miejscem, w którym aplikacja Spring Boot komunikuje się ze światem zewnętrznym, np. z frontendem napisanym w React.
Warto zrozumieć, że Controller nie jest specjalnym rodzajem kodu Java. To zwykła klasa Java, której Spring nadaje określoną rolę dzięki adnotacjom.
Przeanalizujmy następujący przykład:
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getById(
            @PathVariable Long id) {

        CustomerResponse customer = service.getById(id);

        return ResponseEntity.ok(customer);
    }
}
Co dzieje się po kolei?
Załóżmy, że frontend React wysyła żądanie:
GET /api/customers/42
1.	Spring odbiera żądanie HTTP i sprawdza, który Controller obsługuje wskazany adres.
2.	@RequestMapping("/api/customers") określa bazową ścieżkę kontrolera.
3.	@GetMapping("/{id}") wskazuje, że metoda obsługuje żądanie GET z dodatkowym parametrem w ścieżce.
4.	@PathVariable Long id pobiera wartość 42 z adresu URL i przekazuje ją do metody jako zmienną typu Long.
5.	service.getById(id) wywołuje metodę znajdującą się w CustomerService.
6.	Service wykonuje odpowiednią logikę i zwraca obiekt CustomerResponse.
7.	ResponseEntity.ok(customer) tworzy odpowiedź HTTP ze statusem 200 OK i danymi klienta.
8.	Spring zamienia obiekt Java na JSON i wysyła go do frontendu.
Przykładowa odpowiedź:
{
    "id": 42,
    "name": "Jan Kowalski",
    "email": "jan@example.com"
}

Rozbijmy najważniejszą linię:
CustomerResponse customer = service.getById(id);
•	CustomerResponse – typ zmiennej. Określa, jakiego rodzaju dane przechowujemy.
•	customer – nazwa zmiennej.
•	= – operator przypisania.
•	service – obiekt CustomerService, do którego kontroler ma dostęp dzięki Dependency Injection.
•	.getById(id) – wywołanie metody na obiekcie service.
•	id – argument przekazywany do metody.
To jest zwykłe wywołanie metody Java. Nie ma tutaj żadnej specjalnej magii Springa.
Dlaczego Controller nie pobiera danych bezpośrednio z Repository?
Ponieważ każda warstwa ma inne zadanie:
•	Controller odpowiada za komunikację HTTP.
•	Service odpowiada za logikę biznesową.
•	Repository odpowiada za dostęp do danych.
Controller nie powinien wiedzieć, jak dokładnie dane są pobierane z Oracle. Powinien jedynie przekazać zadanie do Service.
A co dzieje się przy POST?
W przypadku POST dane przychodzą zwykle w body żądania jako JSON.
@PostMapping
public ResponseEntity<CustomerResponse> create(
        @Valid @RequestBody CreateCustomerRequest request) {

    CustomerResponse created = service.create(request);

    return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(created);
}
Tutaj:
•	@PostMapping – obsługuje żądanie POST.
•	@RequestBody – informuje Spring, że dane mają zostać odczytane z body żądania i zamienione na obiekt Java.
•	CreateCustomerRequest – DTO przechowujące dane otrzymane od frontendu.
•	@Valid – uruchamia walidację danych.
•	service.create(request) – przekazuje dane do Service.
•	ResponseEntity.status(HttpStatus.CREATED) – ustawia status 201 Created.
•	.body(created) – umieszcza utworzony obiekt w odpowiedzi.
Najważniejsze do zapamiętania:
Controller jest warstwą komunikacyjną. Odbiera dane z HTTP, przekazuje je do Service i zwraca wynik jako odpowiedź HTTP. Nie powinien samodzielnie realizować całej logiki aplikacji.

ROZDZIAŁ VI - WARSTWA BAZODANOWA (PERSISTENCE)
SEKCJA 12 - Encje i repozytoria
12.0. Encja, ORM i Repository – jak te pojęcia się łączą?
•	ORM (Object-Relational Mapping): Technika automatycznego mapowania obiektów w pamięci Javy na wiersze w tabelach relacyjnej bazy danych.

•	Encja (@Entity): Zwykła klasa Javy zarządzana przez JPA, której pola odpowiadają kolumnom tabeli, a pojedynczy obiekt reprezentuje jeden wiersz.

•	Repository (JpaRepository): Interfejs dostępu do danych. Spring Data JPA w czasie uruchamiania aplikacji sam generuje w pamięci jego implementację i zamienia wywołania metod Javy na zapytania SQL.
Przepływ operacji zapisu: 
Service tworzy obiekt Customer ➔ wywołuje customerRepository.save(customer) ➔ Hibernate generuje zapytanie INSERT ➔ baza Oracle zapisuje wiersz i nadaje ID.________________________________________
12.1 JPA a Hibernate
•	JPA (Jakarta Persistence API): Specyfikacja (zbiór zasad i adnotacji takich jak @Entity, @Id, @Column), która określa jak mapować obiekty Javy na tabele. Samo JPA jest tylko standardem na papierze – nie zawiera działającego kodu.
•	Hibernate: Konkretna biblioteka (silnik ORM), która realizuje zasady JPA – otwiera połączenia przez sterownik JDBC, pisze zapytania SQL (SELECT, INSERT, UPDATE, DELETE) i zamienia wiersze z bazy z powrotem na obiekty Javy.
W praktyce:
•	tworzysz klasę Java oznaczoną jako encja;
•	opisujesz jej identyfikator, kolumny i relacje;
•	JPA/Hibernate mapuje obiekty na wiersze tabel;
•	Spring Data JPA upraszcza tworzenie repozytoriów.

12.2 Encja JPA
Encja reprezentuje dane utrwalane w bazie. Zwykle jest mapowana na tabelę, a każdy obiekt odpowiada jednemu rekordowi.
package com.example.demo.customer;

import jakarta.persistence.*;

@Entity
@Table(name = "CUSTOMER")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "customer_seq_gen")
    @SequenceGenerator(
        name = "customer_seq_gen",
        sequenceName = "CUSTOMER_SEQ",
        allocationSize = 1
    )
    private Long id;

    @Column(name = "NAME", nullable = false, length = 100)
    private String name;

    @Column(name = "EMAIL", nullable = false, unique = true, length = 150)
    private String email;

    // Wymagany przez JPA/Hibernate bezargumentowy konstruktor
    protected Customer() {}

    // Konstruktor używany w naszym kodzie (Service) do tworzenia nowego klienta
    public Customer(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
}
 
Szczegółowe wyjaśnienie mechanizmów encji:
•	@Entity i @Table(name = "CUSTOMER") – rejestrują klasę w silniku Hibernate i wiążą ją z konkretną tabelą w schemacie bazy Oracle.
•	@Id i typ obiektowy Long – oznacza klucz główny tabeli. Używamy obiektowego Long (a nie typu prostego long), ponieważ nowo utworzony obiekt przed zapisem w bazie musi mieć id == null – po tym Hibernate rozpoznaje, że ma wykonać INSERT zamiast UPDATE.
•	@GeneratedValue i @SequenceGenerator – konfigurują pobieranie kolejnych numerów ID z sekwencji CUSTOMER_SEQ w bazie Oracle (allocationSize = 1 synchronizuje krok numeracji 1:1 z bazą).
•	@Column(...) – doprecyzowuje nazwę kolumny, wymagalność (nullable = false), unikalność (unique = true) oraz maksymalną długość tekstu (length).
•	Dlaczego wymagany jest pusty konstruktor protected Customer() {}? Kiedy Hibernate pobiera rekord z bazy (SELECT), najpierw tworzy w pamięci pusty obiekt za pomocą refleksji (wywołując konstruktor bezargumentowy), a dopiero potem wypełnia jego pola wartościami odczytanymi z kolumn. Widoczność protected chroni przed przypadkowym wywołaniem new Customer() przez inne klasy z zewnątrz pakietu.
________________________________________
Wyjaśnienie adnotacji:
•	@Entity - oznacza klasę jako encję zarządzaną przez JPA;
•	@Table(name = "CUSTOMER") - wskazuje tabelę;
•	@Id - oznacza klucz główny;
•	@GeneratedValue - określa strategię generowania identyfikatora;
•	@SequenceGenerator - konfiguruje generator korzystający z sekwencji;
•	@Column - pozwala doprecyzować mapowanie kolumny.

Encja powinna spełniać wymagania JPA, m.in. mieć konstruktor bezargumentowy o co najmniej chronionej widoczności w typowym mapowaniu. Szczegóły zależą od wybranej strategii dostępu i wersji dostawcy. W Oracle nazwa tabeli, kolumn i sekwencji musi odpowiadać rzeczywistemu schematowi oraz konfiguracji projektu.
12.3 Repozytorium Spring Data JPA
Repozytorium odpowiada za operacje na danych. Spring Data potrafi wygenerować implementację wielu metod na podstawie interfejsu.
package com.example.demo.customer;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByEmail(String email);
}

Rozbicie deklaracji:
•	public interface CustomerRepository – tworzymy wyłącznie interfejs (kontrakt), bez klasy implementującej. Podczas startu aplikacji Spring Data JPA generuje w pamięci klasę pośredniczącą (Dynamic Proxy) realizującą ten interfejs i rejestruje ją jako Bean.
•	extends JpaRepository<Customer, Long> – dziedziczymy zestaw gotowych metod CRUD. Dwa parametry generyczne oznaczają kolejno:
1.	Customer – typ encji, na której operuje repozytorium.
2.	Long – typ identyfikatora @Id w tej encji (muszą być identyczne).
Najważniejsze gotowe metody z JpaRepository:
•	repository.save(customer) – zapisuje nową encję (INSERT) lub aktualizuje istniejącą (UPDATE) i zwraca utrwalony obiekt.
•	repository.findById(42L) – wyszukuje rekord po kluczu głównym; zwraca Optional<Customer>.
•	repository.findAll() – pobiera wszystkie rekordy z tabeli jako List<Customer>.
•	repository.existsById(42L) – sprawdza istnienie rekordu w bazie (zwraca boolean).
•	repository.deleteById(42L) – usuwa rekord o podanym identyfikatorze.
________________________________________
12.4 Derived Query - metoda wyprowadzana z nazwy
Spring Data JPA parsuje nazwy metod dopisanych w interfejsie repozytorium i automatycznie buduje na ich podstawie zapytania SQL. Nazwa po słowie By musi dokładnie odpowiadać nazwie pola w klasie Encji (np. email ➔ findByEmail):
Optional<Customer> findByEmail(String email);                 // WHERE email = ?
boolean existsByEmail(String email);                          // SELECT count(*) > 0 WHERE email = ?
List<Customer> findByNameContainingIgnoreCase(String text);   // WHERE LOWER(name) LIKE LOWER('%text%')
 (Przy bardzo rozbudowanych warunkach z wieloma And/Or nazwa metody staje się nieczytelna – wtedy stosujemy jawną adnotację @Query omawianą w dalszej części sekcji).
________________________________________
12.5 Optional w repozytorium
Kiedy szukasz w bazie pojedynczego rekordu (np. po id lub email), istnieją dwa możliwe scenariusze: rekord zostanie znaleziony albo nie ma go w bazie. Gdyby repozytorium zwracało w tym drugim przypadku surowy null, zapomnienie o instrukcji if (customer == null) w serwisie doprowadziłoby do awarii aplikacji z błędem NullPointerException.
Dlatego metody takie jak findById czy findByEmail zwracają Optional<Customer> – obiekt-kontener, który może przechowywać encję Customer albo być pusty (Optional.empty()), zmuszając programistę do jawnego obsłużenia braku wyniku przed użyciem obiektu.
Customer customer = repository.findById(id)
        .orElseThrow(() -> new CustomerNotFoundException(id));

Analiza krok po kroku (co dzieje się podczas wykonania tej instrukcji):
1.	repository.findById(id) – Hibernate wysyła do bazy zapytanie SELECT * FROM customer WHERE id = ? i pakuje wynik w obiekt Optional<Customer>.
2.	.orElseThrow(...) – metoda wywoływana bezpośrednio na obiekcie Optional, która decyduje o dalszym przebiegu programu:
o	Scenariusz 1 (Rekord istnieje w bazie): orElseThrow() otwiera pudełko, wyciąga z niego gotowy obiekt Customer i przypisuje go do zmiennej customer. Wyrażenie lambda po prawej stronie w ogóle się nie wykonuje.
o	Scenariusz 2 (Brak rekordu w bazie – Optional jest pusty): orElseThrow() uruchamia przekazaną lambdę () -> new CustomerNotFoundException(id), tworzy obiekt wyjątku i natychmiast przerywa wykonywanie metody serwisu (rzucając ten wyjątek w górę do warstwy webowej).
3.	Co dzieje się dalej z wyjątkiem? Rzucony CustomerNotFoundException trafia do globalnego @RestControllerAdvice (omówionego w punkcie 11.10), który przechwytuje go i odsyła klientowi czystą odpowiedź HTTP 404 Not Found.
Złota zasada: Nigdy nie rozpakowuj repozytorium za pomocą surowego .get() (np. repository.findById(id).get()), ponieważ dla pustego wyniku wyrzuci techniczny błąd NoSuchElementException (co skończy się błędem serwera 500), zamiast czytelnego wyjątku biznesowego 404.

12.6 Repository w Spring Data JPA – jak pisać i rozumieć repozytorium?
Repository to warstwa odpowiedzialna za komunikację z bazą danych. W aplikacji Spring Boot najczęściej korzystamy z Spring Data JPA, które znacząco upraszcza wykonywanie operacji na bazie.
Dzięki Repository nie musimy ręcznie pisać SQL dla każdej podstawowej operacji. Możemy korzystać z gotowych metod, takich jak findById(), findAll() czy save().
Repository współpracuje bezpośrednio z encjami JPA.
12.6.1 Pierwsze repozytorium od podstaw
Załóżmy, że mamy encję Customer, która reprezentuje tabelę klientów w bazie Oracle.
Chcemy utworzyć repozytorium umożliwiające:
•	pobieranie wszystkich klientów;
•	pobieranie klienta po ID;
•	wyszukiwanie klienta po adresie e-mail;
•	sprawdzanie, czy dany e-mail już istnieje;
•	zapisywanie nowych klientów;
•	usuwanie klientów.
Tworzymy plik:
CustomerRepository.java
Przykładowa lokalizacja:
src/main/java/com/example/demo/customer/CustomerRepository.java
Kod:
package com.example.demo.customer;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository
        extends JpaRepository<Customer, Long> {

    Optional<Customer> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Customer> findByNameContainingIgnoreCase(String text);
}
12.6.2 Jak czytać deklarację Repository?
To bardzo ważny fragment. Rozłóżmy deklarację na poszczególne elementy.
public interface CustomerRepository
        extends JpaRepository<Customer, Long>
1. public
Modyfikator dostępu. Oznacza, że interfejs jest dostępny również z innych pakietów.
2. interface
Słowo kluczowe oznaczające deklarację interfejsu.
Interfejs to kontrakt określający, jakie metody są dostępne. Sam w sobie nie jest zwykłą klasą zawierającą implementację tych metod.
3. CustomerRepository
Nazwa naszego interfejsu.
Przyjęta konwencja to nazwa encji + Repository.
Przykłady:
CustomerRepository
OrderRepository
StockRepository
UserRepository
4. extends
Oznacza dziedziczenie. W przypadku interfejsów oznacza rozszerzanie innego interfejsu.
Nasze CustomerRepository rozszerza JpaRepository, dzięki czemu otrzymuje dostęp do metod zdefiniowanych w tym interfejsie.
5. JpaRepository<Customer, Long>
To najważniejsza część deklaracji.
JpaRepository jest interfejsem Spring Data JPA, który udostępnia gotowe operacje na danych.
Przyjmuje dwa parametry generyczne:
•	Customer – typ encji, na której pracuje repozytorium.
•	Long – typ identyfikatora tej encji.
Oznacza to, że nasze CustomerRepository obsługuje operacje na obiektach Customer, których identyfikatory są typu Long.
Przykładowo, gdybyśmy mieli encję Stock z identyfikatorem Long, moglibyśmy utworzyć:
public interface StockRepository
        extends JpaRepository<Stock, Long> {
}
Jeżeli identyfikator byłby typu Integer, deklaracja wyglądałaby tak:
public interface ProductRepository
        extends JpaRepository<Product, Integer> {
}
Typ identyfikatora musi odpowiadać typowi pola oznaczonego @Id w encji.
12.6.3 Dlaczego nie piszemy klasy implementującej Repository?
To jedna z najważniejszych rzeczy do zrozumienia w Spring Data JPA.
W zwykłej Javie, jeżeli tworzymy interfejs, musimy przygotować klasę, która implementuje jego metody.
Przykład:
public interface PaymentService {
    void pay();
}
Implementacja:
public class BlikPaymentService implements PaymentService {

    @Override
    public void pay() {
        System.out.println("Payment completed");
    }
}
W Spring Data JPA sytuacja wygląda inaczej.
Tworzymy jedynie interfejs:
public interface CustomerRepository
        extends JpaRepository<Customer, Long> {

    Optional<Customer> findByEmail(String email);
}
Nie tworzymy ręcznie:
public class CustomerRepositoryImpl {
    // implementacja metod
}
Dlaczego?
Spring Data JPA automatycznie tworzy implementację repozytorium podczas uruchamiania aplikacji.
Wykorzystuje do tego mechanizm proxy, czyli obiekt pośredniczący realizujący zadeklarowany interfejs.
W praktyce oznacza to, że:
1.	Tworzymy interfejs CustomerRepository.
2.	Spring Data JPA wykrywa go podczas uruchamiania aplikacji.
3.	Analizuje interfejs i jego metody.
4.	Tworzy obiekt implementujący ten interfejs.
5.	Udostępnia ten obiekt jako bean Springa.
6.	Możemy wstrzyknąć go do CustomerService przez konstruktor.
Dlatego możemy napisać:
private final CustomerRepository repository;
i później:
repository.findByEmail(email);
Mimo że sami nie napisaliśmy implementacji metody findByEmail().
Spring Data JPA wykonuje za nas znaczną część pracy.
12.6.4 Gotowe metody JpaRepository
Ponieważ CustomerRepository rozszerza JpaRepository, automatycznie otrzymujemy dostęp do wielu gotowych metod.
Najważniejsze z nich:
repository.findById(id);

repository.findAll();

repository.save(customer);

repository.deleteById(id);

repository.existsById(id);
Co robią poszczególne metody?
Metoda	Działanie	Wynik
findById(id)	Pobiera rekord po ID	Optional<Customer>
findAll()	Pobiera wszystkie rekordy	List<Customer>
save(customer)	Zapisuje encję	Customer
deleteById(id)	Usuwa rekord po ID	void
existsById(id)	Sprawdza istnienie rekordu	boolean
Przykładowe użycie:
Optional<Customer> result = repository.findById(42L);
Pobieramy klienta o identyfikatorze 42.
Litera L oznacza, że wartość liczbowa jest typu long, co odpowiada typowi Long używanemu w naszym repozytorium.
Kolejny przykład:
List<Customer> customers = repository.findAll();
Pobieramy wszystkich klientów. Wynik zapisujemy w zmiennej customers, która jest listą obiektów Customer.
Kolejny przykład:
Customer saved = repository.save(customer);
Zapisujemy obiekt Customer w bazie. Metoda zwraca encję po operacji zapisu.
Ważne: nie musimy deklarować tych metod ponownie w CustomerRepository. Są dostępne dzięki extends JpaRepository<Customer, Long>.
12.6.5 Własne metody Repository – Derived Query
Oprócz gotowych metod możemy deklarować własne metody wyszukujące.
Spring Data JPA potrafi analizować nazwy metod i na ich podstawie automatycznie budować zapytania.
Przykład:
Optional<Customer> findByEmail(String email);

Spring interpretuje nazwę findByEmail jako wyszukiwanie encji Customer na podstawie właściwości email.
Nie musimy pisać SQL.
Inne przykłady:
Optional<Customer> findByEmail(String email);

boolean existsByEmail(String email);

List<Customer> findByName(String name);

List<Customer> findByNameContaining(String text);

List<Customer> findByNameContainingIgnoreCase(String text);
Jak rozumieć nazwy?
Fragment	Znaczenie
findBy	Wyszukaj rekordy na podstawie warunku
existsBy	Sprawdź, czy rekord istnieje
deleteBy	Usuń rekordy spełniające warunek
Containing	Wartość zawiera podany fragment
IgnoreCase	Ignoruj wielkość liter
And	Połącz warunki operatorem AND
Or	Połącz warunki operatorem OR
OrderBy	Określ sortowanie wyników
Przykład:
List<Customer> findByNameContainingIgnoreCase(String text);
Jeżeli wywołamy:
repository.findByNameContainingIgnoreCase("jan");
otrzymamy klientów, których nazwa zawiera fragment „jan”, niezależnie od wielkości liter.
Przykładowo może to znaleźć:
•	Jan Kowalski
•	JAN Nowak
•	Marianna Nowak
Spring Data JPA analizuje nazwę metody i tworzy odpowiednie zapytanie.
Ważne: nazwy metod muszą odpowiadać właściwościom encji. Jeżeli encja posiada pole email, używamy findByEmail(), a nie findByMail().
12.6.6 Jak używać Repository w Service?
Samo Repository nie powinno być zazwyczaj wywoływane bezpośrednio przez Controller.
Typowy przepływ wygląda następująco:
Controller
    ↓
Service
    ↓
Repository
    ↓
Database
Przykład CustomerService:
@Service
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    public Customer getById(Long id) {

        return repository.findById(id)
                .orElseThrow(() ->
                    new CustomerNotFoundException(id));
    }

    public boolean isEmailTaken(String email) {

        return repository.existsByEmail(email);
    }
}
Wyjaśnienie kodu:
private final CustomerRepository repository;
Deklarujemy pole przechowujące referencję do obiektu CustomerRepository.
private – pole dostępne tylko wewnątrz klasy.
final – po przypisaniu nie możemy przypisać do niego innego obiektu.
CustomerRepository – typ pola.
repository – nazwa zmiennej.

public CustomerService(CustomerRepository repository) {
    this.repository = repository;
}
To konstruktor wykorzystywany przez Spring do Dependency Injection.
Spring przekazuje gotowy obiekt CustomerRepository jako argument konstruktora.
this.repository oznacza pole klasy, natomiast repository po prawej stronie oznacza parametr konstruktora.
return repository.findById(id)
        .orElseThrow(() ->
            new CustomerNotFoundException(id));
To szczególnie ważny fragment.
repository.findById(id) wyszukuje klienta po ID.
Metoda zwraca Optional<Customer>.
orElseThrow() sprawdza, czy Optional zawiera obiekt.
1.	Jeżeli klient istnieje, zwracamy obiekt Customer.
2.	Jeżeli klient nie istnieje, zgłaszamy wyjątek CustomerNotFoundException.
Dlaczego nie zwracamy po prostu null?
Ponieważ Optional pozwala jawnie reprezentować sytuację, w której wynik wyszukiwania może nie istnieć.
Dzięki temu łatwiej kontrolować sytuacje, w których rekord nie został znaleziony.
Druga metoda:
public boolean isEmailTaken(String email) {

    return repository.existsByEmail(email);
}
Tutaj Service sprawdza, czy adres e-mail jest już wykorzystywany.
Repository wykonuje sprawdzenie w bazie, a Service otrzymuje wynik typu boolean:
true – adres już istnieje;
false – adres nie istnieje.
Service może następnie wykorzystać tę informację do realizacji reguły biznesowej.
12.6.7 Zapisywanie danych – metoda save()
Przyjrzyjmy się zapisaniu nowego klienta.
public Customer create(String name, String email) {

    Customer customer = new Customer(name, email);

    return repository.save(customer);
}
Co się dzieje?
Krok 1. Tworzymy obiekt Java:
Customer customer = new Customer(name, email);
Wywołujemy konstruktor klasy Customer i tworzymy nowy obiekt.
Na tym etapie mamy obiekt w pamięci aplikacji. Nie oznacza to jeszcze, że został zapisany w bazie.
Krok 2. Przekazujemy obiekt do Repository:
repository.save(customer);
Metoda save() przekazuje encję do Spring Data JPA.
Krok 3. Hibernate obsługuje operację bazodanową.
Hibernate odpowiada za mapowanie encji Java na dane relacyjne i przygotowanie odpowiedniej operacji SQL.
Krok 4. Baza danych wykonuje zapis.
W przypadku nowej encji będzie to zazwyczaj operacja INSERT.
Krok 5. Otrzymujemy zapisaną encję.
return repository.save(customer);
Metoda zwraca obiekt encji po operacji zapisu. Może on zawierać już wygenerowany identyfikator.
Ważne: save() służy zarówno do zapisywania nowych encji, jak i zapisywania zmian istniejących encji. Nie jest wyłącznie odpowiednikiem SQL INSERT.
12.6.8 Kiedy używać @Query?
Metody wyprowadzane z nazw są wygodne, ale przy bardziej skomplikowanych zapytaniach ich nazwy mogą stać się bardzo długie.
W takich przypadkach możemy użyć @Query.
Przykład:
@Query("select c from Customer c where c.email = :email")
Optional<Customer> findCustomerByEmail(
        @Param("email") String email);
Wyjaśnienie:
@Query – pozwala zdefiniować własne zapytanie.
select c from Customer c – pobiera obiekty encji Customer.
where c.email = :email – filtruje wyniki według adresu e-mail.
@Param("email") – wiąże parametr metody z parametrem :email w zapytaniu.
Uwaga:
Powyższy przykład wykorzystuje JPQL, a nie zwykły SQL.
JPQL operuje na encjach Java i ich właściwościach, np. Customer i email, a nie bezpośrednio na nazwach tabel i kolumn Oracle.
Jeśli chcemy napisać natywne zapytanie SQL, możemy wykorzystać:
@Query(
    value = "SELECT * FROM CUSTOMER WHERE EMAIL = :email",
    nativeQuery = true
)
Optional<Customer> findByEmailNative(
        @Param("email") String email);
W tym przypadku zapytanie odnosi się już bezpośrednio do tabeli CUSTOMER i kolumny EMAIL w bazie.
W praktyce używaj metod Spring Data, kiedy wystarczają. @Query stosuj wtedy, gdy potrzebujesz bardziej konkretnego zapytania.
Nigdy nie sklejaj wartości pochodzących od użytkownika z tekstem SQL. Korzystaj z parametrów wiązanych.
12.6.9 Podsumowanie – co powinieneś umieć?
Po tej części powinieneś rozumieć:
•	czym jest Repository i jaka jest jego odpowiedzialność;
•	czym różni się interface od class;
co oznacza extends JpaRepository<Customer, Long>;
•	dlaczego nie musimy samodzielnie implementować podstawowych metod;
•	jak działa automatyczne tworzenie zapytań na podstawie nazw metod;
jak korzystać z findById(), findAll(), save() i existsById();
jak deklarować własne metody, np. findByEmail();
czym jest Optional;
•	jak Service korzysta z Repository;
kiedy używać @Query.
Najważniejsza umiejętność: potrafić samodzielnie utworzyć interfejs Repository dla nowej encji, dodać własną metodę wyszukującą i wykorzystać ją w Service.
12.6.10 Ważne: Repository musi odpowiadać strukturze encji
W Twojej obecnej notatce encja Customer ma pokazane pola id i name, natomiast nowe przykłady Repository korzystają również z pola email.
Żeby przykłady działały razem, musisz uzupełnić istniejącą encję.
W sekcji 12.2 Encja JPA dodaj pole:
@Column(name = "EMAIL", nullable = false)
private String email;
Uzupełnij również konstruktor:
public Customer(String name, String email) {
    this.name = name;
    this.email = email;
}
Dodaj getter:
public String getEmail() {
    return email;
}
Ważne: w rzeczywistym projekcie kolumna EMAIL musi istnieć w tabeli CUSTOMER w Oracle. Samo dodanie pola w Javie nie tworzy automatycznie kolumny w każdej konfiguracji projektu.
Dzięki temu będą ze sobą zgodne:
•	encja Customer;
•	CustomerRepository;
•	metody findByEmail() i existsByEmail();
•	CustomerService;
•	przykłady zapisywania klienta.


Kolejność pisania kodu w Spring Boot (Od zera do gotowego API)
Gdy dodajesz nową funkcję do aplikacji (np. obsługę spółek Stock), zawsze budujesz kod od dołu do góry (od bazy danych do warstwy HTTP) w dokładnie tej kolejności:
Krok 1: Encja bazodanowa – Stock.java
Dlaczego jako pierwsza? Zanim napiszesz jakąkolwiek logikę, musisz zdefiniować, jakie dane będą przechowywane w tabeli STOCKS w bazie Oracle.
Co myślisz na starcie i jak piszesz ten plik?
Zaczynasz od samej bazy danych. Zadajesz sobie pytanie: "Jakie dane o akcji giełdowej muszę zapisać na dysku w tabeli?". Potrzebujesz unikalnego numeru w bazie (id), symbolu spółki (symbol), nazwy (name), ceny (price) oraz waluty (currency).
1.	Tworzysz klasę i oznaczasz ją dla bazy danych:
Piszesz public class Stock. Nad nią stawiasz @Entity, co mówi Springowi i Hibernate'owi: "Ta klasa to nie zwykły obiekt w pamięci – utwórz dla niej tabelę w bazie danych". Nadajesz tabeli konkretną nazwę adnotacją @Table(name = "STOCKS").
2.	Definiujesz klucz główny (id):
Każdy wiersz w bazie musi mieć swój unikalny numer. Piszesz private Long id; (typ Long z wielkiej litery, żeby przed zapisem do bazy mógł mieć wartość null). Nad nim stawiasz @Id (to klucz główny) oraz @GeneratedValue(strategy = GenerationType.IDENTITY) (mówisz bazie Oracle: "Sama nadawaj kolejne numery 1, 2, 3... przy dodawaniu nowych wierszy").
3.	Definiujesz pozostałe kolumny:
Piszesz pola private String symbol;, private String name;, private BigDecimal price; (do pieniędzy zawsze BigDecimal, nigdy double) oraz private String currency;. Nad nimi stawiasz @Column(nullable = false), co zakazuje bazie zapisania pustego pola (NULL). Przy symbol dodajesz unique = true, żeby baza nie pozwoliła zapisać dwóch spółek "AAPL".
4.	Dopisujesz dwa konstruktory:
o	Pusty konstruktor protected Stock() {} – wymagany przez Hibernate. Gdy Hibernate pobiera dane z bazy, najpierw tworzy w pamięci pusty obiekt Stock, a potem wypełnia jego pola danymi z tabeli.
o	Konstruktor z parametrami public Stock(String symbol, ...) – tego użyjesz Ty w swoim kodzie, żeby stworzyć gotową akcję do zapisu.
5.	Dopisujesz gettery (getId(), getSymbol() itd.):
Pola są private (enkapsulacja), więc inne klasy muszą mieć możliwość odczytania tych wartości. Nie piszesz zwykłych setterów (setPrice), tylko kontrolowaną metodę updateDetails(...).

package pl.stockpulse.stock;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "STOCKS")
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String symbol;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal price;

    @Column(nullable = false, length = 3)
    private String currency;

    protected Stock() {} // Wymagane przez Hibernate

    public Stock(String symbol, String name, BigDecimal price, String currency) {
        this.symbol = symbol;
        this.name = name;
        this.price = price;
        this.currency = currency;
    }

    public void updateDetails(String symbol, String name, BigDecimal price, String currency) {
        this.symbol = symbol;
        this.name = name;
        this.price = price;
        this.currency = currency;
    }

    public Long getId() { return id; }
    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public String getCurrency() { return currency; }
}

•	Mechanizm: @Entity mapuje klasę na tabelę w bazie, BigDecimal chroni przed błędami zaokrągleń cen, a brak publicznych setterów zapewnia enkapsulację.
________________________________________
Krok 2: Repozytorium – StockRepository.java
Dlaczego jako drugie? Mając encję Stock, tworzysz interfejs dający dostęp do operacji na bazie danych (save, findAll, findBySymbol).
Co myślisz na starcie i jak piszesz ten plik?
Masz już tabelę STOCKS (z Kroku 1). Teraz potrzebujesz narzędzia, które pozwoli Ci wrzucać do niej dane (INSERT), pobierać je (SELECT) i sprawdzać, czy dana spółka już tam siedzi.
1.	Tworzysz interfejs (nie klasę!):
Piszesz public interface StockRepository. Nie piszesz klasy, bo nie chcesz sam pisać zapytań SQL.
2.	Podpinasz go pod Spring Data JPA:
Dopisujesz extends JpaRepository<Stock, Long>. W nawiasach <...> podajesz dwie rzeczy:
o	Stock – na jakiej encji (tabeli) ma operować to repozytorium.
o	Long – jakiego typu jest pole @Id w tej encji.
(W tym momencie dostajesz od Springa za darmo metody save(), findById(), findAll(), deleteById()).
3.	Dopisujesz własne metody wyszukujące po angielsku:
Wiesz, że będziesz musiał sprawdzić, czy symbol istnieje w bazie, oraz pobrać spółkę po symbolu. Piszesz więc w środku dwie linijki bez klamer {}:
o	boolean existsBySymbol(String symbol); – Spring widzi słowo existsBy + nazwę pola Symbol z klasy Stock i sam w tle pisze zapytanie SQL sprawdzające, czy taki rekord istnieje (zwraca true albo false).
o	Optional<Stock> findBySymbol(String symbol); – Spring widzi findBy + Symbol i sam pisze SELECT * FROM stocks WHERE symbol = ?. Opakowujesz wynik w Optional<Stock>, bo spółki o takim symbolu może nie być w bazie (chroni przed NullPointerException).
package pl.stockpulse.stock;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockRepository extends JpaRepository<Stock, Long> {

    boolean existsBySymbol(String symbol);

    Optional<Stock> findBySymbol(String symbol);
}


•	Mechanizm: Nie piszesz klasy implementującej – Spring Data JPA generuje ją w pamięci podczas startu aplikacji i tłumaczy nazwy metod (existsBySymbol, findBySymbol) na zapytania SQL.
________________________________________
Krok 3: Kontrakty wejścia i wyjścia (DTO) – StockCreateRequest.java i StockResponse.java
Dlaczego teraz? Zanim napiszesz Serwis i Kontroler, musisz określić, jakie dane przyjdą z sieci (JSON) oraz jakie dane odeślesz klientowi. Nie używamy tu encji Stock, aby chronić bazę przed wstrzyknięciem niepożądanych pól (np. id).
Co myślisz na starcie i jak piszesz te pliki?
Nie wolno wystawiać klasy Stock (Encji z Kroku 1) bezpośrednio w internecie, bo klient mógłby przesłać w JSON-ie własne id i nadpisać cudzy rekord w bazie. Musisz stworzyć dwa "pudełka" na dane krążące między frontendem a backendem:
•	Jedno na to, co przychodzi od klienta (StockCreateRequest).
•	Drugie na to, co odsyłasz klientowi (StockResponse).
Plik 3A: StockCreateRequest.java (Dane wejściowe + bramka bezpieczeństwa)
1.	Używasz słowa record zamiast class:
Piszesz public record StockCreateRequest(...). Rekord to skrócona klasa w Javie, która sama tworzy prywatne pola final, konstruktor i gettery (np. request.symbol()). Idealnie nadaje się do przenoszenia danych.
2.	Stawiasz adnotacje walidujące nad każdym polem:
Nie ufasz danym z internetu. Zanim dane trafią do Twojego kodu, Spring ma je sprawdzić:
o	@NotBlank – odrzuca null, pusty tekst "" oraz same spacje " ".
o	@Pattern(regexp = ...) – sprawdza wzorzec znaków (np. czy waluta ma dokładnie 3 litery [A-Za-z]{3}).
o	@Size(max = 255) – pilnuje, żeby nazwa nie była dłuższa niż kolumna w bazie danych.
o	@NotNull oraz @DecimalMin("0.0") – pilnuje, żeby cena nie była pusta i nie była liczbą ujemną.
3A. Obiekt żądania z walidacją (StockCreateRequest.java)
package pl.stockpulse.stock;

import jakarta.validation.constraints.*;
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
) {}

•	Mechanizm: Adnotacje z pakietu jakarta.validation.constraints (@NotBlank, @DecimalMin, @Pattern) to pierwsza linia obrony. Gdy Kontroler odbierze JSON-a (z adnotacją @Valid), Spring automatycznie sprawdzi poprawność formatu (np. czy waluta ma 3 litery, a cena nie jest ujemna) zanim jeszcze uruchomi kod Serwisu. W razie błędu automatycznie odrzuci żądanie kodem 400 Bad Request.
3B. Obiekt odpowiedzi z metodą fabrykującą (StockResponse.java)
1.	Tworzysz rekord z polami, które chcesz pokazać światu:
Tutaj dodajesz już pole Long id, ponieważ po zapisaniu akcji w bazie ma ona już nadany numer id i chcesz go zwrócić klientowi.
2.	Dopisujesz statyczną metodę from(Stock stock):
Zamiast w innych plikach w kółko pisać new StockResponse(stock.getId(), stock.getSymbol(), ...), zamykasz to przepisywanie w jednej wygodnej metodzie static wewnątrz samego rekordu. Dzięki temu w serwisie napiszesz po prostu StockResponse.from(savedStock).
package pl.stockpulse.stock;

import java.math.BigDecimal;

public record StockResponse(
        Long id,
        String symbol,
        String name,
        BigDecimal price,
        String currency) {

    // Statyczna metoda fabrykująca – zamyka logikę mapowania Encja -> DTO w jednym miejscu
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

•	Mechanizm: Dzięki metodzie public static StockResponse from(Stock stock) w Serwisie nie musisz za każdym razem ręcznie przepisywać 5 pól konstruktora – piszesz po prostu StockResponse.from(savedStock).
________________________________________
Krok 4: Własne wyjątki biznesowe – StockNotFoundException.java
Dlaczego przed Serwisem? W trakcie pisania Serwisu będziesz potrzebował zasygnalizować błędy biznesowe (np. brak spółki w bazie lub duplikat symbolu).
Co myślisz na starcie i jak piszesz ten plik?
Zanim napiszesz Serwis, zastanawiasz się: "Co zrobię, gdy klient zapyta o akcję XYZ, której nie ma w bazie?". Nie możesz zwrócić null, bo aplikacja wybuchnie. Musisz rzucić własny, czytelny wyjątek, który potem złapiesz i zamienisz na błąd HTTP 404 Not Found.
1.	Tworzysz klasę dziedziczącą po RuntimeException:
Piszesz public class StockNotFoundException extends RuntimeException. Dziedziczenie po RuntimeException sprawia, że jest to wyjątek typu Unchecked (nie musisz dopisywać throws StockNotFoundException w nagłówku każdej metody w całym projekcie).
2.	Przekazujesz komunikat błędu do rodzica przez super(message):
Tworzysz konstruktor przyjmujący String message i od razu oddajesz go wyżej do RuntimeException.
package pl.stockpulse.stock;

public class StockNotFoundException extends RuntimeException {
    public StockNotFoundException(String message) {
        super(message);
    }
}

•	Mechanizm: Dziedziczy po RuntimeException (wyjątek typu Unchecked), dzięki czemu nie zaśmieca sygnatur metod słowem throws i pozwala Springowi automatycznie wycofać transakcję bazodanową (@Transactional).
________________________________________
Krok 5: Logika biznesowa – StockService.java
Dlaczego teraz? Masz już wszystkie klocki (Encję, Repozytorium, DTO i Wyjątki) – teraz składasz je w całość i pilnujesz reguł biznesowych.
Co myślisz na starcie i jak piszesz ten plik?
Masz już encję, repozytorium, DTO i wyjątki. Teraz piszesz "mózg" operacji – klasę, która sprawdzi reguły biznesowe i zapisze dane.
1.	Oznaczasz klasę jako @Service i wstrzykujesz StockRepository:
Stawiasz @Service, żeby Spring utworzył obiekt tej klasy przy starcie. Tworzysz pole private final StockRepository stockRepository; i odbierasz je w konstruktorze (Spring sam je tam wstrzyknie).
2.	Piszesz metodę tworzącą akcję (createStock):
o	Stawiasz nad nią @Transactional – jeśli w połowie metody wyskoczy błąd, Spring wycofa wszystkie zmiany w bazie.
o	Normalizujesz dane: String normalizedSymbol = request.symbol().toUpperCase(); (żeby "aapl" i "AAPL" były traktowane tak samo).
o	Strażnik biznesowy: Pytasz bazę przez repozytorium: if (stockRepository.existsBySymbol(normalizedSymbol)). Jeśli zwróci true, natychmiast przerywasz metodę instrukcją throw new IllegalArgumentException(...).
o	Tworzenie encji i zapis: Tworzysz obiekt Stock stock = new Stock(...) (w pamięci ma jeszcze id = null). Wywołujesz Stock saved = stockRepository.save(stock); – Hibernate wysyła INSERT do Oracle i zwraca obiekt saved z wypełnionym id.
o	Zamiana na odpowiedź: Zwracasz StockResponse.from(saved).
3.	Piszesz metodę pobierającą akcję (getBySymbol):
o	Stawiasz @Transactional(readOnly = true) – informujesz bazę i Hibernate, że metoda tylko czyta dane (działa szybciej).
o	Wywołujesz stockRepository.findBySymbol(...), które zwraca Optional<Stock>. Od razu dopisujesz .orElseThrow(() -> new StockNotFoundException(...)) – jeśli spółki nie ma w bazie, w tym miejscu rzuca Twój wyjątek z Kroku 4.
package pl.stockpulse.stock;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {

    private final StockRepository stockRepository;

    public StockService(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @Transactional
    public StockResponse createStock(StockCreateRequest request) {
        String normalizedSymbol = request.symbol().toUpperCase();

        if (stockRepository.existsBySymbol(normalizedSymbol)) {
            throw new IllegalArgumentException("Stock already exists: " + normalizedSymbol);
        }

        Stock stock = new Stock(
                normalizedSymbol,
                request.name(),
                request.price(),
                request.currency().toUpperCase()
        );

        Stock saved = stockRepository.save(stock);
        return StockResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public StockResponse getBySymbol(String symbol) {
        Stock stock = stockRepository.findBySymbol(symbol.toUpperCase())
                .orElseThrow(() -> new StockNotFoundException("Stock not found: " + symbol));

        return StockResponse.from(stock);
    }
}

•	Mechanizm: Serwis normalizuje dane (toUpperCase()), sprawdza unikalność w bazie, zapisuje encję przez stockRepository.save(), a na końcu zamienia ją na czyste DTO metodą StockResponse.from(...).
________________________________________
Krok 6: Warstwa sieciowa (API) – StockController.java
Dlaczego na końcu logiki? Kiedy Serwis jest gotowy i przetestowany, wystawiasz go na świat przez adresy URL (endpointy HTTP).
Co myślisz na starcie i jak piszesz ten plik?
Serwis jest gotowy, ale nikt z zewnątrz (frontend, Postman, plik .http) nie może go jeszcze wywołać przez internet. Musisz wystawić adresy URL.
1.	Oznaczasz klasę jako @RestController i ustawiasz bazowy adres @RequestMapping:
o	@RestController mówi Springowi: "Ta klasa odbiera zapytania z sieci, a to co zwrócą jej metody, automatycznie zamieniaj na tekst JSON".
o	@RequestMapping("/api/stocks") oznacza, że każdy adres w tej klasie zaczyna się od http://localhost:8080/api/stocks.
o	Przez konstruktor wstrzykujesz StockService.
2.	Tworzysz endpoint do dodawania akcji (@PostMapping):
o	Adnotacja @PostMapping łapie żądania HTTP POST /api/stocks.
o	W nawiasie metody piszesz @Valid @RequestBody StockCreateRequest request:
	@RequestBody każe Springowi wziąć JSON z żądania i włożyć go do rekordu StockCreateRequest.
	@Valid włącza wszystkie reguły sprawdzające (@NotBlank, @Pattern, @DecimalMin), które napisałeś w Kroku 3A. Jeśli JSON jest błędny, Spring odrzuci go tutaj i w ogóle nie wejdzie do środka metody!
o	Wywołujesz serwis i zwracasz ResponseEntity.status(HttpStatus.CREATED).body(response) – wysyła kod HTTP 201 Created oraz JSON z zapisaną spółką.
3.	Tworzysz endpoint do pobierania akcji (@GetMapping("/{symbol}")):
o	Nawiasy klamrowe {symbol} oznaczają zmienną część adresu URL (np. /api/stocks/AAPL).
o	Adnotacja @PathVariable wycina słowo "AAPL" z adresu URL i wkłada je do parametru String symbol.
o	Wywołujesz serwis i zwracasz ResponseEntity.ok(...) – wysyła kod HTTP 200 OK oraz JSON ze spółką.
package pl.stockpulse.stock;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stocks")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @PostMapping
    public ResponseEntity<StockResponse> create(@Valid @RequestBody StockCreateRequest request) {
        StockResponse response = stockService.createStock(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{symbol}")
    public ResponseEntity<StockResponse> getBySymbol(@PathVariable String symbol) {
        return ResponseEntity.ok(stockService.getBySymbol(symbol));
    }
}

•	Mechanizm: Adnotacja @Valid przed @RequestBody uruchamia wszystkie reguły zapisane w StockCreateRequest (@NotBlank, @Pattern, @DecimalMin) jeszcze przed wejściem do metody create.
________________________________________
Krok 7: Globalna obsługa błędów – GlobalExceptionHandler.java
Dlaczego jako ostatni element? Łapie wyjątki rzucone przez Serwis (Krok 5) lub walidację (Krok 3A) i zamienia je na czytelny JSON z odpowiednim kodem HTTP.
Co myślisz na starcie i jak piszesz ten plik?
Co się stanie, gdy w Kroku 5 serwis rzuci StockNotFoundException albo IllegalArgumentException? Domyślnie Spring zwróci brzydki błąd 500 Internal Server Error. Musisz postawić "siatkę bezpieczeństwa", która złapie te wyjątki i zamieni je na ładny JSON z właściwym kodem błędu (404 lub 409).
1.	Oznaczasz klasę adnotacją @RestControllerAdvice:
Mówi Springowi: "Nasłuchuj na błędy ze wszystkich kontrolerów w całym projekcie".
2.	Piszesz metody z adnotacją @ExceptionHandler(NazwaWyjatku.class):
o	Gdy gdziekolwiek w aplikacji poleci StockNotFoundException, Spring natychmiast przerywa normalną pracę i uruchamia metodę handleNotFound, odsyłając kod 404 Not Found oraz obiekt ApiError zamieniony na JSON.

package pl.stockpulse.stock;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(StockNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(StockNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError("STOCK_NOT_FOUND", ex.getMessage()));
    }
}

Podsumowanie – jak zapamiętać tę kolejność przy pisaniu nowego modułu?
Zawsze idziesz od samej bazy w stronę użytkownika:
1.	Stock (@Entity) – jakie kolumny ma tabela w bazie.
2.	StockRepository (JpaRepository) – jakie zapytania do bazy chcemy wykonywać.
3.	StockCreateRequest / StockResponse (record) – jaki JSON wchodzi (z @NotBlank, @Pattern) i jaki wychodzi (z metodą from()).
4.	StockNotFoundException (RuntimeException) – jakie błędy mogą wystąpić.
5.	StockService (@Service) – sprawdzenie reguł biznesowych, zapis przez repozytorium, zwrot DTO.
6.	StockController (@RestController) – wystawienie adresów URL (@PostMapping, @GetMapping + @Valid).
7.	GlobalExceptionHandler (@RestControllerAdvice) – zamiana wyjątków z serwisu na kody 404 / 409.

 

SEKCJA 13 - Transakcje, relacje i wydajność
ACID – podstawowe właściwości transakcji
W bazach relacyjnych transakcje opisuje się często właściwościami ACID: Atomicity (atomowość) – wszystkie operacje transakcji są zatwierdzone albo wycofane; Consistency (spójność) – transakcja zachowuje reguły i ograniczenia danych; Isolation (izolacja) – równoległe transakcje nie powinny widzieć niezatwierdzonych, nieprawidłowych stanów zgodnie z poziomem izolacji; Durability (trwałość) – zatwierdzone zmiany pozostają zapisane mimo typowej awarii.
Przykład: jeśli utworzenie zamówienia i zmniejszenie stanu magazynowego należą do jednej transakcji, błąd w jednym kroku może spowodować rollback, aby nie pozostawić tylko części zmian. Szczegóły izolacji i rollbacku zależą od bazy, konfiguracji i rodzaju wyjątku.
13.1 Czym jest transakcja?
Transakcja grupuje kilka operacji bazodanowych w jedną logiczną całość. Chodzi o to, aby operacja biznesowa nie pozostawiła bazy w częściowo zmienionym stanie.
Przykład: składanie zamówienia może wymagać zapisania zamówienia, jego pozycji i zmiany stanu magazynowego. Jeśli jeden ważny krok się nie powiedzie, operacje powinny zostać cofnięte zgodnie z regułami transakcji.
13.2 @Transactional
W Springu granicę transakcji umieszcza się zwykle na metodzie Service realizującej jedną operację biznesową.
@Service
public class OrderService {
 
    private final OrderRepository repository;
 
    public OrderService(OrderRepository repository) {
        this.repository = repository;
    }
 
    @Transactional
    public Order placeOrder(Order order) {
        // operacje należące do jednej operacji biznesowej
        return repository.save(order);
    }
}
 
@Transactional informuje Springa, że metoda ma zostać wykonana w granicy transakcji. W typowej konfiguracji Spring domyślnie wykonuje rollback dla RuntimeException i Error; checked exception nie zawsze wywołuje rollback, chyba że skonfigurujesz rollbackFor. Zasady należy sprawdzić dla konkretnego projektu.
Dla odczytu można spotkać:
@Transactional(readOnly = true)
public List<Order> getOrders() {
    return repository.findAll();
}
 
readOnly = true komunikuje intencję odczytu i może wpłynąć na zachowanie dostawcy. Nie jest jednak automatyczną gwarancją bezpieczeństwa ani uniwersalnym rozwiązaniem wydajnościowym.
13.3 Relacje JPA
Relacje opisują powiązania encji:
•	@ManyToOne - wiele rekordów wskazuje na jeden rekord, np. wiele zamówień ma jednego klienta;
•	@OneToMany - jeden obiekt ma wiele powiązanych obiektów;
•	@OneToOne - relacja jeden do jednego;
•	@ManyToMany - wiele obiektów może być powiązanych z wieloma innymi.

Przykład: wiele zamówień należy do jednego klienta. Po stronie Order:
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "CUSTOMER_ID")
private Customer customer;
 
Relacja ma stronę właścicielską, która zarządza kluczem obcym. Przy relacjach dwukierunkowych trzeba utrzymywać obie strony spójnie w kodzie. Nie dodawaj automatycznie relacji dwukierunkowych - modeluj tylko to, czego aplikacja rzeczywiście potrzebuje.
13.4 LAZY i EAGER
•	LAZY - powiązane dane mogą zostać pobrane dopiero przy dostępie do relacji;
•	EAGER - powiązane dane są pobierane razem z encją zgodnie z mapowaniem i planem zapytania dostawcy.
Nie ustawiaj EAGER wszędzie. Może to ładować duże grafy obiektów i prowadzić do nadmiarowych zapytań.
Przy LAZY trzeba uważać na dostęp do relacji poza aktywnym kontekstem persystencji/transakcją - może wystąpić błąd braku sesji. Dlatego odpowiedzi REST często mapuje się z encji do DTO wewnątrz odpowiedniej granicy transakcji, zamiast zwracać encję bezpośrednio.
13.5 Problem N+1
N+1 występuje, gdy jedno zapytanie pobiera listę rekordów, a następnie dla każdego rekordu wykonywane jest osobne zapytanie o powiązane dane.
Przykład: pobierasz 20 zamówień jednym zapytaniem (1), a odczyt klienta każdego zamówienia uruchamia kolejne 20 zapytań. Łącznie powstaje 1 + N, czyli 21 zapytań.
Najpierw potwierdź problem w logach SQL lub profilerze. Możliwe rozwiązania to JOIN FETCH, EntityGraph, projekcja DTO albo inne rozwiązanie zgodne z użyciem i standardami projektu. Nie zwiększaj zakresu pobieranych danych bez sprawdzenia skutków.
13.6 Cascade
Cascade przenosi określoną operację na powiązane encje, np. persist, merge lub remove. Przy CascadeType.ALL przenoszone są wszystkie operacje objęte tym zestawem.
Stosuj cascade tylko wtedy, gdy powiązany obiekt rzeczywiście należy do cyklu życia obiektu nadrzędnego. Przykładowo pozycja zamówienia często należy do zamówienia, ale klient nie powinien być automatycznie usuwany razem z zamówieniem.
Po tej sekcji powinieneś umieć: wyjaśnić cel transakcji i @Transactional, odróżnić LAZY od EAGER, opisać N+1 i rozumieć, dlaczego cascade wymaga ostrożności.
SEKCJA 14 - Oracle, SQL i bezpieczeństwo danych
SQL i relacyjna baza danych – podstawowe pojęcia
Relacyjna baza danych przechowuje dane w tabelach składających się z wierszy i kolumn. Klucz główny (PRIMARY KEY) jednoznacznie identyfikuje wiersz. Klucz obcy (FOREIGN KEY) wskazuje rekord w innej tabeli i pomaga utrzymać spójność relacji. SQL to język używany do odczytu i modyfikacji danych oraz definiowania struktur bazy.
SELECT ID, NAME, EMAIL
FROM CUSTOMER
WHERE EMAIL = :email;
SELECT wskazuje kolumny, FROM tabelę, WHERE warunek filtrowania, a :email jest parametrem wiązanym w narzędziu, które obsługuje taki zapis. W kodzie aplikacji używaj parametrów wiązanych zamiast sklejania SQL z tekstem użytkownika – ogranicza to ryzyko SQL injection.
14.1 Java i typy Oracle
W Oracle możesz spotkać m.in.:
Oracle	Typ Java, który często pasuje
VARCHAR2	String
NUMBER (całkowity)	Long, Integer zależnie od zakresu
NUMBER(p,s)	BigDecimal dla wartości dziesiętnych
DATE	Zależnie od znaczenia: LocalDate, LocalDateTime lub inne mapowanie
TIMESTAMP	Zwykle LocalDateTime lub typ z informacją o strefie, zależnie od kontraktu

Dobór typu zależy od rzeczywistego schematu, precyzji kolumny i semantyki danych. Szczególnie uważaj na pieniądze i daty/czas.
14.2 Sekwencje w Oracle
Sekwencja generuje kolejne wartości, często wykorzystywane jako identyfikatory rekordów. W mapowaniu JPA można wskazać generator:
@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "customer_seq_gen")
@SequenceGenerator(
    name = "customer_seq_gen",
    sequenceName = "CUSTOMER_SEQ"
)
private Long id;
 
name jest nazwą generatora w mapowaniu JPA, a sequenceName wskazuje rzeczywistą nazwę sekwencji w bazie. Nazwa i ustawienia muszą odpowiadać istniejącemu schematowi i konwencjom projektu.
14.3 Parametry wiązane i SQL injection
Nie sklejaj wejścia użytkownika z tekstem SQL ani JPQL. Takie łączenie może umożliwić SQL injection, czyli potraktowanie danych użytkownika jako fragmentu wykonywanego zapytania.
Niebezpieczny wzorzec:
String sql = "SELECT * FROM CUSTOMER WHERE EMAIL = '" + email + "'";
 
Bezpieczniej używać parametrów wiązanych lub metod repozytorium.
Przykład Spring Data JPA:
@Query("select c from Customer c where c.email = :email")
Optional<Customer> findByEmail(@Param("email") String email);
 
To jest JPQL, które odwołuje się do encji Customer i jej właściwości email, a nie bezpośrednio do nazw tabel Oracle. :email jest nazwanym parametrem zapytania. @Param("email") wiąże go z parametrem metody String email.
14.4 BigDecimal i precyzja
Do kwot używaj BigDecimal, a nie double:
BigDecimal total = price
        .multiply(BigDecimal.valueOf(quantity))
        .setScale(2, RoundingMode.HALF_UP);
 
•	multiply(...) - mnoży i zwraca nowy BigDecimal;
•	valueOf(...) - tworzy BigDecimal z liczby;
•	setScale(2, ...) - ustawia dwie cyfry po przecinku i określa regułę zaokrąglania;
•	HALF_UP - zaokrągla połówki w górę.
BigDecimal jest niemodyfikowalny, więc każdą operację trzeba przypisać lub przekazać dalej. Dopasuj też precyzję i skalę do kolumny Oracle oraz wymagań biznesowych.
14.5 ddl-auto
W konfiguracji Hibernate możesz spotkać spring.jpa.hibernate.ddl-auto:
•	validate - sprawdza zgodność mapowania z istniejącym schematem;
•	update - może próbować modyfikować schemat na podstawie encji;
•	create / create-drop - tworzą schemat, a w wariancie create-drop usuwają go przy zamykaniu kontekstu.
W bazie współdzielonej i produkcyjnej nie wykonuj przypadkowych zmian schematu przez update. Stosuj zatwierdzony proces migracji i uzgodnienia zespołu. Nigdy nie zmieniaj samodzielnie tabel lub sekwencji bez uzgodnienia.
ROZDZIAŁ VII - JEDNO ŻĄDANIE OD HTTP DO ORACLE
Ta sekcja łączy wcześniejsze rozdziały w jeden przepływ. Wyobraź sobie, że użytkownik w React wypełnia formularz tworzenia klienta i klika „Zapisz”.
Krok 1. Frontend wysyła żądanie
React wysyła:
POST /api/customers
Content-Type: application/json
 
{
  "name": "Jan Kowalski",
  "email": "jan@example.com"
}
 
Krok 2. Controller odbiera żądanie
Spring odnajduje metodę oznaczoną @PostMapping. @RequestBody przekształca JSON w CreateCustomerRequest, a @Valid uruchamia walidację.
Krok 3. Service realizuje logikę biznesową
Controller wywołuje np.:
CustomerResponse created = service.create(request);
 
Service może sprawdzić reguły biznesowe, np. czy adres e-mail jest dostępny. To tutaj powinna znajdować się logika biznesowa, a nie w kontrolerze.
Krok 4. Repository zapisuje dane
Service mapuje DTO wejściowe na encję i wywołuje repozytorium:
Customer customer = mapper.toEntity(request);
Customer saved = repository.save(customer);
 
Repository otrzymuje encję Customer. Spring Data JPA i Hibernate obsługują mapowanie obiektu na operację bazodanową.
Krok 5. Hibernate i sterownik komunikują się z Oracle
Hibernate tłumaczy operację na SQL. Sterownik JDBC wykonuje operację w bazie Oracle. Jeśli identyfikator jest generowany przez sekwencję, mechanizm pobiera odpowiednią wartość zgodnie z konfiguracją.
Krok 6. Wynik wraca przez warstwy
Repository zwraca zapisaną encję, Service mapuje ją na DTO odpowiedzi, a Controller buduje odpowiedź HTTP.
CustomerResponse response = mapper.toResponse(saved);
return ResponseEntity.status(HttpStatus.CREATED).body(response);
 
Krok 7. Backend odsyła odpowiedź
Serwer zwraca np. 201 Created oraz:
{
  "id": 42,
  "name": "Jan Kowalski",
  "email": "jan@example.com"
}
 
React odczytuje JSON i może wyświetlić informację o sukcesie.
Typy danych na granicach warstw
Każda warstwa przyjmuje i zwraca określony typ:
Metoda	Parametr	Wynik
Controller.create(request)	CreateCustomerRequest	ResponseEntity<CustomerResponse>
Service.create(request)	CreateCustomerRequest	CustomerResponse
Repository.save(customer)	Customer	Customer

Przykładowa metoda Service:
public CustomerResponse create(CreateCustomerRequest request) {
    Customer customer = mapper.toEntity(request);
    Customer saved = repository.save(customer);
    return mapper.toResponse(saved);
}
 
Warto umieć wyjaśnić każdy element sygnatury:
•	public - dostęp;
•	CustomerResponse - typ zwracany;
•	create - nazwa metody;
•	CreateCustomerRequest request - parametr wejściowy.

Zapis Controller → Service → Repository → Database opisuje przepływ odpowiedzialności. Wyniki wracają w kierunku przeciwnym. Controller nie powinien budować SQL, Repository nie powinno zwracać statusów HTTP.
Jak przepływa błąd?
•	niepoprawny JSON lub błąd walidacji - zwykle 400;
•	brak klienta - Service zgłasza wyjątek, handler mapuje go na 404;
•	konflikt, np. zajęty e-mail - może zostać zwrócony jako 409;
•	nieoczekiwana awaria - powinna być obsłużona jako błąd serwera, bez ujawniania szczegółów wewnętrznych.

Najważniejszy cel: umieć prześledzić jedną operację od requestu w React, przez kontroler i Service, aż do Oracle, a następnie z powrotem do odpowiedzi JSON.

Dodatkowe wyjaśnienie – co dokładnie dzieje się pomiędzy warstwami?
Najważniejsze jest zrozumienie, że każda warstwa wywołuje kolejną za pomocą zwykłego wywołania metody Java.
Spring zarządza obiektami i ich współpracą, ale podstawowy przepływ programu nadal opiera się na klasach, obiektach, metodach, parametrach i wartościach zwracanych.
Prześledźmy tworzenie klienta.
1. React wysyła żądanie HTTP
Frontend wysyła:
POST /api/customers
Content-Type: application/json
{
    "name": "Jan Kowalski",
    "email": "jan@example.com"
}
2. Controller odbiera żądanie
@PostMapping
public ResponseEntity<CustomerResponse> create(
        @Valid @RequestBody CreateCustomerRequest request) {

    CustomerResponse created = service.create(request);

    return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(created);
}
Spring zamienia JSON na obiekt CreateCustomerRequest.
Controller przekazuje go do Service:
service.create(request);
3. Service realizuje logikę biznesową
Przykładowa implementacja:
@Service
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    public CustomerResponse create(CreateCustomerRequest request) {

        if (repository.existsByEmail(request.email())) {
            throw new CustomerAlreadyExistsException();
        }

        Customer customer = new Customer(
                request.name(),
                request.email()
        );

        Customer saved = repository.save(customer);

        return new CustomerResponse(
                saved.getId(),
                saved.getName(),
                saved.getEmail()
        );
    }
}
Przyjrzyjmy się kolejności:
1.	Service otrzymuje DTO z kontrolera.
2.	Sprawdza, czy e-mail już istnieje, korzystając z Repository.
3.	Jeżeli e-mail jest zajęty, zgłasza wyjątek.
4.	Jeżeli jest dostępny, tworzy nowy obiekt Customer.
5.	Przekazuje obiekt do Repository za pomocą save().
6.	Otrzymuje zapisaną encję.
7.	Tworzy DTO odpowiedzi CustomerResponse.
8.	Zwraca DTO do kontrolera.
4. Repository przekazuje dane do warstwy persystencji
Customer saved = repository.save(customer);
Tutaj nie piszemy ręcznie SQL.
Spring Data JPA udostępnia implementację metody save(), a Hibernate odpowiada za przełożenie operacji na SQL.
Przykładowo może zostać wykonane zapytanie:
INSERT INTO CUSTOMER (ID, NAME, EMAIL)
VALUES (CUSTOMER_SEQ.NEXTVAL, 'Jan Kowalski', 'jan@example.com');
To poglądowy przykład. Rzeczywisty SQL zależy od mapowania encji i konfiguracji Hibernate.
5. Oracle zapisuje rekord
Baza wykonuje operację zapisu.
Hibernate i JPA zarządzają mapowaniem danych, identyfikatorem i synchronizacją zmian z bazą.
6. Wynik wraca do React
Przepływ wraca w odwrotnym kierunku:
Oracle
   ↓
Hibernate / JPA
   ↓
Repository
   ↓
Service
   ↓
Controller
   ↓
HTTP Response
   ↓
React
React otrzymuje przykładowo:
{
    "id": 42,
    "name": "Jan Kowalski",
    "email": "jan@example.com"
}
Status HTTP: 201 Created.
Co jest tutaj najważniejsze z punktu widzenia nauki Javy?
Zwróć uwagę, że cały mechanizm można zrozumieć bez znajomości szczegółów Hibernate.
Warto umieć rozpoznać:
Fragment	Co się dzieje?
service.create(request)	Wywołujemy metodę innego obiektu
request.email()	Pobieramy wartość z obiektu record
new Customer(...)	Tworzymy nowy obiekt
repository.save(customer)	Wywołujemy metodę repozytorium
Customer saved = ...	Zapisujemy wynik metody w zmiennej
new CustomerResponse(...)	Tworzymy obiekt DTO
return ...	Zwracamy wynik do miejsca wywołania
To właśnie jest Java wykorzystywana w Spring Boot.
Spring dostarcza mechanizmy frameworka, ale musisz rozumieć podstawy języka, na których opiera się cały kod.

WARSZTAT PRAKTYCZNY – BUDUJEMY ENDPOINT OD ZERA
Ten rozdział jest praktycznym ćwiczeniem. Nie zaczynamy od gotowego Controller ani od Repository. Najpierw ustalamy, co frontend wysyła i co backend ma zwrócić. Następnie tworzymy potrzebne klasy w kolejności, która pozwala zrozumieć, skąd każda z nich bierze dane.
Przykład: użytkownik w React wypełnia formularz i tworzy klienta. Backend zapisuje go w bazie Oracle i zwraca dane utworzonego klienta. Zakładamy, że projekt ma już Spring Web, Spring Data JPA, sterownik Oracle i starter walidacji (spring-boot-starter-validation).
Cel: co ma się wydarzyć?
Frontend wysyła żądanie HTTP:
Backend ma odpowiedzieć statusem 201 Created i JSON-em:
Ważne: frontend nie wysyła obiektu Java ani encji JPA. Wysyła tekst w formacie JSON przez HTTP. Spring odczyta ten JSON i utworzy z niego obiekt klasy, którą wskażemy w Controllerze.
Kolejność pracy – mapa całego zadania
1. Ustalamy kontrakt API: jaki request przyjmujemy i jaki response zwracamy.
2. Tworzymy DTO requestu – klasę opisującą dane wejściowe.
3. Tworzymy Entity – klasę odwzorowującą rekord w bazie.
4. Tworzymy Repository – sposób odczytu i zapisu encji.
5. Tworzymy Service – reguły biznesowe i połączenie operacji.
6. Tworzymy Controller – wejście HTTP i odpowiedź HTTP.
7. Dodajemy obsługę błędów i sprawdzamy pełny przepływ.
Dlaczego taka kolejność? Bo najpierw wiemy, jakie dane mają wejść i wyjść. Potem przygotowujemy typy danych i dostęp do bazy. Service może wtedy korzystać z gotowego Repository, a Controller na końcu spina HTTP z gotową operacją biznesową. W istniejącym projekcie kolejność tworzenia plików może być inna, ale ta kolejność jest bardzo dobra do nauki.
Krok 1. DTO requestu – opisujemy dane z frontendu
Plik: CreateCustomerRequest.java
Jak to rozumieć:
Skąd Spring wie, że ma wypełnić name i email? Później w Controllerze użyjemy @RequestBody. Spring/Jackson odczyta JSON i dopasuje jego pola do komponentów rekordu.
Krok 2. DTO response – określamy, co oddamy frontendowi
Plik: CustomerResponse.java
Request i Response są osobnymi typami, ponieważ dane, które przyjmujemy, nie muszą być tymi samymi danymi, które zwracamy. ID nadaje baza, więc frontend go nie przesyła. Backend zwróci je po zapisie.
DTO jest kontraktem API. Dzięki niemu nie musimy zwracać encji JPA bezpośrednio i nie ujawniamy przypadkowo wszystkich pól tabeli.
Krok 3. Entity – opisujemy dane przechowywane w bazie
Plik: Customer.java
Jak to rozumieć:
Krok 4. Repository – przygotowujemy zapis i odczyt
Plik: CustomerRepository.java
Czytamy deklarację:
Na tym etapie nie piszemy SQL w Repository. Dla typowych operacji Spring Data JPA generuje potrzebną implementację. Przy bardziej złożonych zapytaniach można użyć @Query.
Krok 5. Service – zapisujemy regułę biznesową
Plik: CustomerService.java
Przejdźmy przez metodę create() dokładnie w kolejności wykonania:
Dlaczego Service zwraca CustomerResponse, a nie Customer? W tym przykładzie Service od razu mapuje encję na DTO odpowiedzi. Dzięki temu Controller nie musi znać szczegółów encji i nie zwracamy jej bezpośrednio do API. W większym projekcie mapowanie można wydzielić do osobnego mappera.
Krok 6. Controller – wystawiamy operację jako endpoint HTTP
Plik: CustomerController.java
Co robi każda część?
Krok 7. Obsługa konfliktu – zamieniamy wyjątek na HTTP 409
W przykładzie Service zgłasza IllegalArgumentException, gdy e-mail jest zajęty. Nie chcemy, aby frontend dostał niekontrolowany błąd 500. Możemy centralnie zamienić ten wyjątek na status 409 Conflict.
Plik: ApiExceptionHandler.java
To uproszczony wariant do nauki. W prawdziwym projekcie lepiej stworzyć własny wyjątek, np. CustomerAlreadyExistsException, i obsługiwać konkretnie ten typ, zamiast mapować każde IllegalArgumentException na 409. Walidację @Valid obsługuje osobna ścieżka błędów.
Krok 8. Cały przepływ – co dzieje się po kliknięciu „Zapisz”?
React wysyła POST /api/customers z JSON-em.
Spring znajduje CustomerController dzięki @RestController i dopasowuje metodę z @PostMapping.
Spring/Jackson tworzy CreateCustomerRequest z JSON-u, a @Valid sprawdza jego pola.
Controller wywołuje service.create(request). To już nie jest HTTP – to zwykłe wywołanie metody Java.
Service sprawdza regułę biznesową przez repository.existsByEmail(...).
Service tworzy Customer i wywołuje repository.save(customer).
Spring Data JPA/Hibernate wykonuje operację zapisu w bazie Oracle.
Repository zwraca zapisaną encję; Service tworzy CustomerResponse i zwraca go Controllerowi.
Controller ustawia 201 Created i zwraca CustomerResponse.
Spring zamienia obiekt odpowiedzi na JSON i wysyła HTTP response do React.
Krok 9. Request i response – porównaj dane wejściowe i wyjściowe
Request – frontend wysyła:
Response – backend zwraca:
Zwróć uwagę na różnicę: request nie zawiera id, ponieważ klient nie powinien sam nadawać identyfikatora. Response zawiera id nadane podczas zapisu. Status HTTP jest częścią odpowiedzi, ale nie jest polem JSON.
Krok 10. Gdzie umieścić pliki?
Dla małego przykładu trzymamy pliki w jednym pakiecie customer, żeby łatwo zobaczyć, że dotyczą tego samego obszaru. W większej aplikacji można rozdzielać pakiety według warstw lub funkcjonalności. Najważniejsze, aby pakiet głównej klasy @SpringBootApplication obejmował pakiety komponentów.
Co warto zapamiętać – kto za co odpowiada?
Najważniejsza myśl: Controller nie „przesyła danych do bazy” samodzielnie. Controller wywołuje Service; Service wywołuje Repository; Repository korzysta z JPA/Hibernate, które współpracują z bazą. W drugą stronę wracają wyniki kolejnych wywołań.
Jak się tego uczyć – ćwiczenie po przeczytaniu
Zakryj kod i spróbuj własnymi słowami opowiedzieć, co frontend wysyła.
Napisz sam CreateCustomerRequest i wyjaśnij, po co są @NotBlank oraz @Email.
Napisz CustomerRepository i wyjaśnij, skąd bierze się metoda save().
Napisz CustomerService i opowiedz, co oznaczają request, customer, saved i return.
Na końcu napisz Controller. Wyjaśnij, co robi @RequestBody, @Valid i @PostMapping.
Zmień przykład: dodaj pole phone albo zmień endpoint na GET /api/customers/{id}. Zastanów się, które pliki trzeba wtedy zmodyfikować.
Nie ucz się całego kodu na pamięć. Celem jest umieć odtworzyć kolejność i odpowiedzieć na pytanie: jakie dane mam na wejściu, która klasa je przyjmuje, kto wykonuje logikę, kto rozmawia z bazą i co wraca na wyjściu?
ROZDZIAŁ VIII - LAMBDY I STREAM API
SEKCJA 15 - Lambda: zachowanie przekazywane jako argument
Lambda i interfejs funkcyjny - po co ten zapis?
Interfejs funkcyjny (functional interface) to interfejs mający dokładnie jedną abstrakcyjną metodę. Może być użyty jako typ dla lambdy. 
Lambda to zwięzły sposób przekazania zachowania, które pasuje do tej metody. Po co? Aby przekazywać warunki i operacje jako argumenty, np. do filtrowania, sortowania lub przekształcania kolekcji.
Predicate<String> hasLongName = name -> name.length() >= 4;
boolean result = hasLongName.test("Marek"); // true

Predicate<String> oznacza warunek przyjmujący String i zwracający boolean. name jest parametrem lambdy, -> oddziela parametr od ciała, a name.length() >= 4 jest wyrażeniem zwracającym true lub false. test() wywołuje zachowanie zapisane w lambdzie.
Lambda to skrócony zapis implementacji interfejsu funkcyjnego - interfejsu, który ma jedną abstrakcyjną metodę.
Wyrażenie lambda w Javie to krótki zapis anonimowej funkcji (metody bez nazwy), którą można przekazać bezpośrednio jako argument do innej metody.
Zamiast pisać całą nową klasę lub pełną definicję metody z nazwą, typem zwracanym i modyfikatorami (public, private), zapisujesz tylko parametry wejściowe, strzałkę -> oraz kod do wykonania.
Ogólna postać:
(parametry) -> wyrażenie
 
Przykład:
(String name) -> name.length() >= 4
 
albo krócej, jeśli Java potrafi wywnioskować typ z kontekstu:
name -> name.length() >= 4
 
name jest parametrem typu String, a wyrażenie po strzałce zwraca boolean.
15.1 Interfejsy funkcyjne
Najczęściej spotkasz:
Interfejs	Przyjmuje	Zwraca	Typowe zastosowanie
Predicate<T>	T	boolean	Warunek / filtr
Function<T, R>	T	R	Przekształcenie danych
Consumer<T>	T	void	Wykonanie działania na elemencie
Supplier<T>	Nic	T	Dostarczenie wartości

Przykłady:
Predicate<String> longName = name -> name.length() >= 4;
Function<String, Integer> length = name -> name.length();
Consumer<String> printer = name -> System.out.println(name);
Supplier<String> defaultName = () -> "Unknown";
 
Lambda pasuje do interfejsu, jeśli zgadza się liczba, typ parametrów i typ wyniku abstrakcyjnej metody.
15.2 Lambda z blokiem
Lambda może zawierać wiele instrukcji. Jeśli ma zwrócić wartość, użyj return:
Predicate<String> longName = (String name) -> {
    System.out.println(name);
    return name.length() >= 4;
};
 
15.3 Method reference
Referencja do metody jest skróconym zapisem lambdy, która wywołuje istniejącą metodę.
name -> name.toUpperCase()
 
można zapisać jako:
String::toUpperCase
 
Oba zapisy oznaczają przekształcenie tekstu do wielkich liter. String::toUpperCase nie jest wywołaniem metody na konkretnej zmiennej - to referencja do metody, którą Stream może wywołać dla kolejnych elementów.
SEKCJA 15.1 - Dane przykładowe i cały pipeline
Zacznijmy od listy:
List<String> names = List.of("Ada", "Marek", "Ania", "Ola");
 
Chcemy zachować nazwy o długości co najmniej 4, zamienić je na wielkie litery, posortować i uzyskać nową listę.
List<String> result = names.stream()
        .filter(name -> name.length() >= 4)
        .map(String::toUpperCase)
        .sorted()
        .toList();
 
Wynik:
[ANIA, MAREK]	
 
SEKCJA 15.2 - Przejście przez kolejne operacje
1. names.stream() tworzy strumień elementów. To nie jest nowa lista; to sposób opisania przetwarzania danych.
2. filter(name -> name.length() >= 4) zostawia elementy, dla których warunek jest prawdziwy. Ada ma 3 znaki - odpada; Marek ma 5 - zostaje; Ania ma 4 - zostaje; Ola ma 3 - odpada.
3. map(String::toUpperCase) przekształca każdy pozostały element. Wynik: MAREK, ANIA. map zamienia każdy element na jeden wynik i może zmienić typ.
4. sorted() sortuje elementy według porządku naturalnego. Wynik: ANIA, MAREK.
5. toList() uruchamia przetwarzanie i zbiera wynik do listy.
SEKCJA 15.3 - Operacje pośrednie, terminalne i leniwe
Operacje pośrednie (intermediate) opisują, co ma się stać, i zwracają kolejny Stream. Są leniwe - same nie rozpoczynają przetwarzania.
Przykłady: filter, map, sorted, distinct, limit.
Operacja terminalna kończy pipeline i uruchamia przetwarzanie.
Przykłady: toList, count, reduce, forEach, findFirst, anyMatch.
Po wykonaniu operacji terminalnej nie używaj ponownie tego samego Stream - strumienie są jednorazowe.
Przykład równoważnej pętli
List<String> result = new ArrayList<>();
 
for (String name : names) {
    if (name.length() >= 4) {
        result.add(name.toUpperCase());
    }
}
 
result.sort(Comparator.naturalOrder());
 
Stream pokazuje „co” chcemy zrobić: filtruj, przekształć, posortuj. Pętla pokazuje krok po kroku „jak”. Wybieraj zapis, który jest czytelniejszy.
Nie umieszczaj niepotrzebnych efektów ubocznych w filter lub map, np. modyfikowania zewnętrznej listy. Stream najlepiej opisuje przekształcenia danych.
SEKCJA 15.4 - Przydatne operacje i pułapki
•	map - przekształca każdy element w jeden wynik;
•	flatMap - przekształca element w strumień/wiele elementów i spłaszcza wynik;
•	distinct - usuwa duplikaty według equals();
•	limit(n) - ogranicza liczbę elementów;
•	anyMatch(predicate) - sprawdza, czy przynajmniej jeden element spełnia warunek;
•	allMatch(predicate) - sprawdza, czy wszystkie elementy spełniają warunek;
•	findFirst() - zwraca Optional z pierwszym elementem, jeśli istnieje;
•	count() - zwraca liczbę elementów.

Przykład map i flatMap:
List<List<String>> groups = List.of(
        List.of("Ada", "Marek"),
        List.of("Ola", "Jan")
);
 
List<String> allNames = groups.stream()
        .flatMap(List::stream)
        .toList();
 
map(List::stream) utworzyłoby strumień strumieni. flatMap(List::stream) spłaszcza go do jednego strumienia nazw.
Uważaj na null, wyjątki i zbyt długie łańcuchy. Nie zakładaj, że kolejność operacji jest obojętna - filtrowanie przed kosztownym przekształceniem może ograniczyć ilość pracy. Nie trzeba zamieniać każdej pętli na Stream.
15.5 Jak czytać sygnatury metod Stream
Uproszczone typy operacji dla Stream<T>:
•	filter(Predicate<? super T> predicate) -> Stream<T> - przyjmuje warunek i zostawia pasujące elementy;
•	map(Function<? super T, ? extends R> mapper) -> Stream<R> - przekształca element typu T w wynik typu R;
•	sorted(Comparator<? super T> comparator) -> Stream<T> - sortuje elementy według przekazanej reguły;
•	toList() -> List<T> - zwraca wynik jako listę niemodyfikowalną;
•	forEach(Consumer<? super T> action) -> void - wykonuje akcję dla każdego elementu i nie tworzy nowej kolekcji.

? super T i ? extends R to składnia wildcardów w generics. Na tym etapie zapamiętaj praktyczny sens: metoda przyjmuje funkcje/porównywacze zgodne z odpowiednimi typami wejściowymi i zwraca wynik określonego typu.
Przykład sortowania po długości:
List<String> sorted = names.stream()
        .sorted(Comparator.comparingInt(String::length))
        .toList();
 
Comparator.comparingInt(String::length) buduje regułę, która porównuje napisy według długości.
ROZDZIAŁ IX - PYTANIA REKRUTACYJNE Z ODPOWIEDZIAMI
SŁOWNICZEK – pojęcia, które warto umieć wyjaśnić własnymi słowami
Klasa – definicja opisująca pola i metody obiektów. Obiekt – konkretny egzemplarz klasy. Instancja – inne określenie obiektu utworzonego z klasy. Referencja – wartość pozwalająca odwołać się do obiektu. Konstruktor – specjalny element uruchamiany przy tworzeniu obiektu.
Interfejs – kontrakt opisujący operacje, które klasa ma udostępnić. Klasa abstrakcyjna – wspólna baza, której nie można bezpośrednio instancjonować. Enkapsulacja – kontrolowanie dostępu do stanu obiektu. Abstrakcja – pokazanie istotnych operacji i ukrycie szczegółów. Dziedziczenie – tworzenie klasy na podstawie innej klasy. Polimorfizm – używanie różnych implementacji przez wspólny typ.
Wyjątek – obiekt opisujący błąd lub nietypową sytuację. Kolekcja – obiekt przechowujący grupę elementów. Generics – mechanizm parametryzowania typów. Optional – kontener reprezentujący wartość, która może nie istnieć. Lambda – zwięzły zapis zachowania zgodnego z interfejsem funkcyjnym.
Bean – obiekt zarządzany przez Spring. IoC – przejęcie przez framework kontroli nad tworzeniem i zarządzaniem obiektami. DI – dostarczenie obiektowi wymaganych zależności. Controller – warstwa obsługująca HTTP. Service – warstwa logiki biznesowej. Repository – warstwa operacji na danych. DTO – obiekt przenoszący dane przez granicę aplikacji. Entity – obiekt mapowany przez JPA na dane w bazie.
JPA – specyfikacja mapowania obiektowo-relacyjnego. Hibernate – popularna implementacja JPA. Transakcja – grupa operacji bazodanowych traktowana jako jedna logiczna całość. Endpoint – konkretny adres i metoda HTTP udostępniające operację API. Request – żądanie klienta. Response – odpowiedź serwera.
Odpowiedzi są wzorcem do nauki, a nie tekstem do mechanicznego recytowania. Na rozmowie dodaj krótki przykład i wyjaśnij, po co dana koncepcja jest potrzebna.
CZĘŚĆ A - JAVA CORE
1. Czym różnią się JDK, JVM i JRE?
JVM (Java Virtual Machine) wykonuje kod bajtowy Javy. JDK (Java Development Kit) zawiera narzędzia potrzebne do tworzenia i kompilowania programów, m.in. kompilator javac. JRE tradycyjnie oznaczało środowisko uruchomieniowe zawierające JVM i biblioteki. Współczesne dystrybucje Javy często dostarczają środowisko w innej formie, dlatego w praktyce najczęściej instalujesz JDK.
2. Czym różni się typ prosty od referencyjnego?
Typ prosty, np. int, long lub boolean, przechowuje wartość prostą i nie może mieć null. Zmienna referencyjna wskazuje na obiekt, np. String albo Customer, i może mieć wartość null. Dla typów prostych używa się operatora == do porównania wartości; dla obiektów trzeba rozumieć różnicę między == i equals().
3. Jaka jest różnica między == a equals()?
Dla typów prostych == porównuje wartości. Dla referencji sprawdza, czy dwie zmienne wskazują na ten sam obiekt. equals() służy do porównywania równości logicznej według implementacji klasy. Przykład: dwa osobne obiekty new String("Java") mogą dać false dla ==, ale true dla equals().
4. Dlaczego String jest niemodyfikowalny?
Operacje na String, np. toUpperCase(), zwracają nowy obiekt zamiast zmieniać istniejący. Niemodyfikowalność ułatwia bezpieczne współdzielenie tekstu, cache'owanie i używanie go jako klucza. Do wielu operacji składania tekstu rozważ StringBuilder.
5. Jaki kontrakt łączy equals() i hashCode()?
Jeżeli dwa obiekty są równe według equals(), muszą mieć taki sam hashCode(). Obiekty nierówne mogą mieć ten sam hash, ale kolizje wpływają na wydajność. HashMap i HashSet korzystają z obu metod, dlatego przy nadpisywaniu equals() trzeba poprawnie nadpisać także hashCode().
6. Czym różni się przeciążanie od nadpisywania?
Overloading tworzy kilka metod o tej samej nazwie, ale różnych listach parametrów. Overriding dostarcza nową implementację metody odziedziczonej z klasy bazowej lub wymaganej przez interfejs. @Override pomaga kompilatorowi wykryć pomyłkę, np. literówkę w nazwie metody.
7. Co oznacza polimorfizm?
Polimorfizm pozwala traktować różne obiekty jako jeden wspólny typ, np. przez klasę bazową lub interfejs. Każdy obiekt może jednak wykonywać tę samą metodę na swój własny sposób.
Przykład:
Animal pet = new Dog();
pet.makeSound();
Zmienna pet jest typu Animal, ale przechowuje obiekt Dog. Dlatego po wywołaniu makeSound() Java uruchomi wersję metody z klasy Dog, a nie z klasy Animal (jeśli Dog nadpisuje tę metodę).
Najważniejsze: wspólny typ pozwala używać różnych obiektów w podobny sposób, ale ich konkretne zachowanie zależy od rzeczywistego typu obiektu.
8. Kiedy wybrać interfejs, a kiedy klasę abstrakcyjną?
Interfejs opisuje kontrakt lub możliwości, które mogą realizować różne klasy. Klasa abstrakcyjna przydaje się, gdy klasy potomne mają współdzielić stan lub część implementacji. Nie używaj dziedziczenia wyłącznie po to, żeby odzyskać kilka metod - rozważ kompozycję.
9. Co to jest enkapsulacja?
Enkapsulacja polega na ukrywaniu wewnętrznych danych obiektu i kontrolowaniu sposobu, w jaki można je odczytywać lub zmieniać. Dzięki temu inne części programu nie mogą dowolnie modyfikować jego stanu.
Przykład:
public class BankAccount {
    private double balance;

    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
        }
    }

    public double getBalance() {
        return balance;
    }
}
Pole balance jest oznaczone jako private, więc nie można zmienić go bezpośrednio spoza klasy. Zamiast tego udostępniamy metodę deposit(), która sprawdza, czy wpłacana kwota jest poprawna, zanim zmieni saldo.
Najważniejsze: enkapsulacja chroni dane obiektu i pozwala określić, na jakich zasadach można je zmieniać.
10. Czy Java przekazuje obiekty przez referencję?
Nie. Java zawsze przekazuje argumenty przez wartość. Dla obiektu kopiowana jest wartość referencji. Metoda może przez tę kopię zmienić wskazywany obiekt, ale przypisanie parametrowi nowego obiektu nie podmieni zmiennej po stronie wywołującego.
11. Czym różni się static od pola instancji?
Pole instancji należy do konkretnego obiektu - każdy obiekt ma własną wartość. Pole static należy do klasy i jest współdzielone przez jej obiekty. Unikaj niepotrzebnego, współdzielonego stanu static, bo utrudnia testowanie i może prowadzić do problemów przy współbieżności.
12. Co oznacza final?
Finalna zmienna może zostać przypisana tylko raz. Dla referencji final blokuje przypisanie innego obiektu, ale niekoniecznie zmianę wnętrza wskazywanego obiektu. Przykład: final List<String> names może nadal pozwalać na names.add("Ada").
13. Kiedy użyć List, Set i Map?
List zachowuje kolejność i może zawierać duplikaty. Set przechowuje unikalne elementy. Map przechowuje pary klucz–wartość, np. identyfikator klienta i obiekt klienta. Wybieraj kolekcję według potrzebnych operacji i gwarancji.
14. Jak działa HashMap na wysokim poziomie?
HashMap używa hashCode() klucza, aby znaleźć obszar przechowywania, a equals() do rozróżnienia kluczy w razie kolizji. Podstawowe operacje są przeciętnie szybkie. Jako klucze wybieraj obiekty o stabilnych regułach equals() i hashCode().
15. Po co są generics?
Generics pozwalają określić typ elementów kolekcji lub wyników, np. List<String> albo Optional<Customer>. Kompilator może wtedy wykryć część błędów typów, a kod nie wymaga wielu ręcznych rzutowań.
16. Czym różni się wyjątek checked od unchecked?
Checked exception trzeba obsłużyć przez try/catch albo zadeklarować w sygnaturze przez throws. Unchecked, zwykle dziedziczące po RuntimeException, nie wymagają tego. Obsługuj wyjątek tam, gdzie potrafisz zareagować; nie ukrywaj go pustym catch.
17. Do czego służy try-with-resources?
Automatycznie zamyka zasoby implementujące AutoCloseable, np. reader pliku lub strumień. Zmniejsza ryzyko wycieku zasobów i zamyka je również wtedy, gdy wewnątrz bloku wystąpi wyjątek.
18. Do czego służy Optional?
Optional<T> wyraża, że wynik może być nieobecny, najczęściej przy wyszukiwaniu rekordu. Ułatwia jawne obsłużenie braku przez np. orElseThrow(). Nie zastępuje każdej referencji i zwykle nie jest potrzebny jako pole encji.
19. Czym jest interfejs funkcyjny?
To interfejs z jedną abstrakcyjną metodą. Przykłady: Predicate<T> (warunek), Function<T,R> (przekształcenie), Consumer<T> (akcja bez wyniku) i Supplier<T> (dostarczenie wartości). Interfejs funkcyjny może być implementowany lambdą lub referencją do metody.
20. Co oznacza składnia lambda x -> ...?
x jest parametrem, a część po strzałce jest ciałem funkcji. Typ parametru często wynika z kontekstu. Dla Predicate<String> lambda name -> name.isEmpty() przyjmuje String i zwraca boolean.
21. Czym różnią się operacje pośrednie i terminalne w Stream API?
filter, map i sorted są pośrednie - budują pipeline i są leniwe. toList, count, reduce i forEach są terminalne - uruchamiają przetwarzanie. Po operacji terminalnej nie używaj ponownie tego samego Stream.
22. Czym różnią się map i flatMap?
map przekształca każdy element w jeden wynik. flatMap może przekształcić element w strumień wielu wyników, a następnie spłaszcza strumienie do jednego. Przykład: spłaszczenie listy list do jednej listy nazw.
23. Czy wynik Stream.toList() można modyfikować?
Nie. Współczesna metoda Stream.toList() zwraca listę niemodyfikowalną. Jeśli potrzebujesz modyfikowalnej listy, możesz użyć np. new ArrayList<>(stream.toList()).
24. Dlaczego do pieniędzy używa się BigDecimal?
Operacje na float i double mogą wprowadzać błędy zaokrągleń, ponieważ wiele ułamków dziesiętnych nie ma dokładnej reprezentacji binarnej. BigDecimal daje kontrolę nad precyzją, skalą i regułą zaokrąglania. Do tworzenia wartości używaj tekstu lub BigDecimal.valueOf(...).
25. Jakich typów daty i czasu użyć w nowej Javie?
Preferuj java.time: LocalDate dla samej daty, LocalTime dla godziny, LocalDateTime dla lokalnej daty i czasu bez strefy, Instant dla punktu na osi czasu, a ZonedDateTime, gdy istotna jest strefa. Dobierz typ do znaczenia danych, a nie wyłącznie do formatu wyświetlania.
CZĘŚĆ B - MAVEN, TESTY, SPRING I BACKEND
26. Do czego służy Maven?
Maven zarządza zależnościami i cyklem budowania projektu: kompilacją, testami i pakowaniem. Konfiguracja znajduje się w pom.xml. Maven Wrapper pozwala używać wersji Mavena ustalonej dla projektu.
27. Czym różni się test jednostkowy od integracyjnego?
Test jednostkowy sprawdza mały fragment logiki w izolacji, często z atrapami zależności. Test integracyjny sprawdza współpracę kilku elementów, np. aplikacji Spring z repozytorium i testową bazą.
28. Co oznacza IoC w Springu?
Inversion of Control oznacza, że kontener Springa przejmuje zarządzanie tworzeniem i cyklem życia obiektów. Klasy nie muszą samodzielnie tworzyć wszystkich potrzebnych zależności.
29. Co to jest Dependency Injection?
To dostarczanie klasie zależności z zewnątrz, np. przez konstruktor. Konstruktorowa DI jasno pokazuje wymagane zależności, pozwala użyć final i ułatwia testowanie.
30. Co to jest bean Springa?
Bean to obiekt utworzony lub zarządzany przez kontener Springa. Może być wykryty przez adnotację komponentu, np. @Service, albo zdefiniowany przez metodę @Bean w klasie konfiguracji.
31. Czym różnią się @Service i @Repository?
Obie adnotacje oznaczają komponenty Springa. @Service opisuje warstwę logiki aplikacyjnej. @Repository oznacza warstwę dostępu do danych i może uczestniczyć w tłumaczeniu wyjątków persystencji.
32. Co robi @SpringBootApplication?
To główna adnotacja aplikacji Spring Boot, łącząca konfigurację, skanowanie komponentów i autokonfigurację. Zwykle znajduje się na klasie startowej z metodą main.
33. Jakie zadania mają Controller, Service i Repository?
Controller obsługuje HTTP, Service realizuje reguły biznesowe i koordynuje operację, a Repository pobiera i zapisuje dane. Podział zapobiega mieszaniu odpowiedzialności i ułatwia testowanie.
34. Co to jest REST endpoint?
To punkt API identyfikowany przez metodę HTTP i ścieżkę, który pozwala wykonać operację na zasobie. Przykład: GET /customers/42 pobiera klienta o identyfikatorze 42.
35. Czym różnią się GET, POST, PUT, PATCH i DELETE?
GET odczytuje; POST zwykle tworzy; PUT zastępuje reprezentację zasobu; PATCH zmienia część danych; DELETE usuwa zasób. Projektuj ich skutki zgodnie z kontraktem API i nie traktuj PUT jak PATCH.
36. Po co używać DTO zamiast zwracać encję?
DTO definiuje kontrakt API niezależnie od modelu bazy. Ogranicza przypadkowe ujawnienie pól, np. haseł, zmniejsza ryzyko problemów z cyklicznymi relacjami i pozwala niezależnie zmieniać model API.
37. Co robi @Valid?
Uruchamia walidację obiektu według ograniczeń, np. @NotBlank, @Email lub @Size. Niepoprawne dane wejściowe powinny prowadzić do czytelnej odpowiedzi 400.
38. Jak wybrać status HTTP?
200 oznacza sukces z treścią; 201 - utworzenie; 204 - sukces bez treści; 400 - błędne dane; 401 - brak prawidłowego uwierzytelnienia; 403 - brak uprawnień; 404 - brak zasobu; 409 - konflikt. 500 jest dla nieoczekiwanych błędów serwera.
39. Czym są JPA i Hibernate?
JPA (obecnie Jakarta Persistence) to specyfikacja mapowania obiektów na dane relacyjne. Hibernate jest jej popularną implementacją, która mapuje encje i może generować SQL na podstawie operacji.
40. Co to jest encja JPA?
To klasa mapowana na dane w bazie. Zwykle ma @Entity, klucz główny @Id i konstruktor bezargumentowy spełniający wymagania JPA. Mapowanie kolumn i relacji określa adnotacjami.
41. Czym różnią się LAZY i EAGER?
LAZY oznacza, że relacja może zostać pobrana przy dostępie do niej. EAGER oznacza, że powiązane dane mają zostać pobrane wcześniej zgodnie z mapowaniem. Żadne ustawienie nie jest najlepsze zawsze - sprawdzaj SQL, granice transakcji i potrzebne dane.
42. Co to jest problem N+1?
Jedno zapytanie pobiera listę, a potem dla każdego elementu wykonywane jest dodatkowe zapytanie o relację. Rozwiązania mogą obejmować JOIN FETCH, EntityGraph lub projekcję DTO. Najpierw potwierdź problem w wygenerowanym SQL.
43. Co oznacza cascade w JPA?
Operacja, np. persist lub remove, jest przekazywana powiązanym encjom. Używaj cascade tylko wtedy, gdy obiekt zależny rzeczywiście należy do cyklu życia rodzica. Nie dodawaj CascadeType.ALL automatycznie.
44. Dlaczego encja Oracle może używać sekwencji?
W wielu schematach Oracle sekwencja generuje wartości klucza głównego. Generator w JPA, nazwa sekwencji i ustawienia alokacji muszą odpowiadać rzeczywistemu schematowi bazy.
45. Czym różni się ddl-auto=validate od update?
validate sprawdza zgodność mapowania z istniejącym schematem. update może próbować zmieniać schemat. W bazach współdzielonych i produkcyjnych używaj zatwierdzonego procesu migracji, a nie niekontrolowanego automatycznego update.
46. Jak ograniczyć ryzyko SQL injection?
Nie sklejaj wejścia użytkownika z tekstem SQL/JPQL. Używaj parametrów wiązanych, zapytań parametryzowanych albo bezpiecznych metod repozytorium. Wtedy dane są traktowane jako wartości, a nie jako fragment składni zapytania.
47. Jakie są typowe testy Springowe?
@WebMvcTest sprawdza wybraną część warstwy webowej; @DataJpaTest testuje repozytoria JPA; @SpringBootTest uruchamia szerszy kontekst aplikacji. Dobierz najmniejszy test, który daje potrzebną pewność.
48. Dlaczego Spring Boot 3 używa pakietów jakarta.*?
Spring Boot 3 opiera się na nowszych API Jakarta, dlatego używa się np. jakarta.validation i jakarta.persistence zamiast starszych javax.*. Spring Boot 3 wymaga Javy 17 lub nowszej.
CZĘŚĆ C - DODATKOWE PODSTAWY I TEMATY NA KOLEJNY KROK
49. Co to jest race condition?
Występuje, gdy wiele wątków równocześnie odczytuje i zmienia wspólny, modyfikowalny stan, a wynik zależy od kolejności operacji. Przykładowo dwa wątki mogą odczytać ten sam licznik, zwiększyć go i zapisać tę samą wartość, tracąc jedno zwiększenie. Pomagają synchronizacja, blokady, atomiki, kolekcje bezpieczne wątkowo lub dane niemodyfikowalne.
50. Czym różnią się synchronized i volatile?
synchronized zapewnia wzajemne wykluczanie w sekcji krytycznej oraz reguły widoczności zmian. volatile zapewnia widoczność aktualnej wartości pola między wątkami, ale nie czyni złożonej operacji, np. count++, atomową. To różne narzędzia i nie należy ich traktować jako zamienników.
51. Czym różnią się Comparable i Comparator?
Comparable definiuje naturalny porządek typu przez metodę compareTo(), zwykle wewnątrz klasy. Comparator opisuje zewnętrzną regułę porównywania, np. Comparator.comparing(Customer::getEmail), i pozwala sortować te same obiekty na różne sposoby.
SEKCJA 18 - Jak odpowiadać na rozmowie technicznej?
Jak studiować tę notatkę? Nie ucz się samych definicji na pamięć. Dla każdego pojęcia spróbuj: (1) powiedzieć definicję własnymi słowami, (2) wyjaśnić, jaki problem rozwiązuje, (3) przeczytać przykład linia po linii, (4) zmienić jedną rzecz w przykładzie i przewidzieć wynik, (5) napisać podobny przykład bez patrzenia. Jeśli nie potrafisz wyjaśnić, dlaczego dana linia istnieje, wróć do jej celu, a nie tylko zapamiętuj składnię.
Ważna kolejność nauki: najpierw Java Core (typy, warunki, pętle, metody, klasy, obiekty, konstruktory, enkapsulacja, dziedziczenie, interfejsy, kolekcje, wyjątki), następnie Maven i testy, potem IoC/DI i Spring, dalej HTTP/DTO/Controller, a na końcu JPA/Hibernate/Oracle oraz pełny przepływ endpointu. Nie zaczynaj od zapamiętywania adnotacji Springa, jeśli nie rozumiesz klas, obiektów i interfejsów.
Gdy dostaniesz pytanie o pojęcie lub fragment kodu, odpowiedz w czterech krokach:
1. Definicja - powiedz krótko, co to jest.
2. Cel - wyjaśnij, po co się tego używa i jaki problem rozwiązuje.
3. Przykład - pokaż mały fragment Javy lub przepływu Controller → Service → Repository.
4. Pułapka albo kompromis - wspomnij, z czym łatwo to pomylić lub kiedy nie należy tego używać.
Nie recytuj definicji bez zrozumienia. Jeśli nie pamiętasz szczegółu, opisz poprawny kierunek rozumowania i zaznacz, co należałoby sprawdzić w dokumentacji projektu.
Jak jasno tłumaczyć sygnaturę metody?
Przykład:
public Optional<Customer> findByEmail(String email)
 
Czytaj od lewej do prawej:
•	public - modyfikator dostępu;
•	Optional<Customer> - typ zwracany: kontener, który może zawierać Customer albo być pusty;
•	findByEmail - nazwa metody;
•	String email - parametr wejściowy, gdzie String jest typem, a email nazwą parametru.

Wywołanie:
Optional<Customer> result = repository.findByEmail("ada@example.com");
 
Argument "ada@example.com" trafia do parametru email. Wynik metody jest zapisywany w result. To dwie różne rzeczy: argument dostarcza dane do metody, a typ zwracany określa, co metoda odda wywołującemu.

POST /api/customers
Content-Type: application/json

{
  "name": "Jan Kowalski",
  "email": "jan@example.com"
}
{
  "id": 42,
  "name": "Jan Kowalski",
  "email": "jan@example.com"
}
package com.example.demo.customer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCustomerRequest(
    @NotBlank
    @Size(max = 100)
    String name,

    @NotBlank
    @Email
    @Size(max = 150)
    String email
) {}
•	record to zwięzły sposób definiowania klasy przechowującej dane. Java automatycznie tworzy m.in. konstruktor i metody odczytu name() oraz email().
•	CreateCustomerRequest jest typem wejściowym endpointu. Nazwa Request przypomina, że to dane przychodzące z zewnątrz.
•	@NotBlank wymaga tekstu, który nie jest pusty ani złożony wyłącznie z białych znaków.
•	@Email sprawdza format adresu e-mail, a @Size ogranicza długość.
•	To nie jest jeszcze zapis do bazy. Ta klasa tylko opisuje i waliduje kształt danych wejściowych.
package com.example.demo.customer;

public record CustomerResponse(
    Long id,
    String name,
    String email
) {}
package com.example.demo.customer;

import jakarta.persistence.*;

@Entity
@Table(name = "CUSTOMER")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "customer_seq")
    @SequenceGenerator(
        name = "customer_seq",
        sequenceName = "CUSTOMER_SEQ",
        allocationSize = 1
    )
    private Long id;

    @Column(name = "NAME", nullable = false, length = 100)
    private String name;

    @Column(name = "EMAIL", nullable = false, unique = true, length = 150)
    private String email;

    protected Customer() {
        // Wymagany przez JPA konstruktor bezargumentowy.
    }

    public Customer(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
}
•	@Entity mówi JPA, że obiekty tej klasy mają być mapowane na dane w bazie.
•	@Table(name = "CUSTOMER") wskazuje tabelę. @Column opisuje mapowanie pól na kolumny.
•	@Id oznacza klucz główny. @GeneratedValue i @SequenceGenerator pokazują przykładową konfigurację sekwencji Oracle.
•	Konstruktor Customer(name, email) pozwala nam utworzyć nowego klienta w Service. ID zostanie nadane przez bazę/mechanizm generowania.
•	To przykład poglądowy: nazwa tabeli, kolumn i sekwencji musi odpowiadać rzeczywistemu schematowi Oracle w projekcie.
package com.example.demo.customer;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    boolean existsByEmail(String email);
}
•	interface oznacza interfejs – deklarujemy, jakie operacje są dostępne, a nie piszemy ich ręcznej implementacji.
•	JpaRepository<Customer, Long> oznacza repozytorium dla encji Customer, której identyfikatorem jest Long.
•	Spring Data JPA dostarcza m.in. save(), findById(), findAll() i deleteById().
•	existsByEmail(String email) to metoda wyprowadzana z nazwy. Spring Data JPA przygotuje zapytanie sprawdzające, czy istnieje klient z takim e-mailem.
package com.example.demo.customer;

import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    public CustomerResponse create(CreateCustomerRequest request) {
        if (repository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Ten e-mail jest już zajęty");
        }

        Customer customer = new Customer(
            request.name(),
            request.email()
        );

        Customer saved = repository.save(customer);

        return new CustomerResponse(
            saved.getId(),
            saved.getName(),
            saved.getEmail()
        );
    }
}
•	Parametr CreateCustomerRequest request – Service dostaje dane, które Controller wcześniej odebrał z HTTP.
•	request.email() i request.name() – odczytujemy wartości z rekordu. Nawiasy oznaczają wywołanie metod odczytu.
•	repository.existsByEmail(...) – pytamy bazę, czy e-mail jest już używany.
•	throw new IllegalArgumentException(...) – jeśli e-mail istnieje, przerywamy normalny przebieg i zgłaszamy wyjątek.
•	new Customer(...) – jeśli walidacja biznesowa przeszła, tworzymy encję, czyli obiekt przeznaczony do zapisu.
•	repository.save(customer) – przekazujemy encję do Repository. Zapisana encja wraca jako saved; może już zawierać nadane ID.
•	new CustomerResponse(...) – tworzymy obiekt odpowiedzi z ID, imieniem i e-mailem.
•	return – oddajemy wynik do miejsca, które wywołało metodę, czyli do Controller.
package com.example.demo.customer;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> create(
        @Valid @RequestBody CreateCustomerRequest request
    ) {
        CustomerResponse created = service.create(request);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(created);
    }
}
•	@RestController oznacza, że klasa obsługuje żądania HTTP, a zwracane obiekty są domyślnie serializowane do JSON.
•	@RequestMapping("/api/customers") ustawia wspólną ścieżkę dla endpointów tej klasy.
•	@PostMapping oznacza, że metoda obsługuje HTTP POST pod ścieżką /api/customers.
•	@RequestBody mówi Springowi, żeby wziął treść JSON requestu i zamienił ją na CreateCustomerRequest.
•	@Valid uruchamia reguły walidacji zdefiniowane w DTO. Jeśli dane są niepoprawne, standardowo odpowiedź będzie miała status 400 i metoda może w ogóle nie zostać wykonana.
•	CustomerResponse created = service.create(request) to zwykłe wywołanie metody Java. Controller przekazuje obiekt do Service.
•	ResponseEntity pozwala kontrolować status HTTP i treść odpowiedzi. 201 Created informuje, że zasób został utworzony.
•	.body(created) ustawia obiekt, który Spring zamieni na JSON i wyśle frontendowi.
package com.example.demo.customer;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleConflict(IllegalArgumentException ex) {
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(ex.getMessage());
    }
}
POST /api/customers
Content-Type: application/json

{
  "name": "Jan Kowalski",
  "email": "jan@example.com"
}
HTTP/1.1 201 Created
Content-Type: application/json

{
  "id": 42,
  "name": "Jan Kowalski",
  "email": "jan@example.com"
}
src/main/java/com/example/demo/
    customer/
        Customer.java
        CreateCustomerRequest.java
        CustomerResponse.java
        CustomerRepository.java
        CustomerService.java
        CustomerController.java
        ApiExceptionHandler.java

•	Request DTO – opisuje dane przychodzące z frontendu.
•	Entity – opisuje dane mapowane na tabelę bazy.
•	Repository – udostępnia operacje odczytu i zapisu.
•	Service – wykonuje reguły biznesowe i koordynuje operację.
•	Response DTO – opisuje dane zwracane do frontendu.
•	Controller – odbiera HTTP, wywołuje Service i buduje HTTP response.
•	Exception Handler – zamienia określone wyjątki na czytelne odpowiedzi HTTP.
