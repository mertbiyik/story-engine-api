package com.example.storyengine.repository;

import com.example.storyengine.entity.ChoiceRequirement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ChoiceRequirement entity'si için veritabanı erişim katmanı.
 */
@Repository
public interface ChoiceRequirementRepository extends JpaRepository<ChoiceRequirement, Long> {

    // Belirli bir seçeneğin tüm gereksinimlerini getir
    List<ChoiceRequirement> findByChoiceId(Long choiceId);
}
