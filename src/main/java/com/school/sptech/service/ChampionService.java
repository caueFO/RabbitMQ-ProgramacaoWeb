package com.school.sptech.service;

import com.school.sptech.entity.Champion;
import com.school.sptech.producer.ChampionMessageProducer;
import com.school.sptech.repository.ChampionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChampionService {

    private final ChampionRepository championRepository;
    private final ChampionMessageProducer messageProducer;

    public List<Champion> findAll() {
        return championRepository.findAll();
    }

    public Optional<Champion> findById(Long id) {
        return championRepository.findById(id);
    }

    public List<Champion> findByRole(String role) {
        return championRepository.findByRole(role);
    }

    public List<Champion> findByName(String name) {
        return championRepository.findByNameContainingIgnoreCase(name);
    }

    public Champion save(Champion champion) {
        Champion savedChampion = championRepository.save(champion);
        messageProducer.sendChampionCreatedMessage(savedChampion);
        log.info("Champion salvo: {}", savedChampion.getName());
        return savedChampion;
    }

    public Champion update(Long id, Champion championDetails) {
        Optional<Champion> existingChampion = championRepository.findById(id);

        if (existingChampion.isPresent()) {
            Champion champion = existingChampion.get();
            champion.setName(championDetails.getName());
            champion.setRole(championDetails.getRole());
            champion.setDescription(championDetails.getDescription());
            champion.setPowerLevel(championDetails.getPowerLevel());

            Champion updatedChampion = championRepository.save(champion);
            messageProducer.sendChampionUpdatedMessage(updatedChampion);
            log.info("Champion atualizado: {}", updatedChampion.getName());
            return updatedChampion;
        }

        throw new RuntimeException("Champion não encontrado com ID: " + id);
    }

    public void deleteById(Long id) {
        Optional<Champion> champion = championRepository.findById(id);

        if (champion.isPresent()) {
            String championName = champion.get().getName();
            championRepository.deleteById(id);
            messageProducer.sendChampionDeletedMessage(id, championName);
            log.info("Champion deletado: {}", championName);
        } else {
            throw new RuntimeException("Champion não encontrado com ID: " + id);
        }
    }
}
