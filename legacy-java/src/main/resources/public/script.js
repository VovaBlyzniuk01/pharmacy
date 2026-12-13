const ordersElement = document.querySelector("#orders");
const form = document.querySelector("#order-form");
const itemsElement = document.querySelector("#items");
const messageElement = document.querySelector("#form-message");

function itemRow(item = {}) {
    const row = document.createElement("div");
    row.className = "item-row";
    row.innerHTML = `
        <label>ID позиції<input class="item-id" required value="${item.id || ""}"></label>
        <label>Назва ліків<input class="item-name" required maxlength="100" value="${item.medicationName || ""}"></label>
        <label><input class="item-prescription" type="checkbox" ${item.prescriptionRequired ? "checked" : ""}> Рецепт</label>
        <button type="button" class="danger remove-item">Видалити</button>`;
    row.querySelector(".remove-item").addEventListener("click", () => row.remove());
    return row;
}

function resetForm() {
    form.reset();
    document.querySelector("#form-mode").value = "create";
    itemsElement.replaceChildren(itemRow());
    messageElement.textContent = "";
}

function payload() {
    const items = [...itemsElement.querySelectorAll(".item-row")].map(row => ({
        id: row.querySelector(".item-id").value,
        medicationName: row.querySelector(".item-name").value,
        prescriptionRequired: row.querySelector(".item-prescription").checked
    }));
    return {
        id: document.querySelector("#order-id").value,
        customerName: document.querySelector("#customer-name").value,
        state: document.querySelector("#order-state").value,
        items
    };
}

async function request(url, options = {}) {
    const response = await fetch(url, options);
    const body = await response.json();
    if (!response.ok) {
        throw new Error(body.error || "Помилка запиту");
    }
    return body;
}

function renderOrders(body) {
    const orders = body.data || [];
    if (!orders.length) {
        ordersElement.innerHTML = '<p class="empty-state">Замовлень ще немає.</p>';
        return;
    }
    ordersElement.replaceChildren();
    orders.forEach(order => {
        const card = document.createElement("article");
        card.className = "order-card";
        const items = order.items.map(item =>
            `<li>${item.medicationName} — рецепт: ${item.prescriptionRequired ? "так" : "ні"}</li>`
        ).join("");
        card.innerHTML = `
            <h3>${order.id}</h3>
            <p><strong>Покупець:</strong> ${order.customerName}</p>
            <p><strong>Стан:</strong> ${order.state}</p>
            <ul class="items-list">${items}</ul>
            <div class="order-actions">
                <button type="button" class="secondary edit-order">Редагувати</button>
                <button type="button" class="danger delete-order">Видалити</button>
            </div>`;
        card.querySelector(".edit-order").addEventListener("click", () => editOrder(order));
        card.querySelector(".delete-order").addEventListener("click", () => deleteOrder(order.id));
        ordersElement.appendChild(card);
    });
}

async function loadOrders() {
    try {
        renderOrders(await request("/api/orders"));
    } catch (error) {
        messageElement.textContent = error.message;
    }
}

function editOrder(order) {
    document.querySelector("#form-mode").value = "edit";
    document.querySelector("#order-id").value = order.id;
    document.querySelector("#customer-name").value = order.customerName;
    document.querySelector("#order-state").value = order.state;
    itemsElement.replaceChildren(...order.items.map(item => itemRow(item)));
    window.scrollTo({ top: 0, behavior: "smooth" });
}

async function deleteOrder(id) {
    if (!window.confirm(`Видалити замовлення ${id}?`)) return;
    try {
        const response = await fetch(`/api/orders/${encodeURIComponent(id)}`, { method: "DELETE" });
        if (!response.ok) {
            const body = await response.json();
            throw new Error(body.error || "Не вдалося видалити замовлення");
        }
        await loadOrders();
    } catch (error) {
        messageElement.textContent = error.message;
    }
}

form.addEventListener("submit", async event => {
    event.preventDefault();
    const mode = document.querySelector("#form-mode").value;
    const id = document.querySelector("#order-id").value;
    const options = {
        method: mode === "edit" ? "PUT" : "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload())
    };
    try {
        await request(mode === "edit" ? `/api/orders/${encodeURIComponent(id)}` : "/api/orders", options);
        resetForm();
        await loadOrders();
    } catch (error) {
        messageElement.textContent = error.message;
    }
});

document.querySelector("#add-item").addEventListener("click", () => itemsElement.appendChild(itemRow()));
document.querySelector("#reset-form").addEventListener("click", resetForm);
document.querySelector("#refresh-orders").addEventListener("click", loadOrders);

resetForm();
loadOrders();
