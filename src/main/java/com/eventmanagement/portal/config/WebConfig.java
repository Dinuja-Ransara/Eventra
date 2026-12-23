package com.eventmanagement.portal.config;

import com.eventmanagement.portal.model.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
        // New uploads come from ./uploads, bundled images from inside the JAR
        registry.addResourceHandler("/sources/**")
                .addResourceLocations("file:./uploads/", "classpath:/static/sources/");
    }

    @Override
    public void addInterceptors(@NonNull InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(@NonNull HttpServletRequest req, @NonNull HttpServletResponse res,
                    @NonNull Object handler) throws Exception {
                String page = req.getServletPath().substring(1);
                if (!page.endsWith(".html")) return true;
                HttpSession session = req.getSession(false);
                Object role = session == null ? null : session.getAttribute("role");
                boolean allowed = true;
                if (page.startsWith("admin-")) {
                    allowed = role == Role.SUPER_ADMIN;
                } else if (page.startsWith("organizer-") || page.equals("dashboard.html")
                        || page.equals("create-event.html")) {
                    allowed = role == Role.ORGANIZER || role == Role.SUPER_ADMIN;
                } else if (page.startsWith("user-")) {
                    allowed = role != null;
                }
                if (!allowed) res.sendRedirect(req.getContextPath() + "/login.html");
                return allowed;
            }
        });
    }
}
