const BASE_URL = (window.location.origin && window.location.origin !== "null" && window.location.protocol.startsWith("http"))
    ? window.location.origin
    : "http://localhost:8080";

document.addEventListener("DOMContentLoaded", initialize);

function initialize() {
    const signupForm = document.getElementById("signupForm");
    if (signupForm) {
        signupForm.addEventListener("submit", handleSignup);
    }
}

async function handleSignup(event) {
    event.preventDefault();
    const user = getUserData();

    if (!checkPassword(user.password, user.confirmPassword)) {
        alert("Passwords do not match.");
        return;
    }

    await signupUser(user);
}

function getUserData() {
    return {
        name: document.getElementById("name").value.trim(),
        email: document.getElementById("email").value.trim(),
        phoneNumber: document.getElementById("phoneNumber").value.trim(),
        gender: document.getElementById("gender").value,
        password: document.getElementById("password").value,
        confirmPassword: document.getElementById("confirmPassword").value
    };
}

function checkPassword(password, confirmPassword) {
    return password === confirmPassword;
}

async function signupUser(user) {
    const signupData = {
        name: user.name,
        email: user.email,
        phoneNumber: user.phoneNumber,
        gender: user.gender,
        password: user.password
    };

    try {
        const response = await fetch(`${BASE_URL}/auth/signup`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(signupData)
        });

        const message = await response.text();

        if (response.ok) {
            alert(message);
            window.location.href = "login.html";
        } else {
            alert(message);
        }
    } catch (error) {
        console.error(error);
        alert("Unable to connect to backend server.");
    }
}
