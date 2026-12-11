package com.perpustakaan.perpustakaan.repository;

import com.perpustakaan.perpustakaan.model.Anggota;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnggotaRepository extends JpaRepository<Anggota, Long> {
    Optional<Anggota> findByPassword(String password); // ← ganti nim jadi password
    Optional<Anggota> findByNama(String nama);
}