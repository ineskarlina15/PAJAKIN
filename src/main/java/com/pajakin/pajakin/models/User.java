package com.pajakin.pajakin.models;

import jakarta.persistence.*;
import lombok.*;
import jakarta.validation.constraints.*;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Username tidak boleh kosong")
    @Size(min = 5, max = 20, message = "Username harus antara 5 sampai 20 karakter")
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "Username hanya boleh huruf dan tanpa spasi")
    @Column(unique = true)    
    private String username;

    @NotBlank(message = "Password tidak boleh kosong")
    @Size(min = 8, message = "Password minimal 8 karakter")
    private String password;

    private String role; // "ADMIN"
}