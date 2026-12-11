package com.perpustakaan.perpustakaan.controller;

import com.perpustakaan.perpustakaan.model.Buku;
import com.perpustakaan.perpustakaan.service.BukuService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.perpustakaan.perpustakaan.repository.PeminjamanRepository;
import com.perpustakaan.perpustakaan.model.Peminjaman;
import java.util.List;
import com.perpustakaan.perpustakaan.repository.BukuRepository;

@RestController
@RequestMapping("/api/buku")
@CrossOrigin(origins = "*")
public class BukuController {

    @Autowired
    private PeminjamanRepository peminjamanRepository;
    
    @Autowired
    private BukuService bukuService;
    
    @Autowired
private BukuRepository bukuRepository;

    @GetMapping
    public List<Buku> getAll() {
        return bukuService.getAll();
    }

    @PostMapping
public ResponseEntity<?> tambah(@RequestBody Buku buku) {
    // Cek kode buku sudah ada
    if (bukuService.getByKode(buku.getKodeBuku()).isPresent()) {
        return ResponseEntity.status(400).body("Kode buku sudah terdaftar!");
    }
    
    // Cek judul + pengarang sudah ada
    if (bukuService.isJudulPengarangExist(buku.getJudul(), buku.getPengarang())) {
        return ResponseEntity.status(400).body("Buku dengan judul dan pengarang yang sama sudah terdaftar!");
    }
    
    return ResponseEntity.ok(bukuService.save(buku));
}
    

    @PutMapping("/{id}")
public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Buku buku) {
    try {
        Buku existing = bukuRepository.findById(id).orElseThrow();

        // Cek kode buku sudah dipakai buku lain
        if (buku.getKodeBuku() != null && !buku.getKodeBuku().equals(existing.getKodeBuku())) {
            if (bukuRepository.findByKodeBuku(buku.getKodeBuku()).isPresent()) {
                return ResponseEntity.status(400).body("Kode buku sudah terdaftar!");
            }
        }

        // Cek judul sudah dipakai buku lain
        if (buku.getJudul() != null && !buku.getJudul().equals(existing.getJudul())) {
            if (bukuRepository.findByJudul(buku.getJudul()).isPresent()) {
                return ResponseEntity.status(400).body("Judul buku sudah terdaftar!");
            }
        }

        existing.setKodeBuku(buku.getKodeBuku());
        existing.setJudul(buku.getJudul());
        existing.setPengarang(buku.getPengarang());
        existing.setStok(buku.getStok());

        return ResponseEntity.ok(bukuRepository.save(existing));
    } catch (Exception e) {
        return ResponseEntity.status(500).body("Error: " + e.getMessage());
    }
}

    @DeleteMapping("/{id}")
public ResponseEntity<?> delete(@PathVariable Long id) {
    try {
        // Cek apakah buku masih dipinjam
        List<Peminjaman> peminjaman = peminjamanRepository
            .findByBukuIdAndStatus(id, Peminjaman.Status.dipinjam);
        
        if (!peminjaman.isEmpty()) {
            return ResponseEntity.status(400)
                .body("Buku masih dipinjam oleh " + peminjaman.size() + 
                      " anggota! Tunggu sampai dikembalikan dulu.");
        }
        
        bukuService.delete(id);
        return ResponseEntity.ok("Buku berhasil dihapus!");
    } catch (Exception e) {
        return ResponseEntity.status(500).body("Error: " + e.getMessage());
    }
}
}