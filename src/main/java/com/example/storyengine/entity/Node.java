package com.example.storyengine.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "nodes")
@Getter
@Setter
@NoArgsConstructor
public class Node {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // PostgreSQL'deki story_id kolonunu Story sınıfına bağlıyoruz
    // @JsonIgnoreProperties: JSON serialize ederken Story'nin içindeki
    // Node listesini tekrar serialize etme → sonsuz döngüyü engeller
    @ManyToOne
    @JoinColumn(name = "story_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Story story;

    @Column(name = "scene_text", columnDefinition = "TEXT")
    private String sceneText;

    @Column(name = "is_ending")
    private Boolean isEnding;
}