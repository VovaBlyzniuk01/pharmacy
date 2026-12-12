# Tasks: Java-прототип аптечної мережі

**Input**: Design documents from `/specs/002-java-pharmacy-prototype/`

**Prerequisites**: plan.md (required), spec.md (required for user stories)

**Tests**: У специфікації не запитано окремий тестовий фреймворк. Перевірка виконуватиметься консольним запуском.

**Organization**: Завдання групуються за сценаріями користувача для незалежної реалізації та перевірки.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Завдання можна виконувати паралельно, якщо працюють із різними файлами
- **[Story]**: [US1], [US2] або [US3] для завдань сценаріїв
- Усі завдання містять точні шляхи до файлів

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Створення мінімальної структури Java-проєкту та документації запуску

- [X] T001 Створити каталоги `src/` та `out/` у корені проєкту за plan.md
- [X] T002 Створити порожню точку входу консольного застосунку `src/PharmacyApp.java`
- [X] T003 Додати шаблон опису та консольних команд компіляції й запуску в `README.md`
- [X] T004 Додати Java-шаблони в `.gitignore` для `.class`, `.jar`, `out/` і `build/`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Створити спільну предметну основу, яку використовують усі сценарії

**CRITICAL**: Жоден сценарій не можна вважати готовим до завершення цієї фази

- [X] T005 [P] Створити базовий тип `PharmacyParticipant` у `src/PharmacyParticipant.java`
- [X] T006 [P] Створити `IMedicationReservation` у `src/IMedicationReservation.java`
- [X] T007 Створити типи ролей `Customer`, `Pharmacist` і `Provisor` у `src/Customer.java`, `src/Pharmacist.java`, `src/Provisor.java`
- [X] T008 Створити сутність `OrderItem` у `src/OrderItem.java`
- [X] T009 Створити сутність `PharmacyOrder` із колекцією позицій і станами життєвого циклу в `src/PharmacyOrder.java`
- [X] T010 Створити клас-імітацію `EPrescriptionVerificationService` у `src/EPrescriptionVerificationService.java`
- [X] T011 Створити клас `MedicationReminder` у `src/MedicationReminder.java`
- [X] T012 Реалізувати фіксований українськомовний консольний оркестратор у `src/PharmacyApp.java`

**Checkpoint**: Спільна предметна модель і точка входу готові до сценаріїв

---

## Phase 3: User Story 1 - Демонстрація бронювання ліків (Priority: P1) 🎯 MVP

**Goal**: Показати пошук ліків, створення замовлення, додавання позицій і перевірку рецепта

**Independent Test**: Запустити `java -cp out PharmacyApp` і перевірити повідомлення про порожнє замовлення, позитивну/негативну перевірку та безрецептурну позицію

- [X] T013 [P] [US1] Реалізувати реалізацію `IMedicationReservation` у `src/Customer.java`
- [X] T014 [US1] Реалізувати в `src/PharmacyOrder.java` композицію `PharmacyOrder *-- OrderItem` та заборону підтвердження порожнього замовлення
- [X] T015 [US1] Реалізувати демонстраційні перевірки рецепта для рецептурних і безрецептурних позицій у `src/EPrescriptionVerificationService.java`
- [X] T016 [US1] Реалізувати переходи `Draft -> AwaitingPrescriptionVerification` та `Draft -> Confirmed` у `src/PharmacyOrder.java`
- [X] T017 [US1] Реалізувати переходи позитивної та негативної перевірки у `src/PharmacyOrder.java`
- [X] T018 [US1] Додати до `src/PharmacyApp.java` послідовність демонстрації бронювання для US1 українською мовою
- [X] T019 [US1] Перевірити US1 консольним запуском і виправити очікуваний текст у `src/PharmacyApp.java`

**Checkpoint**: US1 повністю реалізована й перевірювана окремо

---

## Phase 4: User Story 2 - Демонстрація опрацювання замовлення (Priority: P2)

**Goal**: Показати підтвердження, видачу та скасування замовлення фармацевтом

**Independent Test**: Запустити прототип і перевірити видачу підтвердженого замовлення та відмову у скасуванні після виконання

