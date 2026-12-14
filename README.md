# Theater Booking Application

Detta är en webbapplikation byggd med Kotlin, Spring Boot, Spring MVC, Thymeleaf och Spring Data JPA.

Applikationen låter användaren kontrollera om en plats i teatern är ledig. Platserna lagras i en H2-databas.

## Verktyg och versioner

- Java (JDK): 21
- Kotlin: 2.4.21
- Spring Boot: 4.2.0
- Maven: 3.9+ (eller medföljande Maven Wrapper)
- IDE: IntelliJ IDEA (valfritt)

## Starta applikationen

1. Klona projektet och öppna projektmappen:

   ```bash
   git clone <din-github-url>
   cd theater
   ```

2. Starta applikationen med Maven Wrapper.

   **Windows (PowerShell):**

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

   **macOS / Linux:**

   ```bash
   ./mvnw spring-boot:run
   ```

   Du kan också öppna projektet i IntelliJ IDEA och köra `TheaterApplication.kt` direkt.

3. Applikationen nås på:

   `http://localhost:8080`

## Testa applikationen

### 1. Lägg in platserna i databasen

Databasen är tom första gången applikationen startas. Öppna den här adressen i webbläsaren för att lägga in teaterns 540 platser (rad A–O, plats 1–36):

`http://localhost:8080/bootstrap`

### 2. Kontrollera om en plats är ledig

1. Öppna `http://localhost:8080/`.
2. Välj platsnummer (1–36) och rad (A–O).
3. Klicka på **Check availability**.

Sidan visar om platsen är ledig, tillsammans med pris och beskrivning.

### 3. Öppna H2 Console

1. Öppna `http://localhost:8080/h2-console`.
2. Använd följande uppgifter för att ansluta:
   - **Driver Class:** `org.h2.Driver`
   - **JDBC URL:** `jdbc:h2:file:./theater`
   - **User Name:** `sa`
   - **Password:** lämna tomt
3. Kör följande SQL-fråga för att se de sparade platserna och deras ID:n:

   ```sql
   SELECT * FROM SEATS;
   ```