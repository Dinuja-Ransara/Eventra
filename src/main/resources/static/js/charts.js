(() => {
  const esc = s => String(s ?? "").replace(/[&<>"']/g, c => "&#" + c.charCodeAt(0) + ";");
  const get = async u => { const r = await fetch(u); if (!r.ok) throw Error(u); return r.json(); };
  const price = e => Number((String(e?.ticketInfo || "").match(/LKR\s*([\d,]+)/) || [0, "0"])[1].replace(/,/g, ""));
  const count = list => list.reduce((m, k) => (m[k] = (m[k] || 0) + 1, m), {});
  const green = !!document.getElementById("kpis");
  const main = green ? "#1f7a45" : "#3f9ce6", light = green ? "#a6ee3c" : "#9fd0f7";
  const colors = [main, light, "#1d1d1b", "#f59e0b", "#94a3b8", green ? "#04483a" : "#0b4a80"];
  document.head.insertAdjacentHTML("beforeend", `<style>
  .ch{display:grid;grid-template-columns:repeat(auto-fit,minmax(320px,1fr));gap:20px}
  .ch .card h3{margin-bottom:14px;font-size:16px}.ch svg{width:100%;height:auto;overflow:visible}
  .ch-wide{grid-column:1/-1}
  .ch-strip{display:flex;gap:14px;overflow-x:auto;scroll-snap-type:x mandatory}
  .ch-pic{flex:0 0 260px;height:160px;border-radius:20px;overflow:hidden;position:relative;scroll-snap-align:start}
  .ch-pic img{width:100%;height:100%;object-fit:cover;transition:transform .5s}.ch-pic:hover img{transform:scale(1.1)}
  .ch-pic span{position:absolute;inset:auto 0 0;padding:24px 14px 10px;color:#fff;font-weight:700;background:linear-gradient(transparent,#000c)}
  .ch-bar{height:10px;border-radius:9px;background:#e6eef5;margin:5px 0 12px;overflow:hidden}
  .ch-bar i{display:block;height:100%;border-radius:9px;animation:chGrow 1.1s ease-out both}
  .ch-row{display:flex;justify-content:space-between;font-size:12.5px;font-weight:600;gap:10px}
  .ch-line{stroke-dasharray:1;stroke-dashoffset:1;animation:chDraw 1.6s ease-out forwards}
  .ch-fade{animation:chFade 1.4s ease-in both}
  .ch-up{animation:chUp 1s ease-out both}@keyframes chUp{from{height:0}}
  @keyframes chGrow{from{width:0}}@keyframes chDraw{to{stroke-dashoffset:0}}@keyframes chFade{from{opacity:0}}
  @media(prefers-reduced-motion:reduce){.ch *{animation:none!important;transition:none!important}.ch-line{stroke-dashoffset:0}}
  </style>`);

  const bars = (title, data, unit = "") => {
    const top = Object.entries(data).sort((a, b) => b[1] - a[1]).slice(0, 6), max = Math.max(1, ...top.map(x => x[1]));
    return `<div class="card"><h3>${title}</h3>${top.map(([k, v], i) => `<div class="ch-row"><span>${esc(k)}</span><span>${unit}${v.toLocaleString("en-US")}</span></div><div class="ch-bar"><i style="width:${v / max * 100}%;background:${colors[i]}"></i></div>`).join("") || "<p>No sales yet.</p>"}</div>`;
  };
  const trend = tickets => {
    const days = [...Array(14)].map((_, i) => new Date(Date.now() - (13 - i) * 864e5).toDateString());
    const sold = count(tickets.map(t => new Date(t.createdAt).toDateString()));
    const v = days.map(d => sold[d] || 0), max = Math.max(1, ...v);
    const line = v.map((n, i) => `${i ? "L" : "M"}${i * 46} ${150 - n / max * 130}`).join(" ");
    return `<div class="card ch-wide"><h3>Tickets booked in the last 14 days (${v.reduce((a, b) => a + b, 0)})</h3><svg viewBox="0 0 598 175"><path class="ch-fade" d="${line} L598 150 L0 150Z" fill="${main}22"/><path class="ch-line" pathLength="1" d="${line}" fill="none" stroke="${main}" stroke-width="3"/>${[0, 7, 13].map(i => `<text x="${i * 46}" y="170" font-size="11" fill="#64748b" text-anchor="${i === 0 ? "start" : i === 13 ? "end" : "middle"}">${days[i].slice(4, 10)}</text>`).join("")}<text x="0" y="12" font-size="11" fill="#64748b">Peak: ${Math.max(...v)}</text></svg></div>`;
  };
  const donut = (title, data) => {
    const total = Object.values(data).reduce((a, b) => a + b, 0);
    let at = 0;
    const arcs = Object.values(data).map((v, i) => { const p = v / total * 100, c = `<circle r="50" cx="60" cy="60" fill="none" stroke="${colors[i % 6]}" stroke-width="18" pathLength="100" stroke-dasharray="${p} ${100 - p}" stroke-dashoffset="${-at}"/>`; at += p; return c; }).join("");
    return `<div class="card"><h3>${title}</h3><div style="display:flex;gap:20px;align-items:center"><svg class="ch-fade" style="width:140px;flex-shrink:0" viewBox="0 0 120 120"><g transform="rotate(-90 60 60)">${arcs}</g><text x="60" y="66" text-anchor="middle" font-size="20" font-weight="700">${total}</text></svg><div>${Object.entries(data).map(([k, v], i) => `<div style="font-size:12.5px;margin:4px 0"><b style="color:${colors[i % 6]}">●</b> ${esc(k)}: ${v}</div>`).join("") || "No data yet."}</div></div></div>`;
  };

  const monthly = tickets => {
    const now = new Date(), months = [...Array(8)].map((_, i) => new Date(now.getFullYear(), now.getMonth() - 7 + i, 1));
    const data = months.map(m => { const l = tickets.filter(t => { const d = new Date(t.createdAt); return d.getMonth() === m.getMonth() && d.getFullYear() === m.getFullYear(); }); return [l.filter(t => t.checkedIn).length, l.filter(t => !t.checkedIn).length]; });
    const max = Math.max(1, ...data.map(d => d[0] + d[1]));
    return `<div class="card ch-wide"><h3>Bookings by month</h3><div style="font-size:12px;margin-bottom:8px"><b style="color:${light}">■</b> Not checked in &nbsp; <b>■</b> Checked in</div><div style="display:flex;gap:12px;height:180px;align-items:flex-end">${data.map(([a, b], i) => `<div style="flex:1;text-align:center;font-size:11px;height:100%;display:flex;flex-direction:column;justify-content:flex-end;gap:3px">${a + b || ""}<div class="ch-up" style="height:${b / max * 75}%;background:${light};border-radius:8px"></div><div class="ch-up" style="height:${a / max * 75}%;background:#1d1d1b;border-radius:8px"></div>${months[i].toLocaleString("en-US", { month: "short" })}</div>`).join("")}</div></div>`;
  };
  const recent = (tickets, events) => `<div class="card ch-wide table-wrap"><h3>Recent bookings</h3>${tickets.length ? `<table class="data"><tr><th>Code</th><th>Event</th><th>Buyer</th><th>Price</th><th>Status</th><th>Date</th></tr>${[...tickets].sort((a, b) => b.id - a.id).slice(0, 6).map(t => `<tr><td>${esc(t.code)}</td><td>${esc(t.eventTitle)}</td><td>${esc(t.userEmail)}</td><td>LKR ${price(events.find(e => e.id === t.eventId)).toLocaleString("en-US")}</td><td><span style="color:${t.checkedIn ? "#16a34a" : "#f59e0b"}">●</span> ${t.checkedIn ? "Checked in" : "Booked"}</td><td>${new Date(t.createdAt).toLocaleDateString("en-GB")}</td></tr>`).join("")}</table>` : "<p>No bookings yet.</p>"}</div>`;
  const tiles = (tickets, events) => `<div class="kpi-row ch-wide">${[["Estimated revenue", "LKR " + tickets.reduce((a, t) => a + price(events.find(e => e.id === t.eventId)), 0).toLocaleString("en-US")], ["Tickets sold", tickets.length], ["Live events", events.filter(e => e.status === "APPROVED").length], ["Waiting approval", events.filter(e => e.status !== "APPROVED").length]].map(([a, b], i) => `<div class="kpi-card ${i ? "" : "hi"}"><span>${a}</span><strong>${b}</strong></div>`).join("")}</div>`;

  const analytics = (tickets, events) => {
    const by = id => events.find(e => e.id === id), money = n => "LKR " + Math.round(n).toLocaleString("en-US");
    const sum = (list, key, val) => list.reduce((m, x) => (m[key(x)] = (m[key(x)] || 0) + val(x), m), {});
    const paid = t => price(by(t.eventId)), city = e => String(e?.venue || "Other").split(",").pop().trim();
    const total = tickets.reduce((a, t) => a + paid(t), 0), buyers = count(tickets.map(t => t.userEmail));
    const sold = count(tickets.map(t => t.eventId));
    const prices = events.map(price).filter(Boolean);
    const stats = [["Average ticket price sold", tickets.length ? money(total / tickets.length) : "No sales"], ["Average listed price", prices.length ? money(prices.reduce((a, b) => a + b, 0) / prices.length) : "None"], ["Check-in rate", tickets.length ? Math.round(tickets.filter(t => t.checkedIn).length / tickets.length * 100) + "%" : "No sales"], ["Repeat buyers", Object.values(buyers).filter(n => n > 1).length]];
    const rows = events.map(e => [e, sold[e.id] || 0]).sort((a, b) => b[1] - a[1]);
    return `<div class="kpi-row ch-wide">${stats.map(([a, b]) => `<div class="kpi-card"><span>${a}</span><strong>${b}</strong></div>`).join("")}</div>`
      + donut("Events by category", count(events.map(e => (e.category || "Other").toLowerCase())))
      + bars("Events by city", count(events.map(city)))
      + bars("Events by month", count(events.map(e => new Date(e.eventDate + "T00:00").toLocaleString("en-US", { month: "short", year: "numeric" }))))
      + bars("Listed ticket price by event", Object.fromEntries(events.map(e => [e.title, price(e)])), "LKR ")
      + bars("Revenue by city", sum(tickets, t => city(by(t.eventId)), paid), "LKR ")
      + donut("Tickets by tier", count(tickets.map(t => t.tier)))
      + bars("Bookings by weekday", count(tickets.map(t => new Date(t.createdAt).toLocaleDateString("en-US", { weekday: "long" }))))
      + (green ? bars("Revenue by organizer", sum(tickets, t => by(t.eventId)?.organizerEmail || "Unknown", paid), "LKR ") : "")
      + `<div class="card ch-wide table-wrap"><h3>Event performance</h3><table class="data"><tr><th>Event</th><th>City</th><th>Date</th><th>Days left</th><th>Tickets</th><th>Revenue</th><th>Platform 5%</th></tr>${rows.map(([e, n]) => { const revenue = tickets.filter(t => t.eventId === e.id).reduce((a, t) => a + paid(t), 0), days = Math.ceil((new Date(e.eventDate + "T00:00") - Date.now()) / 864e5); return `<tr><td>${esc(e.title)}</td><td>${esc(city(e))}</td><td>${esc(e.eventDate)}</td><td>${days < 0 ? "Ended" : days}</td><td>${n}</td><td>${money(revenue)}</td><td>${money(revenue * 0.05)}</td></tr>`; }).join("")}</table></div>`;
  };

  // Real figures and a working export on the organizer's Orders page
  const orders = (tickets, events) => {
    const page = document.getElementById("page-orders"), total = tickets.reduce((a, t) => a + price(events.find(e => e.id === t.eventId)), 0);
    page.querySelector(".kpi-row").innerHTML = [["Gross sales", "LKR " + total.toLocaleString("en-US")], ["Orders", tickets.length], ["Average order", "LKR " + Math.round(total / (tickets.length || 1)).toLocaleString("en-US")], ["Your net after 5%", "LKR " + Math.round(total * 0.95).toLocaleString("en-US")]].map(([a, b], i) => `<div class="kpi-card ${i ? "" : "blue"}"><span>${a}</span><strong>${b}</strong></div>`).join("");
    const btn = page.querySelector(".page-toolbar button");
    btn.removeAttribute("onclick");
    btn.onclick = () => document.getElementById("repCsv").click();
  };
  let box, rep, last = "";
  async function draw() {
    const me = await get("/api/auth/me"), admin = me.role === "SUPER_ADMIN";
    const [events, tickets] = await Promise.all([get(admin ? "/api/events" : "/api/events/organizer/" + encodeURIComponent(me.email)), get("/api/organizer/tickets")]);
    const key = JSON.stringify([events, tickets]);
    if (key === last) return;
    last = key;
    const by = id => events.find(e => e.id === id), revenue = {};
    tickets.forEach(t => { const c = by(t.eventId)?.category || "Other"; revenue[c] = (revenue[c] || 0) + price(by(t.eventId)); });
    const total = tickets.reduce((a, t) => a + price(by(t.eventId)), 0);
    const checked = tickets.filter(t => t.checkedIn).length;
    const [report, reportHead] = [analytics(tickets, events), `<div class="card ch-wide"><h3>Download reports</h3><p>Platform fee is 5% of ticket sales. ${green ? "Your earnings: LKR " + Math.round(total * 0.05).toLocaleString("en-US") : "Your net: LKR " + Math.round(total * 0.95).toLocaleString("en-US")}</p><button class="btn-soft" id="repCsv">Download CSV</button> <button class="btn-soft" id="repPdf">Print / Save as PDF</button></div>`];
    rep.innerHTML = reportHead + report;
    if (!green) orders(tickets, events);
    box.innerHTML = (green ? "" : tiles(tickets, events)) + monthly(tickets) + `<div class="ch-strip ch-wide">${events.map(e => `<div class="ch-pic"><img src="${e.imagePath ? "sources/" + encodeURIComponent(e.imagePath) : "aluth-kalawak-poster.jpg"}" alt=""><span>${esc(e.title)}</span></div>`).join("")}</div>`
      + trend(tickets) + bars("Top events by tickets", count(tickets.map(t => t.eventTitle))) + bars("Estimated revenue by category", revenue, "LKR ")
      + donut("Event status", count(events.map(e => e.status))) + donut("Check-ins", tickets.length ? { "Checked in": checked, "Not yet": tickets.length - checked } : {})  + recent(tickets, events);
    document.getElementById("repPdf").onclick = () => print();
    document.getElementById("repCsv").onclick = () => {
      const rows = [["Code", "Event", "Buyer", "Price", "Platform fee 5%", "Organizer net"], ...tickets.map(t => { const p = price(by(t.eventId)); return [t.code, t.eventTitle, t.userEmail, p, p * 0.05, p * 0.95]; })];
      const a = document.createElement("a");
      a.href = URL.createObjectURL(new Blob([rows.map(r => r.map(v => '"' + String(v).replace(/^[=+@-]/, "'$&").replace(/"/g, '""') + '"').join(",")).join("\n")], { type: "text/csv" }));
      a.download = "eventra-report.csv"; a.click();
    };
  }

  const adminKpis = document.getElementById("kpis"), orgPage = document.getElementById("page-overview");
  box = document.createElement("div");
  box.className = "ch";
  if (adminKpis) adminKpis.after(box);
  else if (orgPage) {
    orgPage.append(box);
    const s = orgPage.querySelector(".bento-bottom"); if (s) s.style.display = "none"; // hides sample figures
    const t = orgPage.querySelector(".bento-top"); if (t) t.style.display = "none";
  } else return;
  rep = document.createElement("div");
  rep.className = "ch";
  document.getElementById(adminKpis ? "reports" : "page-reports").prepend(rep);
  const run = () => draw().catch(() => {});
  run();
  setInterval(run, 15000);
})();
