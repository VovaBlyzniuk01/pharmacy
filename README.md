# Імітаційний прототип «Аптечна мережа»

## Опис

Консольний Java-прототип моделює предметну область «Аптечна мережа»:

- учасників: `Customer`, `Pharmacist`, `Provisor`;
- бронювання ліків через `IMedicationReservation`;
- замовлення `PharmacyOrder` і позиції `OrderItem`;
- перевірку електронного рецепта через `EPrescriptionVerificationService`;
- нагадування `MedicationReminder`;
- стани замовлення та професійний огляд.

Мапа імітації доповнена локальним сховищем SQLite та Google Guice.

## Вимоги

Встановлено JDK 21 та Apache Maven 3.9.11.

## Компіляція з консолі Windows

```powershell
mvn clean test
mvn package
```

## Запуск

```powershell
mvn exec:java "-Dexec.mainClass=pharmacy.Main"
```

Після запуску створюються локальні артефакти:

- `target/pharmacy.db` — база даних SQLite;
- `target/pharmacy-report.html` — статична сторінка для відкриття в браузері без сервера.
