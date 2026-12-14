# Svar på frågor -- Kotlin Spring Boot och JPA

## Del 1: Kotlin och Spring Boot

### 1. MainController och Spring MVC

#### 1.1 Vad MainController gör

`MainController` är den klass som tar emot anrop från webbläsaren. Den
hämtar information från serviceklasserna och bestämmer vilken HTML-sida
som ska visas.

-   **Model:** Här lägger controllern information som ska skickas vidare
    till HTML-sidan. I projektet läggs `CheckAvailabilityBackingBean` in
    i modellen.
-   **Thymeleaf:** När controllern returnerar `"seatBooking"` hämtar
    Spring MVC mallen `seatBooking.html`. Thymeleaf använder
    informationen från modellen för att skapa HTML-sidan.
-   **TheaterService och BookingService:** Controllern använder dessa
    klasser via konstruktorn. `TheaterService` hämtar teaterns platser
    och `BookingService` kontrollerar om en plats är ledig med
    `isSeatFree()`.

#### 1.2 Vad som händer när formuläret skickas

1.  Användaren väljer rad och platsnummer och klickar på **Check
    availability**. Då skickas ett POST-anrop till `/checkAvailability`.
2.  Spring MVC tar emot anropet i metoden `checkAvailability()` och
    fyller `CheckAvailabilityBackingBean` med användarens val.
3.  Controllern letar upp platsen. I den första övningen används
    `TheaterService` och i JPA-övningen används `SeatRepository`.
4.  Om platsen finns kontrolleras den med `bookingService.isSeatFree()`.
    Resultatet, priset och beskrivningen sparas i `bean.result`. Om
    platsen inte finns sparas ett felmeddelande där i stället.
5.  Till sist läggs `bean` tillbaka i modellen och `"seatBooking"` visas
    igen med resultatet.

### 2. Kotlin jämfört med Java i Spring Boot

1.  **Nullsäkerhet:** Kotlin skiljer på värden som får vara `null` och
    värden som inte får vara det. Till exempel kan sökningen returnera
    `Seat?`. Då måste vi kontrollera att platsen inte är `null` innan vi
    använder den i `bookingService.isSeatFree()`. Det minskar risken för
    `NullPointerException`.

2.  **Kortare kod och dependency injection:** I Kotlin kan man skriva
    konstruktorn direkt i klasshuvudet. Det gör att man slipper en del
    extra kod. I `MainController` skickas beroendena in via
    konstruktorn:

    ``` kotlin
    @Controller
    class MainController(
        private val theaterService: TheaterService,
        private val bookingService: BookingService
    )
    ```

3.  **when:** Kotlin har `when`, som kan användas för att välja ett
    värde beroende på olika villkor. I `TheaterService` används det för
    att räkna ut pris och beskrivning utifrån rad och platsnummer.

### 3. Förbättra `find()`-funktionen

#### a. Problem med den gamla funktionen

Om funktionen använder `first { ... }` och inte hittar någon plats
kastas ett `NoSuchElementException`. Då får användaren ett serverfel i
stället för ett felmeddelande som applikationen kan hantera.

#### b. En ändrad funktion i `TheaterService`

Med `find { ... }` får man tillbaka platsen om den finns. Om ingen plats
hittas returneras `null`.

``` kotlin
fun find(num: Int, row: Char): Seat? {
    return seats.find { it.seatRow == row && it.num == num }
}
```

#### c. Vad som påverkas i resten av koden

Eftersom funktionen nu kan returnera `null` behöver
`checkAvailability()` kontrollera resultatet innan platsen skickas till
`bookingService.isSeatFree()`. Den metoden behöver ett vanligt
`Seat`-objekt och inte `null`.

#### d. Uppdaterad kod i `MainController`

``` kotlin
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
        bean.result = "Seat ${bean.selectedSeatRow}-${bean.selectedSeatNum} does not exist."
    } else {
        val isFree = bookingService.isSeatFree(selectedSeat)
        bean.result = if (isFree) {
            "$selectedSeat is available."
        } else {
            "Sorry, $selectedSeat is already booked."
        }
    }

    model.addAttribute("bean", bean)
    return "seatBooking"
}
```

## Del 2: Kotlin JPA-övningar

### 1. `Seat` och `SeatRepository`

#### 1.1 Vad de används till

-   **`Seat`:** Är en JPA-entitet som beskriver en teaterplats. Varje
    objekt motsvarar en rad i tabellen `SEATS`, och egenskaperna `id`,
    `seatRow`, `num`, `price` och `description` motsvarar kolumner i
    tabellen.
