# Run Eventra on your computer

1. Install JDK 17 and check it with `java -version`.
2. Open a terminal in the project folder.
3. Windows: `.\mvnw.cmd spring-boot:run` (macOS or Linux: `sh mvnw spring-boot:run`). The first run needs internet.
4. Open http://localhost:8080

Demo logins: admin@eventara.com / admin123, org@eventara.com / org123, user@eventara.com / user123.
Change these before anyone else can reach the app.

Data is saved in `data`, uploads in `uploads`. Run from the project folder each time.

To open it from a phone on the same Wi-Fi, use http://YOUR-PC-IP:8080 and allow Java through the firewall.

Docker: `docker build -t eventra .` then
`docker run -p 8080:8080 -v eventra-data:/app/data -v eventra-uploads:/app/uploads eventra`
