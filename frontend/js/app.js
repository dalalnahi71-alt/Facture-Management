document.addEventListener("DOMContentLoaded", async () => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (!token) { location.replace("../index.html"); return; }
  let user;
  try { user = await apiRequest(AUTH_ENDPOINTS.me); localStorage.setItem(USER_KEY, JSON.stringify(user)); }
  catch (e) { toast(e.message, true); return; }
  const name = user.name || user.email || "User";
  document.querySelectorAll("[data-user-name]").forEach(el => el.textContent = name);
  document.querySelectorAll("[data-user-initials]").forEach(el => el.textContent = initials(name));
  document.querySelectorAll("[data-user-email]").forEach(el => el.textContent = user.email || "");
  document.querySelectorAll("[data-logout]").forEach(el => el.addEventListener("click", () => {
    localStorage.removeItem(TOKEN_KEY); localStorage.removeItem(USER_KEY); location.replace("../index.html");
  }));
  const current = location.pathname.split("/").pop();
  document.querySelectorAll(".nav-link").forEach(a => { if (a.getAttribute("href")?.endsWith(current)) a.classList.add("active"); });
  const menu = document.getElementById("mobileMenu");
  if (menu) menu.addEventListener("click", () => document.querySelector(".sidebar").classList.toggle("open"));
  const dateEl = document.getElementById("todayDate");
  if (dateEl) dateEl.textContent = new Date().toLocaleDateString(({en:"en-GB",fr:"fr-MA",ar:"ar-MA"})[localStorage.getItem("invoiceflow_language")||"en"],{weekday:"short",day:"numeric",month:"short",year:"numeric"});
  document.dispatchEvent(new CustomEvent("invoiceflow:ready", { detail:{ user } }));
});
