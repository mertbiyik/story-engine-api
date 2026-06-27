package com.example.storyengine.repository;

import com.example.storyengine.entity.ChoiceConsequence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ChoiceConsequence entity'si için veritabanı erişim katmanı.
 */
@Repository
public interface ChoiceConsequenceRepository extends JpaRepository<ChoiceConsequence, Long> {

    // Belirli bir seçeneğin tüm sonuçlarını getir
    List<ChoiceConsequence> findByChoiceId(Long choiceId);
}
