package com.herfti_lms.herfti_lms;

import com.herfti_lms.herfti_lms.student.Student;
import com.herfti_lms.herfti_lms.student.StudentRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class HerftiLmsApplication {

	public static void main(String[] args) {
		SpringApplication.run(HerftiLmsApplication.class, args);
	}

	// Seed a demo student on startup if it doesn't exist
	@Bean
	CommandLineRunner seedDemoStudent(StudentRepository students, PasswordEncoder passwordEncoder) {
		return args -> {
			final String email = "student@example.com";
			if (!students.existsByEmail(email)) {
				Student s = new Student(
						"Demo",
						"Student",
						email,
						passwordEncoder.encode("password")
				);
				students.save(s);
				System.out.println("[DataInitializer] Seeded student: " + email + " (password: password)");
			}
		};
	}

}
