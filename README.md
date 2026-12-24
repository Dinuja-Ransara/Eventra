<div align="center"><img src="src/main/resources/static/img/eventra-logo.png" alt="Eventra Logo" width="120" />EventraSri Lanka's modern event discovery, live community feed, and QR ticketing platform.<p>
<a href="https://eventra-s2y0.onrender.com" target="_blank">
<img src="https://img.shields.io/badge/LIVE%20DEMO-eventra--s2y0.onrender.com-3b82f6?style=for-the-badge&logo=render&logoColor=white" alt="Live Demo" />
</a>
<a href="https://github.com/Dinuja-Ransara/Eventra" target="_blank">
<img src="https://img.shields.io/github/stars/Dinuja-Ransara/Eventra?style=for-the-badge&logo=github&color=6366f1" alt="GitHub Stars" />
</a>
<img src="https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 17" />
<img src="https://img.shields.io/badge/Spring%20Boot-3.4.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot" />
<img src="https://img.shields.io/badge/Docker-Enabled-2496ED?style=for-the-badge&logo=docker&logoColor=white" alt="Docker" />
</p><p>
<img src="https://img.shields.io/badge/PostgreSQL-Neon%20Cloud-4169E1?style=flat-square&logo=postgresql&logoColor=white" alt="PostgreSQL" />
<img src="https://img.shields.io/badge/OAuth%202.0-Google-EA4335?style=flat-square&logo=google&logoColor=white" alt="Google OAuth" />
<img src="https://img.shields.io/badge/OAuth%202.0-Facebook-1877F2?style=flat-square&logo=facebook&logoColor=white" alt="Facebook OAuth" />
<img src="https://img.shields.io/badge/Charts-Chart.js-FF6384?style=flat-square&logo=chartdotjs&logoColor=white" alt="Chart.js" />
<img src="https://img.shields.io/badge/Uptime-UptimeRobot-3BD671?style=flat-square&logo=uptimerobot&logoColor=white" alt="UptimeRobot" />
</p><p>
<a href="https://skillicons.dev">
<img src="https://skillicons.dev/icons?i=java,spring,postgres,docker,html,css,js,maven,git,github,vscode&theme=dark" alt="Tech Stack Icons" />
</a>
</p></div>OverviewFinding concerts, cultural festivals, pop-culture conventions, food nights, and coastal sessions in Sri Lanka often means digging through scattered social pages and group chats. Eventra brings event discovery, real-time community updates, QR pass booking, and organizer/admin management into one platform.ExperienceThemeHighlightsPublic & AttendeesArctic Cobalt (#070b14 / #3b82f6 / #6366f1)Discovery, filters, trending cards, live feed, QR passesOrganizersBlue Workspace (theme-blue.css)Scoped events, multi-tier tickets, analytics modal, check-insSuper AdminsGreen Workspace (theme-green.css)Event approvals, trending spotlight, user & feed moderationKey FeaturesAttendeesSmart Event Discovery: Browse events across Colombo, Kandy, Galle, Mirissa, and Nuwara Eliya by city, category, date, or LKR budget.Trending Spotlight Cards: Clear poster previews with bottom-anchored details and instant hover animations.Instant QR Pass Booking: Pick ticket tiers and quantities, view QR passes in your profile, and launch Google Maps directions.Open Community Live Feed: Any signed-in user (USER, ORGANIZER, or SUPER_ADMIN) can publish updates immediately, filter by tag, and edit or delete their own posts.Social Sign-In: One-click attendee login via Google and Facebook OAuth 2.0.OrganizersStrictly Scoped Dashboard: Organizers manage only their own events, revenue metrics, tickets, and attendee check-ins.Upgraded Event Form:Separate Location / Venue and City fieldsSingle dates or Date Ranges (YYYY-MM-DD to YYYY-MM-DD)Preset or manually typed categoriesDynamic multiple ticket tiers & prices (e.g., General: LKR 2500 | VIP: LKR 6000)Event-by-Event Analytics Modal: Click any event card to view status, trending badge, tickets sold, estimated revenue (LKR), and per-tier breakdown.Super AdminsApproval & Trending Controls: Approve, unpublish, edit, delete, or feature events as trending.Platform Moderation: Manage accounts, announcements, ticket sales, audit logs, and analytics across all events.Tech StackCategoryTechnologiesBackendFrontendDatabaseAuth & SecurityHosting & DevOpsProject StructureEventra/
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
Run Locallygit clone https://github.com/Dinuja-Ransara/Eventra.git
cd Eventra
./mvnw spring-boot:run
On Windows PowerShell:.\mvnw.cmd spring-boot:run
Visit http://localhost:8080. Local mode uses a persistent H2 file database (./data/eventradb) with zero extra setup.<details>
<summary><strong>Environment Variables & Docker Deployment (Click to expand)</strong></summary>Environment VariablesVariableDescriptionDefault / ExamplePORTServer HTTP port8080SPRING_DATASOURCE_URLJDBC URL for PostgreSQLjdbc:postgresql://<host>/neondb?sslmode=requireSPRING_DATASOURCE_DRIVER_CLASS_NAMEJDBC driver classorg.postgresql.DriverSPRING_DATASOURCE_USERNAMEDatabase username—SPRING_DATASOURCE_PASSWORDDatabase password—APP_BASE_URLPublic app URL (no trailing slash)https://eventra-s2y0.onrender.comGOOGLE_CLIENT_IDGoogle OAuth 2.0 Client ID—GOOGLE_CLIENT_SECRETGoogle OAuth 2.0 Client Secret—FACEBOOK_CLIENT_IDMeta / Facebook App ID—FACEBOOK_CLIENT_SECRETMeta / Facebook App Secret—OAuth Callback URLsGoogle: <APP_BASE_URL>/api/oauth/google/callbackFacebook: <APP_BASE_URL>/api/oauth/facebook/callbackRun with Dockerdocker build -t eventra:latest .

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
</details>Demo AccountsSeeded automatically on startup via DataSeeder.java:RoleEmailPasswordAttendee (USER)user@eventara.comuser123Organizer (ORGANIZER)org@eventara.comorg123(Admin credentials and extra sample accounts can be configured inside DataSeeder.java before deploying publicly.)<div align="center">Built by Dinuja Ransara<a href="https://eventra-s2y0.onrender.com" target="_blank">
<img src="https://img.shields.io/badge/Try%20Eventra-Live-3b82f6?style=for-the-badge&logo=render&logoColor=white" alt="Try Eventra" />
</a>
<a href="https://github.com/Dinuja-Ransara" target="_blank">
<img src="https://img.shields.io/badge/GitHub-Dinuja--Ransara-181717?style=for-the-badge&logo=github&logoColor=white" alt="GitHub Profile" />
</a></div>