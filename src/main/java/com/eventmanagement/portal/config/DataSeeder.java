package com.eventmanagement.portal.config;

import com.eventmanagement.portal.model.Role;
import com.eventmanagement.portal.model.User;
import com.eventmanagement.portal.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public DataSeeder(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Seed default Super Admin if not already present
        if (userRepository.findByEmail("admin@eventara.com") == null) {
            User admin = new User();
            admin.setName("Super Admin");
            admin.setEmail("admin@eventara.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.SUPER_ADMIN);
            admin.setApproved(true);
            userRepository.save(admin);
        }

        // Seed default Organizer if not already present
        if (userRepository.findByEmail("org@eventara.com") == null) {
            User organizer = new User();
            organizer.setName("Alex Perera");
            organizer.setEmail("org@eventara.com");
            organizer.setPassword(passwordEncoder.encode("org123"));
            organizer.setRole(Role.ORGANIZER);
            organizer.setOrganizationName("Eventra Events");
            organizer.setPhone("+94771234567");
            organizer.setApproved(true);
            userRepository.save(organizer);
        }

        // Seed default Normal User if not already present
        if (userRepository.findByEmail("user@eventara.com") == null) {
            User user = new User();
            user.setName("Sample Traveller");
            user.setEmail("user@eventara.com");
            user.setPassword(passwordEncoder.encode("user123"));
            user.setRole(Role.USER);
            user.setApproved(true);
            userRepository.save(user);
        }

        System.out.println("Sample users seeded into H2 database successfully.");
    }
}
