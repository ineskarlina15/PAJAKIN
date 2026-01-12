package com.pajakin.pajakin.models;

import lombok.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class Laporan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Tanggal jurnal wajib diisi")
    private LocalDate tanggalJurnal;

    @NotBlank(message = "Nomor referensi wajib diisi")
    private String nomorReferensi; // Biasanya berisi ID atau No Pegawai terkait

    @NotBlank(message = "Nama akun tidak boleh kosong")
    private String namaAkun; // Contoh: "Beban PPh 21" atau "Hutang Pajak"

    @NotNull(message = "Nilai debit wajib diisi")
    @Min(value = 0, message = "Nilai debit tidak boleh negatif")
    private Double debit;

    @NotNull(message = "Nilai kredit wajib diisi")
    @Min(value = 0, message = "Nilai kredit tidak boleh negatif")
    private Double kredit;

    @Size(max = 255, message = "Keterangan maksimal 255 karakter")
    private String keterangan;

    private String tipeJurnal;
    private String bulan;
    private Integer tahun;
}