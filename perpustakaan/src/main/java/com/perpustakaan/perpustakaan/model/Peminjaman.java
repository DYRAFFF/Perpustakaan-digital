/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.perpustakaan.perpustakaan.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Data
@Entity
@Table(name = "peminjaman")
/**
 *
 * @author TUF
 */
public class Peminjaman {
     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "username_anggota")
private String usernameAnggota;
    
    public String getUsernameAnggota() { return usernameAnggota; }
    public void setUsernameAnggota(String usernameAnggota) { this.usernameAnggota = usernameAnggota; }
    
    @ManyToOne
@JoinColumn(name = "id_buku")
@com.fasterxml.jackson.annotation.JsonIgnoreProperties({"peminjaman"})
private Buku buku;
    
    @Column(name = "tgl_pinjam")
    private LocalDate tglPinjam;
    
    @Column(name = "tgl_kembali")
    private LocalDate tglKembali;
    
    @Column(name = "tgl_kembali_aktual")
    private LocalDate tglKembaliAktual;
    
    @Enumerated(EnumType.STRING)
    private Status status;
    
    public enum Status {
        dipinjam, dikembalikan
    }
}
