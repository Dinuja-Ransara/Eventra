package com.eventmanagement.portal.repository;

import com.eventmanagement.portal.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Long> {}
