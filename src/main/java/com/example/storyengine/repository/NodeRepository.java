package com.example.storyengine.repository;

import com.example.storyengine.entity.Node;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NodeRepository extends JpaRepository<Node, Long> {
    Optional<Node> findFirstByStoryIdOrderByIdAsc(Long storyId);

    // FAZ 5: Belirli bir hikayeye ait tüm sahneleri getir
    List<Node> findByStoryId(Long storyId);
}