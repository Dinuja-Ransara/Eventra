package com.eventmanagement.portal.repository;

import com.eventmanagement.portal.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByUserEmailOrderByIdDesc(String userEmail);
}
