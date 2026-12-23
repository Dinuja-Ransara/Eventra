// Notification bell for every role
(async () => {
  const esc = s => String(s ?? "").replace(/[&<>"']/g, c => "&#" + c.charCodeAt(0) + ";");
  const get = u => fetch(u).then(r => r.ok ? r.json() : []).catch(() => []);
  const me = await get("/api/auth/me");
  if (!me.role) return;

  // Signed-in profile: menu on the home page, details on the profile page
  const dash = { SUPER_ADMIN: "admin-dashboard.html", ORGANIZER: "dashboard.html" }[me.role];
  const roleName = { SUPER_ADMIN: "Super Admin", ORGANIZER: "Organizer", USER: "Attendee" }[me.role];
  const signOut = async ev => { ev.preventDefault(); await fetch("/api/auth/logout", { method: "POST" }); sessionStorage.clear(); location.href = "index.html"; };
  const signIn = document.getElementById("navSignInBtn");
  if (signIn) {
    const item = 'style="display:block;padding:8px 10px;border-radius:10px;color:#e2e8f0;text-decoration:none;font-weight:600;font-size:13px"';
    const menu = document.createElement("div");
    menu.innerHTML = `<button type="button" aria-label="Profile menu" style="display:inline-flex;align-items:center;gap:5px;height:30px;padding:0 11px;border:0;border-radius:999px;background:linear-gradient(135deg,#3b82f6,#6366f1);color:#fff;font-weight:700;font-size:11.5px;white-space:nowrap;cursor:pointer;box-shadow:0 4px 14px rgba(59,130,246,0.35)"><svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7"/></svg>${esc(me.name)}</button>
      <div hidden style="position:absolute;right:0;top:38px;min-width:210px;background:#0e1629;color:#f8fafc;border:1px solid rgba(96,165,250,0.28);border-radius:14px;padding:12px 14px;box-shadow:0 18px 44px rgba(2,6,23,0.65);z-index:9999;font-size:12.5px">
      <b style="color:#fff">${esc(me.name)}</b><br><small style="color:#94a3b8">${esc(me.email)}<br>${roleName}</small><hr style="border:0;border-top:1px solid rgba(96,165,250,0.16);margin:8px 0">
      <a href="user-profile.html" ${item}>My profile</a>${dash ? `<a href="${dash}" ${item}>Go to dashboard</a>` : ""}<a href="#" data-out style="display:block;padding:8px 10px;border-radius:10px;color:#fca5a5;text-decoration:none;font-weight:600;font-size:13px">Log out</a></div>`;
    menu.style.position = "relative";
    menu.querySelector("button").onclick = () => { const m = menu.querySelector("div"); m.hidden = !m.hidden; };
    menu.querySelector("[data-out]").onclick = signOut;
    signIn.replaceWith(menu);
  }
  const logout = document.getElementById("logout-link");
  if (logout) {
    logout.addEventListener("click", signOut, true);
    if (dash) logout.insertAdjacentHTML("beforebegin", `<a href="${dash}">📊 Go to dashboard</a>`);
    document.querySelector(".dash-main")?.insertAdjacentHTML("afterbegin", `<p style="color:#fff;margin:0 0 14px">👤 <b>${esc(me.name)}</b> · ${esc(me.email)} · ${roleName}</p>`);
  }
  const [events, mine, feed] = await Promise.all([get("/api/events"), get("/api/tickets/me"), get("/api/feed")]);
  const approved = events.filter(e => e.status === "APPROVED");
  const map = e => `<a target="_blank" rel="noopener" href="https://www.google.com/maps/dir/?api=1&destination=${encodeURIComponent(e.venue + ", Sri Lanka")}">Directions</a>`;
  const notes = [];
  const today = new Date().setHours(0, 0, 0, 0), seen = new Set();
  mine.forEach(t => {
    const e = approved.find(x => x.id === t.eventId);
    if (!e || seen.has(e.id)) return;
    seen.add(e.id);
    const days = Math.round((new Date(e.eventDate + "T00:00") - today) / 864e5);
    if (days >= 0) notes.push(`🎟 <b>${esc(e.title)}</b> ${days ? "is in " + days + " day(s)" : "is today"}. ${map(e)}`);
  });
  if (me.role === "SUPER_ADMIN") {
    events.filter(e => e.status !== "APPROVED").forEach(e => notes.push(`⏳ Approve event: <b>${esc(e.title)}</b>`));
    feed.filter(p => p.status === "PENDING").forEach(p => notes.push(`⏳ Approve post by <b>${esc(p.author)}</b>`));
  }
  approved.filter(e => e.offer).forEach(e => notes.push(`🏷 <b>${esc(e.title)}</b>: ${esc(e.offer)}`));
  [...approved].sort((a, b) => b.id - a.id).slice(0, 3).forEach(e => notes.push(`✨ New event: <b>${esc(e.title)}</b>, ${esc(e.eventDate)}. ${map(e)}`));

  const promo = document.getElementById("promoList");
  if (promo) {
    promo.previousElementSibling.textContent = "Your offers";
    promo.innerHTML = approved.filter(e => e.offer && e.organizerEmail === me.email).map(e => `<p><b>${esc(e.title)}</b>: ${esc(e.offer)}</p>`).join("") || "<p>No offers yet. Add one when you create or edit an event.</p>";
  }
  (await get("/api/messages/me")).forEach(m => notes.unshift(`✉️ <b>${esc(m.sender)}</b>: ${esc(m.body)}`));
  const isDashboard = !!document.querySelector(".rail");
  const host = isDashboard ? (document.getElementById("page-marketing") || document.getElementById("feed")) : null;
  if (host && me.role !== "USER") {
    const admin = me.role === "SUPER_ADMIN", own = approved.filter(e => admin || e.organizerEmail === me.email);
    const form = document.createElement("form");
    form.className = "card";
    form.style.marginTop = "16px";
    form.innerHTML = `<h3 style="margin-bottom:8px">Send a notification</h3><select name="eventId" required style="padding:10px 12px;margin:0 0 10px;width:100%;border-radius:10px;border:1px solid #d1d5db">${admin ? '<option value="0">Everyone</option>' : ""}${own.map(e => `<option value="${e.id}">Ticket holders: ${esc(e.title)}</option>`).join("")}</select><textarea name="text" required maxlength="500" rows="3" style="padding:10px 12px;width:100%;border-radius:10px;border:1px solid #d1d5db;margin-bottom:10px" placeholder="Write a message to ticket holders..."></textarea><button type="submit" class="btn-black" style="padding:9px 18px;border-radius:999px;border:0;font-weight:600;cursor:pointer">Send Notification</button>`;
    form.onsubmit = async ev => {
      ev.preventDefault();
      const r = await fetch("/api/messages", { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(Object.fromEntries(new FormData(form))) });
      alert(r.ok ? "Notification sent" : "Could not send");
      if (r.ok) form.reset();
    };
    host.append(form);
  }
  const news = await get("/api/announcement");
  if (news.text) notes.unshift(`📢 ${esc(news.text)}`);
  const page = document.getElementById("page-notifications");
  if (page) {
    page.innerHTML = `<div class="card"><h3>Notifications</h3>${notes.map(n => `<p style="padding:10px 0;border-bottom:1px solid #eee">${n}</p>`).join("") || "<p>No notifications yet.</p>"}</div>`;
    document.querySelectorAll('[data-page="notifications"] [class*="dot"]').forEach(d => d.remove());
  }
  const bell = document.createElement("button"), panel = document.createElement("div");
  bell.type = "button";
  bell.textContent = "🔔 " + notes.length;
  bell.setAttribute("aria-label", "Notifications");
  bell.style.cssText = "position:fixed;right:18px;bottom:80px;z-index:9998;padding:13px 18px;border:0;border-radius:999px;background:#111;color:#fff;font-weight:700;cursor:pointer;box-shadow:0 8px 24px #0005";
  panel.style.cssText = "position:fixed;right:18px;bottom:138px;z-index:9998;width:min(340px,90vw);max-height:60vh;overflow:auto;background:#fff;color:#111;border-radius:18px;padding:8px 16px;box-shadow:0 12px 40px #0004;font-size:13.5px";
  panel.hidden = true;
  panel.innerHTML = notes.map(n => `<p style="padding:8px 0;margin:0;border-bottom:1px solid #eee">${n}</p>`).join("") || "<p>No notifications yet.</p>";
  bell.onclick = () => panel.hidden = !panel.hidden;
  document.body.append(bell, panel);
})();
