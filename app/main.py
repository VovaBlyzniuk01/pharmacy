"""Flask web adapter and Composition Root for Pharmacy MVC application."""
from __future__ import annotations

from pathlib import Path
from flask import Flask, jsonify, request, send_from_directory

from app.controller import OrderController, Result
from app.infrastructure import SqliteOrderStorageService
from app.view import OrderView

BASE_DIR = Path(__file__).resolve().parent.parent
STATIC_DIR = BASE_DIR / "static"


def create_app(db_path: str | Path = BASE_DIR / "data" / "pharmacy.db") -> Flask:
    app = Flask(__name__, static_folder=str(STATIC_DIR), static_url_path="")

    # Composition Root (DIP constructor injection)
    storage = SqliteOrderStorageService(db_path=db_path)
    storage.initialize()
    controller = OrderController(storage=storage)
    view = OrderView()

    def respond(result: Result):
        if result.status == 204:
            return "", 204
        return jsonify(view.render(result)), result.status

    @app.get("/")
    def index():
        return send_from_directory(app.static_folder, "index.html")

    @app.get("/api/orders")
    def list_orders():
        return respond(controller.list_orders())

    @app.get("/api/orders/<order_id>")
    def get_order(order_id: str):
        return respond(controller.get_order(order_id))

    @app.post("/api/orders")
    def create_order():
        payload = request.get_json(silent=True)
        if payload is None:
            return respond(Result(400, "VALIDATION_ERROR", "Некоректний JSON запиту"))
        return respond(controller.create_order(payload))

    @app.put("/api/orders/<order_id>")
    def replace_order(order_id: str):
        payload = request.get_json(silent=True)
        if payload is None:
            return respond(Result(400, "VALIDATION_ERROR", "Некоректний JSON запиту"))
        return respond(controller.replace_order(order_id, payload))

    @app.delete("/api/orders/<order_id>")
    def delete_order(order_id: str):
        return respond(controller.delete_order(order_id))

    return app


if __name__ == "__main__":
    flask_app = create_app()
    print("Запуск вебсервера Аптечна мережа (pharmacy) на http://127.0.0.1:8080 ...")
    flask_app.run(host="127.0.0.1", port=8080, debug=False)
