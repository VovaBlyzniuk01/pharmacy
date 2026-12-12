# IOrderStorageService Contract

The storage interface belongs to the application service boundary. Domain objects call
it without knowing which database or file implementation supplies the data.

## Initialize

Prepare the SQLite database and create required tables if absent.

**Precondition**: The target directory is available or can be created.

**Postcondition**: The database is ready for deterministic demonstration data.

## ResetDemonstrationData

Clear existing demonstration rows before seeding the fixed run.

**Postcondition**: The database contains no duplicate rows from previous runs.

## SaveOrder

Persist a PharmacyOrder and all composed OrderItem values atomically.

**Input**: PharmacyOrder domain object or its repository-safe representation.

**Success**: Order and items are committed together.

**Failure**: No partial order/item state remains.

## ReadOrders

Read persisted orders and their items for console and HTML reporting.

**Success**: Each returned order includes its composed items.

**Failure**: Report generation stops with a clear error and does not claim successful output.
