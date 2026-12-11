package com.perpustakaan.perpustakaan.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendResetPasswordEmail(String toEmail, String token) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Reset Password - Perpustakaan Kampus");
        message.setText(
            "Halo!\n\n" +
            "Kami menerima permintaan reset password untuk akun kamu.\n\n" +
            "Token reset password kamu adalah:\n\n" +
            token + "\n\n" +
            "Token ini berlaku selama 15 menit.\n\n" +
            "Jika kamu tidak meminta reset password, abaikan email ini.\n\n" +
            "Terima kasih,\n" +
            "Tim Perpustakaan Kampus"
        );
        mailSender.send(message);
    }
    public void sendReminderEmail(String toEmail, String namaAnggota, String judulBuku, String tglKembali) {
    SimpleMailMessage message = new SimpleMailMessage();
    message.setTo(toEmail);
    message.setSubject("Reminder: Buku Kamu Jatuh Tempo Besok!");
    message.setText(
        "Halo " + namaAnggota + ",\n\n" +
        "Buku yang kamu pinjam akan jatuh tempo besok:\n\n" +
        "Judul: " + judulBuku + "\n" +
        "Batas Kembali: " + tglKembali + "\n\n" +
        "Segera kembalikan buku untuk menghindari denda Rp 1.000/hari keterlambatan.\n\n" +
        "Terima kasih,\n" +
        "Tim Perpustakaan Kampus"
    );
    mailSender.send(message);
}
}