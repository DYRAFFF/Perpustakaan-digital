package com.perpustakaan.perpustakaan.controller;

import com.perpustakaan.perpustakaan.model.Anggota;
import com.perpustakaan.perpustakaan.model.Buku;
import com.perpustakaan.perpustakaan.model.Peminjaman;
import com.perpustakaan.perpustakaan.service.AnggotaService;
import com.perpustakaan.perpustakaan.service.BukuService;
import com.perpustakaan.perpustakaan.service.PeminjamanService;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.perpustakaan.perpustakaan.service.DendaService;
import com.perpustakaan.perpustakaan.model.User;
import com.perpustakaan.perpustakaan.repository.UserRepository;

@RestController
@RequestMapping("/api/peminjaman")
@CrossOrigin(origins = "*")
public class PeminjamanController {

    @Autowired
    private PeminjamanService peminjamanService;

    @Autowired
    private AnggotaService anggotaService;

    @Autowired
    private BukuService bukuService;
    
    @Autowired
    private DendaService dendaService;

    @Autowired
    private UserRepository userRepository;
    
    @GetMapping
    public List<Peminjaman> getAll() {
        return peminjamanService.getAll();
    }

    @PostMapping("/pinjam")
public ResponseEntity<?> pinjam(@RequestBody Map<String, String> body) {
    String username = body.get("username");
    String kodeBuku = body.get("kodeBuku");

    // Cek user ada di tabel users
    User userAnggota = userRepository.findByUsername(username).orElse(null);
    if (userAnggota == null) {
        return ResponseEntity.status(400).body("Username anggota tidak ditemukan!");
    }

    // Cek terlambat
    if (peminjamanService.isTerlambat(username)) {
        return ResponseEntity.status(400).body(
            "Anggota masih punya buku terlambat! Kembalikan dulu!");
    }

    // Cek buku
    Buku buku = bukuService.getByKode(kodeBuku).orElse(null);
    if (buku == null) {
        return ResponseEntity.status(400).body("Kode buku tidak ditemukan!");
    }
    if (buku.getStok() <= 0) {
        return ResponseEntity.status(400).body("Stok buku habis!");
    }

    Peminjaman p = peminjamanService.pinjam(username, buku);
    return ResponseEntity.ok(p);
}

    @PostMapping("/kembalikan/{id}")
    public ResponseEntity<?> kembalikan(@PathVariable Long id) {
        Peminjaman p = peminjamanService.kembalikan(id);
        int denda = peminjamanService.hitungDenda(p);
        if (denda > 0) {
            return ResponseEntity.ok("Buku dikembalikan! Denda: Rp " + denda);
        }
        return ResponseEntity.ok("Buku dikembalikan! Tidak ada denda.");
    }
    @GetMapping("/denda")
public ResponseEntity<?> getDenda() {
    List<Peminjaman> list = peminjamanService.getAll();
    List<java.util.Map<String, Object>> dendaList = new java.util.ArrayList<>();
    
    for (Peminjaman p : list) {
        if (p.getStatus() == Peminjaman.Status.dikembalikan && 
            p.getTglKembaliAktual() != null) {
            int denda = peminjamanService.hitungDenda(p);
            if (denda > 0) {
                java.util.Map<String, Object> item = new java.util.HashMap<>();
                item.put("id", p.getId());
                item.put("namaAnggota", p.getUsernameAnggota());
                item.put("judulBuku", p.getBuku().getJudul());
                item.put("tglKembali", p.getTglKembali());
                item.put("tglKembaliAktual", p.getTglKembaliAktual());
                item.put("jumlahDenda", denda);
                // Ambil status bayar dari tabel denda
                item.put("statusBayar", dendaService.getStatusBayar(p.getId()));
                dendaList.add(item);
            }
        }
    }
    return ResponseEntity.ok(dendaList);
}

@PostMapping("/denda/lunas/{idPeminjaman}")
public ResponseEntity<?> tandaiLunas(@PathVariable Long idPeminjaman) {
    dendaService.tandaiLunas(idPeminjaman);
    return ResponseEntity.ok("Denda berhasil ditandai lunas!");
}


@PostMapping("/pinjam-anggota")
public ResponseEntity<?> pinjamAnggota(@RequestBody Map<String, String> body) {
    String username = body.get("username");
    String kodeBuku = body.get("kodeBuku");

    // Cari dari tabel users bukan anggota!
    User userAnggota = userRepository.findByUsername(username).orElse(null);
    if (userAnggota == null) {
        return ResponseEntity.status(400).body("Anggota tidak ditemukan!");
    }

    // Cek terlambat
    if (peminjamanService.isTerlambat(username)) {
        return ResponseEntity.status(400).body(
            "Kamu masih punya buku yang belum dikembalikan dan sudah melewati deadline!");
    }

    // Cek buku
    Buku buku = bukuService.getByKode(kodeBuku).orElse(null);
    if (buku == null) {
        return ResponseEntity.status(400).body("Kode buku tidak ditemukan!");
    }
    if (buku.getStok() <= 0) {
        return ResponseEntity.status(400).body("Stok buku habis!");
    }

    Peminjaman p = peminjamanService.pinjam(username, buku);
    
    // Return bukti peminjaman
    java.util.Map<String, Object> bukti = new java.util.HashMap<>();
    bukti.put("id", p.getId());
    bukti.put("namaBuku", buku.getJudul());
    bukti.put("pengarang", buku.getPengarang());
    bukti.put("namaAnggota", username);
    bukti.put("tglPinjam", p.getTglPinjam());
    bukti.put("tglKembali", p.getTglKembali());
    bukti.put("status", p.getStatus());
    
    return ResponseEntity.ok(bukti);
}
@PostMapping("/kirim-reminder")
public ResponseEntity<?> kirimReminder() {
    try {
        peminjamanService.kirimReminderDeadline();
        return ResponseEntity.ok("Reminder berhasil dikirim ke anggota yang deadline besok!");
    } catch (Exception e) {
        return ResponseEntity.status(500).body("Gagal kirim reminder: " + e.getMessage());
    }
}
}