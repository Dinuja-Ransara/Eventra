package com.eventmanagement.portal.controller;

import com.eventmanagement.portal.model.Event;
import com.eventmanagement.portal.model.Role;
import com.eventmanagement.portal.repository.EventRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventRepository eventRepository;

    public EventController(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @GetMapping
    public List<Event> getAllEvents(HttpSession session) {
        List<Event> all = eventRepository.findAll();
        if (session.getAttribute("role") == Role.SUPER_ADMIN) return all;
        return all.stream().filter(e -> "APPROVED".equals(e.getStatus())).toList();
    }

    @GetMapping("/{id}")
    public Event getEventById(@PathVariable("id") Long id, HttpSession session) {
        Event event = find(id);
        if ("APPROVED".equals(event.getStatus())) return event;
        Object role = session.getAttribute("role");
        String email = (String) session.getAttribute("email");
        if (role == Role.SUPER_ADMIN || (email != null && email.equalsIgnoreCase(event.getOrganizerEmail()))) {
            return event;
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found");
    }

    @GetMapping("/organizer/{email}")
    public List<Event> getEventsByOrganizer(@PathVariable("email") String email, HttpSession session) {
        String normalized = email == null ? "" : email.trim().toLowerCase();
        requireOwnerOrAdmin(normalized, session);
        return eventRepository.findByOrganizerEmail(normalized);
    }

    @PostMapping
    public Event createEvent(@RequestBody Event input, HttpSession session) {
        requireOrganizer(session);
        Event event = new Event();
        copy(input, event);
        String email = (String) session.getAttribute("email");
        event.setOrganizerEmail(email == null ? null : email.trim().toLowerCase());
        event.setStatus("PENDING");
        event.setTrending(false);
        return eventRepository.save(event);
    }

    @PutMapping("/{id}")
    public Event updateEvent(@PathVariable("id") Long id, @RequestBody Event input, HttpSession session) {
        Event event = find(id);
        requireOwnerOrAdmin(event.getOrganizerEmail(), session);
        copy(input, event);
        // An organizer's edit has to be approved again
        if (session.getAttribute("role") != Role.SUPER_ADMIN) {
            event.setStatus("PENDING");
            event.setTrending(false);
        }
        return eventRepository.save(event);
    }

    @PostMapping("/upload-image")
    public Map<String, String> uploadImage(@RequestParam("file") MultipartFile file, HttpSession session)
            throws IOException {
        requireOrganizer(session);
        byte[] b = file.getBytes();
        String ext = null;
        if (b.length >= 12) {
            if ((b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8) ext = ".jpg";
            else if ((b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') ext = ".png";
            else if (b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                    && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') ext = ".webp";
        }
        if (ext == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only JPG, PNG or WebP");
        Path dir = Path.of("uploads");
        Files.createDirectories(dir);
        String name = UUID.randomUUID() + ext;
        Files.write(dir.resolve(name), com.eventmanagement.portal.config.Thumbnails.enhance(b, ext));
        return Map.of("imagePath", name);
    }

    @PutMapping("/{id}/approve")
    public Event approveEvent(@PathVariable("id") Long id, HttpSession session) {
        requireAdmin(session);
        Event event = find(id);
        event.setStatus("APPROVED");
        return eventRepository.save(event);
    }

    @PutMapping("/{id}/unapprove")
    public Event unapproveEvent(@PathVariable("id") Long id, HttpSession session) {
        requireAdmin(session);
        Event event = find(id);
        event.setStatus("PENDING");
        event.setTrending(false);
        return eventRepository.save(event);
    }

    @PutMapping("/{id}/trending")
    public Event toggleTrending(@PathVariable("id") Long id, @RequestParam("trending") boolean trending,
            HttpSession session) {
        requireAdmin(session);
        Event event = find(id);
        event.setTrending(trending);
        return eventRepository.save(event);
    }

    @DeleteMapping("/{id}")
    public void deleteEvent(@PathVariable("id") Long id, HttpSession session) {
        Event event = find(id);
        requireOwnerOrAdmin(event.getOrganizerEmail(), session);
        eventRepository.delete(event);
    }

    private void copy(Event from, Event to) {
        if (blank(from.getTitle()) || blank(from.getVenue()) || blank(from.getEventDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title, venue and date are required");
        }
        String rawDate = from.getEventDate().trim();
        try {
            if (rawDate.contains(" to ")) {
                String[] parts = rawDate.split("\\s+to\\s+", 2);
                LocalDate start = LocalDate.parse(parts[0].trim());
                LocalDate end = LocalDate.parse(parts[1].trim());
                if (end.isBefore(start)) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End date must be on or after start date");
                }
                rawDate = start + " to " + end;
            } else {
                rawDate = LocalDate.parse(rawDate).toString();
            }
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Date must be YYYY-MM-DD or YYYY-MM-DD to YYYY-MM-DD");
        }
        String image = from.getImagePath();
        if (image != null && !image.matches("[A-Za-z0-9 _.-]*")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid image name");
        }
        to.setTitle(from.getTitle());
        to.setDescription(from.getDescription());
        to.setImagePath(image);
        to.setCategory(from.getCategory());
        to.setVenue(from.getVenue());
        to.setEventDate(rawDate);
        to.setTicketInfo(from.getTicketInfo());
        to.setOffer(from.getOffer());
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }

    private Event find(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void requireAdmin(HttpSession session) {
        if (session.getAttribute("role") != Role.SUPER_ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    private void requireOrganizer(HttpSession session) {
        Object role = session.getAttribute("role");
        if (role != Role.ORGANIZER && role != Role.SUPER_ADMIN) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
    }

    private void requireOwnerOrAdmin(String owner, HttpSession session) {
        requireOrganizer(session);
        String sessionEmail = (String) session.getAttribute("email");
        if (session.getAttribute("role") != Role.SUPER_ADMIN
                && (sessionEmail == null || owner == null || !sessionEmail.equalsIgnoreCase(owner))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }
}
