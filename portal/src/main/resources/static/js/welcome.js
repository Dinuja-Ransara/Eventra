// Profile menu, guest (view only) mode and planner breakdown
(function () {
  let me = null, checked = false;
  const btn = document.getElementById("profileBtn");
  const menu = document.getElementById("profileMenu");

  function item(text, action) {
    const b = document.createElement("button");
    b.type = "button";
    b.textContent = text;
    b.onclick = () => { menu.hidden = true; typeof action === "string" ? location.href = action : action(); };
    menu.appendChild(b);
  }
  async function logout() {
    await fetch("/api/auth/logout", { method: "POST" });
    sessionStorage.clear();
    location.href = "login.html";
  }
  fetch("/api/auth/me").then(r => r.ok ? r.json() : null).catch(() => null).then(user => {
    me = user; checked = true;
    document.body.classList.toggle("guest", !me);
    const title = document.createElement("strong");
    title.textContent = me ? me.name : "Browsing as guest";
    menu.appendChild(title);
    if (!me) {
      sessionStorage.removeItem("isLoggedIn");
      sessionStorage.setItem("guest", "1");
      item("Log in", "login.html");
      item("Create account", "register.html");
      item("Host events", "register.html?role=organizer");
      return;
    }
    btn.textContent = me.name.trim().charAt(0).toUpperCase() || "👤";
    item("My profile", "user-profile.html");
    item("My tickets", () => document.getElementById("openBookingsBtn").click());
    item("Saved", () => document.getElementById("openSavedBtn").click());
    if (me.role === "ORGANIZER") item("Event dashboard", "dashboard.html");
    if (me.role === "SUPER_ADMIN") item("Admin panel", "admin-events.html");
    item("Log out", logout);
  });
  btn.addEventListener("click", e => {
    e.stopPropagation();
    menu.hidden = !menu.hidden;
    btn.setAttribute("aria-expanded", String(!menu.hidden));
  });
  document.addEventListener("click", e => { if (!e.target.closest(".profile")) menu.hidden = true; });
  document.addEventListener("keydown", e => { if (e.key === "Escape") menu.hidden = true; });

  // Guests can look at everything but cannot act
  const LOCKED = "[data-like],[data-flike],[data-fsave],#gfLbLike,#gfLbSave,#dtBookBtn,#openSavedBtn,#openBookingsBtn,.nav-host";
  function block(e) {
    if (!checked || me) return;
    const locked = e.type === "submit" ? e.target.id !== "ftSubForm"
      : e.type === "dblclick" ? e.target.closest("[data-media],#gfLbImg")
      : e.target.closest(LOCKED);
    if (!locked) return;
    e.preventDefault();
    e.stopImmediatePropagation();
    document.getElementById("loginAsk").hidden = false;
  }
  ["click", "dblclick", "submit"].forEach(t => window.addEventListener(t, block, true));
  const ask = document.createElement("div");
  ask.id = "loginAsk";
  ask.hidden = true;
  ask.innerHTML = '<div role="dialog" aria-label="Log in required"><h3>Log in to use this</h3><p>Booking, saving and posting need an account.</p><a href="login.html">Log in</a><a href="register.html">Sign up</a><button type="button">Keep browsing</button></div>';
  ask.addEventListener("click", e => { if (e.target === ask || e.target.tagName === "BUTTON") ask.hidden = true; });
  document.body.appendChild(ask);

  // Planner: cost split chart and crew dots
  function breakdown() {
    const n = Number(document.getElementById("plPeople").value);
    const on = k => document.querySelector(`[data-extra="${k}"]`).classList.contains("active");
    const parts = [["Ticket", Number(document.getElementById("plTicket").value), "#fbbf24"],
      ["Food", on("food") ? 2200 : 0, "#fb7185"], ["Ride", on("ride") ? Math.round(1800 / n) : 0, "#38bdf8"]];
    const total = parts.reduce((s, p) => s + p[1], 0);
    let at = 0;
    document.getElementById("plDonut").style.background = "conic-gradient(" + parts.map(p => {
      const from = at; at += p[1] / total * 100; return `${p[2]} ${from}% ${at}%`;
    }).join(",") + ")";
    document.getElementById("plLegend").innerHTML = parts.map(p => `<li style="--c:${p[2]}">${p[0]}<b>LKR ${p[1].toLocaleString()}</b></li>`).join("");
    document.getElementById("plCrew").textContent = "🧑".repeat(n);
  }
  const planner = document.getElementById("planner");
  planner.addEventListener("input", breakdown);
  planner.addEventListener("click", () => setTimeout(breakdown));
  breakdown();
})();
