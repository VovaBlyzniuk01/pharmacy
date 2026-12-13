# План перенесення проєкту «pharmacy» на Python 3

## Структура проєкту
- `app/__init__.py` — пакет застосунку
- `app/model.py` — доменна модель (`PharmacyParticipant`, `Customer`, `Pharmacist`, `Provisor`, `OrderItem`, `PharmacyOrder`, `OrderState`, `IOrderStorageService`)
- `app/view.py` — `OrderView` (перетворення `Result` на словник відповіді)
- `app/controller.py` — `OrderController` та `Result` (без імпорту Flask)
- `app/infrastructure.py` — `SqliteOrderStorageService` (робота з `data/pharmacy.db`)
- `app/main.py` — корінь композиції `create_app()` та маршрути Flask на порту `8080`
- `static/` — незмінні файли вебсторінки (`index.html`, `style.css`, `script.js`)
- `tests/test_pharmacy.py` — автоматизовані тести `pytest`
