package com.herfti_lms.herfti_lms.companion;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "companions")
public class Companion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String description;

    @Column(length = 4000)
    private String instructions;

    private String modelProvider; // e.g., "openai"
    private String model; // e.g., "gpt-4o-mini"

    private String voiceProvider; // e.g., "cartesia" | "elevenlabs" | "tavus"
    private String voice; // provider-specific voice id/name

    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }
    public String getModelProvider() { return modelProvider; }
    public void setModelProvider(String modelProvider) { this.modelProvider = modelProvider; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getVoiceProvider() { return voiceProvider; }
    public void setVoiceProvider(String voiceProvider) { this.voiceProvider = voiceProvider; }
    public String getVoice() { return voice; }
    public void setVoice(String voice) { this.voice = voice; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
