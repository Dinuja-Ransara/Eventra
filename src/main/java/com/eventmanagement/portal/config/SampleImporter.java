package com.eventmanagement.portal.config;

import com.eventmanagement.portal.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// Sample data import disabled so Eventra starts cleanly with zero events and posts
@Component
public class SampleImporter implements CommandLineRunner {
    private final EventRepository events;
    private final PostRepository posts;
    private final SettingRepository settings;

    public SampleImporter(EventRepository events, PostRepository posts, SettingRepository settings) {
        this.events = events;
        this.posts = posts;
        this.settings = settings;
    }

    @Override
    public void run(String... args) {
        // Intentionally left empty: no sample events or posts auto-imported.
    }
}
