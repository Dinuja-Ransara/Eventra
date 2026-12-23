package com.eventmanagement.portal.controller;

import com.eventmanagement.portal.model.*;
import com.eventmanagement.portal.repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestController
@RequestMapping("/api")
public class PlatformController {
    private final UserRepository users;
    private final SettingRepository settings;
    private final AuditLogRepository audit;
    private final TicketRepository tickets;

    public PlatformController(UserRepository users, SettingRepository settings, AuditLogRepository audit,
            TicketRepository tickets) {
        this.users = users;
        this.settings = settings;
        this.audit = audit;
        this.tickets = tickets;
    }

    @GetMapping("/announcement")
    public Map<String, String> announcement() {
        return Map.of("text", settings.findById("announcement").map(Setting::getValue).orElse(""));
    }

    @GetMapping("/admin/settings")
    public Map<String, String> settings(HttpSession session) {
        requireAdmin(session);
        Map<String, String> all = new HashMap<>();
        settings.findAll().forEach(s -> all.put(s.getName(), s.getValue()));
        return all;
    }

    @PutMapping("/admin/settings")
    public void save(@RequestBody Map<String, String> body, HttpSession session) {
        requireAdmin(session);
        body.forEach((k, v) -> settings.save(new Setting(k, v)));
    }

    @GetMapping("/admin/audit")
    public List<AuditLog> audit(HttpSession session) {
        requireAdmin(session);
        return audit.findAll(Sort.by(Sort.Direction.DESC, "id")).stream().limit(200).toList();
    }

    @PutMapping("/admin/users/{id}")
    public void editUser(@PathVariable("id") Long id, @RequestBody Map<String, String> body, HttpSession session) {
        requireAdmin(session);
        User u = users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Role role = Role.valueOf(body.get("role"));
        if (u.getEmail().equals(session.getAttribute("email")) && role != u.getRole()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You can't change your own role");
        }
        u.setName(body.get("name"));
        u.setRole(role);
        String password = body.get("password");
        if (password != null && !password.isEmpty()) {
            if (password.length() < 6) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password too short");
            u.setPassword(new BCryptPasswordEncoder().encode(password));
        }
        users.save(u);
    }

    @DeleteMapping("/admin/tickets/{id}")
    public void cancelTicket(@PathVariable("id") Long id, HttpSession session) {
        requireAdmin(session);
        tickets.deleteById(id);
    }

    private void requireAdmin(HttpSession session) {
        if (session.getAttribute("role") != Role.SUPER_ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }
}
