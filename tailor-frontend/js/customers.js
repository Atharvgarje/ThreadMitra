console.log("customers.js loaded");

let editingId = null;

async function loadCustomers() {
    const customers = await get("/api/customers");
    const table = document.getElementById("customerTable");

    table.innerHTML = "";

    customers.forEach(c => {
        table.innerHTML += `
            <tr>
                <td>${c.id}</td>
                <td>${c.name}</td>
                <td>${c.phone}</td>
                <td>${c.address}</td>
                <td>
                    <button class="btn small" onclick="startEditCustomer(${c.id})">Edit</button>
                    <button class="btn small danger" onclick="deleteCustomer(${c.id})">Delete</button>
                </td>
            </tr>
        `;
    });
}

async function saveOrAddCustomer() {
    const name = document.getElementById("cname").value.trim();
    const phone = document.getElementById("cphone").value.trim();
    const address = document.getElementById("caddress").value.trim();

    if (!name || !phone || !address) {
        alert("All fields required");
        return;
    }

    if (editingId) {
        await put(`/api/customers/${editingId}`, { name, phone, address });
        editingId = null;
        document.querySelector(".btn").textContent = "Add Customer";
    } else {
        await post("/api/customers", { name, phone, address });
    }

    document.getElementById("cname").value = "";
    document.getElementById("cphone").value = "";
    document.getElementById("caddress").value = "";

    loadCustomers();
}

async function startEditCustomer(id) {
    const c = await get(`/api/customers/${id}`);

    document.getElementById("cname").value = c.name;
    document.getElementById("cphone").value = c.phone;
    document.getElementById("caddress").value = c.address;

    editingId = id;
    document.querySelector(".btn").textContent = "Save Changes";
}

async function deleteCustomer(id) {
    if (!confirm("Are you sure?")) return;

    await fetch(`http://localhost:8080/api/customers/${id}`, { method: "DELETE" });
    loadCustomers();
}

window.onload = loadCustomers;
