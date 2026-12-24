package com.eventmanagement.portal.controller;

import com.eventmanagement.portal.model.*;
import com.eventmanagement.portal.repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api")
public class HubController {
    private final PostRepository posts;
    private final EventRepository events;
    private final TicketRepository tickets;

    public HubController(PostRepository posts, EventRepository events, TicketRepository tickets) {
        this.posts = posts;
        this.events = events;
        this.tickets = tickets;
    }

    @GetMapping("/feed")
    public List<Map<String, Object>> feed(HttpSession session) {
        boolean admin = session.getAttribute("role") == Role.SUPER_ADMIN;
        return posts.findAll().stream().filter(p -> admin || !"PENDING".equals(p.getStatus())).sorted(Comparator.comparing(Post::getId).reversed())
                .map(p -> Map.<String, Object>of("status", "PENDING".equals(p.getStatus()) ? "PENDING" : "APPROVED", "id", p.getId(), "author", String.valueOf(p.getAuthor()),
                        "tag", String.valueOf(p.getTag()), "text", String.valueOf(p.getText()),
                        "createdAt", String.valueOf(p.getCreatedAt())))
                .toList();
    }

    @PostMapping("/feed")
    public void create(@RequestBody Map<String, String> body, HttpSession session) {
        Object role = session.getAttribute("role");
        if (role == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        Post p = new Post();
        p.setStatus("APPROVED");
        p.setAuthor(String.valueOf(session.getAttribute("name")));
        p.setAuthorEmail((String) session.getAttribute("email"));
        p.setCreatedAt(Instant.now().toString());
        fill(p, body);
    }

    @PutMapping("/feed/{id}/approve")
    public void approve(@PathVariable("id") Long id, HttpSession session) {
        if (session.getAttribute("role") != Role.SUPER_ADMIN) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        Post p = posts.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        p.setStatus("APPROVED");
        posts.save(p);
    }

    @PutMapping("/feed/{id}")
    public void update(@PathVariable("id") Long id, @RequestBody Map<String, String> body, HttpSession session) {
        fill(owned(id, session), body);
    }

    @DeleteMapping("/feed/{id}")
    public void delete(@PathVariable("id") Long id, HttpSession session) {
        posts.delete(owned(id, session));
    }

    // Tickets for the signed-in organizer's own events
    @GetMapping("/organizer/tickets")
    public List<Ticket> myEventTickets(HttpSession session) {
        requireStaff(session);
        return tickets.findAll().stream().filter(t -> owns(t.getEventId(), session)).toList();
    }

    @PutMapping("/organizer/tickets/{id}/checkin")
    public Ticket checkIn(@PathVariable("id") Long id, @RequestParam("value") boolean value, HttpSession session) {
        requireStaff(session);
        Ticket t = tickets.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!owns(t.getEventId(), session)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        t.setCheckedIn(value);
        return tickets.save(t);
    }

    private boolean owns(Long eventId, HttpSession session) {
        String email = (String) session.getAttribute("email");
        return session.getAttribute("role") == Role.SUPER_ADMIN || events.findById(eventId)
                .map(e -> email.equalsIgnoreCase(e.getOrganizerEmail())).orElse(false);
    }

    private void fill(Post p, Map<String, String> body) {
        String text = body.getOrDefault("text", "").trim();
        if (text.isEmpty() || text.length() > 1000) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        p.setText(text);
        p.setTag(body.getOrDefault("tag", "Announcement"));
        posts.save(p);
    }

    private Post owned(Long id, HttpSession session) {
        Object role = session.getAttribute("role");
        if (role == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        String email = (String) session.getAttribute("email");
        Post p = posts.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (role != Role.SUPER_ADMIN
                && (email == null || !email.equalsIgnoreCase(String.valueOf(p.getAuthorEmail())))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return p;
    }

    private void requireStaff(HttpSession session) {
        Object role = session.getAttribute("role");
        if (role != Role.ORGANIZER && role != Role.SUPER_ADMIN) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
    }
}