-   **`SeatRepository`:** Är ett interface som ärver från
    `JpaRepository<Seat, Long>`. Det ger färdiga metoder för att spara,
    hämta, ändra och ta bort platser i databasen. Vi behöver alltså inte
    skriva SQL för de vanliga operationerna.

#### 1.2 Hibernate och databasen

Hibernate sköter kopplingen mellan Kotlin-objekten och H2-databasen. När
applikationen startar läser Hibernate av annoteringarna i `Seat` och
skapar eller uppdaterar tabellen `SEATS`. Det styrs bland annat av
inställningen `spring.jpa.hibernate.ddl-auto=update`.

När vi använder metoder i `SeatRepository` skapar Spring Data JPA och
Hibernate SQL-frågor som körs mot databasen. Resultatet görs sedan om
till `Seat`-objekt.

### 2. Nullsäkerhet i Kotlin och JPA

-   **Nullable och non-nullable:** En variabel som `val num: Int` får
    inte vara `null`. En variabel som `val id: Long?` får däremot vara
    `null`. Frågetecknet visar alltså att värdet kan saknas.
-   **Varför ID kan vara null:** När vi skapar ett nytt `Seat`-objekt
    har det ännu inte sparats i databasen. Därför har det inget ID från
    början. Databasen skapar ID:t när objektet sparas, så fältet börjar
    med `null`: `val id: Long? = null`.
-   **Kontrollera null:** I `MainController` kontrollerar vi om
    `selectedSeat` är `null`. I `else`-delen vet Kotlin att värdet inte
    är `null`, så det kan användas som ett vanligt `Seat`-objekt. Kotlin
    har också safe call (`?.`) och Elvis-operatorn (`?:`), till exempel
    `seat?.description ?: "No description"`.

### 3. Skapa initial data (`createInitialData()`)

1.  **Var kommer platserna ifrån?**

    De hämtas från `theaterService.seats`. Listan innehåller 540
    platser, från rad A till O och plats 1 till 36. Platserna skapas i
    `TheaterService` i dess `init`-block.

2.  **Vad gör `seatRepository.saveAll()`?**

    Metoden sparar alla `Seat`-objekt i listan i databasen.

3.  **Hur sparas platserna?**

    Hibernate ser att objekten saknar ID och ser till att de får varsitt
    nytt ID. Sedan sparas platserna i tabellen `SEATS` med SQL
    INSERT-frågor.

4.  **Varför anropas `homePage(model)`?**

    I stället för att skriva samma kod igen anropas `homePage(model)`.
    Den skapar ett nytt `CheckAvailabilityBackingBean`, lägger till det
    i modellen och visar sidan `"seatBooking"`.

### 4. Hämta platser från databasen

Ett exempel på en metod i `SeatRepository`:

``` kotlin
interface SeatRepository : JpaRepository<Seat, Long> {
    fun findBySeatRow(seatRow: Char): List<Seat>
}
```

Spring Data JPA läser metodens namn och skapar en fråga utifrån det.
`findBy` betyder att vi vill hämta något, och `SeatRow` kopplas till
egenskapen `seatRow` i `Seat`. Parametern används sedan i villkoret för
vilken rad som ska hämtas.

### 5. Vanlig klass eller `data class`?

Jag tycker att en vanlig `class` passar bättre för JPA-entiteter. En
`data class` skapar automatiskt metoder som kan ställa till problem med
Hibernate.

1.  **`equals()` och `hashCode()`:** I en `data class` används alla
    egenskaper i dessa metoder. Om ID:t ändras från `null` till ett
    värde när objektet sparas kan även objektets `hashCode()` ändras.
    Det kan skapa problem om objektet till exempel ligger i en `Set`
    eller används av Hibernate.

2.  **`toString()`:** En `data class` tar med alla egenskaper i sin
    automatiska `toString()`. Om entiteten har relationer till andra
    entiteter kan det leda till att Hibernate försöker hämta mer data
    från databasen. Det kan också orsaka problem med lazy loading eller
    att två entiteter anropar varandra om och om igen.

### 6. Databasgenererade ID:n

1.  **Vad annoteringarna betyder:**

    -   `@Id` visar att `id` är primärnyckeln i tabellen.
    -   `@GeneratedValue` betyder att ID:t skapas automatiskt i stället
        för att vi sätter det själva.

2.  **När ID:t får sitt värde:**

    ID:t tilldelas när objektet sparas i databasen, till exempel med
    `seatRepository.save()` eller `seatRepository.saveAll()`.

3.  **Varför ID är `Long?` och börjar som `null`:**

    Ett nytt `Seat`-objekt har inget ID innan det sparas. Därför används
    `Long?` och startvärdet `null`. När objektet sparas får det ett ID
    från databasen.