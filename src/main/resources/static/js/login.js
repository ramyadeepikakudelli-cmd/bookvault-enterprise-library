const BASE_URL = (window.location.origin && window.location.origin !== "null" && window.location.protocol.startsWith("http"))
    ? window.location.origin
    : "http://localhost:8080";

document.addEventListener("DOMContentLoaded", initialize);

function initialize() {
    const loginForm = document.getElementById("loginForm");
    if (loginForm) {
        loginForm.addEventListener("submit", handleLogin);
    }
}

async function handleLogin(event) {
    event.preventDefault();
    const loginData = getLoginData();
    await loginUser(loginData);
}

function getLoginData() {
    return {
        email: document.getElementById("email").value.trim(),
        password: document.getElementById("password").value.trim()
    };
}

async function loginUser(loginData) {
    try {
        const response = await fetch(`${BASE_URL}/auth/login`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(loginData)
        });

        const token = await response.text();

        if (response.ok) {
            localStorage.setItem("token", token);
            alert("Login Successful!");
            window.location.href = "homepage.html";
        } else {
            alert(token);
        }
    } catch (error) {
        console.error(error);
        alert("Server Error: Unable to connect to backend server.");
    }
}
