
"use strict";

// =====================================================
// CARECONNECT — NGO VOLUNTEER MANAGEMENT SYSTEM
// Spring Boot + MySQL + Servlet + JSP Integration
// =====================================================

// Dynamic application context resolver
const APP_CONTEXT = (function () {
    const pathname = window.location.pathname;

    if (pathname.startsWith("/ngo-volunteer")) {
        return "/ngo-volunteer";
    }

    const segments = pathname.split("/").filter(Boolean);

    if (
        segments.length > 0 &&
        segments[0] !== "index.html" &&
        segments[0] !== "admin-login.html" &&
        segments[0] !== "phase4" &&
        segments[0] !== "admin" &&
        segments[0] !== "api"
    ) {
        return "/" + segments[0];
    }

    return "";
})();

const REGISTER_URL = `${APP_CONTEXT}/phase4/register`;
const LOGIN_URL = `${APP_CONTEXT}/phase4/login`;
const LOGOUT_URL = `${APP_CONTEXT}/phase4/logout`;

let currentUser = null;

// =====================================================
// DOM ELEMENTS
// =====================================================
const registerSection = document.getElementById("registerSection");
const loginSection = document.getElementById("loginSection");
const dashboardSection = document.getElementById("dashboardSection");

const registerForm = document.getElementById("registerForm");
const loginForm = document.getElementById("loginForm");

const message = document.getElementById("message");

const jsonSection = document.getElementById("jsonSection");
const jsonData = document.getElementById("jsonData");

const welcomeMessage = document.getElementById("welcomeMessage");

const showLoginButton = document.getElementById("showLogin");
const showRegisterButton = document.getElementById("showRegister");
const logoutButton = document.getElementById("logoutButton");

// =====================================================
// HELPER FUNCTIONS
// =====================================================
function clearMessage() {
    if (message) {
        message.textContent = "";
        message.className = "";
    }
}

function showMessage(text, type) {
    if (message) {
        message.textContent = text;
        message.className =
            type === "success" ? "success-message" : "error-message";
    }
}

function setError(id, text = "") {
    const element = document.getElementById(id);

    if (element) {
        element.textContent = text;
    }
}

function clearRegistrationErrors() {
    [
        "regFullNameError",
        "regUsernameError",
        "regEmailError",
        "regPasswordError",
        "regConfirmPasswordError"
    ].forEach(id => setError(id));
}

function clearLoginErrors() {
    setError("loginUsernameError");
    setError("loginPasswordError");
}

function showOnly(sectionToShow) {
    [registerSection, loginSection, dashboardSection].forEach(section => {
        if (section) {
            section.hidden = section !== sectionToShow;
        }
    });
}

function validEmail(email) {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email);
}

async function readResponse(response) {
    const contentType = response.headers.get("content-type") || "";

    if (contentType.includes("application/json")) {
        try {
            return await response.json();
        } catch (error) {
            return {
                success: false,
                message: "The server returned invalid JSON."
            };
        }
    }

    return {
        success: false,
        message:
            `Unexpected server response (HTTP ${response.status}). ` +
            "Check the backend logs."
    };
}

// =====================================================
// RESET LOGIN FORM
// =====================================================
function resetLoginFields() {
    if (loginForm) {
        loginForm.reset();
    }

    const loginUsername = document.getElementById("loginUsername");
    const loginPassword = document.getElementById("loginPassword");

    if (loginUsername) {
        loginUsername.value = "";
    }

    if (loginPassword) {
        loginPassword.value = "";
    }

    clearLoginErrors();
}

// =====================================================
// LOGIN PAGE AFTER LOGOUT / BROWSER BACK
// =====================================================
function handleLoginPageShow() {
    const params = new URLSearchParams(window.location.search);

    const loggedOut = params.get("loggedOut") === "true";
    const loginRequired = params.has("loginRequired");

    /*
     * Always clear the login fields when the login page is shown.
     * This also runs when Chrome restores the page from its cache.
     */
    resetLoginFields();

    if (loggedOut || loginRequired) {
        showOnly(loginSection);

        if (jsonSection) {
            jsonSection.hidden = true;
        }

        if (loggedOut) {
            showMessage(
                "You have been signed out successfully. Please sign in again.",
                "success"
            );
        } else {
            showMessage(
                "Please sign in to access your volunteer dashboard.",
                "error"
            );
        }

        return;
    }
}

/*
 * pageshow fires on normal page loads and when the browser restores
 * a page using its back-forward cache.
 */
window.addEventListener("pageshow", function () {
    handleLoginPageShow();
});

// =====================================================
// INITIAL URL PARAMETER HANDLING
// =====================================================
const pageParams = new URLSearchParams(window.location.search);

