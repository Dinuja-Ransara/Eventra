package com.eventmanagement.portal.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity @Data @Table(name = "posts")
public class Post {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String author;
    private String authorEmail;
    private String tag;
    @Column(length = 1000) private String text;
    private String createdAt;
    private String status;
}
