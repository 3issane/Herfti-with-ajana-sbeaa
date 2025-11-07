package com.herfti_lms.herfti_lms.config;

import com.herfti_lms.herfti_lms.admin.Admin;
import com.herfti_lms.herfti_lms.admin.AdminRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner seedDefaultAdmin(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.default.firstname:Admin}") String firstName,
            @Value("${app.admin.default.lastname:User}") String lastName,
            @Value("${app.admin.default.email:admin@herfti.local}") String email,
            @Value("${app.admin.default.password:admin123}") String password
    ) {
        return args -> {
            if (!adminRepository.existsByEmail(email)) {
                Admin admin = new Admin(firstName, lastName, email, passwordEncoder.encode(password));
                adminRepository.save(admin);
                log.info("Seeded default admin {} (email: {})", firstName + " " + lastName, email);
            } else {
                log.info("Default admin already present (email: {})", email);
            }
        };
    }
}
