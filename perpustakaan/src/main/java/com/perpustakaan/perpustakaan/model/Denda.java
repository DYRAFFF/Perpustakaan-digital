/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.perpustakaan.perpustakaan.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "denda")
/**
 *
 * @author TUF
 */
public class Denda {
     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "id_peminjaman")
    private Peminjaman peminjaman;
    
    @Column(name = "jumlah_denda")
    private int jumlahDenda;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status_bayar")
    private StatusBayar statusBayar;
    
    public enum StatusBayar {
        belum, sudah
    }
}
