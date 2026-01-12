package com.pajakin.pajakin.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.pajakin.pajakin.models.Pegawai;
import com.pajakin.pajakin.models.Pph21;

@Repository
public interface Pph21Repository extends JpaRepository<Pph21,Long>{
    List<Pph21> findByPegawaiId(Long PegawaiId);
    @Query("SELECT SUM(p.pph21Bulanan) FROM Pph21 p")
    Double getTotalPph21();
    void deleteByPegawai(Pegawai pegawai);

    List<Pph21> findByBulanPajakAndTahunPajak(String bulanPajak, Integer tahunPajak);
    @Query("SELECT SUM(p.pph21Bulanan) FROM Pph21 p WHERE p.bulanPajak = :bulan AND p.tahunPajak = :tahun")
    Double getTotalPph21ByPeriode(@Param("bulan") String bulan, @Param("tahun") Integer tahun); //pencarian periode

}