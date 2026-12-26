document.addEventListener("DOMContentLoaded", async () => {
  document.getElementById("year").textContent = new Date().getFullYear();
  if (localStorage.getItem(TOKEN_KEY)) {
    try { await apiRequest(AUTH_ENDPOINTS.me); location.replace("pages/dashboard.html"); return; }
    catch (_) { localStorage.removeItem(TOKEN_KEY); localStorage.removeItem(USER_KEY); }
  }
  let registering = false;
  const form = document.getElementById("authForm");
  const alertBox = document.getElementById("authAlert");
  const nameField = document.getElementById("nameField");
  const password = document.getElementById("password");
  const submit = document.getElementById("authSubmit");
  function mode() {
    document.getElementById("authEyebrow").textContent = registering ? "GET STARTED" : "WELCOME BACK";
    document.getElementById("authTitle").textContent = registering ? "Create your account" : "Sign in to your account";
    document.getElementById("authSubtitle").textContent = registering ? "Create your InvoiceFlow workspace access." : "Enter your details to access your workspace.";
    nameField.classList.toggle("hidden", !registering);
    document.getElementById("name").required = registering;
    password.autocomplete = registering ? "new-password" : "current-password";
    submit.innerHTML = registering ? 'Create account <span>→</span>' : 'Sign in <span>→</span>';
    document.getElementById("authSwitch").innerHTML = registering ? 'Already have an account? <button type="button" class="text-button" id="switchAuth">Sign in</button>' : 'New to InvoiceFlow? <button type="button" class="text-button" id="switchAuth">Create an account</button>';
    document.getElementById("switchAuth").addEventListener("click", () => { registering = !registering; alertBox.className = "alert hidden"; mode(); });
  }
  mode();
  form.addEventListener("submit", async e => {
    e.preventDefault(); alertBox.className = "alert hidden"; submit.disabled = true; submit.textContent = registering ? "Creating account…" : "Signing in…";
    const payload = { email: document.getElementById("email").value.trim(), password: password.value };
    if (registering) payload.name = document.getElementById("name").value.trim();
    try {
      const result = await apiRequest(registering ? AUTH_ENDPOINTS.register : AUTH_ENDPOINTS.login, { method:"POST", body:JSON.stringify(payload) });
      if (!result?.accessToken) throw new Error("The authentication response did not contain an accessToken. Check the auth service response.");
      localStorage.setItem(TOKEN_KEY, result.accessToken);
      localStorage.setItem(USER_KEY, JSON.stringify({ id:result.userId, name:result.name, email:result.email, role:result.role }));
      location.replace("pages/dashboard.html");
    } catch (err) {
      alertBox.textContent = err.message; alertBox.className = "alert error";
      submit.disabled = false; mode();
    }
  });
});
