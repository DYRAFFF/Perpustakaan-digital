package com.perpustakaan.perpustakaan.service;

import com.perpustakaan.perpustakaan.model.Anggota;
import com.perpustakaan.perpustakaan.repository.AnggotaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.perpustakaan.perpustakaan.repository.UserRepository;

@Transactional
@Service
public class AnggotaService {

    @Autowired
    private AnggotaRepository anggotaRepository;

    public List<Anggota> getAll() {
        return anggotaRepository.findAll();
    }

    public Optional<Anggota> getByPassword(String password) {
        return anggotaRepository.findByPassword(password);
    }

    public Anggota save(Anggota anggota) {
        return anggotaRepository.save(anggota);
    }

    @Autowired
private UserRepository userRepository;

@Transactional
public void delete(Long id) {
    // Ambil data anggota dulu
    Anggota anggota = anggotaRepository.findById(id).orElseThrow();
    
    // Hapus dari tabel users berdasarkan username (nama anggota)
    userRepository.findByUsername(anggota.getNama())
        .ifPresent(user -> userRepository.delete(user));
    
    // Hapus dari tabel anggota
    anggotaRepository.deleteById(id);
}
}