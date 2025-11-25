const BASE_URL = "http://localhost:8080";

async function get(path) {
    const res = await fetch(BASE_URL + path);
    return res.json();
}

async function post(path, body) {
    const res = await fetch(BASE_URL + path, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body)
    });
    return res.json();
}

async function put(path, body) {
    const res = await fetch(BASE_URL + path, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body)
    });

    // If server returns NO content (204 / empty), avoid .json() crash
    const text = await res.text();
    try {
        return text ? JSON.parse(text) : {};
    } catch (e) {
        return {};
    }
}

