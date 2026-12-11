# Inlämning 3 – Backend

## Del 1 – Kotlin och Spring Boot

### Fråga 1 – MainController och Spring MVC

#### a) Vad är syftet med MainController?

MainController hanterar inkommande HTTP-anrop och fungerar som en koppling mellan användaren, backend och vyerna. Den
tar emot information, anropar olika services och returnerar rätt vy.

#### b) Hur samverkar MainController med Model?

Model används för att skicka information till vyn, som t.ex. ett objekt av typen `CheckAvailabilityBackingBean`. Detta
objekt innehåller information som exempelvis rad och platsnummer, som sedan kan användas och visas i vyn.

#### c) Hur samverkar MainController med Thymeleaf?

MainController skickar tillbaka vilken vy som ska visas, och Thymeleaf använder informationen som skickas med i
Model-objektet för att bygga en dynamisk sida. Exempelvis visas resultatet via:

```html
<p th:text="${bean.result}"></p>
```

#### d) Hur samverkar MainController med TheaterService och BookingService?

MainController får tillgång till services via dependency injection i konstruktorn. TheaterService används för att hitta
den valda platsen, och BookingService används för att kontrollera ifall den valda platsen är ledig.

#### e) Vad händer när användaren skickar formuläret för att kontrollera en plats?

1. Användaren väljer rad och platsnummer.
2. Ett POST-anrop skickas till `/checkAvailability`.
3. Med hjälp av `@ModelAttribute` fylls egenskaperna (raden och platsnumret) i CheckAvailabilityBackingBean-objektet.
4. TheaterService söker efter den valda platsen.
5. BookingService kontrollerar ifall platsen är ledig.
6. Resultatet sparas i `bean.result`.
7. Objektet skickas tillbaka till vyn och Thymeleaf visar resultatet (om platsen är ledig eller ej).

### Fråga 2 – Kotlin jämfört med Java

**Vilka fördelar kan Kotlin erbjuda jämfört med Java när man utvecklar en Spring Boot-applikation? Beskriv minst tre
fördelar och ge exempel på hur de kan användas i projektet.**

#### Fördel 1 – Nullsäkerhet

En fördel med Kotlin är nullsäkerheten. I Kotlin måste man explicit uttrycka ifall en variabel ska få vara null genom
att använda `?` efter att ha angett typen (`val num: Int?`). Detta minskar risken för NullPointerExceptions eftersom man
måste hantera det. Kotlin kräver att man hanterar nullable värden så man inte använder dem på ett sätt som kräver
non-null-värden!

Kodexempel:

```kotlin
var id: Long? = null
```

(I projektet använder vi Long? eftersom en plats ännu inte har fått något ID innan den
sparas i databasen.)

#### Fördel 2 – Mindre kod

Mindre kod generellt – när man exempelvis skapar en klass så skapar Kotlin automatiskt getters och setters för
properties som deklareras med `var`. Detta leder till betydligt mindre kod, vilket generellt sett gör koden lättare att
läsa.

Kodexempel:

```kotlin
var selectedSeatNum: Int = 1
var selectedSeatRow: Char = 'A'
```

(Här genererar Kotlin automatiskt getters och setters, så vi slipper skriva dem själva som vi behöver i Java.)

#### Fördel 3 – Konstruktorer och Dependency Injection

Att man kan deklarera konstruktorn direkt efter klassnamnet gör Kotlin bra för dependency injection – vi slipper skriva
en separat konstruktor och separat instansvariabel som i Java när vi använder val eller var i konstruktorn. Återigen –
mindre kod.

Kodexempel:

```kotlin
class MainController(
    private val theaterService: TheaterService,
    private val bookingService: BookingService,
    private val seatRepository: SeatRepository
)
```

(Här deklarerar vi konstruktorn och klassens properties samtidigt, vilket gör att vi slipper skriva en separat
konstruktor och tilldela instansvariablerna manuellt.)

### Fråga 3 – Förbättra find()-funktionen

#### a) Vilket problem kan uppstå med den ursprungliga implementationen om den efterfrågade platsen inte finns?

Om en plats inte finns så finns det i den ursprungliga implementationen inget som hanterar detta – koden förutsätter att
en plats alltid finns. Så om man skulle försöka hitta en plats som inte finns med `first()` skulle ett
`NoSuchElementException` kastas.

#### b) Skriv om funktionen så att den kan hantera situationen där platsen inte finns.

Genom att byta ut `first()` mot `find()` kan null returneras ifall inget Seat finns. För att koden ska funka måste vi då
även uppdatera returtypen `Seat` till `Seat?`.

Kodexempel:

```kotlin
fun find(num: Int, row: Char): Seat? {
    return hiddenSeats.find {
        it.num == num && it.row == row
    }
}
```

