package com.aman.minicrm.config;

import com.aman.minicrm.entity.Role;
import com.aman.minicrm.entity.User;
import com.aman.minicrm.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Local development helper: gives the seeded admin a real BCrypt password and creates a sales rep.
 * The password comes from app.dev.password in application-local.properties (never committed).
 */
@Component
@Profile("local")
@ConditionalOnProperty(name = "app.dev.password")
public class DevUserInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DevUserInitializer.class);

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String devPassword;

    public DevUserInitializer(UserRepository users, PasswordEncoder passwordEncoder,
                              @Value("${app.dev.password}") String devPassword) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.devPassword = devPassword;
    }

    @Override
    public void run(String... args) {
        ensureUser("admin@crm.local", "Dev Admin", Role.ADMIN);
        ensureUser("rep@crm.local", "Dev Sales Rep", Role.SALES_REP);
    }

    private void ensureUser(String email, String fullName, Role role) {
        User user = users.findByEmail(email).orElseGet(() -> {
            User created = new User();
            created.setEmail(email);
            created.setFullName(fullName);
            created.setRole(role);
            return created;
        });
        String hash = user.getPasswordHash();
        if (hash == null || !hash.startsWith("$2")) { // not a BCrypt hash yet (seed placeholder or new user)
            user.setPasswordHash(passwordEncoder.encode(devPassword));
            users.save(user);
            log.info("Set the development password for {}", email);
        }
    }
}