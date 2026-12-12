# Імітаційний прототип «Аптечна мережа»

## Опис

Консольний Java-прототип моделює предметну область «Аптечна мережа»:

- учасників: `Customer`, `Pharmacist`, `Provisor`;
- бронювання ліків через `IMedicationReservation`;
- замовлення `PharmacyOrder` і позиції `OrderItem`;
- перевірку електронного рецепта через `EPrescriptionVerificationService`;
- нагадування `MedicationReminder`;
- стани замовлення та професійний огляд.

Прототип не використовує зовнішні бібліотеки, базу даних або мережу. Дії замінено фіксованими українськомовними повідомленнями в консолі.

## Вимоги

Встановлено JDK 8 або новішу версію.

## Компіляція з консолі Windows

```powershell
New-Item -ItemType Directory -Force out
javac -encoding UTF-8 -d out src\*.java
```

## Запуск

```powershell
java -cp out PharmacyApp
```
