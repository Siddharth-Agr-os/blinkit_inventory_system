const API_BASE_URL = window.location.port === "8080" ? "" : "http://localhost:8080";
const REGISTER_ENDPOINT = `${API_BASE_URL}/api/users/register`;

const PHONE_PATTERN = /^(\+\d{1,3}[\s-]?)?\d{10}$/;
const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

const formEl = document.getElementById("registration_form");
const statusEl = document.getElementById("form_status");
const submitBtn = document.getElementById("submit_btn");
const passwordInput = document.getElementById("pass");
const togglePasswordBtn = document.getElementById("toggle_password");

const fieldMap = {
    name: {
        input: document.getElementById("name"),
        error: document.getElementById("error_name"),
    },
    email: {
        input: document.getElementById("email_id"),
        error: document.getElementById("error_email"),
    },
    number: {
        input: document.getElementById("phone_n"),
        error: document.getElementById("error_number"),
    },
    passwordHash: {
        input: document.getElementById("pass"),
        error: document.getElementById("error_passwordHash"),
    },
    address: {
        input: document.getElementById("address"),
        error: document.getElementById("error_address"),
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
    submitBtn.disabled = isLoading;
    submitBtn.textContent = isLoading ? "Creating Account..." : "Create Account";
}

function validatePayload(payload) {
    const errors = {};

    if (!payload.name) {
        errors.name = "Name field is required.";
    } else if (payload.name.length < 2 || payload.name.length > 120) {
        errors.name = "Name must be between 2 and 120 characters.";
    }

    if (!payload.email) {
        errors.email = "Email field is required.";
    } else if (payload.email.length < 2 || payload.email.length > 200 || !EMAIL_PATTERN.test(payload.email)) {
        errors.email = "Please enter a valid email address.";
    }

    if (!payload.number) {
        errors.number = "Phone number field is required.";
    } else if (payload.number.length < 2 || payload.number.length > 20 || !PHONE_PATTERN.test(payload.number)) {
        errors.number = "Phone number must be 10 digits (with optional country code).";
    }

    if (!payload.passwordHash) {
        errors.passwordHash = "Password field is required.";
    }

    if (!payload.address) {
        errors.address = "Address field is required.";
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
        name: fieldMap.name.input.value.trim(),
        email: fieldMap.email.input.value.trim(),
        number: fieldMap.number.input.value.trim(),
        passwordHash: fieldMap.passwordHash.input.value,
        address: fieldMap.address.input.value.trim(),
    };

    const clientErrors = validatePayload(payload);
    if (Object.keys(clientErrors).length > 0) {
        applyFieldErrors(clientErrors);
        showStatus("Please fix the highlighted fields before submitting.", "error");
        return;
    }

    setLoading(true);

    try {
        const response = await fetch(REGISTER_ENDPOINT, {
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
            const errorMessage = data?.message || `Registration failed (status ${response.status}).`;
            showStatus(errorMessage, "error");
            return;
        }

        formEl.reset();
        const registeredEmail = data?.email ? ` (${data.email})` : "";
        showStatus(`Account created successfully${registeredEmail}! You can now log in.`, "success");
    } catch (error) {
        showStatus(
            "Unable to reach the server. Make sure the backend service is running on port 8080.",
            "error"
        );
        console.error("Registration request failed:", error);
    } finally {
        setLoading(false);
    }
});
