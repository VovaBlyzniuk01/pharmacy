# Quickstart: SQLite and Guice validation

## Prerequisites

- JDK 21
- Maven 3.9.11
- Write access to the repository `target` directory

Для поточного середовища Maven встановлено у `C:\Tools\apache-maven-3.9.11`;
його каталог `bin` додано до PATH користувача. Новий термінал має розпізнавати `mvn`.

## Build

```powershell
mvn clean test
mvn package
```

## Run

```powershell
mvn exec:java "-Dexec.mainClass=pharmacy.Main"
```

The console prints the existing pharmacy scenarios. After the scenarios finish, the
application creates:

- `target/pharmacy.db`
- `target/pharmacy-report.html`

Open `target/pharmacy-report.html` directly in a browser.

## Acceptance checks

1. Verify that `target/pharmacy.db` exists after the run.
2. Run again and verify demonstration rows are deterministic without duplicates.
3. Compare every medication name and prescription flag on the HTML page with persisted data.
4. Verify `PharmacyOrder` receives storage through constructor injection and imports no
   concrete SQLite implementation.
5. Verify SQL appears only in storage service classes, not in domain or report classes.
