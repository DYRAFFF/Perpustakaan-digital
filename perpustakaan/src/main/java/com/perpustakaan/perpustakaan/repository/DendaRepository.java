package com.perpustakaan.perpustakaan.repository;

import com.perpustakaan.perpustakaan.model.Denda;
import com.perpustakaan.perpustakaan.model.Peminjaman;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DendaRepository extends JpaRepository<Denda, Long> {
    Optional<Denda> findByPeminjamanId(Long peminjamanId);
    Optional<Denda> findByPeminjaman(Peminjaman peminjaman);
}