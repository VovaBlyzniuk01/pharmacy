# Phase 0: Research

## Decision: Maven Java 21 project

- **Decision**: Convert the existing console prototype to a single Maven module named
  `pharmacy` with the standard `src/main/java` and `src/test/java` layout.
- **Rationale**: Maven supplies reproducible dependencies and output artifacts under `target`.
- **Alternatives considered**: Manual javac; rejected because Maven is an explicit requirement.

## Decision: Google Guice 7

- **Decision**: Define `PharmacyModule extends AbstractModule`, bind
  `IOrderStorageService` to `SqliteOrderStorageService`, and obtain application objects
  through `injector.getInstance(...)`.
- **Rationale**: Constructor injection keeps `PharmacyOrder` independent of concrete storage.
- **Alternatives considered**: Direct construction or field injection; rejected because they
  weaken inversion and constructor injection requirements.

## Decision: SQLite JDBC in target

- **Decision**: Store the demonstration database in `target/pharmacy.db`, create the schema
  automatically when missing, and reset demonstration rows at each run before seeding.
- **Rationale**: A deterministic reset prevents duplicate data across repeated runs while
  preserving the database artifact in `target`.
- **Alternatives considered**: Append on every run; rejected because repeated runs would
  duplicate identical demonstration orders.

## Decision: OrderItem data model

- **Decision**: Persist `medicationName`, `prescriptionRequired`, and stable order/item IDs.
- **Rationale**: These are the existing public `OrderItem` attributes and the IDs preserve
  the PharmacyOrder to OrderItem relationship.
- **Alternatives considered**: Add new domain attributes; rejected because existing data
  should be the persistence boundary.

## Decision: Static report

- **Decision**: Generate `target/pharmacy-report.html` after all console scenarios complete.
  The page displays orders and items read through `IOrderStorageService` with no server or
  external resource dependency.
- **Rationale**: It provides a verifiable local view of database results.
- **Alternatives considered**: Live HTTP server or browser integration; rejected because the
  requirement is a static file usable without a server.

## Decision: Test approach

- **Decision**: Use JUnit tests for service persistence, Guice bindings, constructor injection,
  repeatable database behavior, and report content.
- **Rationale**: These tests cover architecture and output without relying on manual
  console inspection alone.

## Decision: Maven toolchain

- **Decision**: Use JDK 21.0.11 and Apache Maven 3.9.11. Maven is installed at
  `C:\Tools\apache-maven-3.9.11`, and its `bin` directory is added to the user `PATH`.
- **Rationale**: The repository environment did not initially provide `mvn`, so a manual
  installation provides reproducible build commands without replacing the system JDK.
