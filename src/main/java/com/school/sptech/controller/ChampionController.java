package com.school.sptech.controller;

import com.school.sptech.entity.Champion;
import com.school.sptech.service.ChampionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/champions")
@RequiredArgsConstructor
public class ChampionController {

    private final ChampionService championService;

    @GetMapping
    public ResponseEntity<List<Champion>> getAllChampions() {
        List<Champion> champions = championService.findAll();
        return ResponseEntity.ok(champions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Champion> getChampionById(@PathVariable Long id) {
        Optional<Champion> champion = championService.findById(id);
        return champion.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/role/{role}")
    public ResponseEntity<List<Champion>> getChampionsByRole(@PathVariable String role) {
        List<Champion> champions = championService.findByRole(role);
        return ResponseEntity.ok(champions);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Champion>> searchChampionsByName(@RequestParam String name) {
        List<Champion> champions = championService.findByName(name);
        return ResponseEntity.ok(champions);
    }

    @PostMapping
    public ResponseEntity<Champion> createChampion(@RequestBody Champion champion) {
        try {
            Champion savedChampion = championService.save(champion);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedChampion);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Champion> updateChampion(@PathVariable Long id, @RequestBody Champion championDetails) {
        try {
            Champion updatedChampion = championService.update(id, championDetails);
            return ResponseEntity.ok(updatedChampion);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteChampion(@PathVariable Long id) {
        try {
            championService.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
