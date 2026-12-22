// Show a limited number of cards with a "View all" button
[["cardGrid", 8, "events"], ["gfStream", 3, "posts"]].forEach(([id, limit, name]) => {
  const list = document.getElementById(id);
  if (!list) return;
  const btn = document.createElement("button");
  btn.type = "button";
  btn.style.cssText = "display:block;margin:24px auto;padding:12px 28px;border:0;border-radius:999px;background:#111512;color:#fff;font-weight:700;cursor:pointer";
  list.after(btn);
  let open = false;
  const apply = () => {
    [...list.children].forEach((c, i) => c.style.display = !open && i >= limit ? "none" : "");
    btn.hidden = list.children.length <= limit;
    btn.style.display = btn.hidden ? "none" : "block";
    btn.textContent = open ? "Show less" : `View all ${list.children.length} ${name}`;
  };
  btn.onclick = () => { open = !open; apply(); if (!open) list.scrollIntoView({ behavior: "smooth" }); };
  new MutationObserver(apply).observe(list, { childList: true });
  apply();
});
