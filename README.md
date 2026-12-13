# pharmacy — Аптечна мережа (Python 3 + Flask + SQLite)

Вебзастосунок обліку замовлень аптечної мережі, перенесений з Java (гілка `mvc`) на Python 3 за архітектурним шаблоном «Модель-Вигляд-Контролер» (MVC) та принципом інверсії залежностей (DIP).

## Встановлення залежностей
```powershell
pip install -r requirements.txt
```

## Запуск тестів
```powershell
pytest -v
```

## Запуск вебсервера
```powershell
python -m app.main
```
Вебсторінка доступна за адресою: `http://127.0.0.1:8080/`

## Маршрути API
- `GET /api/orders` — список усіх замовлень
- `GET /api/orders/<id>` — отримання замовлення за ID
- `POST /api/orders` — створення нового замовлення
- `PUT /api/orders/<id>` — оновлення замовлення
- `DELETE /api/orders/<id>` — видалення замовлення
