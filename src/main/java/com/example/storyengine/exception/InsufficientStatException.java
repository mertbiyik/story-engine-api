package com.example.storyengine.exception;

/**
 * Yetersiz Stat İstisnası.
 *
 * Oyuncunun stat değeri, seçenek gereksinimlerini karşılamadığında fırlatılır.
 * Örnek: Oyuncunun SANITY=30, ama seçenek SANITY>=50 gerektiriyor.
 *
 * HTTP durum kodu: 400 BAD REQUEST
 */
public class InsufficientStatException extends RuntimeException {

    public InsufficientStatException(String message) {
        super(message);
    }

    /**
     * Detaylı mesaj ile fabrika metodu.
     * Örnek: InsufficientStatException.of("SANITY", 50, 30)
     * → "Yetersiz stat! SANITY en az 50 olmalı (Mevcut: 30)"
     */
    public static InsufficientStatException of(String statName, int required, int current) {
        return new InsufficientStatException(
                "Yetersiz stat! " + statName + " en az " + required + " olmalı (Mevcut: " + current + ")"
        );
    }
}
