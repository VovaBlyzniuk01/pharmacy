# Implementation Plan: Java-прототип аптечної мережі

**Branch**: `002-java-pharmacy-prototype` | **Date**: 2026-12-12 | **Spec**: [Специфікація](./spec.md)

**Input**: Feature specification from `/specs/002-java-pharmacy-prototype/spec.md`

**Note**: This template is filled in by the `/speckit-plan` command; its definition describes the execution workflow.

## Summary

Створити мінімальний консольний Java-прототип аптечної мережі, який демонструє фіксовану послідовність сценаріїв бронювання, перевірки рецепта, опрацювання замовлення, нагадування та професійного огляду без бази даних і зовнішніх залежностей.

## Technical Context

<!--
  ACTION REQUIRED: Replace the content in this section with the technical details
  for the project. The structure here is presented in advisory capacity to guide
  the iteration process.
-->

**Language/Version**: Java SE 8+

**Primary Dependencies**: Зовнішні залежності відсутні; лише стандартна бібліотека Java

**Storage**: База даних і файлове сховище відсутні; демонстраційні дані зберігаються лише в пам'яті процесу

**Testing**: Консольний запуск і перевірка очікуваних українськомовних повідомлень без стороннього тестового фреймворку

**Target Platform**: Консоль Windows/Linux/macOS із доступом до JDK

**Project Type**: Одномодульний консольний застосунок

**Performance Goals**: Повний демонстраційний запуск завершується за секунд; перегляд займає менше 2 хвилин

**Constraints**: Без мережі, зовнішніх бібліотек, бази даних, GUI та інтерактивного меню

**Scale/Scope**: Один записаний набір демонстраційних об'єктів і сценаріїв

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

Перевірка принципів проходить: модель зберігає названі предметні типи й зв'язки; інформація виводиться українською; технічні назви залишаються англійськими; складність обмежена одним консольним процесом.

## Project Structure

### Documentation (this feature)

```text
specs/002-java-pharmacy-prototype/
├── plan.md              # This file (/speckit-plan command output)
├── research.md          # Phase 0 output (/speckit-plan command)
├── data-model.md        # Phase 1 output (/speckit-plan command)
├── quickstart.md        # Phase 1 output (/speckit-plan command)
├── contracts/           # Phase 1 output (/speckit-plan command)
└── tasks.md             # Phase 2 output (/speckit-tasks command - NOT created by /speckit-plan)
```

### Source Code (repository root)
<!--
  ACTION REQUIRED: Replace the placeholder tree below with the concrete layout
  for this feature. Delete unused options and expand the chosen structure with
  real paths (e.g., apps/admin, packages/something). The delivered plan must
  not include Option labels.
-->

```text
# [REMOVE IF UNUSED] Option 1: Single project (DEFAULT)
src/
├── models/
├── services/
├── cli/
└── lib/

tests/
├── contract/
├── integration/
└── unit/

# [REMOVE IF UNUSED] Option 2: Web application (when "frontend" + "backend" detected)
backend/
├── src/
│   ├── models/
│   ├── services/
│   └── api/
└── tests/

frontend/
├── src/
│   ├── components/
│   ├── pages/
│   └── services/
└── tests/

# [REMOVE IF UNUSED] Option 3: Mobile + API (when "iOS/Android" detected)
api/
└── [same as backend above]

ios/ or android/
└── [platform-specific structure: feature modules, UI flows, platform tests]
```

**Structure Decision**: [Document the selected structure and reference the real
directories captured above]

## Complexity Tracking

> **Fill ONLY if Constitution Check has violations that must be justified**

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| [e.g., 4th project] | [current need] | [why 3 projects insufficient] |
| [e.g., Repository pattern] | [specific problem] | [why direct DB access insufficient] |
