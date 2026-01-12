package com.pajakin.pajakin.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pajakin.pajakin.models.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long>{
        /*Optional<User>: "Untuk menghindari NullPointerException. Dengan Optional, jika username tidak ditemukan,
        sistem tidak akan langsung error, tapi kita bisa memberikan penanganan yang lebih rapi (seperti pesan 'User tidak ditemukan')." */

    Optional<User> findByUsername(String username);
}