#### c) Vilka andra delar av koden påverkas av att funktionens returtyp ändras?

MainController påverkas av förändringen eftersom den anropar funktionen och nu kan få tillbaka null. Därför måste
MainController kontrollera att det returnerade objektet inte är null innan `BookingService.isSeatFree()` anropas,
eftersom BookingService tar ett Seat – inte null.

#### d) Visa hur den berörda koden i MainController behöver uppdateras.

```kotlin
@PostMapping("/checkAvailability")
fun checkAvailability(
    @ModelAttribute("bean") bean: CheckAvailabilityBackingBean,
    model: Model
): String {

    val selectedSeat = theaterService.find(
        bean.selectedSeatNum,
        bean.selectedSeatRow
    )

    if (selectedSeat == null) {
        bean.result = "Seat not found"
    } else {
        val available = bookingService.isSeatFree(selectedSeat)

        bean.result = if (available) {
            "Seat is available"
        } else {
            "Seat is unavailable"
        }
    }

    model.addAttribute("bean", bean)
    return "seatBooking"
}
```

Nu visas felmeddelandet "Seat not found" ifall platsen inte finns, istället för att programmet kraschar. Om platsen
finns och är tillgänglig blir bean.result "Seat is available", annars "Seat is unavailable". I JPA-implementationen (
SeatRepository) använder jag också Seat? som returtyp för att kunna hantera platser som inte finns i databasen.
---

## Del 2 – Kotlin och JPA

### Fråga 1 – Seat och SeatRepository

#### a) Vad är Seat-entitetens roll?

Seat representerar en plats i teatern och innehåller ett ID, en rad, ett platsnummer, ett pris och en beskrivning (hur
bra vy man har från platsen). Genom att använda `@Entity` så talar vi om att klassen är en JPA-entitet som kan sparas i
databasen. Varje sparat Seat-objekt motsvarar på så sätt en rad i databasen.

#### b) Vad är SeatRepositorys roll?

SeatRepository ansvarar för att ge tillgång till databasen och alla Seats som är sparade där. Genom att ärva från
`JpaRepository<Seat, Long>` så får man automatiskt tillgång till metoder för att spara, hämta, uppdatera och radera. Man
behöver alltså inte själv implementera dessa metoder – Spring Data JPA förstår själv om man formulerar sökmetodernas
namn på rätt sätt. För att hitta en plats med rad och platsnummer kan man exempelvis skriva en metod som heter
`findBySeatRowAndNum`.

#### c) Hur samverkar Seat och SeatRepository med Hibernate och databasen?

Hibernate är en implementation av JPA – den hanterar kopplingen mellan våra Kotlin-objekt och databasen. När man
använder SeatRepository för att t.ex. spara ett Seat är det alltså Hibernate som hanterar SQL-kommandona. När man hämtar
ett objekt från databasen är det Hibernate som skapar ett Seat-objekt med den information som finns sparad i databasen.

### Fråga 2 – Nullsäkerhet i Kotlin och JPA

#### a) Vad är skillnaden mellan en nullable och en non-nullable variabel?

En nullable variabel får vara null, och en non-nullable variabel får inte vara null – precis som namnen tyder på. En
nullable variabel måste deklareras med ett frågetecken efter datatypen (`var id: Long?`) – en non-nullable behöver inte
detta (`var id: Int`). Kotlin kontrollerar vad man deklarerat vid kompilering för att undvika fel när man jobbar med
värden som kan vara null.

#### b) Varför kan ett databasgenererat ID behöva vara nullable i en JPA-entitet?

När vi skapar ett nytt Seat-objekt så har det inte sparats i databasen än – det har inte fått något ID. Det är när
objektet sparas i databasen som ID:t genereras.

#### c) Hur kan man hantera ett värde som eventuellt är null?

Ett sätt att hantera nullvärden är att använda if-satser:

```kotlin
if (value == null) {
    // Hantera nullvärdet
}
```

Man kan även använda safe call-operatorn `?.`:

```kotlin
val price = selectedSeat?.price
```

Om `selectedSeat` är null blir svaret då null istället för att ett exception kastas.

Man kan även använda Elvis-operatorn `?:` för att ange ett alternativt värde:

```kotlin
val seatNumber = selectedSeat?.num ?: 0
```

### Fråga 3 – Skapa initial data

#### a) Vad gör funktionen createInitialData() i MainController?

Funktionen `createInitialData()` i MainController används för att fylla databasen med teaterns ursprungliga platser.

#### b) Varifrån kommer informationen om platserna?

Informationen kommer från TheaterService, där två loopar går igenom alla rader och platser och anger rätt rad,
platsnummer, pris och description baserat på olika förutsättningar/egenskaper.

#### c) Vad gör seatRepository.saveAll()?

