package com.example.storyengine.repository;

import com.example.storyengine.entity.Story;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StoryRepository extends JpaRepository<Story, Long> {
    // JpaRepository bizim için standart (kaydet, sil, id ile bul) metodlarını otomatik sağlar.
}
