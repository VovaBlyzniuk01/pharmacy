"""Domain model for Pharmacy (Аптечна мережа) with validation rules R1-R6 and DIP."""
from __future__ import annotations

from abc import ABC, abstractmethod
from dataclasses import dataclass, field
from enum import Enum
from typing import List, Optional, Protocol


class OrderState(str, Enum):
    Draft = "Draft"
    AwaitingPrescriptionVerification = "AwaitingPrescriptionVerification"
    Confirmed = "Confirmed"
    ReadyForPickup = "ReadyForPickup"
    Completed = "Completed"
    Cancelled = "Cancelled"


class PharmacyParticipant(ABC):
    def __init__(self, name: str) -> None:
        if not isinstance(name, str) or not name.strip():
            raise ValueError("R3: Ім'я учасника є обов'язковим")
        self._name = name.strip()

    @property
    def name(self) -> str:
        return self._name

    @abstractmethod
    def get_role(self) -> str:
        ...


class Customer(PharmacyParticipant):
    def get_role(self) -> str:
        return "Покупець"


class Pharmacist(PharmacyParticipant):
    def get_role(self) -> str:
        return "Фармацевт"


class Provisor(PharmacyParticipant):
    def get_role(self) -> str:
        return "Провізор"


class IMedicationReservation(Protocol):
    def reserve(self, order_id: str) -> bool:
        ...


class EPrescriptionVerificationService:
    def verify_prescription(self, item: OrderItem) -> bool:
        return bool(item.medication_name and item.id)


@dataclass
class MedicationReminder:
    order_id: str
    message: str


@dataclass(frozen=True)
class OrderItem:
    id: str
    order_id: str
    medication_name: str
    prescription_required: bool

    def __post_init__(self) -> None:
        self.validate_id(self.id)
        self.validate_order_id(self.order_id)
        self.validate_medication_name(self.medication_name)

    @staticmethod
    def validate_id(item_id: str) -> None:
        if not isinstance(item_id, str) or not item_id.strip():
            raise ValueError("R1: ID позиції є обов'язковим")

    @staticmethod
    def validate_order_id(order_id: str) -> None:
        if not isinstance(order_id, str) or not order_id.strip():
            raise ValueError("R2: ID замовлення позиції є обов'язковим")

    @staticmethod
    def validate_medication_name(medication_name: str) -> None:
        if not isinstance(medication_name, str) or not medication_name.strip() or len(medication_name) > 100:
            raise ValueError("R5: Назва ліків має містити від 1 до 100 символів")

    def to_dict(self) -> dict:
        return {
            "id": self.id,
            "orderId": self.order_id,
            "medicationName": self.medication_name,
            "prescriptionRequired": self.prescription_required,
        }


class IOrderStorageService(Protocol):
    def initialize(self) -> None:
        ...

    def reset_demonstration_data(self) -> None:
        ...

    def save_order(self, order: PharmacyOrder) -> None:
        ...

    def read_orders(self) -> List[PharmacyOrder]:
        ...

    def find_order(self, order_id: str) -> Optional[PharmacyOrder]:
        ...

    def replace_order(self, order: PharmacyOrder) -> None:
        ...

    def delete_order(self, order_id: str) -> None:
        ...


@dataclass
class PharmacyOrder:
    id: str
    customer_name: str
    state: OrderState
    items: List[OrderItem] = field(default_factory=list)

    def __post_init__(self) -> None:
        self.validate_id(self.id)
        self.validate_customer_name(self.customer_name)
        self.validate_state(self.state)

    @staticmethod
    def validate_id(order_id: str) -> None:
        if not isinstance(order_id, str) or not order_id.strip():
            raise ValueError("R1: ID замовлення є обов'язковим")

    @staticmethod
    def validate_customer_name(customer_name: str) -> None:
        if not isinstance(customer_name, str) or not customer_name.strip():
            raise ValueError("R3: Ім'я покупця є обов'язковим")

    @staticmethod
    def validate_state(state: OrderState) -> None:
        if not isinstance(state, OrderState):
            raise ValueError("R4: Неприпустимий стан замовлення")

    def validate_for_create_or_replace(self) -> None:
        self.validate_id(self.id)
        self.validate_customer_name(self.customer_name)
        self.validate_state(self.state)
        if not self.items:
            raise ValueError("R6: Замовлення повинно містити хоча б одну позицію")
        for item in self.items:
            if item.order_id != self.id:
                raise ValueError("R2: ID замовлення позиції не збігається з ID замовлення")

    def to_dict(self) -> dict:
        return {
            "id": self.id,
            "customerName": self.customer_name,
            "state": self.state.value,
            "items": [item.to_dict() for item in self.items],
        }
