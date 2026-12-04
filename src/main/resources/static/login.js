import { isSupabaseConfigured, supabase } from "./supabase.js";

const form = document.getElementById("loginForm");
const message = document.getElementById("authMessage");
const emailInput = document.getElementById("email");
const passwordInput = document.getElementById("password");
const submitButton = form.querySelector('button[type="submit"]');
let isSubmitting = false;

function showMessage(text, state) {
  message.textContent = text;
  message.dataset.state = state;
  message.hidden = false;
}

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  if (isSubmitting) {
    return;
  }
  message.hidden = true;

  const email = emailInput.value.trim();
  const password = passwordInput.value;

  if (!email || !password) {
    showMessage("Enter your email address and password.", "error");
    return;
  }

  if (!emailInput.validity.valid) {
    showMessage("Enter a valid email address.", "error");
    return;
  }

  if (!isSupabaseConfigured) {
    showMessage("Supabase is not configured. Add your Project URL and Publishable Key to supabase-config.js.", "error");
    return;
  }

  isSubmitting = true;
  submitButton.disabled = true;
  const originalButtonText = submitButton.textContent;
  submitButton.textContent = "Signing in...";

  try {
    const { data, error } = await supabase.auth.signInWithPassword({ email, password });

    if (error) {
      const isInvalidCredentials = error.message.toLowerCase().includes("invalid login credentials");
      showMessage(
        isInvalidCredentials ? "The email or password is incorrect." : error.message,
        "error"
      );
    } else if (data.session) {
      showMessage("You are signed in successfully.", "success");
      window.location.assign("/dashboard.html");
    } else {
      showMessage("Sign-in completed without an active session. Please try again.", "error");
    }
  } catch (error) {
    showMessage(error instanceof Error ? error.message : "Sign-in failed. Please try again.", "error");
  } finally {
    isSubmitting = false;
    submitButton.disabled = false;
    submitButton.textContent = originalButtonText;
  }
});