Metoden `seatRepository.saveAll()` används för att spara alla platser i databasen.

#### d) Hur sparas informationen i databasen?

Alla nya Seat-objekt sparas som varsin rad i databasen och alla får varsitt unikt ID när de sparas. Hibernate översätter
operationerna på Seat-objekten till SQL-kommandon för att kunna göra detta.

#### e) Vad händer när funktionen anropar homePage(model)?

Metoden `homePage()` skapar ett nytt CheckAvailabilityBackingBean-objekt, lägger till det i Model-objektet och
returnerar vyn `seatBooking`. Det gör att startsidan visas när platserna har sparats.

### Fråga 4 – Hämta platser från databasen

#### a) Skriv ett exempel på en metod i SeatRepository som hämtar alla platser i en viss rad.

En metod för att hämta alla platser på en viss rad:

```kotlin
fun findBySeatRow(seatRow: Char): List<Seat>
```

För att hämta en viss rad:

```kotlin
val seats = seatRepository.findBySeatRow('A')
```

#### b) Hur vet Spring Data JPA vilken fråga som ska köras utifrån metodens namn?

Spring Data JPA analyserar metodens namn och följer ett visst mönster. Exempelvis innebär `findBy` att man vill hitta
objekt utifrån vissa egenskaper. Seat-entiteten har exempelvis egenskapen `seatRow`, så en metod skulle kunna heta
`findBySeatRow`. Då kan en sökning automatiskt skapas som motsvarar SQL-frågan:

```sql
SELECT * FROM seats WHERE seat_row = 'A';
```

Detta kallas för en derived query method. Man behöver inte själv skriva SQL-frågan eller implementera metoden!

### Fråga 5 – Vanlig klass eller data class?

#### a) Varför är en vanlig klass ofta ett bättre val för JPA-entiteter?

En JPA-entitet representerar ett objekt med en identitet i databasen. Även om objektets egenskaper förändras så kommer
det fortfarande ha samma identitet i databasen. Om priset på en plats ändras från 18 till 21 kr, så kommer det
fortfarande vara samma plats i databasen.

Data classes fungerar annorlunda – de genererar automatiskt metoder baserat på egenskaperna i primärkonstruktorn,
exempelvis `hashCode()` och `equals()`. Det innebär att om priset ändras från 18 till 21, så kan `hashCode()` och
`equals()` ge andra resultat – vilket inte är så praktiskt när objektet fortfarande representerar samma plats i
databasen!

Alltså får man större kontroll över hur objektet jämförs och hanteras med en vanlig klass.

#### b) Nämn minst två egenskaper hos Kotlin data class som kan skapa problem när klassen används som en JPA-entitet.

**Problem 1 – equals() och hashCode()**

Två egenskaper hos data class som kan orsaka problem är som sagt `hashCode()` och `equals()`, som jag nämnde ovan,
eftersom de genereras automatiskt baserat på egenskaperna i primärkonstruktorn. Om dessa egenskaper förändras, så kan
även resultaten från `hashCode()` och `equals()` förändras. Det kan orsaka problem om objektet används i t.ex. ett
HashSet eller som nyckel i en HashMap. Om ett objekts hashCode förändras efter att det har lagts till i ett HashSet kan
det bli svårt att hitta objektet igen.

**Problem 2 – copy()**

Ett annat problem är den automatiskt genererade `copy()`-metoden. Om ID är en del av primärkonstruktorn så kan en ny
kopia få samma ID, vilket inte är idealt – då representerar två objekt samma identitet i databasen!

### Fråga 6 – Databasgenererade ID:n

#### a) Vad gör @Id?

`@Id` är en annotering som deklarerar att egenskapen är entitetens primärnyckel. Primärnyckeln används för att
identifiera varje unik rad i databastabellen.

#### b) Vad gör @GeneratedValue?

`@GeneratedValue` gör så att ID:n genereras automatiskt – man behöver inte sätta dem själv. Med exempelvis
`GenerationType.IDENTITY` så genereras ett nytt ID av databasen när en ny rad läggs till.

#### c) När får ID:t sitt värde?

När ett nytt Seat-objekt skapas har det inte direkt ett ID, utan med `GenerationType.IDENTITY` är det när Hibernate
sparar objektet genom en INSERT-operation som databasen genererar ett nytt ID som sedan tilldelas till Seat-objektet.

#### d) Varför kan ID-fältet deklareras som Long? och få startvärdet null?

Long är ett bra val för ID:n eftersom det representerar ett heltal och kan hantera ett stort antal unika ID:n.
Frågetecknet i Kotlin som gör att ID:t kan vara null från början är viktigt eftersom Seat-objektet som sagt inte får ett
ID förrän det sätts in i databasen. Eftersom ID:t genereras automatiskt behöver vi inte själva tilldela något ID!