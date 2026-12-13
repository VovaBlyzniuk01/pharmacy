# Implementation Plan: Вебінтерфейс перегляду й зміни замовлень

**Branch**: `004-pharmacy-mvc` | **Date**: 2026-12-12 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `/specs/004-pharmacy-mvc/spec.md`

## Summary

Додати MVC-вебінтерфейс до наявного Maven-прототипу для перегляду й повної
зміни замовлень SQLite. Реалізація збережатиме наявні сутності та таблиці
`pharmacy_orders` і `order_items`, ізолюючи Javalin у одній реалізації
інтерфейсу вебсервера.

## Technical Context

**Language/Version**: JDK 21

**Primary Dependencies**: Maven, Google Guice 7, Javalin 6,
jackson-databind, slf4j-simple

**Storage**: Наявна локальна база SQLite `target/pharmacy.db`; нові таблиці
не створюються

**Testing**: JUnit 5, HTTP-клієнт у інтеграційних тестах і перевірка контракту
сховища

**Target Platform**: Локальний вебсервер на порту `8080`

**Project Type**: Одномодульний Maven-вебзастосунок із статичним клієнтом

**Performance Goals**: Основні CRUD-дії завершуються менше ніж за 1 секунду
локально для одного користувача

**Constraints**: Без зовнішнього сервера БД; без авторизації й багатокористувацьких
ролей; один Javalin-адаптер; SQL лише в сервісі сховища

**Scale/Scope**: Один локальний користувач, наявна кількість замовлень і позицій,
чотири CRUD-маршрути й три статичні ресурси

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

1. MVC розділений: модель `PharmacyOrder`/`OrderItem` не залежить від Javalin,
   вигляду або контролера. **PASS**
2. Контролер звертається до моделі й вигляду і не містить SQL. **PASS**
3. Вигляд перетворює предметний результат на HTTP-код і HTML/JSON. **PASS**
4. Javalin закритий в одному класі-реалізації інтерфейсу вебсервера. **PASS**
5. Контролери й доменні класи не містять SQL. **PASS**
6. Нова схема SQLite не додається. **PASS**

## Project Structure

### Documentation (this feature)

```text
specs/004-pharmacy-mvc/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── mvc-web-api.md
├── specify-prompt.md
└── spec.md
```

### Source Code (repository root)

```text
src/
├── main/java/pharmacy/
│   ├── Main.java
│   ├── PharmacyModule.java
│   ├── domain/
│   ├── services/storage/
│   ├── controller/
│   ├── view/
│   └── infrastructure/web/
└── main/resources/public/
    ├── index.html
    ├── script.js
    └── style.css

src/test/java/pharmacy/
├── controller/
├── storage/
├── view/
└── web/
```

**Structure Decision**: Єдиний Maven-проєкт із пакетами `domain`,
`services/storage`, `controller`, `view` та `infrastructure/web`.
Статичний клієнт розташовується у `src/main/resources/public`.

## Complexity Tracking

Порушень конституційних gate немає. Складність обмежена одним вебадаптером,
одним контролером, одним виглядом і наявним сервісом сховища.
