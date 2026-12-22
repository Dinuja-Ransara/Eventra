// Home page account menu. The server still enforces access to the dashboards.
(async function () {
  const area = document.getElementById("accountArea");
  let me = null;
  try {
    const res = await fetch("/api/auth/me");
    if (res.ok) me = await res.json();
  } catch (e) {}
  function add(text, href) {
    const a = document.createElement("a");
    a.className = "nav-pill";
    a.textContent = text;
    a.href = href;
    a.style.textDecoration = "none";
    area.appendChild(a);
    return a;
  }
  if (!me) {
    add("Log in", "login.html");
    add("Sign up", "register.html");
    add("Host events", "register.html?role=organizer");
    return;
  }
  if (me.role === "ORGANIZER") add("Event dashboard", "dashboard.html");
  if (me.role === "SUPER_ADMIN") add("Admin panel", "admin-events.html");
  add("Log out", "#").addEventListener("click", async e => {
    e.preventDefault();
    await fetch("/api/auth/logout", { method: "POST" });
    sessionStorage.clear();
    location.reload();
  });
})();
