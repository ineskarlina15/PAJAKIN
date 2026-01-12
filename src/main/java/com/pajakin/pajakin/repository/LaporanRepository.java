package com.pajakin.pajakin.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.pajakin.pajakin.models.Laporan;

import jakarta.transaction.Transactional;

@Repository
public interface LaporanRepository extends JpaRepository<Laporan, Long> {

    // Di LaporanRepository.java
    List<Laporan> findByBulanIgnoreCaseAndTahun(String bulan, Integer tahun);

    List<Laporan> findByTanggalJurnalBetween(LocalDate start, LocalDate end);

    // Di LaporanRepository.java tanggal terbaru
    List<Laporan> findAllByOrderByTanggalJurnalDescIdAsc();

    // ambil histori transaksi untuk satu akun tertentu
    List<Laporan> findByNamaAkunOrderByTanggalJurnalAscIdAsc(String namaAkun);

    // ambil daftar nama akun saja
    @Query("SELECT DISTINCT l.namaAkun FROM Laporan l")
    List<String> findDistinctNamaAkun();

    // Di dalam file LaporanRepository.java
    //Digunakan pada deleteByNomorReferensi. Ini penting jika ada data pajak yang salah dan dihapus, maka catatan jurnal terkait juga harus bisa dihapus secara aman.
    @Modifying
    @Transactional
    void deleteByNomorReferensi(String nomorReferensi);
}
