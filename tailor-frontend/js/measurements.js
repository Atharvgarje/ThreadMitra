console.log("measurements.js loaded");

const $ = id => document.getElementById(id);

async function loadMeasurements() {
    try {
        const data = await get("/api/measurements");
        const table = $("mTable");
        table.innerHTML = "";

        data.forEach(m => {
            table.innerHTML += `
                <tr>
                    <td>${m.id}</td>
                    <td>${m.itemType}</td>
                    <td><pre>${m.fieldsJson}</pre></td>
                    <td>
                        <button class="btn small" onclick="editMeasurement(${m.id})">Edit</button>
                        <button class="btn small danger" onclick="deleteMeasurement(${m.id})">Delete</button>
                    </td>
                </tr>
            `;
        });

    } catch (e) {
        alert("Failed to load measurements");
        console.error(e);
    }
}

function previewJson() {
    try {
        const jsonText = $("mJson").value.trim();
        const parsed = JSON.parse(jsonText);

        $("previewCard").style.display = "block";
        $("previewJson").textContent = JSON.stringify(parsed, null, 2);

    } catch (e) {
        alert("Invalid JSON!");
    }
}

async function saveMeasurement() {
    const id = $("mId").value.trim();
    const itemType = $("mItemType").value.trim();
    const jsonText = $("mJson").value.trim();

    if (!itemType) return alert("Item type required");

    let parsed;
    try {
        parsed = JSON.parse(jsonText);
    } catch {
        return alert("Invalid JSON format");
    }

    const payload = {
        itemType,
        fieldsJson: JSON.stringify(parsed)
    };

    try {
        if (id) {
            await put(`/api/measurements/${id}`, payload);
        } else {
            await post("/api/measurements", payload);
        }

        alert("Saved successfully");
        resetForm();
        loadMeasurements();

    } catch (e) {
        alert("Save failed");
        console.error(e);
    }
}

async function editMeasurement(id) {
    try {
        const m = await get(`/api/measurements/${id}`);

        $("mId").value = m.id;
        $("mItemType").value = m.itemType;
        $("mJson").value = m.fieldsJson;

        previewJson();

    } catch (e) {
        alert("Failed to load measurement");
    }
}

async function deleteMeasurement(id) {
    if (!confirm("Delete this measurement?")) return;

    try {
        await del(`/api/measurements/${id}`);
        loadMeasurements();

    } catch (e) {
        alert("Delete failed");
    }
}

function resetForm() {
    $("mId").value = "";
    $("mItemType").value = "";
    $("mJson").value = "";
    $("previewCard").style.display = "none";
}

window.onload = loadMeasurements;
