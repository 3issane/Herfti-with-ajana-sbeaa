package com.herfti_lms.herfti_lms.auth;

import com.herfti_lms.herfti_lms.auth.dto.AuthResponse;
import com.herfti_lms.herfti_lms.auth.dto.LoginRequest;
import com.herfti_lms.herfti_lms.auth.dto.SignupRequest;
import com.herfti_lms.herfti_lms.admin.Admin;
import com.herfti_lms.herfti_lms.admin.AdminRepository;
import com.herfti_lms.herfti_lms.security.JwtService;
import com.herfti_lms.herfti_lms.student.Student;
import com.herfti_lms.herfti_lms.student.StudentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AdminRepository adminRepository;

    public AuthController(StudentRepository studentRepository, PasswordEncoder passwordEncoder, JwtService jwtService, AdminRepository adminRepository) {
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.adminRepository = adminRepository;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest req) {
        if (req.email() == null || req.password() == null || req.firstname() == null || req.lastname() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "All fields are required"));
        }
        if (studentRepository.existsByEmail(req.email())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email already in use"));
        }
        Student s = new Student(req.firstname(), req.lastname(), req.email(), passwordEncoder.encode(req.password()));
        studentRepository.save(s);
        String token = jwtService.generateToken(s.getEmail(), Map.of("id", s.getId(), "fn", s.getFirstname(), "ln", s.getLastname(), "role", "student"));
        return ResponseEntity.ok(new AuthResponse(token, s.getId(), s.getFirstname(), s.getLastname(), s.getEmail(), "student"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
    // Try student first
    var studentOpt = studentRepository.findByEmail(req.email())
        .filter(s -> passwordEncoder.matches(req.password(), s.getPassword()));
    if (studentOpt.isPresent()) {
        var s = studentOpt.get();
        String token = jwtService.generateToken(s.getEmail(), Map.of("id", s.getId(), "role", "student"));
        return ResponseEntity.ok(new AuthResponse(token, s.getId(), s.getFirstname(), s.getLastname(), s.getEmail(), "student"));
    }

    // Then try admin
    var adminOpt = adminRepository.findByEmail(req.email())
        .filter(a -> passwordEncoder.matches(req.password(), a.getPassword()));
    if (adminOpt.isPresent()) {
        var a = adminOpt.get();
        String token = jwtService.generateToken(a.getEmail(), Map.of("id", a.getId(), "role", "admin"));
        return ResponseEntity.ok(new AuthResponse(token, a.getId(), a.getFirstname(), a.getLastname(), a.getEmail(), "admin"));
    }

    return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
    }
}
