import { isSupabaseConfigured, supabase } from "./supabase.js";

export async function requireSession() {
  if (!isSupabaseConfigured || !supabase) {
    throw new Error("Supabase is not configured. Check supabase-config.js.");
  }

  const { data, error } = await supabase.auth.getSession();
  if (error) {
    throw new Error(`Could not restore your Supabase session: ${error.message}`);
  }

  if (!data.session) {
    window.location.replace("/login.html");
    return null;
  }

  return data.session;
}

export async function apiRequest(path, options = {}) {
  const session = await requireSession();
  if (!session) {
    throw new Error("Your session has ended. Please sign in again.");
  }

  const headers = new Headers(options.headers || {});
  headers.set("Authorization", `Bearer ${session.access_token}`);
  if (options.body && !headers.has("Content-Type")) {
    headers.set("Content-Type", "application/json");
  }

  const response = await fetch(path, { ...options, headers });
  if (response.status === 204) {
    return null;
  }

  const responseText = await response.text();
  let result = null;
  if (responseText) {
    try {
      result = JSON.parse(responseText);
    } catch {
      result = null;
    }
  }

  if (!response.ok) {
    if (response.status === 401) {
      throw new Error(
        result?.detail ||
          "The backend rejected the access token (401). Your Supabase session is still active; check the backend JWT issuer and JWKS settings."
      );
    }
    throw new Error(result?.detail || result?.message || result?.title || `Request failed (${response.status}).`);
  }

  return result;
}

export async function logout() {
  if (supabase) {
    const { error } = await supabase.auth.signOut();
    if (error) {
      throw error;
    }
  }
  window.location.replace("/login.html");
}

export function showMessage(element, text, state = "info") {
  element.textContent = text;
  element.dataset.state = state;
  element.hidden = false;
}

export function clearMessage(element) {
  element.textContent = "";
  element.hidden = true;
}

export function formatDate(value) {
  if (!value) {
    return "Not set";
  }
  return new Intl.DateTimeFormat(undefined, { dateStyle: "medium" }).format(new Date(`${value}T00:00:00`));
}