- [X] T020 [P] [US2] Додати опрацювання підтверджених замовлення у `src/Pharmacist.java`
- [X] T021 [US2] Реалізувати переходи `Confirmed -> Fulfilled` та дозволені переходи до `Cancelled` у `src/PharmacyOrder.java`
- [X] T022 [US2] Заборонити повторне скасування або підтвердження термінальних станів у `src/PharmacyOrder.java`
- [X] T023 [US2] Додати українськомовні повідомлення видачі та скасування до `src/PharmacyApp.java`
- [X] T024 [US2] Перевірити US2 консольним запуском у `src/PharmacyApp.java`

**Checkpoint**: US1 та US2 працюють послідовно в одному безінтерактивному запуску

---

## Phase 5: User Story 3 - Демонстрація нагадування та професійного огляду (Priority: P3)

**Goal**: Показати нагадування покупцеві та професійний огляд провізора

**Independent Test**: Запустити прототип і перевірити окремі українськомовні повідомлення для нагадування та огляду

- [X] T025 [P] [US3] Реалізувати зв'язок `Customer --> MedicationReminder` у `src/Customer.java` та `src/MedicationReminder.java`
- [X] T026 [P] [US3] Реалізувати зв'язок `MedicationReminder ..> OrderItem` у `src/MedicationReminder.java`
- [X] T027 [US3] Реалізувати професійний огляд позиції у `src/Provisor.java`
- [X] T028 [US3] Додати демонстрацію нагадування та огляду до фіксованої послідовності `src/PharmacyApp.java`
- [X] T029 [US3] Перевірити US3 консольним запуском у `src/PharmacyApp.java`

**Checkpoint**: Усі три сценарії демонструються одним запуском

---

## Phase N: Polish & Cross-Cutting Concerns

**Purpose**: Завершити консольну документацію та кінцеву перевірку всього прототипу

- [X] T030 Перевірити узгодженість усіх англійських назв типів із документацією предметної області в `docs/`
- [X] T031 Додати точні команди компіляції й запуску для Windows у `README.md`
- [X] T032 Додати у `README.md` короткий опис результатів консольної демонстрації
- [X] T033 [P] Перекомпілювати всі вихідні Java-файли у каталог `out/` і зафіксувати відсутність помилок
- [X] T034 Запустити повний демонстраційний сценарій як `java -cp out PharmacyApp`
- [X] T035 Перевірити негативні сценарії порожнього замовлення, нечинного рецепта й термінального стану
- [X] T036 Перевірити наявність усіх вимог FR-001–FR-015 у вихідному консольному сценарії

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Без залежностей
- **Foundational (Phase 2)**: Залежить від Setup і блокує всі сценарії
- **User Stories (Phase 3+)**: Виконуються після Foundational у порядку P1 → P2 → P3
- **Polish (Final Phase)**: Залежить від завершення всіх бажаних сценаріїв

### User Story Dependencies

- **US1 (P1)**: Не залежить від US2/US3 і є MVP
- **US2 (P2)**: Використовує спільну модель US1, але перевіряється окремо
- **US3 (P3)**: Використовує спільні сутності замовлення й позиції, але перевіряється окремо

### Within Each User Story

- Моделі та типи створюються перед сценарійною логікою
- Станові переходи реалізуються перед консольним оркестратором
- Завдання перевірки виконуються після реалізації конкретного сценарію

---

## Parallel Execution Examples

### Parallel Example: User Story 1

- T013 реалізація Customer в `src/Customer.java`
- T015 реалізація перевірки рецепта в `src/EPrescriptionVerificationService.java`
- T018 після завершення T014–T017 оркестрування US1 в `src/PharmacyApp.java`

### Parallel Example: User Story 2

- T020 опрацювання фармацевтом у `src/Pharmacist.java`
- T021–T022 зміни станів у `src/PharmacyOrder.java`

### Parallel Example: User Story 3

- T025 зв'язок Customer — MedicationReminder
- T026 зв'язок MedicationReminder — OrderItem
- T027 професійний огляд у `src/Provisor.java`

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Завершити Phase 1 і Phase 2
2. Реалізувати й перевірити US1
3. Зупинитися для окремої перевірки бронювання

### Incremental Delivery

1. Підготувати структуру й спільну модель
2. Додати US1 — перевірити незалежно
3. Додати US2 — перевірити опрацювання
4. Додати US3 — перевірити нагадування й огляд
5. Виконати фінальну консольну перевірку й README
