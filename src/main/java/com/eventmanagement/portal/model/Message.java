package com.eventmanagement.portal.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity @Data @Table(name = "messages")
public class Message {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long eventId; // 0 = everyone
    private String sender;
    @Column(length = 500) private String body;
}
