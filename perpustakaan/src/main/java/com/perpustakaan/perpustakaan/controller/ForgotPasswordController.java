package com.perpustakaan.perpustakaan.controller;

import com.perpustakaan.perpustakaan.service.ForgotPasswordService;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class ForgotPasswordController {

    @Autowired
    private ForgotPasswordService forgotPasswordService;

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        if (email == null || email.isEmpty()) {
            return ResponseEntity.status(400).body("Email tidak boleh kosong!");
        }
        String result = forgotPasswordService.forgotPassword(email);
        if (result.equals("success")) {
            return ResponseEntity.ok("Token reset password telah dikirim ke email kamu!");
        }
        return ResponseEntity.status(400).body(result);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> body) {
        String token = body.get("token");
        String newPassword = body.get("newPassword");
        String confirmPassword = body.get("confirmPassword");

        String result = forgotPasswordService.resetPassword(token, newPassword, confirmPassword);
        if (result.equals("success")) {
            return ResponseEntity.ok("Password berhasil direset! Silakan login.");
        }
        return ResponseEntity.status(400).body(result);
    }
}