package com.eventmanagement.portal.config;

import com.eventmanagement.portal.model.*;
import com.eventmanagement.portal.repository.*;
import jakarta.servlet.http.*;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.*;
import java.io.IOException;
import java.time.Instant;

@Configuration
public class PlatformGuard implements WebMvcConfigurer, HandlerInterceptor {
    private final UserRepository users;
    private final SettingRepository settings;
    private final AuditLogRepository audit;

    public PlatformGuard(UserRepository users, SettingRepository settings, AuditLogRepository audit) {
        this.users = users;
        this.settings = settings;
        this.audit = audit;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this).order(-1);
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws IOException {
        String path = req.getServletPath();
        HttpSession session = req.getSession(false);
        Object role = null;
        // Suspended, deleted or re-assigned accounts take effect immediately
        if (session != null && session.getAttribute("email") != null) {
            User u = users.findByEmail((String) session.getAttribute("email"));
            if (u == null || !u.isApproved()) {
                session.invalidate();
            } else {
                session.setAttribute("role", u.getRole());
                role = u.getRole();
            }
        }
        if (req.getMethod().equals("GET") || !path.startsWith("/api/") || role == Role.SUPER_ADMIN
                || path.equals("/api/auth/login") || path.equals("/api/auth/logout")) return true;
        String blocked = on("maintenance") ? "The platform is under maintenance"
                : path.equals("/api/auth/register") && on("closeRegistration") ? "Registration is closed"
                : path.startsWith("/api/tickets") && on("pauseSales") ? "Ticket sales are paused" : null;
        if (blocked == null) return true;
        res.setStatus(503);
        res.setContentType("application/json");
        res.getWriter().write("{\"success\":false,\"message\":\"" + blocked + "\"}");
        return false;
    }

    @Override
    public void afterCompletion(HttpServletRequest req, HttpServletResponse res, Object handler, Exception ex) {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("email") == null || req.getMethod().equals("GET")
                || !req.getServletPath().startsWith("/api/") || ex != null || res.getStatus() >= 400) return;
        String query = req.getQueryString() == null ? "" : "?" + req.getQueryString();
        audit.save(new AuditLog(null, Instant.now().toString(), (String) session.getAttribute("email"),
                req.getMethod() + " " + req.getServletPath() + query));
    }

    private boolean on(String name) {
        return settings.findById(name).map(s -> "true".equals(s.getValue())).orElse(false);
    }
}
