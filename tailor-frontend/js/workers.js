console.log("workers.js loaded");

let editingWorkerId = null;

async function loadWorkers() {
    const workers = await get("/api/workers");
    const table = document.getElementById("workerTable");

    table.innerHTML = "";
    workers.forEach(w => {
        table.innerHTML += `
            <tr>
                <td>${w.id}</td>
                <td>${w.name}</td>
                <td>${w.phone}</td>
                <td>${w.role}</td>
                <td>
                    <button class="btn small" onclick="startEditWorker(${w.id})">Edit</button>
                    <button class="btn small danger" onclick="deleteWorker(${w.id})">Delete</button>
                </td>
            </tr>
        `;
    });
}

async function saveOrAddWorker() {
    const name = document.getElementById("wname").value.trim();
    const phone = document.getElementById("wphone").value.trim();
    const role = document.getElementById("wrole").value.trim();

    if (!name || !phone || !role) {
        alert("Fill all fields");
        return;
    }

    if (editingWorkerId) {
        await put(`/api/workers/${editingWorkerId}`, {
            name, phone, role
        });
        editingWorkerId = null;
        document.querySelector(".btn").textContent = "Add Worker";
    } else {
        await post("/api/workers", { name, phone, role });
    }

    document.getElementById("wname").value = "";
    document.getElementById("wphone").value = "";
    document.getElementById("wrole").value = "";

    loadWorkers();
}

async function startEditWorker(id) {
    const w = await get(`/api/workers/${id}`);

    document.getElementById("wname").value = w.name;
    document.getElementById("wphone").value = w.phone;
    document.getElementById("wrole").value = w.role;

    editingWorkerId = id;
    document.querySelector(".btn").textContent = "Save Changes";
}

async function deleteWorker(id) {
    if (!confirm("Delete this worker?")) return;

    await fetch(`http://localhost:8080/api/workers/${id}`, {
        method: "DELETE"
    });

    loadWorkers();
}

window.onload = loadWorkers;
