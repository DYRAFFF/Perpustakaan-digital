/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.perpustakaan.perpustakaan.service;

import com.perpustakaan.perpustakaan.model.Buku;
import com.perpustakaan.perpustakaan.repository.BukuRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
/**
 *
 * @author TUF
 */
@Service
public class BukuService {
     @Autowired
    private BukuRepository bukuRepository;

    public List<Buku> getAll() {
        return bukuRepository.findAll();
    }

    public Optional<Buku> getById(Long id) {
        return bukuRepository.findById(id);
    }

    public Optional<Buku> getByKode(String kode) {
        return bukuRepository.findByKodeBuku(kode);
    }

    public Buku save(Buku buku) {
        return bukuRepository.save(buku);
    }

    public void delete(Long id) {
        bukuRepository.deleteById(id);
    }
    
    public boolean isJudulPengarangExist(String judul, String pengarang) {
    return bukuRepository.findByJudulAndPengarang(judul, pengarang).isPresent();
}
}
