package com.example.storyengine.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.Map;

/**
 * Sahne Yanıt DTO'su — API'den client'a dönen ana veri paketi.
 *
 * FAZ 3 ile genişletildi:
 *   - sessionId: Oyuncunun aktif oturum kimliği
 *   - playerStats: Anlık stat değerleri (ör: {"HEALTH": 80, "SANITY": 50})
 *   - playerInventory: Envanter durumu (ör: {"ANAHTAR": 1, "İKSİR": 3})
 *   - availableChoices: Zengin seçenek listesi (locked/unlocked bilgisiyle)
 */
@Getter
@Builder
public class SceneResponse {

    // Sahne metni — Oyuncuya gösterilecek hikaye anlatımı
    private String text;

    // Oyun bitti mi? Son sahneye ulaşıldıysa true
    private boolean isEnding;

    // Oyuncunun aktif oturum ID'si
    private Long sessionId;

    // Oyuncunun anlık statları — anahtar: stat adı, değer: stat değeri
    // Örn: {"HEALTH": 80, "SANITY": 50, "GOLD": 120}
    private Map<String, Integer> playerStats;

    // Oyuncunun envanteri — anahtar: eşya adı, değer: miktar
    // Örn: {"ANAHTAR": 1, "İKSİR": 3, "GİZLİ_BELGE": 1}
    private Map<String, Integer> playerInventory;

    // Zengin seçenek listesi — her seçeneğin locked/unlocked durumu ile birlikte
    private List<ChoiceDTO> availableChoices;
}