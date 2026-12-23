package com.eventmanagement.portal.controller;

import com.eventmanagement.portal.model.*;
import com.eventmanagement.portal.repository.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.*;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

// Google and Facebook sign-in for attendee accounts
@RestController
@RequestMapping("/api/oauth")
public class OAuthController {
    private final UserRepository users;
    private final SettingRepository settings;
    private final Environment env;

    public OAuthController(UserRepository users, SettingRepository settings, Environment env) {
        this.users = users;
        this.settings = settings;
        this.env = env;
    }

    @GetMapping("/{provider}")
    public void start(@PathVariable("provider") String provider, HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        boolean google = provider.equals("google");
        String id = env.getProperty((google ? "GOOGLE" : "FACEBOOK") + "_CLIENT_ID", "");
        if (id.isEmpty()) {
            res.sendRedirect("/login.html?social=setup");
            return;
        }
        String state = UUID.randomUUID().toString();
        req.getSession().setAttribute("oauthState", state);
        res.sendRedirect((google ? "https://accounts.google.com/o/oauth2/v2/auth?scope=openid%20email%20profile"
                : "https://www.facebook.com/dialog/oauth?scope=email,public_profile")
                + "&response_type=code&client_id=" + enc(id) + "&redirect_uri=" + enc(callback(provider))
                + "&state=" + state);
    }

    @GetMapping("/{provider}/callback")
    public void finish(@PathVariable("provider") String provider,
            @RequestParam(name = "code", required = false) String code,
            @RequestParam(name = "state", required = false) String state,
            HttpServletRequest req, HttpServletResponse res) throws IOException, InterruptedException {
        boolean google = provider.equals("google");
        HttpSession session = req.getSession();
        Object expected = session.getAttribute("oauthState");
        session.removeAttribute("oauthState");
        if (code == null || expected == null || !expected.equals(state)) {
            res.sendRedirect("/login.html?social=failed");
            return;
        }
        String prefix = google ? "GOOGLE" : "FACEBOOK";
        String form = "grant_type=authorization_code&code=" + enc(code) + "&redirect_uri=" + enc(callback(provider))
                + "&client_id=" + enc(env.getProperty(prefix + "_CLIENT_ID", ""))
                + "&client_secret=" + enc(env.getProperty(prefix + "_CLIENT_SECRET", ""));
        JsonNode token = call(HttpRequest.newBuilder(URI.create(google ? "https://oauth2.googleapis.com/token"
                : "https://graph.facebook.com/oauth/access_token"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form)));
        JsonNode me = call(HttpRequest.newBuilder(URI.create(google ? "https://openidconnect.googleapis.com/v1/userinfo"
                : "https://graph.facebook.com/me?fields=name,email"))
                .header("Authorization", "Bearer " + token.path("access_token").asText()));
        String email = me.path("email").asText("").trim().toLowerCase();
        if (email.isEmpty() || (google && !me.path("email_verified").asBoolean())) {
            res.sendRedirect("/login.html?social=failed");
            return;
        }
        User user = users.findByEmail(email);
        if (user == null) {
            if (settings.findById("closeRegistration").map(s -> "true".equals(s.getValue())).orElse(false)) {
                res.sendRedirect("/login.html?social=closed");
                return;
            }
            user = new User();
            user.setName(me.path("name").asText("Guest"));
            user.setEmail(email);
            user.setPassword(new BCryptPasswordEncoder().encode(UUID.randomUUID().toString()));
            user.setRole(Role.USER);
            user.setApproved(true);
            users.save(user);
        }
        // Organizer and admin accounts must use their password
        if (user.getRole() != Role.USER || !user.isApproved()) {
            res.sendRedirect("/login.html?social=password");
            return;
        }
        req.changeSessionId();
        session.setAttribute("email", user.getEmail());
        session.setAttribute("role", user.getRole());
        session.setAttribute("name", user.getName());
        res.sendRedirect("/index.html");
    }

    private String callback(String provider) {
        return env.getProperty("APP_BASE_URL", "http://localhost:8080") + "/api/oauth/" + provider + "/callback";
    }

    private static JsonNode call(HttpRequest.Builder request) throws IOException, InterruptedException {
        HttpResponse<String> response = HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.ofString());
        return new ObjectMapper().readTree(response.body());
    }

    private static String enc(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
