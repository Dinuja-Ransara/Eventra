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

    private void seedUserIfMissing(String name, String email, String rawPassword, Role role, String org, String phone) {
        if (userRepository.findByEmail(email) != null) return;
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(rawPassword));
        u.setRole(role);
        if (org != null) u.setOrganizationName(org);
        if (phone != null) u.setPhone(phone);
        u.setApproved(true);
        userRepository.save(u);
    }

    @Override
    public void run(String... args) {
        // Default Admin, Organizer & Traveller
        seedUserIfMissing("Super Admin", "admin@eventara.com", "admin123", Role.SUPER_ADMIN, null, null);
        seedUserIfMissing("Alex Perera", "org@eventara.com", "org123", Role.ORGANIZER, "Eventra Events", "+94771234567");
        seedUserIfMissing("Sample Traveller", "user@eventara.com", "user123", Role.USER, null, null);

        // 2 Additional Organizer Logins
        seedUserIfMissing("Shehan Wijesinghe", "colombo.org@eventra.com", "orgcolombo123", Role.ORGANIZER, "Lanka Live Collective", "+94772002001");
        seedUserIfMissing("Amaya Gunasekara", "galle.org@eventra.com", "orggalle123", Role.ORGANIZER, "Southern Coast Events", "+94772002002");

        // 5 Additional Sample User Logins
        seedUserIfMissing("Kasun Silva", "kasun@eventra.com", "kasun123", Role.USER, null, "+94771001001");
        seedUserIfMissing("Nethmi Fernando", "nethmi@eventra.com", "nethmi123", Role.USER, null, "+94771001002");
        seedUserIfMissing("Tharindu Jayasinghe", "tharindu@eventra.com", "tharindu123", Role.USER, null, "+94771001003");
        seedUserIfMissing("Dilini Wickramasinghe", "dilini@eventra.com", "dilini123", Role.USER, null, "+94771001004");
        seedUserIfMissing("Kavindu Rodrigo", "kavindu@eventra.com", "kavindu123", Role.USER, null, "+94771001005");

        System.out.println("Default and sample accounts seeded successfully.");
    }
}
