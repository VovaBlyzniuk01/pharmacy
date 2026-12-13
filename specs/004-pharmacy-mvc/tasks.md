# Tasks: Вебінтерфейс перегляду й зміни замовлень

**Input**: План і артефакти проєктування з `/specs/004-pharmacy-mvc/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/

**Organization**: Завдання згруповані за User Stories P1-P3 для незалежної перевірки й реалізації.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Завдання можна виконувати паралельно в різних файлах
- **[Story]**: Зв'язок із US1, US2 або US3
- Кожне завдання містить точний шлях до файлу

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Додати залежності й базову структуру для MVC-вебзастосунку.

- [X] T001 Додати Javalin 6, jackson-databind і slf4j-simple до залежностей у pom.xml.
- [X] T002 [P] Створити пакети MVC у src/main/java/pharmacy/controller/, src/main/java/pharmacy/view/ та src/main/java/pharmacy/infrastructure/web/.
- [X] T003 [P] Створити пусті директорії клієнтських ресурсів у src/main/resources/public/ і тестові пакети у src/test/java/pharmacy/{controller,view,web}/.
- [X] T004 Перевірити сумісність JDK 21 і налаштування Maven exec у pom.xml.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Створити спільні межі MVC, контракт сховища й HTTP-контракти.

**CRITICAL**: Цю фазу необхідно завершити до реалізації всіх User Stories.

- [X] T005 Розширити IOrderStorageService у src/main/java/pharmacy/services/storage/IOrderStorageService.java операціями пошуку, повної заміни й видалення замовлення.
- [X] T006 Реалізувати CRUD-операції наявних таблиць SQLite у src/main/java/pharmacy/services/storage/SqliteOrderStorageService.java без зміни схеми БД.
- [X] T007 Додати канонічну перевірку R1-R6 для `PharmacyOrder.id`, `PharmacyOrder.customerName`, `PharmacyOrder.state`, `PharmacyOrder.items`, `OrderItem.orderId`, `OrderItem.medicationName` і `OrderItem.prescriptionRequired` у src/main/java/pharmacy/domain/PharmacyOrder.java та src/main/java/pharmacy/domain/OrderItem.java за data-model.md.
- [X] T008 Створити незалежний інтерфейс вебсервера у src/main/java/pharmacy/infrastructure/web/IWebServer.java.
- [X] T009 Створити базовий контролер і контракт результатів MVC у src/main/java/pharmacy/controller/OrderController.java.
- [X] T010 Створити клас-вигляд для HTML/JSON-результатів у src/main/java/pharmacy/view/OrderView.java.
- [X] T011 Реєструвати всі маршрути Javalin і запускати сервер на порту 8080 у src/main/java/pharmacy/infrastructure/web/JavalinWebServer.java.
- [X] T012 Прив'язати MVC і сховище через Google Guice у src/main/java/pharmacy/PharmacyModule.java.
- [X] T013 Замінити консольний запуск демо-на головному вебзапуску у src/main/java/pharmacy/Main.java.
- [X] T014 Додати спільне JSON-кодування й обробку помилок у src/main/java/pharmacy/view/OrderView.java та src/main/java/pharmacy/controller/OrderController.java.

**Checkpoint**: Фундамент готовий; усі залежності і межі MVC визначені.

---

## Phase 3: User Story 1 - Перегляд замовлень і позицій (Priority: P1) MVP

**Goal**: Користувач переглядає всі замовлення й їхні позиції.

**Independent Test**: Запустити сервер із наповненою базою, відкрити сторінку й перевірити HTML/JSON і порожній стан.

### Tests for User Story 1

- [X] T015 [P] [US1] Додати контрактний тест GET /api/orders і GET /api/orders/{id} у src/test/java/pharmacy/web/OrderReadWebContractTest.java за contracts/mvc-web-api.md.
- [X] T016 [P] [US1] Додати інтеграційний тест читання замовлень і позицій у src/test/java/pharmacy/storage/SqliteOrderStorageReadTest.java.

### Implementation for User Story 1

- [X] T017 [US1] Реалізувати читання всіх замовлень і композиційних позицій у src/main/java/pharmacy/services/storage/SqliteOrderStorageService.java.
- [X] T018 [US1] Реалізувати маршрут GET /api/orders і GET /api/orders/{id} у src/main/java/pharmacy/infrastructure/web/JavalinWebServer.java.
- [X] T019 [US1] Реалізувати сценарій перегляду через контролер у src/main/java/pharmacy/controller/OrderController.java.
- [X] T020 [US1] Реалізувати форматування порожнього й наповненого перегляду в src/main/java/pharmacy/view/OrderView.java.
- [X] T021 [P] [US1] Створити офіційний HTML перегляду у src/main/resources/public/index.html.
- [X] T022 [P] [US1] Додати завантаження замовлень і відображення порожнього стану у src/main/resources/public/script.js.
- [X] T023 [P] [US1] Створити офіційні адаптивні стилі для перегляду у src/main/resources/public/style.css.

**Checkpoint**: User Story 1 повністю переглядається незалежно від створення й видалення.

---

## Phase 4: User Story 2 - Створення та оновлення замовлення (Priority: P2)

**Goal**: Користувач створює й повністю оновлює замовлення за R1-R6.

**Independent Test**: Створити замовлення через POST, повністю замінити його через PUT і перевірити дані сховища й JSON-відповіді.

### Tests for User Story 2

- [X] T024 [P] [US2] Додати контрактні тести POST /api/orders і PUT /api/orders/{id} у src/test/java/pharmacy/web/OrderWriteWebContractTest.java.
- [X] T025 [P] [US2] Додати тести обмежень `PharmacyOrder.customerName`, `PharmacyOrder.state`, `OrderItem.medicationName` і `OrderItem.prescriptionRequired` за data-model.md у src/test/java/pharmacy/domain/OrderValidationTest.java.
- [X] T026 [P] [US2] Додати інтеграційний тест повної заміни позицій атомарно у src/test/java/pharmacy/storage/SqliteOrderStorageWriteTest.java.

### Implementation for User Story 2

- [X] T027 [US2] Реалізувати попередню перевірку R1-R6 у src/main/java/pharmacy/controller/OrderController.java.
- [X] T028 [US2] Реалізувати канонічну перевірку R1-R6 для `PharmacyOrder.id`, `PharmacyOrder.customerName`, `PharmacyOrder.state`, `PharmacyOrder.items`, `OrderItem.orderId`, `OrderItem.medicationName` і `OrderItem.prescriptionRequired` у src/main/java/pharmacy/domain/PharmacyOrder.java та src/main/java/pharmacy/domain/OrderItem.java за data-model.md.
- [X] T029 [US2] Реалізувати створення й повну заміну замовлення в src/main/java/pharmacy/services/storage/SqliteOrderStorageService.java без створення нових таблиць.
- [X] T030 [US2] Реалізувати маршрути POST /api/orders і PUT /api/orders/{id} у src/main/java/pharmacy/infrastructure/web/JavalinWebServer.java.
- [X] T031 [US2] Реалізувати JSON даних і помилок за R1-R6 у src/main/java/pharmacy/view/OrderView.java.
- [X] T032 [P] [US2] Додати форми створення й редагування офіційного стилю у src/main/resources/public/index.html.
- [X] T033 [P] [US2] Реалізувати POST/PUT у src/main/resources/public/script.js і показ помилок валідації.

**Checkpoint**: Створення й повна заміна працюють незалежно від видалення.

---

## Phase 5: User Story 3 - Видалення замовлення (Priority: P3)

**Goal**: Користувач видаляє замовлення й усі його позиції.

**Independent Test**: Створити тимчасове замовлення, видалити його й перевірити відсутність записів і результат 404 для повторного видалення.

### Tests for User Story 3

- [X] T034 [P] [US3] Додати контрактний тест DELETE /api/orders/{id} у src/test/java/pharmacy/web/OrderDeleteWebContractTest.java.
- [X] T035 [P] [US3] Додати інтеграційний тест каскадного видалення замовлення і його позицій у src/test/java/pharmacy/storage/SqliteOrderStorageDeleteTest.java.

### Implementation for User Story 3

- [X] T036 [US3] Реалізувати перевірку R1-R2 перед видаленням у src/main/java/pharmacy/controller/OrderController.java.
- [X] T037 [US3] Реалізувати видалення замовлення й позицій в одному SQLite-транзакції у src/main/java/pharmacy/services/storage/SqliteOrderStorageService.java.
- [X] T038 [US3] Реалізувати маршрут DELETE /api/orders/{id} у src/main/java/pharmacy/infrastructure/web/JavalinWebServer.java.
- [X] T039 [US3] Реалізувати 204 і 404 відповіді вигляду у src/main/java/pharmacy/view/OrderView.java.
- [X] T040 [P] [US3] Додати підтвердження видалення й оновлення списку у src/main/resources/public/script.js.

**Checkpoint**: Усі три User Stories працюють незалежно й без порушення наявних даних.

---

## Phase N: Polish & Cross-Cutting Concerns

**Purpose**: Узгодити докладну архітектуру, інструкції й усі CRUD-сценарії.

- [X] T041 [P] Оновити docs/class.mmd namespace model, view, controller та infrastructure.
- [X] T042 [P] Оновити docs/sequence.mmd блоками box для клієнта й MVC-компонентів.
- [X] T043 [P] Створити docs/component.puml для MVC, сховища й Javalin.
- [X] T044 [P] Перевірити відсутність SQL поза src/main/java/pharmacy/services/storage/ у тестах і документації.
- [X] T045 Запустити mvn clean test і виправити помилки усіх контролерів/інтеграційних тестів.
- [X] T046 Запустити локальний сервер і перевірити quickstart у specs/004-pharmacy-mvc/quickstart.md.
- [X] T047 [P] Перевірити responsive офіційний дизайн index.html, script.js і style.css у src/main/resources/public/.
- [X] T048 Актуалізувати фінальний промпт у specs/004-pharmacy-mvc/specify-prompt.md відповідно до реалізації.

---

## Dependencies & Execution Order

### Phase Dependencies

- Phase 1 Setup без попередніх залежностей.
- Phase 2 Foundational блокує реалізацію усіх User Stories.
- Phase 3 P1, Phase 4 P2 і Phase 5 P3 можуть початися паралельно після Foundation.
- Phase N стартує після бажаного набору User Stories.

### User Story Dependencies

- US1: Після Foundational; не залежить від US2/US3.
- US2: Після Foundational; повторно використовує сховище й вигляд US1.
- US3: Після Foundational; повторно використовує контролер і сервіс сховища.

### Parallel Opportunities

- У Setup: T002-T003.
- У Foundation: сервіси й класи MVC можна розділити після визначення контрактів.
- У US1: читання сховища, клієнтські файли й контракти тестів.
- У US2: перевірки моделі, контрактні тести й клієнтські ресурси.
- У US3: тести видалення й оновлення клієнтського сценарію.

---

## Parallel Example: User Story 1

```text
T015 Contract test GET /api/orders
T016 Storage integration test readOrders
T021 index.html
T022 script.js
T023 style.css
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Завершити Setup і Foundational.
2. Реалізувати US1: перегляд замовлень і порожній стан.
3. Перевірити independently через сторінку й API.

### Incremental Delivery

1. Setup + Foundation → спільна архітектура готова.
2. US1 → MVP перегляду.
3. US2 → створення й повна заміна.
4. US3 → видалення.
5. Polish → діаграми, дизайн і повна перевірка.

### Parallel Team Strategy

- Developer A: Foundation сховища.
- Developer B: MVC і Javalin.
- Developer C: клієнтські ресурси й документація.

---

## Phase 6: Convergence

- [X] T049 Доповнити docs/sequence.mmd повним CRUD-потоком POST, PUT і DELETE у межах MVC-блоків відповідно до FR-012 і SC-005 (partial).
- [X] T050 Додати в src/test/java/pharmacy/web/OrderReadWebContractTest.java success-кейс GET /api/orders/{id} із замовленням і позиціями для T015 та US1/AC1-AC2 (partial).
