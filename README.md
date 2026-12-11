# Theater – Inlämning 3 Backend

## Verktyg och tekniker

- Java 21
- Kotlin 2.2.21
- Spring Boot 4.0.10
- Maven (Maven Wrapper)
- IntelliJ IDEA
- Spring MVC
- Thymeleaf
- Spring Data JPA
- Hibernate
- H2 Database

## Starta applikationen

Java 21 måste vara installerat.
Klona projektet från GitHub och öppna en terminal i projektets rotmapp.

### macOS

Kör följande kommando:

```bash
bash start.sh
```

### Windows

Dubbelklicka på `start.bat` eller kör följande kommando i PowerShell:

```powershell
.\start.bat
```

Startskriptet startar applikationen och öppnar automatiskt startsidan i webbläsaren när servern är redo.

För att avsluta, tryck Ctrl+C i terminalen.

## Testa applikationen

### 1. Hello World

Öppna: Klicka på länk på första sidan

### 2. Anslut till databasen

Öppna: Klicka på H2-länken

Driver Class:  `org.h2.Driver`
JDBC URL: `jdbc:h2:file:./theater`
User Name: `sa`
Password: Lämna tomt

Klicka på Connect och kör följande SQL-fråga:

```sql
SELECT * FROM SEATS;
```

### 3. Skapa initial data

Om databasen är tom, klicka på "Initialize" länken

Detta anropar `createInitialData()` och sparar teaterns 540 platser i databasen.

Gå tillbaka till H2 Console och kör:

```sql
SELECT * FROM SEATS;
```

Om platser redan finns i databasen kommer inga nya läggas till om du trycker på initialize igen.

### 4. Kontrollera en plats

1. Välj en rad, exempelvis A.
2. Välj ett platsnummer, exempelvis 10.
3. Skicka formuläret.
4. Kontrollera att resultatet visas på sidan.

Förväntat resultat: **Seat is available**

BookingService returnerar för närvarande `true` eftersom riktig bokningslogik inte ingår i denna övning.

### 5. Testa en ogiltig plats

Klicka på "Test invalid seat" på startsidan för att testa felhanteringen.
Förväntat resultat: **Seat not found**

## Teorifrågor

Svar på teorifrågor finns i [answers.md](./answers.md).