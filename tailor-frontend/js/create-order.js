/* create-order.js
   Responsibilities:
   - load customers / measurements / workers to dropdowns
   - preview selected measurement JSON
   - live calculation of balance
   - create order via POST /api/orders
*/

console.log("create-order.js loaded");

const $ = id => document.getElementById(id);

async function initCreateOrderPage() {
  await Promise.all([loadCustomers(), loadMeasurements(), loadWorkers()]);
  attachEventListeners();
  recalcSummary();
}

function attachEventListeners() {
  $("price").addEventListener("input", recalcSummary);
  $("advance").addEventListener("input", recalcSummary);
  $("itemType").addEventListener("input", recalcSummary);
  $("deliveryDate").addEventListener("change", recalcSummary);
  $("urgent").addEventListener("change", recalcSummary);
  $("selMeasurement").addEventListener("change", onMeasurementChange);
  // FIXED: removed non-existing function onCustomerChange
  $("selCustomer").addEventListener("change", recalcSummary);
  $("selWorker").addEventListener("change", recalcSummary);
}

async function loadCustomers() {
  try {
    const data = await get("/api/customers");
    const sel = $("selCustomer");
    sel.innerHTML = `<option value="">-- Select customer --</option>`;
    data.forEach(c => {
      sel.innerHTML += `<option value="${c.id}">${c.name} — ${c.phone}</option>`;
    });
  } catch (e) { 
    console.error("loadCustomers", e); 
    alert("Failed to load customers"); 
  }
}

async function loadMeasurements() {
  try {
    const data = await get("/api/measurements");
    const sel = $("selMeasurement");
    sel.innerHTML = `<option value="">-- Choose measurement (optional) --</option>`;
    data.forEach(m => {
      sel.innerHTML += `<option value="${m.id}" data-json='${escapeHtml(m.fieldsJson)}'>
        ${m.itemType} — #${m.id}
      </option>`;
    });
  } catch (e) { 
    console.error("loadMeasurements", e); 
    alert("Failed to load measurements"); 
  }
}

async function loadWorkers() {
  try {
    const data = await get("/api/workers");
    const sel = $("selWorker");
    sel.innerHTML = `<option value="">No worker assigned</option>`;
    data.forEach(w => {
      sel.innerHTML += `<option value="${w.id}">${w.name} — ${w.role}</option>`;
    });
  } catch (e) { 
    console.error("loadWorkers", e);
  }
}

function onMeasurementChange() {
  const sel = $("selMeasurement");
  const idx = sel.selectedIndex;

  if (idx <= 0) {
    $("measurementPreviewCard").style.display = "none";
    $("measurementPreview").textContent = "";
    return;
  }

  const json = sel.options[idx].getAttribute("data-json") || "{}";

  try {
    const parsed = JSON.parse(unescapeHtml(json));
    $("measurementPreviewCard").style.display = "block";
    $("measurementPreview").textContent = JSON.stringify(parsed, null, 2);
  } catch (e) {
    $("measurementPreviewCard").style.display = "block";
    $("measurementPreview").textContent = json;
  }
}

// helpers to safely handle JSON inside HTML attributes
function escapeHtml(str) {
  return String(str)
    .replace(/&/g,'&amp;')
    .replace(/</g,'&lt;')
    .replace(/>/g,'&gt;')
    .replace(/"/g,'&quot;');
}

function unescapeHtml(str) {
  return String(str)
    .replace(/&amp;/g,'&')
    .replace(/&lt;/g,'<')
    .replace(/&gt;/g,'>')
    .replace(/&quot;/g,'"');
}

function recalcSummary() {
  const cust = $("selCustomer").selectedOptions[0]?.text || "—";
  $("sumCustomer").textContent = cust;
  $("sumItem").textContent = $("itemType").value || "—";
  $("sumDelivery").textContent = $("deliveryDate").value || "—";

  const price = Number($("price").value || 0);
  const advance = Number($("advance").value || 0);
  const balance = Math.max(0, price - advance);

  $("sumPrice").textContent = price.toFixed(2);
  $("sumAdvance").textContent = advance.toFixed(2);
  $("sumBalance").textContent = balance.toFixed(2);
  $("sumUrgent").textContent = $("urgent").checked ? "Yes" : "No";
}

async function createOrder() {
  const customerId = $("selCustomer").value;
  const measurementId = $("selMeasurement").value || null;
  const itemType = $("itemType").value.trim();
  const deliveryDate = $("deliveryDate").value || null;
  const price = Number($("price").value || 0);
  const advance = Number($("advance").value || 0);
  const urgent = $("urgent").checked;
  const workerId = $("selWorker").value || null;

  if (!customerId) return alert("Select a customer");
  if (!itemType) return alert("Add item type");
  if (price <= 0) return alert("Set valid price");
  if (advance < 0 || advance > price) return alert("Advance must be between 0 and price");

  const payload = {
    customerId: Number(customerId),
    measurementId: measurementId ? Number(measurementId) : null,
    itemType,
    price,
    advance,
    deliveryDate,
    urgent
  };

  try {
    const created = await post("/api/orders", payload);

    if (workerId) {
      await put(`/api/orders/assign/${created.id}`, { workerId: Number(workerId) });
    }

    alert("Order created #" + created.id);
    resetOrderForm();

    window.location.href = "orders.html";

  } catch (e) {
    console.error("createOrder", e);
    alert("Failed to create order.");
  }
}

function resetOrderForm() {
  $("selCustomer").value = "";
  $("selMeasurement").value = "";
  $("itemType").value = "";
  $("deliveryDate").value = "";
  $("price").value = "";
  $("advance").value = "";
  $("urgent").checked = false;
  $("selWorker").value = "";
  $("measurementPreviewCard").style.display = "none";
  recalcSummary();
}

async function previewAndCreate() {
  recalcSummary();
  const ok = confirm(
    `Create order?\nCustomer: ${$("selCustomer").selectedOptions[0]?.text}\nItem: ${$("itemType").value}\nPrice: ${$("price").value}\nAdvance: ${$("advance").value}`
  );
  if (ok) await createOrder();
}

window.addEventListener("DOMContentLoaded", initCreateOrderPage);
