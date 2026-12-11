package com.perpustakaan.perpustakaan.repository;

import com.perpustakaan.perpustakaan.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByUsernameAndPassword(String username, String password);
    Optional<User> findByEmail(String email);
    List<User> findByRole(User.Role role); // ← untuk ambil semua anggota
}