/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.perpustakaan.perpustakaan.service;

import com.perpustakaan.perpustakaan.model.User;
import com.perpustakaan.perpustakaan.repository.UserRepository;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
/**
 *
 * @author TUF
 */
public class AuthService {
    @Autowired
    private UserRepository userRepository;

    public Optional<User> login(String username, String password) {
        return userRepository.findByUsernameAndPassword(username, password);
    }

    public User register(User user) {
        return userRepository.save(user);
    }
    
    public boolean isUsernameExist(String username) {
        return userRepository.findByUsername(username).isPresent();
    }
}
