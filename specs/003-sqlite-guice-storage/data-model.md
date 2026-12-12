# Data Model

## PharmacyOrder

- **Fields**:
  - `id`: stable string or numeric identifier
  - `customerName`: demonstration customer name
  - `state`: one of Draft, AwaitingPrescriptionVerification, Confirmed, Fulfilled,
    Cancelled
- **Relationships**:
  - One PharmacyOrder contains one or more OrderItem records.
- **Lifecycle**: Existing transitions remain unchanged.

## OrderItem

- **Fields**:
  - `id`: stable item identifier
  - `orderId`: reference to PharmacyOrder
  - `medicationName`: existing medication name
  - `prescriptionRequired`: existing boolean value
- **Validation**:
  - `medicationName` MUST be non-empty.
  - `prescriptionRequired` MUST be explicit true or false.
  - `orderId` MUST reference an existing PharmacyOrder.

## IOrderStorageService

- **Responsibilities**:
  - Create/reset the SQLite demonstration schema.
  - Save a PharmacyOrder and all composed OrderItem records.
  - Read orders and items for the static report.
- **Constraints**:
  - It is the only storage interface used by PharmacyOrder.
  - It MUST NOT expose SQL APIs to domain or report classes.

## SQLite tables

### pharmacy_orders

| Column | Type | Null | Description |
|--------|------|------|-------------|
| id | TEXT/INTEGER PRIMARY KEY | No | PharmacyOrder identifier |
| customer_name | TEXT | No | Demonstration customer name |
| state | TEXT | No | Domain state |

### order_items

| Column | Type | Null | Description |
|--------|------|------|-------------|
| id | TEXT/INTEGER PRIMARY KEY | No | OrderItem identifier |
| order_id | TEXT/INTEGER FOREIGN KEY | No | Parent PharmacyOrder |
| medication_name | TEXT | No | Existing medication name |
| prescription_required | INTEGER | No | 0 or 1 |
