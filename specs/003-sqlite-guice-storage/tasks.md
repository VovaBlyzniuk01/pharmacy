# Tasks: Збереження замовлень у SQLite через Guice

**Input**: Документи дизайну з `/specs/003-sqlite-guice-storage/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/

**Organization**: Завдання згруповані за user stories для незалежної реалізації та перевірки.

## Format: `[ID] [P?] [Story] Description`

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Перетворення наявного прототипу на Maven-проєкт pharmacy.

- [X] T001 Створити Maven-структуру `pom.xml`, `src/main/java/pharmacy/` та `src/test/java/pharmacy/` у корені проєкту.
- [X] T002 [P] Додати до `pom.xml` JDK 21, Guice 7, sqlite-jdbc та JUnit/Surefire.
- [X] T003 Перенести всі наявні Java-класи з `src/*.java` у відповідні пакети під `src/main/java/pharmacy/`.
- [X] T004 Оновити точку входу та Maven Exec Plugin у `pom.xml` для запуску класу `pharmacy.Main`.
- [X] T005 Перевірити, що `mvn test` і `mvn package` виконуються JDK 21 у корені проєкту.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Базові доменні моделі, інтерфейс сховища й конфігурація контейнера.

**CRITICAL**: Жодна user story не може почати реалізацію до завершення цієї фази.

- [X] T006 Створити інтерфейс `IOrderStorageService` у `src/main/java/pharmacy/services/storage/IOrderStorageService.java`.
- [X] T007 Реалізувати службовий клас SQLite для контрактів Initialize, ResetDemonstrationData, SaveOrder і ReadOrders у `src/main/java/pharmacy/services/storage/SqliteOrderStorageService.java`.
- [X] T008 Додати модуль Guice `PharmacyModule extends AbstractModule` у `src/main/java/pharmacy/PharmacyModule.java` та зв'язати IOrderStorageService з SqliteOrderStorageService.
- [X] T009 Змінити конструктор `PharmacyOrder` у `src/main/java/pharmacy/domain/PharmacyOrder.java`, щоб приймати лише IOrderStorageService та не створювати конкретне сховище.
- [X] T010 Адаптувати `OrderItem` у `src/main/java/pharmacy/domain/OrderItem.java` до полів data-model.md: `OrderItem.id`, `OrderItem.orderId`, `OrderItem.medicationName` і `OrderItem.prescriptionRequired`.
- [X] T011 Адаптувати `PharmacyOrder` до полів data-model.md: `PharmacyOrder.id`, `PharmacyOrder.customerName` і `PharmacyOrder.state`.
- [X] T012 Створити спільну структуру створення SQLite-файлу в `target/pharmacy.db` і перевірку теки target для всіх службових операцій.
- [X] T013 Створити тестову конфігурацію тимчасової БД у `src/test/java/pharmacy/storage/` без використання production-файлу.

**Checkpoint**: Базовий Maven-проєкт, доменні моделі, контракт сховища й Guice-модуль готові.

---

## Phase 3: User Story 1 - Збереження позицій замовлення (Priority: P1) MVP

**Goal**: Позиції PharmacyOrder зберігаються у SQLite й читаються після демонстраційних сценаріїв.

**Independent Test**: Запустити сценарій із позиціями, повторно прочитати дані із target/pharmacy.db і порівняти атрибути позицій.

### Tests for User Story 1

- [X] T014 [P] [US1] Додати JUnit-контрактний тест IOrderStorageService у `src/test/java/pharmacy/storage/IOrderStorageServiceContractTest.java`.
- [X] T015 [P] [US1] Додати інтеграційний тест збереження й читання PharmacyOrder/OrderItem у `src/test/java/pharmacy/storage/SqliteOrderStorageServiceTest.java`.

### Implementation for User Story 1

- [X] T016 [US1] Реалізувати створення таблиць pharmacy_orders і order_items відповідно до data-model.md для `PharmacyOrder.id`, `PharmacyOrder.customerName`, `PharmacyOrder.state`, `OrderItem.id`, `OrderItem.orderId`, `OrderItem.medicationName` і `OrderItem.prescriptionRequired`.
- [X] T017 [US1] Реалізувати детерміноване скидання демонстраційних записів у `SqliteOrderStorageService` перед повторним запуском.
- [X] T018 [US1] Реалізувати атомарне збереження одного PharmacyOrder разом із усіма його позиціями у `SqliteOrderStorageService`.
- [X] T019 [US1] Застосувати обмеження з data-model.md: `OrderItem.medicationName` non-empty, `OrderItem.prescriptionRequired` explicit true/false та `OrderItem.orderId` existing parent.
- [X] T020 [US1] Реалізувати ReadOrders у `SqliteOrderStorageService` для повернення замовлень із композиційними позиціями.
- [X] T021 [US1] Викликати збереження під час демонстраційних сценаріїв із `src/main/java/pharmacy/Main.java` через PharmacyOrder/IOrderStorageService.
- [X] T022 [US1] Після завершення сценаріїв перечитати дані із SQLite та надрукувати їх у консоль із `src/main/java/pharmacy/Main.java`.

**Checkpoint**: User Story 1 самостійно зберігала, перечитувала й демонструвала позиції замовлення.

---

## Phase 4: User Story 2 - Constructor Injection через Guice (Priority: P2)

**Goal**: PharmacyOrder отримує лише IOrderStorageService через конструктор, а об'єкти створюються Guice injector.

**Independent Test**: Передати тестову реалізацію IOrderStorageService в PharmacyOrder через конструктор і перевірити створення основного об'єкта через injector.getInstance(...).

### Tests for User Story 2

- [X] T023 [P] [US2] Додати тест конструкторного впровадження PharmacyOrder із тестовим сховищем у `src/test/java/pharmacy/guice/PharmacyOrderInjectionTest.java`.
- [X] T024 [P] [US2] Додати тест зв'язування Guice для IOrderStorageService у `src/test/java/pharmacy/guice/PharmacyModuleTest.java`.

### Implementation for User Story 2

- [X] T025 [US2] Усунути будь-яке створення конкретного сховища всередині PharmacyOrder у `src/main/java/pharmacy/domain/PharmacyOrder.java`.
- [X] T026 [US2] Зв'язати IOrderStorageService із конкретною реалізацією в `src/main/java/pharmacy/PharmacyModule.java`.
- [X] T027 [US2] Створити застосунок, сценарії та основні об'єкти через `injector.getInstance(...)` у `src/main/java/pharmacy/Main.java`.
- [X] T028 [US2] Перевірити і адаптувати всі виклики PharmacyOrder у `src/main/java/pharmacy/` до конструкторного API.

**Checkpoint**: Інверсія залежностей працює окремо: доменний клас не має SQL або конкретного сховища.

---

## Phase 5: User Story 3 - Статична вебсторінка результатів (Priority: P3)

**Goal**: Після сценаріїв дані з SQLite формують локальний HTML-звіт у target.

**Independent Test**: Запустити застосунок, відкрити target/pharmacy-report.html локально й порівняти атрибути позицій із прочитаною БД.

### Tests for User Story 3

- [X] T029 [P] [US3] Додати тест читання даних для звітного формувача у `src/test/java/pharmacy/reporting/HtmlReportGeneratorTest.java`.
- [X] T030 [P] [US3] Додати перевірку локального HTML-артефакту в `src/test/java/pharmacy/reporting/StaticReportTest.java`.

### Implementation for User Story 3

- [X] T031 [US3] Створити клас генерації звіту у `src/main/java/pharmacy/reporting/HtmlReportGenerator.java`, який приймає IOrderStorageService через конструктор.
- [X] T032 [US3] Реалізувати читання замовлень і позицій через IOrderStorageService після завершення Main-сценаріїв.
- [X] T033 [US3] Сформувати `target/pharmacy-report.html` із відображенням `PharmacyOrder` та його `OrderItem`, включно з medicationName і prescriptionRequired.
- [X] T034 [US3] Забезпечити повністю локальне HTML-відображення без зовнішніх ресурсів або мережевого сервера.
- [X] T035 [US3] Додати зрозумілий результат помилки читання БД без створення частково хибного HTML-файлу в `src/main/java/pharmacy/reporting/HtmlReportGenerator.java`.

**Checkpoint**: Усі три user stories формують повний, самостійно перевірюваний інкремент.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Узгодження документації, артефактів і остаточної перевірки.

- [X] T036 Оновити `docs/class.mmd` для IOrderStorageService, SqliteOrderStorageService, AbstractModule та зв'язку PharmacyOrder --> IOrderStorageService.
- [X] T037 Оновити `docs/sequence.mmd` для Guice injector, збереження позицій, читання БД і генерації статичного звіту.
- [X] T038 Оновити `README.md` командами Maven 21, запуском програми і шляхами target/pharmacy.db та target/pharmacy-report.html.
- [X] T039 Перевірити відсутність SQL-запитів поза класами збереження в `src/main/java/pharmacy/`.
- [X] T040 Запустити повну перевірку за quickstart.md: `mvn clean test`, `mvn package`, повторний запуск і порівняння HTML із БД.

---

## Dependencies & Execution Order

### Phase Dependencies

- Setup (Phase 1) має завершитися до Foundational.
- Foundational (Phase 2) блокує всі user stories.
- US1, US2 і US3 можуть виконуватися після Phase 2; US3 залежить від ReadOrders, але не змінює US1/US2.
- Polish (Phase 6) залежить від усіх обраних user stories.

### User Story Dependencies

- **US1 (P1)**: Не залежить від US2/US3 після базової фази; є MVP.
- **US2 (P2)**: Не залежить від реалізації HTML і може перевірятися окремо.
- **US3 (P3)**: Потребує реалізованого ReadOrders із US1 і IOrderStorageService із Phase 2.

### Parallel Opportunities

- T002 може виконуватися паралельно з T001.
- Тести T014/T015, T023/T024 і T029/T030 можуть виконуватися паралельно.
- Окремі оновлення docs T036/T037 можуть виконуватися паралельно після стабілізації реалізації.

---

## Parallel Example: User Story 1

```text
T014 Contract test for IOrderStorageService
T015 SQLite integration test for PharmacyOrder and OrderItem
```

## Parallel Example: User Story 2

```text
T023 Constructor injection test
T024 Guice binding test
```

## Parallel Example: User Story 3

```text
T029 HTML report data test
T030 Static report artifact test
```

---

## Implementation Strategy

### MVP First (US1 Only)

1. Завершити Phase 1 і Phase 2.
2. Завершити Phase 3 для US1.
3. Перевірити збереження й повторне читання через SQLite.
4. Зупинитися для приймання MVP до додавання Guice і HTML.

### Incremental Delivery

1. Setup + Foundational.
2. Додати US1 — SQLite-збереження.
3. Додати US2 — інверсія залежностей.
4. Додати US3 — статична сторінка.
5. Завершити polish і quickstart-перевірку.

## Notes
- Завдання зі [P] торкаються окремих файлів і не мають залежності від незавершених завдань.
- Завдання US1-US3 мають мітки для відстеження специфікації.
- Дані data-model.md явно зв'язані з реалізаційними завданнями через назви сутностей і полів.

## Phase 7: Convergence

- [X] T041 Розширити статичний HTML-звіт у `src/main/java/pharmacy/reporting/HtmlReportGenerator.java`, щоб відображати всі атрибути позиції `OrderItem.id`, `OrderItem.orderId`, `OrderItem.medicationName` і `OrderItem.prescriptionRequired`, та додати перевірку повноти в reporting-тестах per SC-003 (partial)
