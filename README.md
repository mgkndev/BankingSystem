# BankingSystem

## Requirements

- JDK 21 or newer (the `java` and `javac` commands must be available on `PATH`).
- Internet connection on first launch so Maven can be downloaded and Maven can resolve JavaFX and Gson.

## Windows

Double-click `run.bat`. The script checks for JDK 21+, downloads Apache Maven automatically on first use, and then runs the JavaFX application. The console remains open after the application exits so any error can be read.

You can also run the project from Command Prompt or PowerShell:

```powershell
.\mvnw.cmd clean javafx:run
```

You do not need to install Maven or JavaFX separately.

## macOS / Linux

Requirements: JDK 21+, `curl` or `wget`, and `unzip`.

```bash
chmod +x ./mvnw
./mvnw clean javafx:run
```

The launcher downloads Apache Maven if it is not already cached. Maven downloads the JavaFX and Gson dependencies from Maven repositories.

## Market data

Market API configuration is loaded from `src/main/resources/market.properties`.
