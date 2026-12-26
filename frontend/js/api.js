async function apiRequest(path, options = {}) {
  const token = localStorage.getItem(TOKEN_KEY);
  const headers = { ...(options.headers || {}) };
  if (options.body && !headers["Content-Type"]) headers["Content-Type"] = "application/json";
  if (token) headers.Authorization = `Bearer ${token}`;
  let response;
  try {
    response = await fetch(`${API_BASE_URL}${path}`, { ...options, headers });
  } catch (error) {
    throw new Error("Cannot reach the API Gateway at http://localhost:8080. Start the backend services and Gateway, then try again.");
  }
  if (response.status === 204) {
    if (!response.ok) throw new Error("Request failed.");
    return null;
  }
  const raw = await response.text();
  let data = null;
  if (raw) { try { data = JSON.parse(raw); } catch { data = raw; } }
  if (!response.ok) {
    const message = typeof data === "string" ? data : (data?.message || data?.detail || data?.error || data?.errors?.[0]?.defaultMessage || `Request failed (${response.status})`);
    if (response.status === 401 && path !== AUTH_ENDPOINTS.login && path !== AUTH_ENDPOINTS.register) {
      localStorage.removeItem(TOKEN_KEY); localStorage.removeItem(USER_KEY);
      if (!location.pathname.endsWith("/index.html") && !location.pathname.endsWith("/")) location.replace("../index.html");
    }
    throw new Error(message);
  }
  return data;
}
function money(value) {
  const n = Number(value ?? 0);
  const lang = localStorage.getItem("invoiceflow_language") || "en";
  const locale = lang === "ar" ? "ar-MA" : lang === "fr" ? "fr-MA" : "en-US";
  return `${n.toLocaleString(locale,{minimumFractionDigits:2,maximumFractionDigits:2})} MAD`;
}
function dateText(value) {
  if (!value) return "—";
  const d = new Date(`${value}`.length === 10 ? `${value}T00:00:00` : value);
  const lang = localStorage.getItem("invoiceflow_language") || "en";
  const locale = lang === "ar" ? "ar-MA" : lang === "fr" ? "fr-MA" : "en-GB";
  return Number.isNaN(d.getTime()) ? value : d.toLocaleDateString(locale,{day:"2-digit",month:"short",year:"numeric"});
}
function escapeHTML(value) {
  return String(value ?? "").replace(/[&<>"']/g, c => ({ "&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;" }[c]));
}
function toast(message, isError = false) {
  let el = document.getElementById("toast");
  if (!el) { el = document.createElement("div"); el.id = "toast"; el.className = "toast"; document.body.appendChild(el); }
  el.textContent = message; el.classList.toggle("error", isError); el.classList.remove("hidden");
  clearTimeout(window.__toastTimer); window.__toastTimer = setTimeout(() => el.classList.add("hidden"), 4200);
}
function statusPill(status) {
  const key = String(status || "INCONNU").toLowerCase();
  const labels = { BROUILLON:{fr:"Brouillon",ar:"مسودة"}, EMISE:{fr:"Émise",ar:"صادرة"}, PAYEE:{fr:"Payée",ar:"مدفوعة"}, EN_RETARD:{fr:"En retard",ar:"متأخرة"} };
  const lang=localStorage.getItem("invoiceflow_language")||"en";
  const label=labels[String(status||"").toUpperCase()]?.[lang] || String(status || "INCONNU").replaceAll("_"," ");
  return `<span class="status ${escapeHTML(key)}">${escapeHTML(label)}</span>`;
}
function initials(name) {
  return String(name || "User").trim().split(/\s+/).slice(0,2).map(x => x[0]?.toUpperCase() || "").join("") || "U";
}
