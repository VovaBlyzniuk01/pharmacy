"""View layer for Pharmacy MVC (no Flask dependency)."""
from __future__ import annotations

from typing import Any, Dict


class OrderView:
    def render(self, result: Any) -> Dict[str, Any]:
        response: Dict[str, Any] = {}
        if result.code is not None:
            response["code"] = result.code
        if isinstance(result.body, str):
            response["error"] = result.body
        elif result.body is not None:
            response["data"] = result.body
        return response
