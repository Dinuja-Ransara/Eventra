package com.eventmanagement.portal.controller;

import com.eventmanagement.portal.model.*;
import com.eventmanagement.portal.repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestController
@RequestMapping("/api/messages")
public class MessageController {
    private final MessageRepository messages;
    private final EventRepository events;
    private final TicketRepository tickets;

    public MessageController(MessageRepository messages, EventRepository events, TicketRepository tickets) {
        this.messages = messages;
        this.events = events;
        this.tickets = tickets;
    }

    @PostMapping
    public void send(@RequestBody Map<String, String> data, HttpSession session) {
        Object role = session.getAttribute("role");
        String email = (String) session.getAttribute("email");
        long eventId = Long.parseLong(data.getOrDefault("eventId", "0"));
        boolean owns = role == Role.ORGANIZER && events.findById(eventId)
                .map(e -> email.equalsIgnoreCase(e.getOrganizerEmail())).orElse(false);
        if (role != Role.SUPER_ADMIN && !owns) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        String text = data.getOrDefault("text", "").trim();
        if (text.isEmpty() || text.length() > 500) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        Message m = new Message();
        m.setEventId(eventId);
        m.setSender(String.valueOf(session.getAttribute("name")));
        m.setBody(text);
        messages.save(m);
    }

    // Messages for everyone, plus those for events this person holds tickets to
    @GetMapping("/me")
    public List<Message> mine(HttpSession session) {
        String email = (String) session.getAttribute("email");
        if (email == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        Set<Long> booked = new HashSet<>();
        booked.add(0L);
        tickets.findAll().stream().filter(t -> email.equalsIgnoreCase(t.getUserEmail()))
                .forEach(t -> booked.add(t.getEventId()));
        return messages.findAll().stream().filter(m -> booked.contains(m.getEventId()))
                .sorted(Comparator.comparing(Message::getId).reversed()).limit(20).toList();
    }
}
