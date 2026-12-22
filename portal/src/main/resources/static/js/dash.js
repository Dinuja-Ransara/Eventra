// Super admin and organizer dashboards, using live data only
(function () {
  const admin = document.body.classList.contains("admin");
  const $ = id => document.getElementById(id);
  const empty = text => `<p class="mute">${text}</p>`;

  async function api(url, method = "GET") {
    const res = await fetch(url, { method });
    if (res.status === 401 || res.status === 403) { location.href = "login.html"; throw new Error("not allowed"); }
    if (!res.ok) throw new Error("Request failed (" + res.status + ")");
    return method === "GET" ? res.json() : null;
  }

  async function load() {
    const me = await api("/api/auth/me");
    const events = await api(admin ? "/api/events" : "/api/events/organizer/" + encodeURIComponent(me.email));
    const users = admin ? await api("/api/admin/users") : [];
    const approved = events.filter(e => e.status === "APPROVED").length;
    const waiting = users.filter(u => !u.approved);
    const pct = events.length ? Math.round(approved / events.length * 100) : 0;
    $("sub").textContent = `Hi ${me.name}, here is what is happening.`;
    $("ring").style.setProperty("--p", pct);
    $("pct").textContent = pct + "%";

    const stats = [["Total events", events.length], ["Live", approved], ["Pending approval", events.length - approved]];
    stats.push(admin ? ["Users", users.length] : ["Trending", events.filter(e => e.trending).length]);
    $("stats").innerHTML = stats.map(s => `<div class="card"><h3>${s[0]}</h3><div class="num">${s[1]}</div></div>`).join("");

    $("list").innerHTML = events.map(e => `<div class="row">
      <div><strong>${esc(e.title)}</strong><div class="mute">${esc(e.venue)} · ${esc(e.eventDate)}</div></div>
      <span class="tag ${e.status === "APPROVED" ? "APPROVED" : ""}">${esc(e.status)}</span>
      ${admin ? `${e.status === "APPROVED" ? "" : `<button class="btn main" data-do="approve" data-id="${e.id}">Approve</button>`}
      <button class="btn" data-do="trend" data-id="${e.id}" data-on="${!e.trending}">${e.trending ? "Untrend" : "Trend"}</button>
      <button class="btn" data-do="delete" data-id="${e.id}">Delete</button>` : `<a class="btn" href="organizer-events.html">Manage</a>`}
    </div>`).join("") || empty("No events yet.");

    const counts = {};
    events.forEach(e => counts[e.category || "Other"] = (counts[e.category || "Other"] || 0) + 1);
    $("cats").innerHTML = Object.entries(counts).map(([name, n]) =>
      `<div class="mute">${esc(name)} · ${n}</div><div class="bar"><i style="width:${n / events.length * 100}%"></i></div>`).join("") || empty("Nothing to chart yet.");

    if (admin) {
      $("pending").innerHTML = waiting.map(u => `<div class="row"><div><strong>${esc(u.name)}</strong><div class="mute">${esc(u.email)}<br>${esc(u.details)}</div></div><button class="btn main" data-do="user" data-id="${u.id}">Approve</button></div>`).join("") || empty("No requests waiting.");
      $("users").innerHTML = users.map(u => `<div class="row"><div><strong>${esc(u.name)}</strong><div class="mute">${esc(u.email)}</div></div><span class="tag">${esc(u.role)}</span></div>`).join("");
    } else {
      const next = events.filter(e => new Date(e.eventDate) >= new Date(new Date().toDateString()))
        .sort((a, b) => a.eventDate.localeCompare(b.eventDate))[0];
      $("next").innerHTML = next ? `<div class="num" style="font-size:28px">${esc(next.title)}</div><p class="mute">${esc(next.eventDate)} · ${esc(next.venue)}</p>` : empty("No upcoming event.");
    }
  }

  document.addEventListener("click", async e => {
    const b = e.target.closest("[data-do]");
    if (!b) return;
    const { id, on } = b.dataset;
    try {
      if (b.dataset.do === "approve") await api(`/api/events/${id}/approve`, "PUT");
      if (b.dataset.do === "trend") await api(`/api/events/${id}/trending?trending=${on}`, "PUT");
      if (b.dataset.do === "user") await api(`/api/admin/users/${id}/approve`, "PUT");
      if (b.dataset.do === "delete") {
        if (!confirm("Delete this event?")) return;
        await api(`/api/events/${id}`, "DELETE");
      }
      await load();
    } catch (err) { alert(err.message); }
  });
  $("logout-btn").addEventListener("click", () => { sessionStorage.clear(); setTimeout(() => location.href = "login.html", 200); });
  load().catch(err => $("sub").textContent = err.message);
})();
