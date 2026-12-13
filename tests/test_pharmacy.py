"""Automated tests for Pharmacy Python port (Model, DIP, SQLite, Flask REST)."""
from __future__ import annotations

from typing import Dict, List, Optional
import pytest

from app.infrastructure import SqliteOrderStorageService
from app.main import create_app
from app.model import (
    Customer,
    OrderItem,
    OrderState,
    Pharmacist,
    PharmacyOrder,
    Provisor,
)


class FakeOrderStorageService:
    """In-memory fake implementation of IOrderStorageService for DIP testing."""

    def __init__(self) -> None:
        self._orders: Dict[str, PharmacyOrder] = {}

    def initialize(self) -> None:
        pass

    def reset_demonstration_data(self) -> None:
        self._orders.clear()

    def save_order(self, order: PharmacyOrder) -> None:
        self._orders[order.id] = order

    def replace_order(self, order: PharmacyOrder) -> None:
        self._orders[order.id] = order

    def read_orders(self) -> List[PharmacyOrder]:
        return list(self._orders.values())

    def find_order(self, order_id: str) -> Optional[PharmacyOrder]:
        return self._orders.get(order_id)

    def delete_order(self, order_id: str) -> None:
        self._orders.pop(order_id, None)


def test_participant_hierarchy():
    assert Customer("Близнюк Володимир").get_role() == "Покупець"
    assert Pharmacist("Іваненко Олена").get_role() == "Фармацевт"
    assert Provisor("Петренко Тарас").get_role() == "Провізор"


def test_order_item_validation_rules():
    with pytest.raises(ValueError, match="R1"):
        OrderItem(id="", order_id="order001", medication_name="Дуфалак", prescription_required=True)
    with pytest.raises(ValueError, match="R2"):
        OrderItem(id="item1", order_id="", medication_name="Дуфалак", prescription_required=True)
    with pytest.raises(ValueError, match="R5"):
        OrderItem(id="item1", order_id="order001", medication_name="", prescription_required=False)


def test_pharmacy_order_validation_rules():
    with pytest.raises(ValueError, match="R1"):
        PharmacyOrder(id="", customer_name="Володимир", state=OrderState.Draft, items=[])
    with pytest.raises(ValueError, match="R3"):
        PharmacyOrder(id="order001", customer_name="", state=OrderState.Draft, items=[])
    order = PharmacyOrder(id="order001", customer_name="Володимир", state=OrderState.Draft, items=[])
    with pytest.raises(ValueError, match="R6"):
        order.validate_for_create_or_replace()


def test_dip_with_fake_storage():
    storage = FakeOrderStorageService()
    item = OrderItem(id="i1", order_id="order001", medication_name="Дуфалак", prescription_required=True)
    order = PharmacyOrder(id="order001", customer_name="Близнюк В.", state=OrderState.Draft, items=[item])
    order.validate_for_create_or_replace()
    storage.save_order(order)
    assert len(storage.read_orders()) == 1
    assert storage.find_order("order001") is not None
    storage.delete_order("order001")
    assert storage.find_order("order001") is None


def test_sqlite_storage_crud(tmp_path):
    db_file = tmp_path / "test_pharmacy.db"
    storage = SqliteOrderStorageService(db_path=db_file)
    storage.initialize()
    item = OrderItem(id="i1", order_id="order001", medication_name="Вітамін D3", prescription_required=False)
    order = PharmacyOrder(id="order001", customer_name="Близнюк Володимир", state=OrderState.Confirmed, items=[item])
    storage.replace_order(order)
    loaded = storage.find_order("order001")
    assert loaded is not None
    assert loaded.customer_name == "Близнюк Володимир"
    assert len(loaded.items) == 1
    storage.delete_order("order001")
    assert storage.read_orders() == []


def test_flask_rest_routes_end_to_end(tmp_path):
    app = create_app(db_path=tmp_path / "web_pharmacy.db")
    client = app.test_client()

    # 1. GET empty list -> 200
    r_list = client.get("/api/orders")
    assert r_list.status_code == 200
    assert r_list.get_json()["data"] == []

    # 2. POST valid -> 201
    r_create = client.post("/api/orders", json={
        "id": "order001",
        "customerName": "Близнюк Володимир",
        "state": "Draft",
        "items": [{"id": "i1", "medicationName": "Дуфалак", "prescriptionRequired": True}],
    })
    assert r_create.status_code == 201
    assert r_create.get_json()["data"]["id"] == "order001"

    # 3. POST duplicate -> 409
    r_dup = client.post("/api/orders", json={
        "id": "order001",
        "customerName": "Близнюк Володимир",
        "state": "Draft",
        "items": [{"id": "i1", "medicationName": "Дуфалак", "prescriptionRequired": True}],
    })
    assert r_dup.status_code == 409

    # 4. PUT update -> 200
    r_put = client.put("/api/orders/order001", json={
        "id": "order001",
        "customerName": "Близнюк Володимир",
        "state": "Confirmed",
        "items": [{"id": "i1", "medicationName": "Дуфалак та Вітамін D3", "prescriptionRequired": False}],
    })
    assert r_put.status_code == 200
    assert r_put.get_json()["data"]["state"] == "Confirmed"

    # 5. PUT invalid -> 400
    r_bad = client.put("/api/orders/order001", json={
        "id": "order002",
        "customerName": "Близнюк Володимир",
        "state": "Draft",
        "items": [{"id": "i1", "medicationName": "Дуфалак", "prescriptionRequired": False}],
    })
    assert r_bad.status_code == 400

    # 6. DELETE -> 204
    r_del = client.delete("/api/orders/order001")
    assert r_del.status_code == 204

    # 7. GET missing -> 404
    r_missing = client.get("/api/orders/order001")
    assert r_missing.status_code == 404
