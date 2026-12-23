package com.eventmanagement.portal.controller;

import com.eventmanagement.portal.dto.LoginResponse;
import com.eventmanagement.portal.model.Role;
import com.eventmanagement.portal.model.User;
import com.eventmanagement.portal.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("email") == null || session.getAttribute("role") == null) {
            return ResponseEntity.status(401).body(Map.of("loggedIn", false));
        }
        String email = (String) session.getAttribute("email");
        Object role = session.getAttribute("role");
        String name = (String) session.getAttribute("name");
        if (name == null) {
            User user = userRepository.findByEmail(email);
            name = user != null && user.getName() != null ? user.getName() : "User";
            session.setAttribute("name", name);
        }
        return ResponseEntity.ok(Map.of(
                "loggedIn", true,
                "email", email,
                "role", role.toString(),
                "name", name));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody Map<String, String> body, HttpServletRequest request) {
        User user = userRepository.findByEmail(clean(body.get("email")).toLowerCase());
        String password = body.get("password");
        if (user == null || password == null || !encoder.matches(password, user.getPassword())) {
            return fail(401, "Invalid email or password");
        }
        if (!user.isApproved()) {
            return fail(403, "Your organizer account is waiting for admin approval");
        }
        HttpSession old = request.getSession(false);
        if (old != null) old.invalidate();
        HttpSession session = request.getSession(true);
        session.setAttribute("email", user.getEmail());
        session.setAttribute("role", user.getRole());
        session.setAttribute("name", user.getName());
        return ResponseEntity.ok(new LoginResponse(true, user.getRole().name(), user.getName(), "Login successful"));
    }

    @PostMapping("/logout")
    public void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
    }

    @PostMapping("/register")
    public ResponseEntity<LoginResponse> register(@RequestBody Map<String, String> body) {
        String name = clean(body.get("name"));
        String email = clean(body.get("email")).toLowerCase();
        String password = body.get("password");
        String role = clean(body.get("role"));
        if (name.isEmpty() || !email.contains("@") || password == null || password.length() < 6) {
            return fail(400, "Enter a name, a valid email and a password of at least 6 characters");
        }
        if (!role.equals("USER") && !role.equals("ORGANIZER")) {
            return fail(400, "Invalid role");
        }
        if (userRepository.findByEmail(email) != null) {
            return fail(400, "Email is already in use");
        }
        if (role.equals("ORGANIZER") && java.util.stream.Stream.of("organizationName", "phone", "address", "registrationNo")
                .anyMatch(k -> clean(body.get(k)).isEmpty())) {
            return fail(400, "Organizers must give organization, phone, address and registration or ID number");
        }
        User user = new User();
        user.setAddress(body.get("address"));
        user.setRegistrationNo(body.get("registrationNo"));
        user.setWebsite(body.get("website"));
        user.setName(name);
        user.setEmail(email);
        user.setPassword(encoder.encode(password));
        user.setRole(Role.valueOf(role));
        user.setApproved(user.getRole() == Role.USER);
        user.setOrganizationName(body.get("organizationName"));
        user.setPhone(body.get("phone"));
        userRepository.save(user);
        return ResponseEntity.ok(new LoginResponse(true, role, name, "Registration successful"));
    }

    private static String clean(String s) {
        return s == null ? "" : s.trim();
    }

    private static ResponseEntity<LoginResponse> fail(int status, String message) {
        return ResponseEntity.status(status).body(new LoginResponse(false, null, null, message));
    }
}
