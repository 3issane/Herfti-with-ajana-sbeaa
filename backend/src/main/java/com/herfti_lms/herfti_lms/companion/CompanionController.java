package com.herfti_lms.herfti_lms.companion;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/companions")
public class CompanionController {
    private final CompanionRepository repo;

    public CompanionController(CompanionRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Companion> list() {
        return repo.findAll();
    }

    @PostMapping
    public ResponseEntity<Companion> create(@RequestBody Companion body) {
        // Basic shape validation
        if (body.getName() == null || body.getName().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        Companion saved = repo.save(body);
        return ResponseEntity.created(URI.create("/api/companions/" + saved.getId())).body(saved);
    }
}
