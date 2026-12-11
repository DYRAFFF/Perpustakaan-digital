package com.perpustakaan.perpustakaan.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.perpustakaan.perpustakaan.model.Anggota;
import com.perpustakaan.perpustakaan.repository.AnggotaRepository;
import com.perpustakaan.perpustakaan.repository.UserRepository;
import com.perpustakaan.perpustakaan.service.AnggotaService;
import com.perpustakaan.perpustakaan.service.AuthService;

@RestController
@RequestMapping("/api/anggota")
@CrossOrigin(origins = "*")
public class AnggotaController {

    @Autowired
    private AnggotaRepository anggotaRepository;
    @Autowired
    private AnggotaService anggotaService;
    @Autowired
    private AuthService authService;
    
    @GetMapping
    public List<Anggota> getAll() {
        return anggotaService.getAll();
    }

    @PostMapping
public ResponseEntity<?> tambah(@RequestBody Anggota anggota) {
    return ResponseEntity.status(400).body("Tidak bisa daftar akun disini! Gunakan halaman Register.");
}

@Autowired
private UserRepository userRepository;
@PutMapping("/{id}")
public ResponseEntity<?> update(@PathVariable Long id, @RequestBody java.util.Map<String, String> body) {
    try {
        Anggota existing = anggotaRepository.findById(id).orElseThrow();
        
        // Simpan nama LAMA dulu sebelum diubah
        String namaLama = existing.getNama();
        
        String namaBaru = body.get("nama");
        String alamatBaru = body.get("alamat");
        String noHpBaru = body.get("noHp");
        String emailBaru = body.get("email");
        
        // Update tabel anggota
        if (namaBaru != null) existing.setNama(namaBaru);
        if (alamatBaru != null) existing.setAlamat(alamatBaru);
        if (noHpBaru != null) existing.setNoHp(noHpBaru);
        if (emailBaru != null) existing.setEmail(emailBaru);
        anggotaService.save(existing);
        
        // Update tabel users pakai nama LAMA untuk cari
        userRepository.findByUsername(namaLama)
            .ifPresent(user -> {
                if (namaBaru != null) user.setUsername(namaBaru);
                if (emailBaru != null) user.setEmail(emailBaru);
                if (alamatBaru != null) user.setAlamat(alamatBaru);
                if (noHpBaru != null) user.setNoHp(noHpBaru);
                userRepository.save(user);
            });
        
        return ResponseEntity.ok(existing);
    } catch (Exception e) {
        return ResponseEntity.status(500).body("Error: " + e.getMessage());
    }
}

@DeleteMapping("/{id}")
public ResponseEntity<?> delete(@PathVariable Long id) {
    try {
        anggotaService.delete(id);
        return ResponseEntity.ok("Anggota berhasil dihapus!");
    } catch (Exception e) {
        return ResponseEntity.status(500).body("Gagal menghapus: " + e.getMessage());
    }
}
}