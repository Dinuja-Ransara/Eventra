// Custom line icons in place of emojis, and travel-focused wording
(() => {
  const P = {
    pin: "M12 21s7-6.2 7-11.5a7 7 0 1 0-14 0C5 14.800 12 21 12 21zM12 12a2.500 2.500 0 1 0 0-5 2.500 2.500 0 0 0 0 5z",
    cal: "M4 6h16v14H4zM4 10h16M8 3v5M16 3v5", purse: "M5 9h14l1 11H4zM8 9a4 4 0 0 1 8 0M12 13v3",
    group: "M9 11a3 3 0 1 0 0-6 3 3 0 0 0 0 6zM3 20c0-7 12-7 12 0M16 5.500a3 3 0 0 1 0 5.500M17 14c3 .500 4 3 4 6",
    bell: "M6 17V11a6 6 0 0 1 12 0v6l2 2H4zM10 21h4", ticket: "M3 7h18v3a2 2 0 0 0 0 4v3H3v-3a2 2 0 0 0 0-4zM15 7v10",
    tag: "M3 12V4h8l10 10-8 8zM7.500 8.500h.100", spark: "M12 3q1 8 9 9-8 1-9 9-1-8-9-9 8-1 9-9z",
    mail: "M3 6h18v12H3zM3 7l9 7 9-7", horn: "M4 10v4h3l9 5V5l-9 5zM19 9q2 3 0 6", wait: "M7 3h10M7 21h10M8 3c0 7 8 11 8 18M16 3c0 7-8 11-8 18",
    compass: "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM16 8l-2 6-6 2 2-6z", lamp: "M12 3q5 6 0 9-5-3 0-9zM4 14h16q-2 6-8 6t-8-6z",
    note: "M9 18V5l11-2v12M9 18a3 2.500 0 1 1-6 0 3 2.500 0 0 1 6 0zM20 15a3 2.500 0 1 1-6 0 3 2.500 0 0 1 6 0z",
    bowl: "M3 11h18a9 8 0 0 1-18 0zM8 7q-1-2 1-4M13 7q-1-2 1-4", mask: "M4 4h16v7a8 9 0 0 1-16 0zM8 9h2M14 9h2M9 14q3 3 6 0",
    wave: "M2 16q5-5 10 0t10 0M2 20q5-5 10 0t10 0M7 12a6 6 0 0 1 11-3", user: "M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8zM4 21c0-8 16-8 16 0",
    sun: "M3 17h18M7 17a5 5 0 0 1 10 0M12 5v3M4.500 9.500l2 2M19.500 9.500l-2 2M7 21h10", moon: "M20 14A8.500 8.500 0 1 1 10 4a7 7 0 0 0 10 10z",
    heart: "M12 20S3 14.500 3 8.500C3 4 9 3 12 7c3-4 9-3 9 1.500C21 14.500 12 20 12 20z", star: "M12 3l2.600 6 6.400.600-4.800 4.300 1.400 6.300-5.600-3.300-5.600 3.300 1.400-6.300L3 9.600 9.400 9z",
    chart: "M4 20V4M4 20h16M8 16v-4M12 16V8M16 16v-6", gear: "M12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6zM12 2v3M12 19v3M2 12h3M19 12h3M5 5l2 2M17 17l2 2M5 19l2-2M17 7l2-2", home: "M3 11l9-8 9 8M5 10v11h14V10"
  };
  const E = { "📍": "pin", "📅": "cal", "🗓": "cal", "💰": "purse", "👥": "group", "🔔": "bell", "🎟": "ticket", "🏷": "tag", "✨": "spark", "✦": "spark", "✉": "mail", "📢": "horn", "⏳": "wait", "🧭": "compass", "🪔": "lamp", "🎶": "note", "🎵": "note", "🍛": "bowl", "🎨": "mask", "🏄": "wave", "👤": "user", "📊": "chart", "🌅": "sun", "🌇": "sun", "☀": "sun", "🌙": "moon", "♡": "heart", "♥": "heart", "☆": "star", "★": "star" };
  const svg = n => `<svg class="cy-ico" viewBox="0 0 24 24" aria-hidden="true"><path d="${P[n]}"/></svg>`;
  const re = new RegExp("(" + Object.keys(E).join("|") + ")\\uFE0F?", "u");
  const words = {
    "Upcoming Events": "Journeys worth timing", "Plan Your Next Night Out": "Plan your island escape", "Live Event Feed": "Postcards from the island",
    "Upcoming": "Festivals & trips", "Nearby": "Near you", "Live Feed": "Postcards", "Plan Event": "Trip planner", "Post Update": "Share a moment", "Tickets": "My passes", "Saved": "Wishlist",
    "Where every event finds its crowd.": "Every journey has a festival waiting.", "Welcome back": "Welcome back, traveller",
    "Full control of events, tickets and accounts.": "Watch over every festival, tour and traveller on the island.",
    "Let's look at your live events and ticket activity overview.": "See how travellers are finding your experiences.",
    "Create Event": "Create experience", "✦ Create Event": "✦ Create experience", "Attendees & Check-in": "Travellers & Check-in", "Discover Events": "Discover journeys"
  };
  function walk(root) {
    const w = document.createTreeWalker(root, NodeFilter.SHOW_TEXT), list = [];
    while (w.nextNode()) list.push(w.currentNode);
    list.forEach(n => {
      const box = n.parentElement;
      if (!box || box.closest("script,style,textarea,input,svg")) return;
      let t = n.nodeValue;
      const key = t.trim();
      if (Object.hasOwn(words, key)) t = t.replace(key, words[key]);
      t = t.replace(/Eventara(?![\w.]*\.com)(?!\.)/g, "Eventra");
      if (re.test(t) && box.tagName !== "OPTION") {
        const parts = t.split(new RegExp(re.source, "gu"));
        n.replaceWith(...parts.map((p, i) => { if (i % 2 === 0) return document.createTextNode(p); const s = document.createElement("span"); s.innerHTML = svg(E[p]); return s; }));
      } else if (t !== n.nodeValue) n.nodeValue = t;
    });
  }
  const b = document.body;
  b.classList.add(document.getElementById("kpis") ? "cy-admin" : document.getElementById("page-overview") ? "cy-org" : document.getElementById("cardGrid") ? "cy-home" : "cy-auth");
  if (document.getElementById("kpis")) {
    const icons = { overview: "home", events: "cal", organizers: "lamp", attendees: "group", orders: "ticket", users: "user", feed: "mail", reports: "chart", settings: "gear", audit: "wait" };
    document.querySelectorAll(".rail [data-page]").forEach(x => { if (icons[x.dataset.page]) x.firstElementChild.innerHTML = svg(icons[x.dataset.page]); });
  }
  walk(b);
  new MutationObserver(m => m.forEach(r => r.addedNodes.forEach(n => walk(n.nodeType === 3 ? n.parentNode || b : n)))).observe(b, { childList: true, subtree: true });
})();
