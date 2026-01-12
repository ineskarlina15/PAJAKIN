package com.pajakin.pajakin.models;

import lombok.*;

import java.time.LocalDate;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class Pph21 {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Data pegawai wajib ada")
    @ManyToOne
    @JoinColumn(name = "pegawai_id")
    private Pegawai pegawai;

    private String periodePajak;

    @NotNull(message = "Total bruto tidak boleh kosong")
    @PositiveOrZero(message = "Total bruto tidak boleh negatif")
    private Double totalBruto;

    @NotNull(message = "Biaya jabatan tidak boleh kosong")
    @Max(value = 500000, message = "Biaya jabatan maksimal Rp500.000")
    private Double biayaJabatan;
    
    @NotNull(message = "Total pengurang tidak boleh kosong")
    @PositiveOrZero(message = "Total pengurang tidak boleh negatif")
    private Double totalPengurang;

    @NotNull(message = "Netto setahun tidak boleh kosong")
    @PositiveOrZero(message = "Netto setahun tidak boleh negatif")
    private Double nettoSetahun;

    @NotNull(message = "Nilai PTKP tidak boleh kosong")
    @Min(value = 54000000, message = "Nilai PTKP minimal Rp54.000.000")
    private Double ptkp;

    @NotNull(message = "PKP tidak boleh kosong")
    @PositiveOrZero(message = "PKP tidak boleh negatif")
    private Double pkp;

    @NotNull(message = "PPh 21 tahunan tidak boleh kosong")
    @PositiveOrZero(message = "PPh 21 tahunan tidak boleh negatif")
    private Double pph21Tahunan;

    @NotNull(message = "PPh 21 bulanan tidak boleh kosong")
    @PositiveOrZero(message = "PPh 21 bulanan tidak boleh negatif")
    private Double pph21Bulanan;

    private LocalDate tanggalHitung;
    private String bulanPajak;
    private Integer tahunPajak;

}