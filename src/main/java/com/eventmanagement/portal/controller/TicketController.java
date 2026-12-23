package com.eventmanagement.portal.controller;

import com.eventmanagement.portal.model.Event;
import com.eventmanagement.portal.model.Ticket;
import com.eventmanagement.portal.repository.EventRepository;
import com.eventmanagement.portal.repository.TicketRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketRepository ticketRepository;
    private final EventRepository eventRepository;
    private final SecureRandom random = new SecureRandom();

    public TicketController(TicketRepository ticketRepository, EventRepository eventRepository) {
        this.ticketRepository = ticketRepository;
        this.eventRepository = eventRepository;
    }

    @GetMapping("/me")
    public List<Map<String, Object>> myTickets(HttpSession session) {
        String email = requireEmail(session);
        return ticketRepository.findByUserEmailOrderByIdDesc(email).stream()
                .map(TicketController::toMap)
                .toList();
    }

    @GetMapping("/all")
    public List<Map<String, Object>> allTickets(HttpSession session) {
        requireAdmin(session);
        return ticketRepository.findAll().stream().map(TicketController::toMap).toList();
    }

    @PutMapping("/{id}/checkin")
    public Map<String, Object> checkIn(@PathVariable("id") Long id, @RequestParam("value") boolean value,
            HttpSession session) {
        requireAdmin(session);
        Ticket t = ticketRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket not found"));
        t.setCheckedIn(value);
        return toMap(ticketRepository.save(t));
    }

    private void requireAdmin(HttpSession session) {
        if (session.getAttribute("role") != com.eventmanagement.portal.model.Role.SUPER_ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    @PostMapping
    public List<Map<String, Object>> purchase(@RequestBody Map<String, Object> body, HttpSession session) {
        String email = requireEmail(session);
        Long eventId;
        int qty;
        try {
            eventId = Long.valueOf(String.valueOf(body.get("eventId")));
            qty = Integer.parseInt(String.valueOf(body.get("qty")));
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid event or quantity");
        }
        if (qty < 1 || qty > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be between 1 and 10");
        }
        String tier = body.get("tier") == null ? "General" : String.valueOf(body.get("tier")).trim();
        if (tier.isEmpty()) tier = "General";

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        if (!"APPROVED".equals(event.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Event is not open for ticket sales");
        }

        List<Ticket> saved = new ArrayList<>();
        for (int i = 0; i < qty; i++) {
            Ticket t = new Ticket();
            t.setEventId(event.getId());
            t.setEventTitle(event.getTitle());
            t.setEventDate(event.getEventDate());
            t.setVenue(event.getVenue());
            t.setTier(tier);
            t.setCode(generateCode());
            t.setUserEmail(email);
            saved.add(ticketRepository.save(t));
        }
        return saved.stream().map(TicketController::toMap).toList();
    }

    private String generateCode() {
        return String.format("EVT-%04d%04d-LK", random.nextInt(10000), random.nextInt(10000));
    }

    private String requireEmail(HttpSession session) {
        Object email = session.getAttribute("email");
        if (email == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in first");
        }
        return String.valueOf(email).trim().toLowerCase();
    }

    private static Map<String, Object> toMap(Ticket t) {
        return Map.of(
                "id", t.getId(),
                "eventId", t.getEventId(),
                "eventTitle", t.getEventTitle() == null ? "" : t.getEventTitle(),
                "date", t.getEventDate() == null ? "" : t.getEventDate(),
                "venue", t.getVenue() == null ? "" : t.getVenue(),
                "tier", t.getTier() == null ? "General" : t.getTier(),
                "code", t.getCode(),
                "userEmail", String.valueOf(t.getUserEmail()),
                "checkedIn", Boolean.TRUE.equals(t.getCheckedIn()));
    }
}
