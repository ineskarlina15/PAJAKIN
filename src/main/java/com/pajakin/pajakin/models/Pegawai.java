package com.pajakin.pajakin.models;

import lombok.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class Pegawai {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nama wajib diisi")
    @Pattern(regexp = "^[A-Z][a-z]*(\\s[A-Z][a-z]*)*$", message = "Nama harus diawali huruf besar")
    private String nama;

    @NotBlank(message = "Nomor pegawai wajib diisi")
    @Pattern(regexp = "^[0-9]+$", message = "Nomor pegawai hanya boleh berisi angka")
    private String noPegawai;

    private String statusPtkp; // Relasi ke MasterPtkp (Contoh: "TK/0")

    // Komponen Gaji
    @NotNull(message = "Gaji pokok wajib diisi")
    @Min(value = 6000000, message = "Gaji pokok minimal Rp 6.000.000")
    private Double gajiPokok;

    @NotNull(message = "Tunjangan wajib diisi")
    @Min(value = 500000, message = "Tunjangan minimal Rp 500.000")
    private Double tunjangan;

    // Komponen Jamsostek (Materi 8 & 9)
    // Di Pegawai.java
    private Double jkk; // Jaminan Kecelakaan Kerja (Dibayar Perusahaan - Menambah Bruto)
    private Double jkm; // Jaminan Kematian (Dibayar Perusahaan - Menambah Bruto)
    private Double jht; // Jaminan Hari Tua (Dibayar Pegawai - Pengurang)
    private Double jp; // Jaminan Pensiun (Dibayar Pegawai - Pengurang)
    private Double jpk; // Jaminan Pemeliharaan Kesehatan (Dibayar Perusahaan - Menambah Bruto)

    @NotNull(message = "Iuran pensiun wajib diisi")
    @Min(value = 0, message = "Iuran tidak boleh negatif")
    private Double iuranPensiun; // Pengurang lainnya

    private Integer kelompokJkk;
    private Boolean punyaNpwp;
    private Double hasilPph21;

    private Double gajiIstri = 0.0;
    @ManyToOne
    @JoinColumn(name = "ptkp_id")
    private MasterPtkp masterPtkp;
}