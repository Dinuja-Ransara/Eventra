&lt;p align=&quot;center&quot;&gt;
  &lt;img src=&quot;src/main/resources/static/img/eventra-logo.png&quot; alt=&quot;Eventra Logo&quot; width=&quot;110&quot; /&gt;
&lt;/p&gt;

&lt;h1 align=&quot;center&quot;&gt;Eventra&lt;/h1&gt;

&lt;p align=&quot;center&quot;&gt;
  &lt;strong&gt;Sri Lanka&#39;s modern event discovery, live community feed, and QR ticketing platform.&lt;/strong&gt;
&lt;/p&gt;

&lt;p align=&quot;center&quot;&gt;
  &lt;a href=&quot;https://eventra-s2y0.onrender.com&quot;&gt;
    &lt;img src=&quot;https://img.shields.io/badge/Live%20Demo-eventra--s2y0.onrender.com-3b82f6?style=for-the-badge&amp;logo=render&amp;logoColor=white&quot; alt=&quot;Live Demo&quot; /&gt;
  &lt;/a&gt;
  &lt;img src=&quot;https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&amp;logo=openjdk&amp;logoColor=white&quot; alt=&quot;Java 17&quot; /&gt;
  &lt;img src=&quot;https://img.shields.io/badge/Spring%20Boot-3.4.5-6DB33F?style=for-the-badge&amp;logo=springboot&amp;logoColor=white&quot; alt=&quot;Spring Boot 3.4.5&quot; /&gt;
  &lt;img src=&quot;https://img.shields.io/badge/PostgreSQL-Neon-4169E1?style=for-the-badge&amp;logo=postgresql&amp;logoColor=white&quot; alt=&quot;PostgreSQL&quot; /&gt;
  &lt;img src=&quot;https://img.shields.io/badge/Docker-Ready-2496ED?style=for-the-badge&amp;logo=docker&amp;logoColor=white&quot; alt=&quot;Docker&quot; /&gt;
&lt;/p&gt;

&lt;p align=&quot;center&quot;&gt;
  &lt;img src=&quot;https://img.shields.io/badge/Auth-Google%20OAuth-EA4335?style=flat-square&amp;logo=google&amp;logoColor=white&quot; alt=&quot;Google OAuth&quot; /&gt;
  &lt;img src=&quot;https://img.shields.io/badge/Auth-Facebook%20OAuth-1877F2?style=flat-square&amp;logo=facebook&amp;logoColor=white&quot; alt=&quot;Facebook OAuth&quot; /&gt;
  &lt;img src=&quot;https://img.shields.io/badge/Frontend-HTML5%20%7C%20CSS3%20%7C%20JS-6366f1?style=flat-square&amp;logo=javascript&amp;logoColor=white&quot; alt=&quot;Frontend&quot; /&gt;
  &lt;img src=&quot;https://img.shields.io/badge/Build-Maven-C71A36?style=flat-square&amp;logo=apachemaven&amp;logoColor=white&quot; alt=&quot;Maven&quot; /&gt;
  &lt;img src=&quot;https://img.shields.io/badge/Local%20DB-H2-0f172a?style=flat-square&quot; alt=&quot;H2&quot; /&gt;
&lt;/p&gt;

---

## Overview

Finding concerts, cultural festivals, pop-culture conventions, food nights, and coastal sessions in Sri Lanka often means digging across scattered social pages and group chats. **Eventra** brings event discovery, real-time community updates, QR pass booking, and organizer/admin management into a single platform.

- **Public & User Experience** styled in the **Arctic Cobalt** dark glass theme (`#070b14` / `#0e1629` / `#3b82f6` / `#6366f1`).
- **Organizer Dashboard** styled in a clean **Blue** workspace (`theme-blue.css`).
- **Super Admin Dashboard** styled in a clean **Green** workspace (`theme-green.css`).

---

## Key Features

### For Attendees
- **Event Discovery & Filtering**: Browse events across Colombo, Kandy, Galle, Mirissa, Nuwara Eliya, and more by city, category, date, or LKR budget.
- **Featured & Trending Spotlight**: Highlighted trending cards with clear poster previews and bottom-anchored details.
- **Instant QR Pass Booking**: Choose ticket tiers, quantity, and view booked QR passes from your profile.
- **Community Live Feed**: Any signed-in user (`USER`, `ORGANIZER`, or `SUPER_ADMIN`) can publish live updates immediately, filter posts, and edit or delete their own posts.
- **Social Sign-In**: One-click attendee login with **Google** and **Facebook** OAuth 2.0.
- **Wishlist & Directions**: Save favorite events and open Google Maps directions directly from event details.

### For Organizers
- **Scoped Dashboard**: Organizers view and manage **only their own events**, charts, tickets, and check-ins.
- **Flexible Event Creation**:
  - Separate **Location / Venue** and **City** fields
  - Single dates or **Date Ranges** (`YYYY-MM-DD to YYYY-MM-DD`)
  - Preset or **manually typed categories**
  - Dynamic **multiple ticket tiers & prices** (e.g., `General: LKR 2500 | VIP: LKR 6000`)
  - Poster image upload with automatic enhancement
