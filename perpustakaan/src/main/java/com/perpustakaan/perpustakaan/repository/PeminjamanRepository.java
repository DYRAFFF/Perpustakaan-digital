package com.perpustakaan.perpustakaan.repository;

import com.perpustakaan.perpustakaan.model.Peminjaman;
import com.perpustakaan.perpustakaan.model.Anggota;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface PeminjamanRepository extends JpaRepository<Peminjaman, Long> {
    List<Peminjaman> findByUsernameAnggota(String usernameAnggota);
    List<Peminjaman> findByStatus(Peminjaman.Status status);
    List<Peminjaman> findByStatusAndTglKembali(Peminjaman.Status status, LocalDate tglKembali);
    List<Peminjaman> findByBukuIdAndStatus(Long bukuId, Peminjaman.Status status);
    List<Peminjaman> findByUsernameAnggotaAndStatus(String usernameAnggota, Peminjaman.Status status);
    void deleteByUsernameAnggota(String usernameAnggota);
}