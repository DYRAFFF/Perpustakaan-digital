package com.perpustakaan.perpustakaan.service;

import com.perpustakaan.perpustakaan.model.Denda;
import com.perpustakaan.perpustakaan.model.Peminjaman;
import com.perpustakaan.perpustakaan.repository.DendaRepository;
import com.perpustakaan.perpustakaan.repository.PeminjamanRepository;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DendaService {

    @Autowired
    private DendaRepository dendaRepository;

    @Autowired
    private PeminjamanRepository peminjamanRepository;

    public String getStatusBayar(Long idPeminjaman) {
        Peminjaman p = peminjamanRepository.findById(idPeminjaman).orElse(null);
        if (p == null) return "belum";
        Optional<Denda> denda = dendaRepository.findByPeminjaman(p);
        if (denda.isPresent()) {
            return denda.get().getStatusBayar().toString();
        }
        return "belum";
    }

    public void tandaiLunas(Long idPeminjaman) {
    Peminjaman p = peminjamanRepository.findById(idPeminjaman).orElseThrow();
    
    // Hitung jumlah denda
    long selisih = java.time.temporal.ChronoUnit.DAYS.between(
        p.getTglKembali(), p.getTglKembaliAktual()
    );
    int jumlahDenda = selisih > 0 ? (int) selisih * 1000 : 0;
    
    Optional<Denda> existing = dendaRepository.findByPeminjaman(p);
    
    if (existing.isPresent()) {
        Denda denda = existing.get();
        denda.setJumlahDenda(jumlahDenda); // ← isi jumlah denda
        denda.setStatusBayar(Denda.StatusBayar.sudah);
        dendaRepository.save(denda);
    } else {
        Denda denda = new Denda();
        denda.setPeminjaman(p);
        denda.setJumlahDenda(jumlahDenda); // ← isi jumlah denda
        denda.setStatusBayar(Denda.StatusBayar.sudah);
        dendaRepository.save(denda);
    }
}
}