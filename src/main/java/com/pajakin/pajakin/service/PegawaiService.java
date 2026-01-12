package com.pajakin.pajakin.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort;

import com.pajakin.pajakin.models.Pegawai;
import com.pajakin.pajakin.repository.PegawaiRepository;
import com.pajakin.pajakin.repository.Pph21Repository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PegawaiService {
    private final PegawaiRepository pegawaiRepository;
    private final Pph21Repository pph21Repository;

    // 1. Read
    public List<Pegawai> getAllPegawai(String field) {
        return pegawaiRepository.findAll(Sort.by(Sort.Direction.ASC, field));
    }

    // 2. Read -> Fitur search
    public List<Pegawai> searchPegawai(String keyword) {
        return pegawaiRepository.findByNamaContainingIgnoreCaseOrNoPegawaiContainingIgnoreCase(keyword, keyword);
    }

    //3. Create
    @Transactional
    public void simpanPegawai(Pegawai pegawai) throws Exception{
        if (pegawai.getId() == null){
             if (pegawaiRepository.existsByNoPegawai(pegawai.getNoPegawai())){
                 throw new Exception("Gagal Simpan: Nomor Pegawai " + pegawai.getNoPegawai() + " sudah digunakan!");
             }
        }

        if(pegawai.getMasterPtkp() != null){
            pegawai.setStatusPtkp(pegawai.getMasterPtkp().getKodePtkp());
        }

        if (pegawai.getIuranPensiun() != null && pegawai.getIuranPensiun() > pegawai.getGajiPokok()) {
            throw new Exception("Gagal Simpan: Iuran pensiun tidak boleh melebihi gaji pokok!");
        }

        double upah = pegawai.getGajiPokok();
        pegawai.setJkk(Math.round(upah * hitungPersenJkk(pegawai.getKelompokJkk())) * 1.0);
        pegawai.setJkm(Math.round(upah * 0.0030) * 1.0); // Jaminan Kematian 0.3%
        pegawai.setJht(Math.round(upah * 0.02) * 1.0);   // JHT Pegawai 2%
        pegawai.setJp(Math.round(upah * 0.01) * 1.0);    // JP Pegawai 1%

        if (pegawai.getHasilPph21() == null) pegawai.setHasilPph21(Math.round(0.0)* 1.0);

        // Simpan data (JPA otomatis membedakan Insert atau Update berdasarkan ID)
        pegawaiRepository.save(pegawai);
    
    }

    private double hitungPersenJkk(Integer kelompok) {
        if (kelompok == null) return 0.0024;
        return switch (kelompok) {
            case 2 -> 0.0054;
            case 3 -> 0.0089;
            case 4 -> 0.0127;
            case 5 -> 0.0174;
            default -> 0.0024; // Kelompok 1
        };
    }

    // 4. DELETE: Menghapus data
    @Transactional
    public void deletePegawai(Long id) {
        Pegawai p = pegawaiRepository.findById(id).orElseThrow(() -> new RuntimeException("Pegawai tidak ditemukan"));
        pph21Repository.deleteByPegawai(p);
        pegawaiRepository.delete(p);
    }

    // 5. READ: Mengambil satu data untuk kebutuhan Edit
    public Pegawai getById(Long id) throws Exception {
        return pegawaiRepository.findById(id).orElseThrow(() -> new Exception("Pegawai dengan ID " + id + " tidak ditemukan"));
    }
}