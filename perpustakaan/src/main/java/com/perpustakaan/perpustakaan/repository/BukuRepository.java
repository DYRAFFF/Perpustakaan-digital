package com.perpustakaan.perpustakaan.repository;

import com.perpustakaan.perpustakaan.model.Buku;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BukuRepository extends JpaRepository<Buku, Long> {
    Optional<Buku> findByKodeBuku(String kodeBuku);
    Optional<Buku> findByJudulAndPengarang(String judul, String pengarang);
    Optional<Buku> findByJudul(String judul);
}