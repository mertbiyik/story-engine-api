package com.example.storyengine.exception;

import com.example.storyengine.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Global Hata Yakalayıcı.
 *
 * @RestControllerAdvice sayesinde uygulamadaki TÜM controller'lardan
 * fırlatılan exception'ları tek bir merkezde yakalar ve
 * tutarlı JSON formatlı hata yanıtları üretir.
 *
 * Her exception türü için ayrı handler metodu tanımlanmıştır:
 *   - 400 BAD REQUEST     → Validation, InsufficientStat, MissingItem, InvalidGameAction
 *   - 403 FORBIDDEN       → Unauthorized, AccessDenied
 *   - 401 UNAUTHORIZED    → BadCredentials (yanlış şifre)
 *   - 404 NOT FOUND       → ResourceNotFound
 *   - 409 CONFLICT        → DuplicateResource
 *   - 500 INTERNAL ERROR  → Beklenmeyen tüm hatalar
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ==========================================================================
    // 404 NOT FOUND — Kaynak bulunamadı
    // ==========================================================================

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
            ResourceNotFoundException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    // ==========================================================================
    // 400 BAD REQUEST — Yetersiz stat
    // ==========================================================================

    @ExceptionHandler(InsufficientStatException.class)
    public ResponseEntity<ErrorResponse> handleInsufficientStat(
            InsufficientStatException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    // ==========================================================================
    // 400 BAD REQUEST — Eksik eşya
    // ==========================================================================

    @ExceptionHandler(MissingItemException.class)
    public ResponseEntity<ErrorResponse> handleMissingItem(
            MissingItemException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    // ==========================================================================
    // 400 BAD REQUEST — Geçersiz oyun aksiyonu
    // ==========================================================================

    @ExceptionHandler(InvalidGameActionException.class)
    public ResponseEntity<ErrorResponse> handleInvalidGameAction(
            InvalidGameActionException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    // ==========================================================================
    // 403 FORBIDDEN — Yetkisiz erişim (uygulama seviyesi)
    // ==========================================================================

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorResponse> handleUnauthorized(
            UnauthorizedException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.FORBIDDEN, ex.getMessage(), request);
    }

    // ==========================================================================
    // 403 FORBIDDEN — Spring Security erişim reddedildi
    // ==========================================================================

    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            AuthorizationDeniedException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.FORBIDDEN,
                "Bu işlem için yetkiniz bulunmuyor.", request);
    }

    // ==========================================================================
    // 401 UNAUTHORIZED — Yanlış kullanıcı adı/şifre veya bulunamayan kullanıcı
    // ==========================================================================

    @ExceptionHandler({BadCredentialsException.class, AuthenticationException.class})
    public ResponseEntity<ErrorResponse> handleAuthenticationException(
            Exception ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.UNAUTHORIZED,
                "Kullanıcı adı veya şifre hatalı!", request);
    }

    // ==========================================================================
    // 409 CONFLICT — Mükerrer kaynak
    // ==========================================================================

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateResource(
            DuplicateResourceException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    // ==========================================================================
    // 400 BAD REQUEST — @Valid doğrulama hataları
    // ==========================================================================

    /**
     * @Valid anotasyonundan gelen DTO validation hatalarını yakalar.
     * Her alan hatası ayrı bir string olarak validationErrors listesinde döner.
     *
     * Örnek: username boş + email geçersiz →
     * validationErrors: ["Kullanıcı adı boş olamaz", "Geçerli bir e-posta adresi giriniz"]
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        // Her alan hatasından mesajı çıkar ve listeye topla
        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fieldError -> fieldError.getDefaultMessage())
                .collect(Collectors.toList());

        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message("Giriş verileri doğrulanamadı")
                .path(request.getRequestURI())
                .validationErrors(errors)
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    // ==========================================================================
    // 500 INTERNAL SERVER ERROR — Beklenmeyen hatalar
    // ==========================================================================

    /**
     * Yukarıdaki handler'ların hiçbirine uymayan beklenmeyen hataları yakalar.
     * Güvenlik amacıyla hatanın detayı client'a gönderilmez.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, HttpServletRequest request) {
        // Hata ayıklamak için konsola bas
        ex.printStackTrace();
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR,
                "Beklenmeyen bir hata: " + ex.getMessage(), request);
    }

    // ==========================================================================
    // YARDIMCI METOD
    // ==========================================================================

    /**
     * ErrorResponse oluşturup ResponseEntity'ye sarar.
     * Tüm handler'lar tarafından kullanılan ortak builder metodu.
     */
    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status, String message, HttpServletRequest request) {

        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .path(request.getRequestURI())
                .build();

        return new ResponseEntity<>(errorResponse, status);
    }
}