if (pageParams.has("loginRequired")) {
    showOnly(loginSection);

    showMessage(
        "Please sign in to access your volunteer dashboard.",
        "error"
    );
} else if (pageParams.has("loggedOut")) {
    showOnly(loginSection);

    showMessage(
        "You have been signed out successfully. Please sign in again.",
        "success"
    );
}

// =====================================================
// SWITCH BETWEEN LOGIN AND REGISTRATION
// =====================================================
if (showLoginButton) {
    showLoginButton.addEventListener("click", function () {
        showOnly(loginSection);

        if (jsonSection) {
            jsonSection.hidden = true;
        }

        clearMessage();
        clearRegistrationErrors();
        resetLoginFields();
    });
}

if (showRegisterButton) {
    showRegisterButton.addEventListener("click", function () {
        showOnly(registerSection);

        if (jsonSection) {
            jsonSection.hidden = true;
        }

        clearMessage();
        clearRegistrationErrors();
        resetLoginFields();

        if (registerForm) {
            registerForm.reset();
        }
    });
}

// =====================================================
// REGISTRATION
// =====================================================
if (registerForm) {
    registerForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        clearRegistrationErrors();
        clearMessage();

        const name =
            document.getElementById("regFullName")?.value.trim() || "";

        const username =
            document.getElementById("regUsername")?.value.trim() || "";

        const email =
            document.getElementById("regEmail")?.value.trim() || "";

        const password =
            document.getElementById("regPassword")?.value || "";

        const confirmPassword =
            document.getElementById("regConfirmPassword")?.value || "";

        let isValid = true;

        if (!name) {
            setError("regFullNameError", "Full name is required.");
            isValid = false;
        } else if (name.length < 3) {
            setError(
                "regFullNameError",
                "Full name must contain at least 3 characters."
            );
            isValid = false;
        } else if (!/^[A-Za-z ]+$/.test(name)) {
            setError(
                "regFullNameError",
                "Full name can contain only letters and spaces."
            );
            isValid = false;
        }

        if (!username) {
            setError("regUsernameError", "Username is required.");
            isValid = false;
        } else if (username.length < 3) {
            setError(
                "regUsernameError",
                "Username must contain at least 3 characters."
            );
            isValid = false;
        } else if (!/^[A-Za-z0-9_.-]+$/.test(username)) {
            setError(
                "regUsernameError",
                "Username can contain only letters, numbers, hyphens, and underscores."
            );
            isValid = false;
        }

        if (!email) {
            setError("regEmailError", "Email address is required.");
            isValid = false;
        } else if (!validEmail(email)) {
            setError(
                "regEmailError",
                "Please enter a valid email address."
            );
            isValid = false;
        }

        if (!password) {
            setError("regPasswordError", "Password is required.");
            isValid = false;
        } else if (password.length < 8) {
            setError(
                "regPasswordError",
                "Password must contain at least 8 characters."
            );
            isValid = false;
        } else if (!/[A-Z]/.test(password)) {
            setError(
                "regPasswordError",
                "Password must contain at least one uppercase letter."
            );
            isValid = false;
        } else if (!/[a-z]/.test(password)) {
            setError(
                "regPasswordError",
                "Password must contain at least one lowercase letter."
            );
            isValid = false;
        } else if (!/[0-9]/.test(password)) {
            setError(
                "regPasswordError",
                "Password must contain at least one number."
            );
            isValid = false;
        } else if (!/[!@#$%^&*(),.?":{}|<>_\-+=/\\[\];'`~]/.test(password)) {
            setError(
                "regPasswordError",
                "Password must contain at least one special character."
            );
            isValid = false;
        }

        if (!confirmPassword) {
            setError(
                "regConfirmPasswordError",
                "Please confirm your password."
            );
            isValid = false;
        } else if (confirmPassword !== password) {
            setError(
                "regConfirmPasswordError",
                "Passwords do not match."
            );
            isValid = false;
        }

        if (!isValid) {
            showMessage(
                "Please fix the validation errors and try again.",
                "error"
            );
            return;
        }

        const submitButton =
            registerForm.querySelector('button[type="submit"]');

        try {
            if (submitButton) {
                submitButton.disabled = true;
                submitButton.textContent = "Creating Account...";
            }

            showMessage(
                "Registering your volunteer account...",
                "success"
            );

            const response = await fetch(REGISTER_URL, {
                method: "POST",
                credentials: "same-origin",
                headers: {
                    "Content-Type": "application/json",
                    "Accept": "application/json"
                },
                body: JSON.stringify({
                    name: name,
                    username: username,
                    email: email,
                    password: password,
                    confirmPassword: confirmPassword
                })
            });

            const result = await readResponse(response);

            if (!response.ok || result.success !== true) {
                showMessage(
                    result.message ||
                    "Registration failed. Please try again.",
                    "error"
                );
                return;
            }

            if (jsonData) {
                jsonData.textContent = JSON.stringify({
                    name: name,
                    username: username,
                    email: email,
                    registration: "successful",
                    role: "VOLUNTEER"
                }, null, 2);
            }

            if (jsonSection) {
                jsonSection.hidden = false;
            }

            registerForm.reset();
            showOnly(loginSection);

            /*
             * After registration, prefill the username for convenience.
             * Logout always clears this field.
             */
            const loginInput =
                document.getElementById("loginUsername");

            if (loginInput) {
                loginInput.value = username || email;
            }

            showMessage(
                "Account created successfully! Please sign in with your credentials.",
                "success"
            );

        } catch (error) {
            console.error("Registration error:", error);

            showMessage(
                "Cannot connect to the server. Check the application and MySQL status.",
                "error"
            );
        } finally {
            if (submitButton) {
                submitButton.disabled = false;
                submitButton.innerHTML =
                    'Create Volunteer Account <span>→</span>';
            }
        }
    });
}

