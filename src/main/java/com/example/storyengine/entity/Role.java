package com.example.storyengine.entity;

/**
 * Kullanıcı rollerini tanımlayan enum.
 * USER  → Normal oyuncu: Hikaye oynayabilir, seçim yapabilir.
 * ADMIN → Yönetici: Hikaye/sahne/seçenek CRUD işlemleri yapabilir.
 */
public enum Role {
    USER,
    ADMIN
}
