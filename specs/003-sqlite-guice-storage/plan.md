# Implementation Plan: Збереження замовлень у SQLite через Guice

**Branch**: `003-sqlite-guice-storage` | **Date**: 2026-12-12 | **Spec**: [специфікація](./spec.md)

## Summary

Доповнити консольний Java-прототип Maven-проєктом pharmacy з локальним файлом SQLite
для композиції PharmacyOrder *-- OrderItem. Google Guice створює реалізацію
IOrderStorageService й основні об'єкти застосунку. Після сценаріїв служба сховища
повертає дані з БД, з яких формуються `target/pharmacy-report.html` і файл БД.

## Technical Context

**Language/Version**: Java 21

**Primary Dependencies**: Apache Maven, Google Guice 7, org.xerial/sqlite-jdbc

**Verified Toolchain**: JDK 21.0.11; Apache Maven 3.9.11 у `C:\Tools\apache-maven-3.9.11`

**Storage**: Локальний SQLite-файл у `target`; зв'язок PharmacyOrder 1 до 1..* OrderItem

**Testing**: Maven Surefire з JUnit: перевірки сховища, контейнера та HTML-виводу

**Target Platform**: Maven-застосунок у Windows/Linux/macOS без серверного процесу

**Project Type**: Одномодульний консольний застосунок зі статичною вебсторінкою

**Performance Goals**: Повний демонстраційний запуск завершується за декілька секунд

**Constraints**: SQLite без зовнішнього сервера; SQL лише в сервісі збереження;
PharmacyOrder отримує IOrderStorageService через конструктор і не створює SQLite-клас

**Scale/Scope**: Фіксований набір демонстраційних замовлень і позицій

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- **PASS**: Збереження дозволене для наступного етапу й не вводиться у концептуальні класи раніше.
- **PASS**: Доменні класи залежать від IOrderStorageService лише через абстракцію сховища.
- **PASS**: Конкретна реалізація впроваджується через конструктор PharmacyOrder.
- **PASS**: SQL-запити розміщуються лише в класах-сервісах збереження даних.
- **PASS**: Наявний предметний зв'язок PharmacyOrder *-- OrderItem збережено.

### Post-Design

- **PASS**: Модель даних визначає PharmacyOrder, OrderItem та зв'язок за `order_id`.
- **PASS**: Контракт IOrderStorageService описує ініціалізацію, скидання, збереження й читання.
- **PASS**: Quickstart перевіряє збірку, повторний запуск, БД і статичний HTML.
- **PASS**: Maven і JDK перевірені для Windows; Maven додано до PATH користувача.

## Project Structure

### Documentation (this feature)

```text
specs/003-sqlite-guice-storage/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── IOrderStorageService.md
└── checklists/
    └── requirements.md
```

### Source Code (repository root)

```text
pom.xml
src/
├── main/
│   └── java/
│       └── pharmacy/
│           ├── Main.java
│           ├── PharmacyModule.java
│           ├── domain/
│           ├── services/
│           │   └── storage/
│           └── reporting/
└── test/
    └── java/
        └── pharmacy/
            ├── storage/
            └── guice/
docs/
├── class.mmd
└── sequence.mmd
target/
├── pharmacy.db
└── pharmacy-report.html
```

**Structure Decision**: Один Maven-модуль достатній. Існуючі доменні класи переходять до
пакетної структури Maven; SQL ізолюється в `SqliteOrderStorageService`; звіт читає дані
через `IOrderStorageService`.

## Complexity Tracking

Немає порушень конституції, що потребують окремого обґрунтування.
