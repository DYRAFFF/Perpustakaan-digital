package com.perpustakaan.perpustakaan.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "anggota")
public class Anggota {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String password; // ← ganti nim jadi password
    
    @Column(nullable = false)
    private String nama;
    
    private String alamat;
    
    @Column(name = "no_hp")
    private String noHp;
        
    @Column(unique = true)
private String email;

// Getter & Setter
public String getEmail() { return email; }
public void setEmail(String email) { this.email = email; }
}