/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.perpustakaan.perpustakaan.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "buku")
/**
 *
 * @author TUF
 */
public class Buku {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "kode_buku", unique = true, nullable = false)
    private String kodeBuku;
    
    @Column(nullable = false)
    private String judul;
    
    private String pengarang;
    
    private int stok;
}
