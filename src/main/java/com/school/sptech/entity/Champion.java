package com.school.sptech.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "champions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Champion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String role;

    @Column(length = 500)
    private String description;

    @Column(name = "power_level")
    private Integer powerLevel;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public Champion(String name, String role, String description, Integer powerLevel) {
        this.name = name;
        this.role = role;
        this.description = description;
        this.powerLevel = powerLevel;
        this.createdAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
