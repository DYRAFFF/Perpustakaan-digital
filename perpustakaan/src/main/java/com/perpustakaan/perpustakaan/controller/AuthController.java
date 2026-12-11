package com.perpustakaan.perpustakaan.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.perpustakaan.perpustakaan.model.Denda;
import com.perpustakaan.perpustakaan.model.Peminjaman;
import com.perpustakaan.perpustakaan.model.User;
import com.perpustakaan.perpustakaan.repository.DendaRepository;
import com.perpustakaan.perpustakaan.repository.PeminjamanRepository;
import com.perpustakaan.perpustakaan.repository.UserRepository;
import com.perpustakaan.perpustakaan.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PeminjamanRepository peminjamanRepository;
    
    @Autowired
    private DendaRepository dendaRepository;
    
    @PostMapping("/login")
public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
    String username = body.get("username");
    String password = body.get("password");

    Optional<User> user = authService.login(username, password);
    if (user.isPresent()) {
        return ResponseEntity.ok(user.get());
    }
    return ResponseEntity.status(401).body("Username atau password salah!");
}

    @PostMapping("/register")
public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
    String nama = body.get("nama");
    String password = body.get("password");
    String alamat = body.get("alamat");
    String noHp = body.get("noHp");
    String email = body.get("email");

    if (email == null || email.isEmpty()) {
        return ResponseEntity.status(400).body("Email tidak boleh kosong!");
    }
    if (authService.isUsernameExist(nama)) {
        return ResponseEntity.status(400).body("Nama sudah terdaftar!");
    }
    if (userRepository.findByEmail(email).isPresent()) {
        return ResponseEntity.status(400).body("Email sudah terdaftar!");
    }

    // Simpan ke tabel users saja!
    User user = new User();
    user.setUsername(nama);
    user.setPassword(password);
    user.setRole(User.Role.anggota);
    user.setEmail(email);
    user.setAlamat(alamat);
    user.setNoHp(noHp);
    authService.register(user);

    return ResponseEntity.ok("Register berhasil!");
}

// Ambil semua anggota
@GetMapping("/anggota")
public ResponseEntity<?> getAllAnggota() {
    return ResponseEntity.ok(
        userRepository.findByRole(User.Role.anggota)
    );
}

// Update anggota
@PutMapping("/anggota/{id}")
public ResponseEntity<?> updateAnggota(
    @PathVariable Long id, 
    @RequestBody java.util.Map<String, String> body) {
    try {
        User existing = userRepository.findById(id).orElseThrow();

        // Cek username sudah dipakai user lain
        String namaBaru = body.get("nama");
        if (namaBaru != null && !namaBaru.equals(existing.getUsername())) {
            if (userRepository.findByUsername(namaBaru).isPresent()) {
                return ResponseEntity.status(400).body("Nama sudah terdaftar!");
            }
        }

        // Cek email sudah dipakai user lain
        String emailBaru = body.get("email");
        if (emailBaru != null && !emailBaru.equals(existing.getEmail())) {
            if (userRepository.findByEmail(emailBaru).isPresent()) {
                return ResponseEntity.status(400).body("Email sudah terdaftar!");
            }
        }

        if (namaBaru != null) existing.setUsername(namaBaru);
        if (body.get("alamat") != null) existing.setAlamat(body.get("alamat"));
        if (body.get("noHp") != null) existing.setNoHp(body.get("noHp"));
        if (emailBaru != null) existing.setEmail(emailBaru);

        return ResponseEntity.ok(userRepository.save(existing));
    } catch (Exception e) {
        return ResponseEntity.status(500).body("Error: " + e.getMessage());
    }
}

@Transactional
@DeleteMapping("/anggota/{id}")
public ResponseEntity<?> deleteAnggota(@PathVariable Long id) {
    try {
        User user = userRepository.findById(id).orElseThrow();

        // Cek masih meminjam buku
        List<Peminjaman> dipinjam = peminjamanRepository
            .findByUsernameAnggotaAndStatus(
                user.getUsername(), Peminjaman.Status.dipinjam);
        
        if (!dipinjam.isEmpty()) {
            return ResponseEntity.status(400)
                .body("Anggota masih meminjam " + dipinjam.size() + 
                      " buku! Tunggu sampai dikembalikan dulu.");
        }

        // Cek denda belum lunas
List<Peminjaman> semuaPeminjaman = peminjamanRepository
    .findByUsernameAnggota(user.getUsername());

for (Peminjaman p : semuaPeminjaman) {
    // Cek apakah ada keterlambatan yang belum dibayar
    boolean adaKeterlambatan = p.getTglKembaliAktual() != null && 
        p.getTglKembaliAktual().isAfter(p.getTglKembali());
    boolean sudahBayar = dendaRepository.findByPeminjaman(p).isPresent();
    
    if (adaKeterlambatan && !sudahBayar) {
        return ResponseEntity.status(400)
            .body("Anggota masih punya denda belum lunas! Lunasi denda terlebih dahulu.");
    }
}

        // Hapus denda dulu
        for (Peminjaman p : semuaPeminjaman) {
            dendaRepository.findByPeminjamanId(p.getId())
                .ifPresent(d -> dendaRepository.delete(d));
        }

        // Hapus peminjaman
        peminjamanRepository.deleteByUsernameAnggota(user.getUsername());

        // Hapus user
        userRepository.deleteById(id);
        return ResponseEntity.ok("Anggota berhasil dihapus!");
    } catch (Exception e) {
        return ResponseEntity.status(500).body("Error: " + e.getMessage());
    }
}

}