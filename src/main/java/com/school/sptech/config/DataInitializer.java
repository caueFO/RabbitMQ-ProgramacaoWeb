package com.school.sptech.config;

import com.school.sptech.entity.Champion;
import com.school.sptech.repository.ChampionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final ChampionRepository championRepository;

    @Override
    public void run(String... args) {
        if (championRepository.count() == 0) {
            log.info("Inicializando dados de campeões...");

            Champion yasuo = new Champion("Yasuo", "Assassin", "Um espadachim ágil de Ionia que empunha o vento.", 85);
            Champion garen = new Champion("Garen", "Tank", "Um guerreiro corajoso de Demacia.", 78);
            Champion jinx = new Champion("Jinx", "ADC", "Uma criminosa maluca de Zaun.", 82);
            Champion lux = new Champion("Lux", "Mage", "Uma maga da luz de Demacia.", 80);
            Champion thresh = new Champion("Thresh", "Support", "O Guardião das Correntes.", 75);

            championRepository.save(yasuo);
            championRepository.save(garen);
            championRepository.save(jinx);
            championRepository.save(lux);
            championRepository.save(thresh);

            log.info("Dados iniciais criados com sucesso! {} campeões adicionados.", championRepository.count());
        }
    }
}
