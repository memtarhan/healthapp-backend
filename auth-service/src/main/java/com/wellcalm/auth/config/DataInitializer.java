package com.wellcalm.auth.config;

import com.wellcalm.auth.repository.UserRepository;
import com.wellcalm.common.entity.User;
import com.wellcalm.common.entity.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        createUserIfNotExists(
                "superadmin@wellcalm.com",
                "SuperAdmin123",
                "Super Admin",
                "+905001234567",
                UserRole.SUPER_ADMIN
        );

        createUserIfNotExists(
                "admin@wellcalm.com",
                "Admin123",
                "Admin User",
                "+905001234568",
                UserRole.ADMIN
        );

        log.info("Data initialization completed.");
    }

    private void createUserIfNotExists(String email, String password, String fullName, String phone, UserRole role) {
        if (userRepository.existsByEmail(email)) {
            log.info("User already exists: {} ({})", email, role);
            return;
        }

        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setFullName(fullName);
        user.setPhone(phone);
        user.setRole(role);

        userRepository.save(user);
        log.info("Created {} user: {}", role, email);
    }
}
