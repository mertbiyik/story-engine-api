package com.example.storyengine.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "choices")
@Getter
@Setter
@NoArgsConstructor
public class Choice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Kararın verildiği mevcut sahne
    @ManyToOne
    @JoinColumn(name = "current_node_id")
    @JsonIgnoreProperties({"story", "hibernateLazyInitializer", "handler"})
    private Node currentNode;

    // Karar verildikten sonra gidilecek sahne
    @ManyToOne
    @JoinColumn(name = "next_node_id")
    @JsonIgnoreProperties({"story", "hibernateLazyInitializer", "handler"})
    private Node nextNode;

    @Column(name = "choice_text")
    private String choiceText;

    // ========== FAZ 2: Seçenek Gereksinimleri ==========
    // Bu seçeneğin görünür olması için gerekli ön koşullar
    // CascadeType.ALL: Seçenek silindiğinde gereksinimleri de silinir
    // orphanRemoval: Listeden çıkarılan gereksinimler DB'den de silinir
    @OneToMany(mappedBy = "choice", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ChoiceRequirement> requirements = new ArrayList<>();

    // ========== FAZ 2: Seçenek Sonuçları ==========
    // Bu seçenek seçildiğinde uygulanacak etkiler (hasar, eşya kazanma vb.)
    @OneToMany(mappedBy = "choice", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ChoiceConsequence> consequences = new ArrayList<>();
}