package com.pajakin.pajakin.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pajakin.pajakin.models.Pegawai;

@Repository
public interface PegawaiRepository extends JpaRepository<Pegawai, Long> {
    List<Pegawai> findByNamaContainingIgnoreCaseOrNoPegawaiContainingIgnoreCase(String nama, String noPegawai);  //untuk fitur pencarian
    boolean existsByNoPegawai(String noPegawai); //agar tidak ganda nomor pegawainya


}
