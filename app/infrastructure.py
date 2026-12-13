"""SQLite infrastructure implementation of IOrderStorageService."""
from __future__ import annotations

import sqlite3
from pathlib import Path
from typing import List, Optional

from app.model import OrderItem, OrderState, PharmacyOrder


class SqliteOrderStorageService:
    def __init__(self, db_path: str | Path = "data/pharmacy.db") -> None:
        self._db_path = Path(db_path)

    def _connect(self) -> sqlite3.Connection:
        self._db_path.parent.mkdir(parents=True, exist_ok=True)
        conn = sqlite3.connect(self._db_path)
        conn.execute("PRAGMA foreign_keys = ON")
        return conn

    def initialize(self) -> None:
        with self._connect() as conn:
            conn.execute(
                """
                CREATE TABLE IF NOT EXISTS pharmacy_orders (
                    id TEXT PRIMARY KEY,
                    customer_name TEXT NOT NULL,
                    state TEXT NOT NULL
                )
                """
            )
            conn.execute(
                """
                CREATE TABLE IF NOT EXISTS order_items (
                    id TEXT PRIMARY KEY,
                    order_id TEXT NOT NULL,
                    medication_name TEXT NOT NULL,
                    prescription_required INTEGER NOT NULL,
                    FOREIGN KEY (order_id) REFERENCES pharmacy_orders(id) ON DELETE CASCADE
                )
                """
            )
            conn.commit()

    def reset_demonstration_data(self) -> None:
        self.initialize()
        with self._connect() as conn:
            conn.execute("DELETE FROM order_items")
            conn.execute("DELETE FROM pharmacy_orders")
            conn.commit()

    def save_order(self, order: PharmacyOrder) -> None:
        self.replace_order(order)

    def replace_order(self, order: PharmacyOrder) -> None:
        self.initialize()
        with self._connect() as conn:
            conn.execute(
                """
                INSERT INTO pharmacy_orders (id, customer_name, state)
                VALUES (?, ?, ?)
                ON CONFLICT(id) DO UPDATE SET
                    customer_name = excluded.customer_name,
                    state = excluded.state
                """,
                (order.id, order.customer_name, order.state.value),
            )
            conn.execute("DELETE FROM order_items WHERE order_id = ?", (order.id,))
            for item in order.items:
                conn.execute(
                    """
                    INSERT INTO order_items (id, order_id, medication_name, prescription_required)
                    VALUES (?, ?, ?, ?)
                    """,
                    (item.id, order.id, item.medication_name, 1 if item.prescription_required else 0),
                )
            conn.commit()

    def read_orders(self) -> List[PharmacyOrder]:
        self.initialize()
        with self._connect() as conn:
            order_rows = conn.execute(
                "SELECT id, customer_name, state FROM pharmacy_orders ORDER BY id"
            ).fetchall()
            item_rows = conn.execute(
                "SELECT id, order_id, medication_name, prescription_required FROM order_items ORDER BY id"
            ).fetchall()

        items_by_order: dict[str, List[OrderItem]] = {}
        for item_id, order_id, med_name, presc in item_rows:
            items_by_order.setdefault(order_id, []).append(
                OrderItem(
                    id=item_id,
                    order_id=order_id,
                    medication_name=med_name,
                    prescription_required=bool(presc),
                )
            )

        return [
            PharmacyOrder(
                id=oid,
                customer_name=cname,
                state=OrderState(state_str),
                items=items_by_order.get(oid, []),
            )
            for oid, cname, state_str in order_rows
        ]

    def find_order(self, order_id: str) -> Optional[PharmacyOrder]:
        if not isinstance(order_id, str) or not order_id.strip():
            return None
        for order in self.read_orders():
            if order.id == order_id:
                return order
        return None

    def delete_order(self, order_id: str) -> None:
        self.initialize()
        with self._connect() as conn:
            conn.execute("DELETE FROM order_items WHERE order_id = ?", (order_id,))
            conn.execute("DELETE FROM pharmacy_orders WHERE id = ?", (order_id,))
            conn.commit()
