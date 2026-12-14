# BankingSystem

## Requirements
- JDK 21 or newer
- Internet connection on first launch (Maven and JavaFX/Gson dependencies are downloaded automatically)

## Windows
Double-click `run.bat`, or run this command in PowerShell:

```powershell
.\mvnw.cmd clean javafx:run
```

## macOS / Linux
Make the wrapper executable if needed, then run:

```bash
chmod +x ./mvnw
./mvnw clean javafx:run
```

You do not need to install Maven or JavaFX separately. Maven Wrapper downloads Maven; `pom.xml` manages JavaFX and Gson.

Market API configuration is loaded from `src/main/resources/market.properties`.
