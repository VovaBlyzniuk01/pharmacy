# Специфікація перенесення проєкту «pharmacy» (Аптечна мережа) на Python 3

- **Початкова гілка:** `mvc` (остання виконана задача: `004-pharmacy-mvc`)
- **Нова задача:** `005-pharmacy-python-port`
- **Гілка виконання:** `individual`
- **Технологічний стек:** Python 3.13, Flask 3.1, sqlite3 (вбудований), pytest 9.2, ручне зв'язування залежностей у корені композиції (`app/main.py`).
- **Джерело поведінки:** `legacy-java/src/main/java/pharmacy/` та специфікації `specs/001-*`..`specs/004-*`, `docs/`.

## Таблиця відповідності поведінки (Java → Python)

| Поведінка в Java-версії | Де реалізовано в новому коді | Чим перевіряється |
|---|---|---|
| Ієрархія `PharmacyParticipant`, `Customer`, `Pharmacist`, `Provisor` | `app/model.py` | Автотест `test_participant_hierarchy` |
| `OrderItem` (правила R1, R2, R5) | `app/model.py` (`OrderItem`) | Автотест `test_order_item_validation_rules` |
| `PharmacyOrder` (правила R1–R6, стани `State`) | `app/model.py` (`PharmacyOrder`, `OrderState`) | Автотести `test_pharmacy_order_validation`, `test_dip_with_fake_storage` |
| Інтерфейс `IOrderStorageService` (DIP) | `app/model.py` (`IOrderStorageService`) | Автотест `test_dip_with_fake_storage` |
| `SqliteOrderStorageService` (SQLite) | `app/infrastructure.py` | Автотест `test_sqlite_storage_crud` |
| `OrderController` (CRUD без залежності від Flask) | `app/controller.py` | Автотест `test_flask_rest_routes_end_to_end` |
| `OrderView` (формування JSON-відповіді) | `app/view.py` | Автотест `test_flask_rest_routes_end_to_end` |
| `JavalinWebServer` + `PharmacyModule` + `Main` (порт 8080) | `app/main.py` (`create_app()`) | Автотест `test_flask_rest_routes_end_to_end` + ручна перевірка |
| Статична вебсторінка (`/public/*`) | `static/index.html`, `static/style.css`, `static/script.js` | Ручна перевірка у браузері |
