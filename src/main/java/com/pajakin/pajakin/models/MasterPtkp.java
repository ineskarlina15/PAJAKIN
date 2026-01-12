package com.pajakin.pajakin.models;

import lombok.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class MasterPtkp {
    @Id
    @NotBlank(message = "Kode PTKP wajib diisi")
    @Pattern(regexp = "^(TK/|K/|K/I/)[0-3]$", message = "Format PTKP salah (Contoh: TK/0, K/1, K/I/3)")
    private String kodePtkp; // TK/0, K/0, K/I/3, dll.
    
    @NotNull(message = "Nilai nominal PTKP wajib diisi")
    @Min(value = 54000000, message = "Nilai PTKP minimal Rp54.000.000")
    private Double nilaiPtkp; // Contoh: 54.000.000

    @NotBlank(message = "Keterangan wajib diisi")
    private String keterangan;
}