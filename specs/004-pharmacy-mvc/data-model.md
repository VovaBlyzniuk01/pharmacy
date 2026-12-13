# Data Model: Вебінтерфейс MVC

## PharmacyOrder

- `id`: стабільний ID для пошуку, оновлення й видалення.
- `customerName`: непорожній рядок 1-100 символів.
- `state`: один із `Draft`, `AwaitingPrescriptionVerification`, `Confirmed`,
  `Fulfilled`, `Cancelled`.
- `items`: композиція `OrderItem`; мінімум одна позиція для нового замовлення.

## OrderItem

- `id`: стабільний ID позиції.
- `orderId`: посилання на існуюче `PharmacyOrder`.
- `medicationName`: непорожній рядок 1-100 символів.
- `prescriptionRequired`: явне булеве значення.

## R1-R6

| Правило | Умови |
|---------|-------|
| R1 | ID замовлення обов'язковий для PUT і DELETE |
| R2 | Замовлення з ID повинно існувати для PUT і DELETE |
| R3 | Ім'я покупця непорожнє і має 1-100 символів |
| R4 | Стан належить переліченому набору |
| R5 | Назва ліків непорожня і має 1-100 символів |
| R6 | Нове замовлення має щонайменше одну позицію; рецепт має явне true/false |

## Збереження

Використовуються лише таблиці попереднього етапу:

```text
pharmacy_orders(id, customer_name, state)
order_items(id, order_id, medication_name, prescription_required)
```

Повний `PUT` видаляє поточний набір позицій замовлення й записує повний переданий
набір в межах однієї транзакції.
