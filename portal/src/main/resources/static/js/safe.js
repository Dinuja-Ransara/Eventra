// Escapes saved text before it goes into innerHTML
function esc(v) {
  return String(v ?? "").replace(/[&<>"'`\\]/g, c => "&#" + c.charCodeAt(0) + ";");
}

// Resolve uploaded/bundled event poster path safely
function resolveEventImg(imagePath) {
  const clean = (imagePath || "").trim();
  if (!clean || clean === "aluth-kalawak-poster.jpg") return "aluth-kalawak-poster.jpg";
  if (clean.startsWith("sources/") || clean.startsWith("http://") || clean.startsWith("https://")) return clean;
  return `sources/${clean}`;
}

// Sync sessionStorage with the server-side HttpSession cookie
async function syncSessionWithServer() {
  try {
    const res = await fetch("/api/auth/me");
    if (res.ok) {
      const me = await res.json();
      if (me && me.loggedIn) {
        sessionStorage.setItem("isLoggedIn", "true");
        sessionStorage.setItem("userEmail", me.email);
        sessionStorage.setItem("userRole", me.role);
        sessionStorage.setItem("userName", me.name || "User");
        return me;
      }
    }
    if (res.status === 401) {
      sessionStorage.removeItem("isLoggedIn");
      sessionStorage.removeItem("userEmail");
      sessionStorage.removeItem("userRole");
      sessionStorage.removeItem("userName");
    }
  } catch (err) {
    console.warn("Session sync skipped:", err);
  }
  return null;
}

// End the server session on logout
document.addEventListener("click", e => {
  if (e.target.closest("#logout-link, #logout-btn")) fetch("/api/auth/logout", { method: "POST", keepalive: true });
}, true);
