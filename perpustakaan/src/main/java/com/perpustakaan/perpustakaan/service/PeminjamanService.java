package com.perpustakaan.perpustakaan.service;

import com.perpustakaan.perpustakaan.model.Anggota;
import com.perpustakaan.perpustakaan.model.Buku;
import com.perpustakaan.perpustakaan.model.Peminjaman;
import com.perpustakaan.perpustakaan.repository.BukuRepository;
import com.perpustakaan.perpustakaan.repository.PeminjamanRepository;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import java.time.LocalDate;
import com.perpustakaan.perpustakaan.repository.UserRepository;
import com.perpustakaan.perpustakaan.model.User;

@Service
@Transactional  
public class PeminjamanService {

    @Autowired
    private PeminjamanRepository peminjamanRepository;
    
    @Autowired
    private BukuRepository bukuRepository;
    
    @Autowired
    private EmailService emailService;

    @Autowired
    private UserRepository userRepository;
    
    public List<Peminjaman> getAll() {
        return peminjamanRepository.findAll();
    }

    public List<Peminjaman> getByUsername(String username) {
    return peminjamanRepository.findByUsernameAnggota(username);
}

   @Transactional
public Peminjaman pinjam(String username, Buku buku) {
    // Kurangi stok
    buku.setStok(buku.getStok() - 1);
    bukuRepository.save(buku);

    // Simpan peminjaman
    Peminjaman p = new Peminjaman();
    p.setUsernameAnggota(username);
    p.setBuku(buku);
    p.setTglPinjam(LocalDate.now());
    p.setTglKembali(LocalDate.now().plusDays(14));
    p.setStatus(Peminjaman.Status.dipinjam);
    return peminjamanRepository.save(p);
}

    @Transactional
public Peminjaman kembalikan(Long idPeminjaman) {
    Peminjaman p = peminjamanRepository.findById(idPeminjaman).orElseThrow();
    p.setTglKembaliAktual(LocalDate.now());
    p.setStatus(Peminjaman.Status.dikembalikan);

    Buku buku = p.getBuku();
    buku.setStok(buku.getStok() + 1);
    bukuRepository.save(buku);

    return peminjamanRepository.save(p);
}

    public int hitungDenda(Peminjaman p) {
        if (p.getTglKembaliAktual() == null) return 0;
        long selisih = ChronoUnit.DAYS.between(p.getTglKembali(), p.getTglKembaliAktual());
        return selisih > 0 ? (int) selisih * 1000 : 0;
    }

    public boolean isTerlambat(String username) {
    List<Peminjaman> list = peminjamanRepository.findByUsernameAnggota(username);
        for (Peminjaman p : list) {
            if (p.getStatus() == Peminjaman.Status.dipinjam &&
                p.getTglKembali().isBefore(LocalDate.now())) {
                return true;
            }
        }
        return false;
    }
    
public void kirimReminderDeadline() {
    LocalDate besok = LocalDate.now().plusDays(1);
    
    List<Peminjaman> list = peminjamanRepository.findByStatusAndTglKembali(
        Peminjaman.Status.dipinjam, besok
    );

    for (Peminjaman p : list) {
        User user = userRepository.findByUsername(p.getUsernameAnggota()).orElse(null);
        if (user != null && user.getEmail() != null) {
            emailService.sendReminderEmail(
                user.getEmail(),
                user.getUsername(),
                p.getBuku().getJudul(),
                p.getTglKembali().toString()
            );
        }
    }
}
}