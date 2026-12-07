package com.wrampath.service;

import com.wrampath.dto.ResetPasswordRequest;
import com.wrampath.entity.PasswordResetToken;
import com.wrampath.entity.User;
import com.wrampath.exception.ApiException;
import com.wrampath.repository.PasswordResetTokenRepository;
import com.wrampath.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class PasswordResetService {
    private final UserRepository users;
    private final PasswordResetTokenRepository tokens;
    private final PasswordEncoder encoder;
    private final JavaMailSender mailSender;
    private final SecureRandom random = new SecureRandom();
    @Value("${wrampath.frontend-url:http://localhost:5174}") private String frontendUrl;
    @Value("${spring.mail.username:}") private String mailFrom;

    public PasswordResetService(UserRepository users, PasswordResetTokenRepository tokens,
        PasswordEncoder encoder, JavaMailSender mailSender) {
        this.users = users; this.tokens = tokens; this.encoder = encoder; this.mailSender = mailSender;
    }

    @Transactional
    public void requestReset(String email) {
        Optional<User> found = users.findByEmailIgnoreCase(email.trim());
        // Always return the same API response to avoid account enumeration.
        if (found.isEmpty()) return;
        User user = found.get();
      tokens.deleteAllByUser_Id(user.getId());
        byte[] bytes = new byte[32]; random.nextBytes(bytes);
        String raw = HexFormat.of().formatHex(bytes);
        tokens.save(new PasswordResetToken(sha256(raw), user, LocalDateTime.now().plusMinutes(30)));
        if (mailFrom == null || mailFrom.isBlank()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Email delivery is not configured");
        }
        String link = frontendUrl.replaceAll("/+$", "") + "/reset-password?token=" + raw;
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailFrom); message.setTo(user.getEmail());
        message.setSubject("WRAMPATH password reset");
        message.setText("We received a request to reset your WRAMPATH password.\n\nOpen this link within 30 minutes:\n" + link +
            "\n\nIf you did not request this, ignore this email.");
        mailSender.send(message);
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        String hash = sha256(request.token());
        PasswordResetToken token = tokens.findByTokenHashAndUsedFalse(hash)
            .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "This reset link is invalid or expired"));
        if (token.getExpiresAt().isBefore(LocalDateTime.now()))
            throw new ApiException(HttpStatus.BAD_REQUEST, "This reset link is invalid or expired");
        User user = token.getUser();
        user.setPasswordHash(encoder.encode(request.password()));
        token.setUsed(true);
        users.save(user);
        tokens.save(token);
    }

    private String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception ex) { throw new IllegalStateException("Unable to process reset token", ex); }
    }
}