- **Event-by-Event Analytics Modal**: Click any event card to inspect status, trending badge, tickets sold, estimated revenue (LKR), and per-tier breakdown.
- **Attendee Check-In**: Mark ticket holders checked in/out in real time.

### For Super Admins
- **Event Approval & Trending Controls**: Approve, unpublish, edit, delete, or feature events as trending.
- **User & Feed Moderation**: Manage accounts, review platform-wide ticket sales, announcements, audit logs, and analytics modals across every event.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Backend** | Java 17, Spring Boot 3.4.5, Spring Data JPA, Spring Security (BCrypt) |
| **Database** | PostgreSQL (Neon cloud) & H2 file database (local fallback) |
| **Authentication** | Server-side `HttpSession` + Google & Facebook OAuth 2.0 |
| **Frontend** | HTML5, CSS3, Vanilla JavaScript, Chart.js |
| **Deployment** | Docker (multi-stage Maven build + Eclipse Temurin 17 JRE) on Render |

---

## Project Structure

```text
Eventra/
├── Dockerfile
├── pom.xml
└── src/main/
    ├── java/com/eventmanagement/portal/
    │   ├── config/         # DataSeeder, Thumbnails, WebConfig, PlatformGuard
    │   ├── controller/     # Auth, OAuth, Event, Ticket, Hub, Admin, Message
    │   ├── model/          # User, Event, Ticket, Post, Role, Setting, AuditLog
    │   └── repository/     # Spring Data JPA repositories
    └── resources/
        ├── application.properties
        └── static/
            ├── index.html
            ├── login.html / register.html
            ├── event.html / event-details.html
            ├── user-profile.html / user-tickets.html / user-saved.html
            ├── dashboard.html / create-event.html / organizer-*.html
            ├── admin-dashboard.html
            ├── css/        # eventara-theme.css (Arctic Cobalt), theme-blue.css, theme-green.css
            ├── js/         # hub.js, ceylon.js, charts.js, safe.js, data.js
            ├── img/        # eventra-logo.png
            └── sources/    # Bundled event posters
```

---

## Running Locally

### Prerequisites
- **Java 17**
- **Maven 3.9+** (or use the included `./mvnw` wrapper)

### Start the App
```bash
git clone https://github.com/Dinuja-Ransara/Eventra.git
cd Eventra
./mvnw spring-boot:run
```

On Windows PowerShell:
```powershell
.\mvnw.cmd spring-boot:run
```

Open **`http://localhost:8080`** in your browser. By default, local mode uses a persistent **H2 file database** at `./data/eventradb` — no external database setup needed.

---

## Environment Variables (Cloud & OAuth)

| Variable | Description | Default / Example |
| :--- | :--- | :--- |
| `PORT` | Server HTTP port | `8080` |
| `SPRING_DATASOURCE_URL` | JDBC URL for PostgreSQL | `jdbc:postgresql://<host>/neondb?sslmode=require` |
| `SPRING_DATASOURCE_DRIVER_CLASS_NAME` | JDBC driver class | `org.postgresql.Driver` |
| `SPRING_DATASOURCE_USERNAME` | Database username | — |
| `SPRING_DATASOURCE_PASSWORD` | Database password | — |
| `APP_BASE_URL` | Public app URL *(no trailing slash)* | `http://localhost:8080` |
| `GOOGLE_CLIENT_ID` | Google OAuth 2.0 Client ID | — |
| `GOOGLE_CLIENT_SECRET` | Google OAuth 2.0 Client Secret | — |
| `FACEBOOK_CLIENT_ID` | Meta / Facebook App ID | — |
| `FACEBOOK_CLIENT_SECRET` | Meta / Facebook App Secret | — |

### OAuth Callback URLs
- **Google**: `<APP_BASE_URL>/api/oauth/google/callback`
- **Facebook**: `<APP_BASE_URL>/api/oauth/facebook/callback`

---

## Docker Deployment

```bash
docker build -t eventra:latest .

docker run -d \
  --name eventra \
  --restart unless-stopped \
  -p 8080:8080 \
  -e PORT=8080 \
  -e APP_BASE_URL="https://your-domain.com" \
  -e SPRING_DATASOURCE_URL="jdbc:postgresql://<host>/neondb?sslmode=require" \
  -e SPRING_DATASOURCE_DRIVER_CLASS_NAME="org.postgresql.Driver" \
  -e SPRING_DATASOURCE_USERNAME="<db_user>" \
  -e SPRING_DATASOURCE_PASSWORD="<db_password>" \
  -v $(pwd)/uploads:/app/uploads \
  eventra:latest
```

---

## Demo Accounts

Seeded automatically on first startup via `DataSeeder.java`:

| Role | Email | Password |
| :--- | :--- | :--- |
| **Attendee (`USER`)** | `user@eventara.com` | `user123` |
| **Organizer (`ORGANIZER`)** | `org@eventara.com` | `org123` |

*(Admin credentials and additional sample accounts can be reviewed or changed inside `DataSeeder.java` before production use.)*

---

## Author

**Dinuja Ransara**
- Live Demo: [eventra-s2y0.onrender.com](https://eventra-s2y0.onrender.com)
- GitHub: [@Dinuja-Ransara](https://www.google.com/search?q=https%3A%2F%2Fgithub.com%2FDinuja-Ransara)