// =====================================================
// LOGIN
// =====================================================
if (loginForm) {
    loginForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        clearLoginErrors();
        clearMessage();

        const identifier =
            document.getElementById("loginUsername")?.value.trim() || "";

        const password =
            document.getElementById("loginPassword")?.value || "";

        let isValid = true;

        if (!identifier) {
            setError(
                "loginUsernameError",
                "Username or email is required."
            );
            isValid = false;
        } else if (identifier.includes("@") && !validEmail(identifier)) {
            setError(
                "loginUsernameError",
                "Please enter a valid email address."
            );
            isValid = false;
        } else if (!identifier.includes("@") && identifier.length < 3) {
            setError(
                "loginUsernameError",
                "Username must be at least 3 characters."
            );
            isValid = false;
        }

        if (!password) {
            setError("loginPasswordError", "Password is required.");
            isValid = false;
        }

        if (!isValid) {
            showMessage(
                "Please enter your sign-in credentials.",
                "error"
            );
            return;
        }

        const submitButton =
            loginForm.querySelector('button[type="submit"]');

        try {
            if (submitButton) {
                submitButton.disabled = true;
                submitButton.textContent = "Signing in...";
            }

            showMessage("Authenticating...", "success");

            const response = await fetch(LOGIN_URL, {
                method: "POST",
                credentials: "same-origin",
                headers: {
                    "Content-Type": "application/json",
                    "Accept": "application/json"
                },
                body: JSON.stringify({
                    email: identifier,
                    username: identifier,
                    password: password
                })
            });

            const result = await readResponse(response);

            if (!response.ok || result.success !== true) {
                showMessage(
                    result.message ||
                    "Invalid credentials. Please verify your username/email and password.",
                    "error"
                );
                return;
            }

            currentUser = {
                name: result.name,
                username: result.username,
                email: result.email
            };

            /*
             * Replace the login history entry with the dashboard.
             */
            if (result.dashboardUrl) {
                window.location.replace(result.dashboardUrl);
            } else {
                window.location.replace(
                    `${APP_CONTEXT}/phase4/dashboard`
                );
            }

        } catch (error) {
            console.error("Login error:", error);

            showMessage(
                "Cannot connect to the server. Please ensure the backend application is running.",
                "error"
            );
        } finally {
            if (submitButton) {
                submitButton.disabled = false;
                submitButton.innerHTML = 'Sign In <span>→</span>';
            }
        }
    });
}

// =====================================================
// LOGOUT
// =====================================================
if (logoutButton) {
    logoutButton.addEventListener("click", async function (event) {
        event.preventDefault();

        if (!window.confirm("Are you sure you want to log out?")) {
            return;
        }

        const button = logoutButton;

        button.disabled = true;
        button.textContent = "Logging out...";

        try {
            const response = await fetch(LOGOUT_URL, {
                method: "POST",
                credentials: "same-origin",
                headers: {
                    "Accept": "application/json"
                },
                cache: "no-store"
            });

            const result = await readResponse(response);

            if (!response.ok || result.success !== true) {
                throw new Error(
                    result.message ||
                    "Logout failed. Please try again."
                );
            }

            currentUser = null;

            /*
             * Navigate to a fresh login URL and replace the dashboard
             * history entry. The pageshow handler clears both fields.
             */
            window.location.replace(
                `${APP_CONTEXT}/index.html?loggedOut=true`
            );

        } catch (error) {
            console.error("Logout error:", error);

            button.disabled = false;
            button.textContent = "Log Out";

            showMessage(
                error.message ||
                "Unable to log out. Please try again.",
                "error"
            );
        }
    });
}
