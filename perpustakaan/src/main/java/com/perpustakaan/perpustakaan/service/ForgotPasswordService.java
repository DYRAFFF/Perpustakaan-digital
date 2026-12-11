package com.perpustakaan.perpustakaan.service;

import com.perpustakaan.perpustakaan.model.PasswordResetToken;
import com.perpustakaan.perpustakaan.model.User;
import com.perpustakaan.perpustakaan.repository.PasswordResetTokenRepository;
import com.perpustakaan.perpustakaan.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ForgotPasswordService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Autowired
    private EmailService emailService;

    @Transactional
    public String forgotPassword(String email) {
        // Cek email ada di database
        Optional<User> user = userRepository.findByEmail(email);
        if (user.isEmpty()) {
            return "Email tidak terdaftar!";
        }

        // Hapus token lama kalau ada
        tokenRepository.deleteByEmail(email);

        // Buat token baru
        String token = UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setEmail(email);
        resetToken.setToken(token);
        resetToken.setExpiredAt(LocalDateTime.now().plusMinutes(15));
        tokenRepository.save(resetToken);

        // Kirim email
        emailService.sendResetPasswordEmail(email, token);

        return "success";
    }

    @Transactional
    public String resetPassword(String token, String newPassword, String confirmPassword) {
        // Cek password sama
        if (!newPassword.equals(confirmPassword)) {
            return "Password baru tidak sama!";
        }

        // Cek token valid
        Optional<PasswordResetToken> resetToken = tokenRepository.findByToken(token);
        if (resetToken.isEmpty()) {
            return "Token tidak valid!";
        }

        // Cek token expired
        if (resetToken.get().getExpiredAt().isBefore(LocalDateTime.now())) {
            tokenRepository.delete(resetToken.get());
            return "Token sudah expired! Minta reset password lagi.";
        }

        // Update password di tabel users
        String email = resetToken.get().getEmail();
        Optional<User> user = userRepository.findByEmail(email);
        if (user.isEmpty()) {
            return "User tidak ditemukan!";
        }

        user.get().setPassword(newPassword);
        userRepository.save(user.get());

        // Hapus token
        tokenRepository.delete(resetToken.get());

        return "success";
    }
}