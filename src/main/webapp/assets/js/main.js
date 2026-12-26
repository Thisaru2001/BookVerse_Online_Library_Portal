"use strict";

/* Progressive enhancement: every function also works without this script, because the
   server validates all input and all buttons submit ordinary forms. */

// ----- Mobile navigation
const menuToggle = document.querySelector(".menu-toggle");

function setMenuOpen(open) {
    document.body.classList.toggle("menu-open", open);
    menuToggle.setAttribute("aria-expanded", String(open));
}

menuToggle.addEventListener("click", () => {
    setMenuOpen(menuToggle.getAttribute("aria-expanded") !== "true");
});
document.addEventListener("keydown", (event) => {
    if (event.key === "Escape" && document.body.classList.contains("menu-open")) {
        setMenuOpen(false);
        menuToggle.focus();
    }
});

// ----- Search: apply a changed filter at once
document.querySelectorAll("form[data-autosubmit]").forEach((form) => {
    form.querySelectorAll("select, input[type=checkbox]").forEach((filter) => {
        filter.addEventListener("change", () => form.requestSubmit());
    });
});

// ----- Form validation with the messages next to the fields
function validationMessage(field) {
    const label = field.labels[0].firstChild.textContent.trim();
    const other = field.dataset.matches && document.getElementById(field.dataset.matches);
    if (field.required && field.value.trim() === "") {
        return `${label} is required`;
    }
    if (field.validity.typeMismatch || field.validity.patternMismatch) {
        return `${label} must be a valid email address`;
    }
    // Checked by hand, because browsers ignore minlength for values they filled in themselves
    if (field.minLength > 0 && field.value.length < field.minLength) {
        return `${label} must have at least ${field.minLength} characters`;
    }
    if (other && field.value !== other.value) {
        return `${label} does not match the password above`;
    }
    return field.validationMessage;
}

function validate(field) {
    const message = validationMessage(field);
    document.getElementById(`${field.id}-error`).textContent = message;
    if (message) {
        field.setAttribute("aria-invalid", "true");
    } else {
        field.removeAttribute("aria-invalid");
    }
    return !message;
}

document.querySelectorAll("form[data-validate]").forEach((form) => {
    form.noValidate = true; // Replaces the browser's own message bubbles
    const fields = [...form.querySelectorAll(".field input, .field select, .field textarea")];
    fields.forEach((field) => {
        field.addEventListener("change", () => validate(field));
        field.addEventListener("input", () => {
            if (field.hasAttribute("aria-invalid")) {
                validate(field);
            }
        });
    });
    form.addEventListener("submit", (event) => {
        const invalid = fields.filter((field) => !validate(field));
        if (invalid.length > 0) {
            event.preventDefault();
            invalid[0].focus();
        }
    });
});

// ----- Confirmation before deleting, cancelling and similar actions
const dialog = document.getElementById("confirm-dialog");
let confirmedButton = null;

document.addEventListener("submit", (event) => {
    const button = event.submitter;
    if (event.defaultPrevented || !button || !button.dataset.confirm) {
        return;
    }
    if (button === confirmedButton) {
        confirmedButton = null;
        return;
    }
    event.preventDefault();
    document.getElementById("confirm-text").textContent = button.dataset.confirm;
    dialog.returnValue = "no";
    dialog.onclose = () => {
        if (dialog.returnValue === "yes") {
            confirmedButton = button;
            // Passing the button keeps its name and value in the submitted data
            button.form.requestSubmit(button);
        }
    };
    dialog.showModal();
});

// ----- Toast notifications: can be closed; good news disappears by itself
document.querySelectorAll(".toast").forEach((toast) => {
    const close = document.createElement("button");
    close.type = "button";
    close.className = "toast__close";
    close.setAttribute("aria-label", "Close message");
    close.textContent = "\u00d7";
    close.addEventListener("click", () => toast.remove());
    toast.append(close);
    if (toast.classList.contains("toast--ok")) {
        setTimeout(() => toast.remove(), 8000);
    }
});

// ----- Cover images that cannot be loaded reveal the drawn cover beneath
document.querySelectorAll(".cover img").forEach((image) => {
    const remove = () => image.remove();
    if (image.complete && image.naturalWidth === 0 && image.loading !== "lazy") {
        remove();
    } else {
        image.addEventListener("error", remove);
    }
});
