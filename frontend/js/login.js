const API_BASE_URL = window.location.port === "8080" ? "" : "http://localhost:8080";
const LOGIN_ENDPOINT = `${API_BASE_URL}/api/users/login`;
// Target page to redirect to after a successful login
const INVENTORY_REDIRECT_URL = "./inventory_system.html";

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

const formEl = document.getElementById("login_form");
const statusEl = document.getElementById("form_status");
const loginBtn = document.getElementById("login_btn");
const loginBtnLabel = loginBtn.querySelector(".btn_label");
const passwordInput = document.getElementById("pass");
const togglePasswordBtn = document.getElementById("toggle_password");

const fieldMap = {
    email: {
        input: document.getElementById("email_id"),
        error: document.getElementById("error_email"),
    },
    passwordHash: {
        input: document.getElementById("pass"),
        error: document.getElementById("error_passwordHash"),
    },
};

function showStatus(message, type) {
    statusEl.textContent = message;
    statusEl.className = `form_status ${type === "success" ? "status_success" : "status_error"}`;
    statusEl.hidden = false;
}

function clearStatus() {
    statusEl.textContent = "";
    statusEl.className = "form_status";
    statusEl.hidden = true;
}

function setFieldError(fieldName, message) {
    const entry = fieldMap[fieldName];
    if (!entry) return;
    entry.error.textContent = message;
    entry.input.classList.toggle("input_invalid", Boolean(message));
}

function clearAllFieldErrors() {
    Object.keys(fieldMap).forEach((key) => setFieldError(key, ""));
}

function setLoading(isLoading) {
    loginBtn.disabled = isLoading;
    loginBtnLabel.textContent = isLoading ? "Signing In..." : "SIGN IN";
}

function validatePayload(payload) {
    const errors = {};

    if (!payload.email) {
        errors.email = "Email field is required.";
    } else if (payload.email.length < 2 || payload.email.length > 120 || !EMAIL_PATTERN.test(payload.email)) {
        errors.email = "Please enter a valid email address (2-120 characters).";
    }

    if (!payload.passwordHash) {
        errors.passwordHash = "Password field is required.";
    }

    return errors;
}

function applyFieldErrors(errors) {
    Object.entries(errors).forEach(([field, message]) => {
        setFieldError(field, message);
    });
}

togglePasswordBtn.addEventListener("click", () => {
    const isHidden = passwordInput.type === "password";
    passwordInput.type = isHidden ? "text" : "password";
    togglePasswordBtn.textContent = isHidden ? "Hide" : "Show";
    togglePasswordBtn.setAttribute("aria-label", isHidden ? "Hide password" : "Show password");
    togglePasswordBtn.setAttribute("aria-pressed", String(isHidden));
});

Object.entries(fieldMap).forEach(([fieldName, { input }]) => {
    input.addEventListener("input", () => {
        setFieldError(fieldName, "");
    });
});

formEl.addEventListener("reset", () => {
    clearAllFieldErrors();
    clearStatus();
    passwordInput.type = "password";
    togglePasswordBtn.textContent = "Show";
    togglePasswordBtn.setAttribute("aria-label", "Show password");
    togglePasswordBtn.setAttribute("aria-pressed", "false");
});

formEl.addEventListener("submit", async (event) => {
    event.preventDefault();
    clearAllFieldErrors();
    clearStatus();

    const payload = {
        email: fieldMap.email.input.value.trim(),
        passwordHash: fieldMap.passwordHash.input.value,
    };

    const clientErrors = validatePayload(payload);
    if (Object.keys(clientErrors).length > 0) {
        applyFieldErrors(clientErrors);
        showStatus("Please fix the highlighted fields before submitting.", "error");
        return;
    }

    setLoading(true);

    try {
        const response = await fetch(LOGIN_ENDPOINT, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
            },
            body: JSON.stringify(payload),
        });

        const data = await response.json().catch(() => null);

        if (!response.ok) {
            if (data?.fieldError && typeof data.fieldError === "object") {
                applyFieldErrors(data.fieldError);
            }
            const errorMessage = data?.message || `Sign in failed (status ${response.status}).`;
            showStatus(errorMessage, "error");
            return;
        }

        localStorage.setItem("loggedInUser", JSON.stringify(data));
        // Redirect immediately to the inventory system page once login succeeds
        window.location.href = INVENTORY_REDIRECT_URL;
    } catch (error) {
        showStatus(
            "Unable to reach the server. Make sure the backend service is running on port 8080.",
            "error"
        );
        console.error("Login request failed:", error);
    } finally {
        setLoading(false);
    }
});
