"""Controller layer for Pharmacy MVC (no Flask dependency)."""
from __future__ import annotations

from dataclasses import dataclass
from typing import Any, Dict, List

from app.model import IOrderStorageService, OrderItem, OrderState, PharmacyOrder


@dataclass(frozen=True)
class Result:
    status: int
    code: str | None
    body: Any


class OrderController:
    def __init__(self, storage: IOrderStorageService) -> None:
        self._storage = storage

    def list_orders(self) -> Result:
        try:
            orders = [o.to_dict() for o in self._storage.read_orders()]
            return Result(200, None, orders)
        except Exception as exc:
            return Result(500, "STORAGE_ERROR", str(exc))

    def get_order(self, order_id: str) -> Result:
        if not isinstance(order_id, str) or not order_id.strip():
            return Result(400, "VALIDATION_ERROR", "R1: ID замовлення є обов'язковим")
        try:
            found = self._storage.find_order(order_id)
            if found is None:
                return Result(404, "NOT_FOUND", "R2: Замовлення не знайдено")
            return Result(200, None, found.to_dict())
        except Exception as exc:
            return Result(500, "STORAGE_ERROR", str(exc))

    def create_order(self, payload: Dict[str, Any] | None) -> Result:
        try:
            order = self._order_from_payload(payload)
            if self._storage.find_order(order.id) is not None:
                return Result(409, "CONFLICT", "Замовлення з таким ID вже існує")
            order.validate_for_create_or_replace()
            self._storage.replace_order(order)
            saved = self._storage.find_order(order.id) or order
            return Result(201, None, saved.to_dict())
        except ValueError as exc:
            return Result(400, "VALIDATION_ERROR", str(exc))
        except Exception as exc:
            return Result(500, "STORAGE_ERROR", str(exc))

    def replace_order(self, order_id: str, payload: Dict[str, Any] | None) -> Result:
        if not isinstance(order_id, str) or not order_id.strip():
            return Result(400, "VALIDATION_ERROR", "R1: ID замовлення є обов'язковим")
        try:
            if self._storage.find_order(order_id) is None:
                return Result(404, "NOT_FOUND", "R2: Замовлення не знайдено")
            order = self._order_from_payload(payload)
            if order.id != order_id:
                return Result(400, "VALIDATION_ERROR", "R1: ID у маршруті й тіло запиту повинні збігатися")
            order.validate_for_create_or_replace()
            self._storage.replace_order(order)
            saved = self._storage.find_order(order_id) or order
            return Result(200, None, saved.to_dict())
        except ValueError as exc:
            return Result(400, "VALIDATION_ERROR", str(exc))
        except Exception as exc:
            return Result(500, "STORAGE_ERROR", str(exc))

    def delete_order(self, order_id: str) -> Result:
        if not isinstance(order_id, str) or not order_id.strip():
            return Result(400, "VALIDATION_ERROR", "R1: ID замовлення є обов'язковим")
        try:
            if self._storage.find_order(order_id) is None:
                return Result(404, "NOT_FOUND", "R2: Замовлення не знайдено")
            self._storage.delete_order(order_id)
            return Result(204, None, None)
        except ValueError as exc:
            return Result(400, "VALIDATION_ERROR", str(exc))
        except Exception as exc:
            return Result(500, "STORAGE_ERROR", str(exc))

    @staticmethod
    def _order_from_payload(payload: Dict[str, Any] | None) -> PharmacyOrder:
        if not isinstance(payload, dict):
            raise ValueError("Тіло запиту є обов'язковим")
        order_id = str(payload.get("id", "") or "")
        customer_name = str(payload.get("customerName", "") or "")
        PharmacyOrder.validate_id(order_id)
        PharmacyOrder.validate_customer_name(customer_name)

        state_text = str(payload.get("state", "") or "")
        try:
            state = OrderState(state_text)
        except ValueError as exc:
            raise ValueError("R4: Неприпустимий стан замовлення") from exc

        raw_items = payload.get("items")
        if not isinstance(raw_items, list) or not raw_items:
            raise ValueError("R6: Замовлення повинно містити хоча б одну позицію")

        items: List[OrderItem] = []
        for raw in raw_items:
            if not isinstance(raw, dict):
                raise ValueError("Некоректний формат позиції замовлення")
            item_id = str(raw.get("id", "") or "")
            med_name = str(raw.get("medicationName", "") or "")
            prescription = bool(raw.get("prescriptionRequired", False))
            items.append(OrderItem(id=item_id, order_id=order_id, medication_name=med_name, prescription_required=prescription))

        return PharmacyOrder(id=order_id, customer_name=customer_name, state=state, items=items)
