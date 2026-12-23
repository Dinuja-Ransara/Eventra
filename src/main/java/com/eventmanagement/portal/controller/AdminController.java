package com.eventmanagement.portal.controller;

import com.eventmanagement.portal.model.Role;
import com.eventmanagement.portal.model.User;
import com.eventmanagement.portal.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/users")
public class AdminController {

    private final UserRepository userRepository;

    public AdminController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<Map<String, Object>> list(HttpSession session) {
        requireAdmin(session);
        return userRepository.findAll().stream().map(u -> Map.<String, Object>of(
                "id", u.getId(),
                "name", String.valueOf(u.getName()),
                "email", u.getEmail(),
                "role", u.getRole().name(),
                "approved", u.isApproved())).toList();
    }

    @PutMapping("/{id}/approve")
    public Map<String, Object> approve(@PathVariable("id") Long id, HttpSession session) {
        requireAdmin(session);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        user.setApproved(true);
        userRepository.save(user);
        return Map.of("id", user.getId(), "approved", user.isApproved());
    }

    @PutMapping("/{id}/suspend")
    public void suspend(@PathVariable("id") Long id, HttpSession session) {
        User user = manageable(id, session);
        user.setApproved(false);
        userRepository.save(user);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") Long id, HttpSession session) {
        userRepository.delete(manageable(id, session));
    }

    // Admin accounts can't be suspended or deleted
    private User manageable(Long id, HttpSession session) {
        requireAdmin(session);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (user.getRole() == Role.SUPER_ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return user;
    }

    private void requireAdmin(HttpSession session) {
        if (session.getAttribute("role") != Role.SUPER_ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }
}
