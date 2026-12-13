# CRC-картки проєкту «Аптечна мережа» (pharmacy, Python 3)

| Клас | Обов'язки | Співвиконавці |
|---|---|---|
| `PharmacyParticipant`, `Customer`, `Pharmacist`, `Provisor` | Представляють учасників аптечної мережі та їхні ролі | `PharmacyOrder` |
| `OrderItem` | Зберігає дані позиції замовлення та перевіряє правила R1, R2, R5 | `PharmacyOrder` |
| `PharmacyOrder` | Агрегат замовлення, перевіряє правила R1–R6 та керує станами `OrderState` | `OrderItem`, `IOrderStorageService` |
| `IOrderStorageService` | Інтерфейс (Protocol) збереження та читання замовлень | `PharmacyOrder`, `OrderController`, `SqliteOrderStorageService` |
| `SqliteOrderStorageService` | Реалізація `IOrderStorageService` на базі `sqlite3` (`data/pharmacy.db`) | `IOrderStorageService`, `PharmacyOrder`, `OrderItem` |
| `OrderController` | Координує CRUD-сценарії, викликає модель і повертає `Result` | `IOrderStorageService`, `PharmacyOrder` |
| `OrderView` | Перетворює `Result` контролера на словник JSON-відповіді | `OrderController` |
| `create_app` (`app/main.py`) | Корінь композиції (DIP) та тонкий вебадаптер Flask на порту 8080 | `SqliteOrderStorageService`, `OrderController`, `OrderView` |
