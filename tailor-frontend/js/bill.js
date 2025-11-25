console.log("bill.js loaded");

const $ = id => document.getElementById(id);
let lastBill = null;

/* -------------------- LOAD ORDER -------------------- */

async function loadOrder() {
    const id = Number($("orderId").value);
    if (!id) return alert("Enter order id");

    try {
        const order = await get(`/api/orders/${id}`);
        populateInvoice(order);

        // Try to fetch existing bill
        try {
            const bill = await get(`/api/bills/order/${id}`);
            lastBill = bill;
            $("billNumber").textContent = bill.billNumber;
            $("billDate").textContent = bill.createdAt;
        } catch (err) {
            lastBill = null;
            $("billNumber").textContent = "";
            $("billDate").textContent = "";
        }

        $("invoiceContainer").style.display = "block";

    } catch (e) {
        console.error(e);
        alert("Order not found");
    }
}

/* -------------------- POPULATE BILL VIEW -------------------- */

function populateInvoice(order) {
    $("orderIdView").textContent = order.id;
    $("itemType").textContent = order.itemType;
    $("delivery").textContent = order.deliveryDate || "-";
    $("custName").textContent = order.customer?.name || "-";
    $("custPhone").textContent = order.customer?.phone || "-";
    $("custAddress").textContent = order.customer?.address || "-";

    $("priceCell").textContent = order.price?.toFixed(2) || "0.00";
    $("advanceCell").textContent = order.advance?.toFixed(2) || "0.00";

    $("balanceCell").textContent = ((order.price || 0) - (order.advance || 0)).toFixed(2);

    $("orderId").value = order.id;
}

/* -------------------- CREATE BILL -------------------- */

async function createBill() {
    const orderId = Number($("orderId").value);
    if (!orderId) return alert("Enter order id");

    try {
        const bill = await post(`/api/bills/${orderId}`, {});
        lastBill = bill;

        $("billNumber").textContent = bill.billNumber;
        $("billDate").textContent = bill.createdAt;

        alert("Bill created: " + bill.billNumber);

    } catch (e) {
        console.error(e);
        alert("Failed to create bill. Check server logs.");
    }
}

/* -------------------- DOWNLOAD PDF -------------------- */

async function fetchPdf() {
    if (!lastBill) return alert("No bill created/loaded. Generate bill first.");

    try {
        const id = lastBill.id;

        const res = await fetch(`http://localhost:8080/api/bills/${id}/pdf`);
        if (!res.ok) throw new Error("PDF failed");

        const blob = await res.blob();
        const url = URL.createObjectURL(blob);

        const a = document.createElement("a");
        a.href = url;
        a.download = `${lastBill.billNumber}.pdf`;
        document.body.appendChild(a);
        a.click();
        a.remove();
        URL.revokeObjectURL(url);

    } catch (e) {
        console.error(e);
        alert("Failed to download PDF");
    }
}
