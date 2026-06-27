package com.example.storyengine.repository;

import com.example.storyengine.entity.Choice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChoiceRepository extends JpaRepository<Choice, Long> {

    // İş Mantığı: Oyuncu bir sahnedeyken, sadece "o sahneden (currentNode)" gidilebilecek seçenekleri bulmamız lazım.
    // Spring Boot bu metodun ismini okuyup SQL sorgusunu ("SELECT * FROM choices WHERE current_node_id = ?") kendisi yazar!
    List<Choice> findByCurrentNodeId(Long currentNodeId);
}