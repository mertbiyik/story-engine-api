package com.example.storyengine.exception;

/**
 * Yetkisiz Erişim İstisnası.
 *
 * Kullanıcı, kendisine ait olmayan bir kaynağa erişmeye çalıştığında fırlatılır.
 * Örnek: Başka bir kullanıcının oturumuna erişim denemesi.
 *
 * HTTP durum kodu: 403 FORBIDDEN
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
