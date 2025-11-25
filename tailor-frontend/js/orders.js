console.log("orders.js loaded");

let selectedOrderId = null;
let editOrderId = null;

/* ---------- LOAD ORDERS ---------- */

async function loadOrders() {
    const statusFilter = document.getElementById("statusFilter").value;

    let url = "/api/orders";
    if (statusFilter) url = `/api/orders/status/${statusFilter}`;

    try {
        const orders = await get(url);
        const table = document.getElementById("ordersTable");
        table.innerHTML = "";

        orders.forEach(o => {
            const balance = o.price - o.advance;

            table.innerHTML += `
                <tr>
                    <td>${o.id}</td>
                    <td>${o.customer?.name || "-"}</td>
                    <td>${o.itemType}</td>
                    <td>${o.price}</td>
                    <td>${o.advance}</td>
                    <td>${balance}</td>
                    <td>${o.workerName || (o.workerId ? o.workerId : "-")}</td>
                    <td><span class="status-badge ${o.status}">${o.status}</span></td>
                    <td>${o.deliveryDate || "-"}</td>

                    <td>
                        <button class="btn small" onclick="openStatusModal(${o.id}, '${o.status}')">Status</button>
                        <button class="btn small" onclick="openEditModal(${o.id})">Edit</button>
                        <button class="btn small danger" onclick="deleteOrder(${o.id})">Delete</button>
                    </td>
                </tr>
            `;
        });

    } catch (e) {
        console.error("loadOrders", e);
        alert("Failed to load orders");
    }
}


/* ---------- STATUS MODAL ---------- */

function openStatusModal(orderId, currentStatus) {
    selectedOrderId = orderId;
    document.getElementById("statusSelect").value = currentStatus;
    document.getElementById("statusModal").style.display = "flex";
}

function closeStatusModal() {
    document.getElementById("statusModal").style.display = "none";
}

async function confirmStatusUpdate() {
    const newStatus = document.getElementById("statusSelect").value;

    try {
        await put(`/api/orders/status/${selectedOrderId}`, { status: newStatus });
        closeStatusModal();
        loadOrders();
        alert("Status updated!");
    } catch (e) {
        console.error(e);
        alert("Failed to update status");
    }
}


/* ---------- EDIT ORDER MODAL (PRICE, ADVANCE, BALANCE, ITEM, DATE, URGENT) ---------- */

function openEditModal(orderId) {
    if (!orderId) {
        console.error("openEditModal called WITHOUT orderId");
        return;
    }

    editOrderId = orderId;

    get(`/api/orders/${orderId}`).then(o => {
        document.getElementById("editItemType").value = o.itemType || "";
        document.getElementById("editPrice").value = o.price || 0;
        document.getElementById("editAdvance").value = o.advance || 0;
        document.getElementById("editBalance").value = o.balance || (o.price - o.advance);
        document.getElementById("editDeliveryDate").value = o.deliveryDate || "";
        document.getElementById("editUrgent").checked = o.urgent;

        document.getElementById("editOrderModal").style.display = "flex";

        console.log("Editing order:", editOrderId);
    });
}

function closeEditModal() {
    document.getElementById("editOrderModal").style.display = "none";
}

function recalcEditBalance() {
    const price = Number(document.getElementById("editPrice").value || 0);
    const advance = Number(document.getElementById("editAdvance").value || 0);
    document.getElementById("editBalance").value = price - advance;
}

document.addEventListener("DOMContentLoaded", () => {
    const priceInput = document.getElementById("editPrice");
    const advInput = document.getElementById("editAdvance");

    if (priceInput && advInput) {
        priceInput.addEventListener("input", recalcEditBalance);
        advInput.addEventListener("input", recalcEditBalance);
    }
});

async function saveOrderEdits() {
    if (!editOrderId) {
        alert("Order ID missing. Cannot update.");
        return;
    }

    const payload = {
        itemType: document.getElementById("editItemType").value,
        price: Number(document.getElementById("editPrice").value),
        advance: Number(document.getElementById("editAdvance").value),
        deliveryDate: document.getElementById("editDeliveryDate").value,
        urgent: document.getElementById("editUrgent").checked
    };

    try {
        console.log("PUT → /api/orders/" + editOrderId, payload);
        await put(`/api/orders/${editOrderId}`, payload);

        closeEditModal();
        loadOrders();
        alert("Order updated!");
    } catch (e) {
        console.error("Update failed", e);
        alert("Could not update order.");
    }
}


/* ---------- DELETE ORDER ---------- */

async function deleteOrder(id) {
    if (!confirm("Delete this order?")) return;

    try {
        await del(`/api/orders/${id}`);
        loadOrders();
    } catch (e) {
        alert("Delete failed");
    }
}

window.onload = loadOrders;
