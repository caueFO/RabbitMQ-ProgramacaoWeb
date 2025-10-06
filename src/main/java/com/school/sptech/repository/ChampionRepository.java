package com.school.sptech.repository;

import com.school.sptech.entity.Champion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChampionRepository extends JpaRepository<Champion, Long> {

    List<Champion> findByRole(String role);

    List<Champion> findByNameContainingIgnoreCase(String name);

    List<Champion> findByPowerLevelGreaterThan(Integer powerLevel);
}
