package com.pajakin.pajakin.service;

import org.springframework.stereotype.Service;

import com.pajakin.pajakin.models.User;
import com.pajakin.pajakin.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public void register(User user) throws Exception {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new Exception("Username sudah digunakan!");
        }
        
        user.setRole("ADMIN");
        userRepository.save(user);
    }

    public User login(String username, String password) throws Exception {
        return userRepository.findByUsername(username).filter(u -> u.getPassword().equals(password)).orElseThrow(() -> new Exception("Username atau Password salah!"));
    }

    public void deleteUser(Long id){
        userRepository.deleteById(id);
    }
}
