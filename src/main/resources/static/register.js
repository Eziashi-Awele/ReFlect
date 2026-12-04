import { isSupabaseConfigured, supabase } from "./supabase.js";

const form = document.getElementById("registerForm");
const message = document.getElementById("authMessage");
const submitButton = form.querySelector('button[type="submit"]');
let isSubmitting = false;

function showMessage(text, state) {
  message.textContent = text;
  message.dataset.state = state;
  message.hidden = false;
}

function validateRegistration(firstName, lastName, email, programme, password, emailInput) {
  if (!firstName || !lastName || !email || !programme || !password) {
    showMessage("Please complete all required fields.", "error");
    return false;
  }

  if (!emailInput.validity.valid) {
    showMessage("Enter a valid email address.", "error");
    return false;
  }

  if (password.length < 8 || !/[A-Z]/.test(password) || !/[a-z]/.test(password) || !/[0-9]/.test(password)) {
    showMessage("Use at least 8 characters with uppercase, lowercase, and a number.", "error");
    return false;
  }

  return true;
}

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  if (isSubmitting) {
    return;
  }
  message.hidden = true;

  const firstNameInput = document.getElementById("firstName");
  const lastNameInput = document.getElementById("lastName");
  const emailInput = document.getElementById("email");
  const programmeInput = document.getElementById("programme");
  const passwordInput = document.getElementById("password");

  const firstName = firstNameInput.value.trim();
  const lastName = lastNameInput.value.trim();
  const email = emailInput.value.trim();
  const programme = programmeInput.value.trim();
  const password = passwordInput.value;

  if (!validateRegistration(firstName, lastName, email, programme, password, emailInput)) {
    return;
  }

  if (!isSupabaseConfigured) {
    showMessage("Supabase is not configured. Add your Project URL and Publishable Key to supabase-config.js.", "error");
    return;
  }

  isSubmitting = true;
  submitButton.disabled = true;
  const originalButtonText = submitButton.textContent;
  submitButton.textContent = "Creating account...";

  try {
    const { data, error } = await supabase.auth.signUp({
      email,
      password,
      options: {
        data: { firstName, lastName, programme }
      }
    });

    if (error) {
      showMessage(error.message || "Registration failed. Please try again.", "error");
    } else if (data.session) {
      showMessage("Your account was created successfully.", "success");
    } else {
      showMessage("Check your email for a confirmation link to finish creating your account.", "success");
    }
  } catch (error) {
    showMessage(error instanceof Error ? error.message : "Registration failed. Please try again.", "error");
  } finally {
    isSubmitting = false;
    submitButton.disabled = false;
    submitButton.textContent = originalButtonText;
  }
});
