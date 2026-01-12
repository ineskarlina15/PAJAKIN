package com.pajakin.pajakin.service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pajakin.pajakin.models.Pegawai;
import com.pajakin.pajakin.models.Pph21;
import com.pajakin.pajakin.repository.PegawaiRepository;
import com.pajakin.pajakin.repository.Pph21Repository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class Pph21Service {
    private final PegawaiRepository pegawaiRepository;
    private final Pph21Repository pph21Repository;
    private final LaporanService laporanService;

    @Transactional
    public Map<String, Object> hitungDanSimpanPph21(Long pegawaiId, String bulan, Integer tahun) throws Exception {
        Pegawai p = pegawaiRepository.findById(pegawaiId)
                .orElseThrow(() -> new Exception("Data pegawai tidak ditemukan untuk ID: " + pegawaiId));

        if (p.getMasterPtkp() == null) {
            throw new Exception("Status PTKP belum ditentukan untuk pegawai: " + p.getNama());
        }

        // 1. Perhitungan Bruto (Gaji + Tunjangan + Premi Perusahaan)
        double upah = p.getGajiPokok() + (p.getTunjangan() != null ? p.getTunjangan() : 0);
        double jpkPersh = p.getGajiPokok() * 0.06;
        double jhtPersh = p.getGajiPokok() * 0.037;
        double jkk = (p.getJkk() != null) ? p.getJkk() : (p.getGajiPokok() * 0.0174); // 1.74% jika kosong
        double jkm = (p.getJkm() != null) ? p.getJkm() : 0;

        // Bruto = Upah + Premi dibayar Perusahaan
        double bruto = upah + jkk + jkm + jpkPersh;

        // JPK Pegawai 3%, JHT Pegawai 2%
        double jpkPegawai = p.getGajiPokok() * 0.03;
        double jhtPegawai = p.getGajiPokok() * 0.02;
        double jpPegawai = (p.getJp() != null ? p.getJp() : 0);

        // 2. Perhitungan Pengurang
        double biayaJabatan = Math.min(bruto * 0.05, 500000); // Maks 500rb/bulan
        double totalPengurang = biayaJabatan + jhtPegawai + jpPegawai
                + (p.getIuranPensiun() != null ? p.getIuranPensiun() : 0);

        double nettoSebulan = bruto - totalPengurang;
        double nettoSetahunPegawai = nettoSebulan * 12;

        double gajiIstriSetahun = (p.getGajiIstri() != null) ? p.getGajiIstri() : 0;
        // double nettoSetahunGabungan = nettoSetahunPegawai + gajiIstriSetahun;

        // 3. PKP (Pembulatan ke bawah ribuan penuh)
        double ptkp = p.getMasterPtkp().getNilaiPtkp(); // Mengambil nominal dari MasterPtkp
        double pkp = Math.max(0, Math.floor((nettoSetahunPegawai - ptkp) / 1000) * 1000); // 4. Tarif Progresif Pasal 17
        double pajakNormal = kalkulasiTarifProgresif(pkp);

        double pajakFinalSetahun = Boolean.FALSE.equals(p.getPunyaNpwp()) ? pajakNormal * 1.20 : pajakNormal;
        double pph21Sebulan = pajakFinalSetahun / 12;

        
        // 5. Simpan ke Entitas Pph21 (Ketentuan No. 5)
        Pph21 hasil = new Pph21();
        hasil.setPegawai(p);
        hasil.setBulanPajak(bulan);
        hasil.setTahunPajak(tahun);
        hasil.setPeriodePajak(bulan + " " + tahun);
        hasil.setTanggalHitung(LocalDate.now());
        hasil.setTotalBruto(bruto);
        hasil.setBiayaJabatan(biayaJabatan);
        hasil.setTotalPengurang(totalPengurang);
        hasil.setNettoSetahun(nettoSetahunPegawai);
        hasil.setPtkp(ptkp);
        hasil.setPkp(pkp);
        hasil.setPph21Tahunan(pajakFinalSetahun);
        hasil.setPph21Bulanan(Math.round(pph21Sebulan) * 1.0);
        Pph21 savedPph = pph21Repository.save(hasil);
        
        p.setJpk(jpkPegawai);
        p.setJht(jhtPegawai);
        p.setHasilPph21(Math.round(pph21Sebulan) * 1.0);
        pegawaiRepository.save(p);

        // 1. Hitung porsi perusahaan saja (untuk beban gaji)
        double tunjanganBpjsPersh = jkk + jkm + jpkPersh + jhtPersh;
        double bebanGajiJurnal = upah + tunjanganBpjsPersh;

        double totalBpjsKredit = (jkk + jkm + jpkPersh + jhtPersh) + (jkk + jkm + jpkPegawai + jhtPegawai);

        return buatRincianMap(p, bruto, biayaJabatan, totalPengurang, pkp, pph21Sebulan, bulan, tahun, jpkPersh,
                pajakNormal,
                pajakFinalSetahun, gajiIstriSetahun);
    }

    private double kalkulasiTarifProgresif(double pkp) {
        double pajak = 0;
        double sisaPkp = pkp;

        // Lapis 1 (5%)
        double lapis1 = Math.min(sisaPkp, 60000000);
        pajak += lapis1 * 0.05;
        sisaPkp -= lapis1;

        // Lapis 2 (15%)
        if (sisaPkp > 0) {
            double lapis2 = Math.min(sisaPkp, 190000000);
            pajak += lapis2 * 0.15;
            sisaPkp -= lapis2;
        }

        // Lapis 3 (25%)
        if (sisaPkp > 0) {
            double lapis3 = Math.min(sisaPkp, 250000000);
            pajak += lapis3 * 0.25;
            sisaPkp -= lapis3;
        }

        // Lapis 4 (30%)
        if (sisaPkp > 0) {
            double lapis4 = Math.min(sisaPkp, 4500000000L);
            pajak += lapis4 * 0.30;
            sisaPkp -= lapis4;
        }

        // Lapis 5 (35%)
        if (sisaPkp > 0) {
            pajak += sisaPkp * 0.35;
        }

        return pajak;
    }

    private Map<String, Object> buatRincianMap(Pegawai p, double bruto, double biayaJabatan, double totalPengurang,
            double pkp, double hasil, String bulan, Integer tahun, double jpk, double pajakNormal,
            double pajakFinalSetahun, double gajiIstriSetahun) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", p.getId());
        // periode
        map.put("bulan", bulan);
        map.put("tahun", tahun);
        map.put("nama", p.getNama());
        map.put("punyaNpwp", p.getPunyaNpwp());
        map.put("gajiIstri", gajiIstriSetahun);

        String kode = p.getMasterPtkp().getKodePtkp();
        map.put("ptkp_status", kode);
        map.put("ptkp_nilai", p.getMasterPtkp().getNilaiPtkp());

        map.put("ptkpWP", 54000000.0);
        map.put("ptkpKawin", kode.startsWith("K") ? 4500000.0 : 0.0);
        map.put("ptkpIstri", kode.startsWith("K/I") ? 54000000.0 : 0.0);

        int jmlTanggungan = Character.getNumericValue(kode.charAt(kode.length() - 1));
        map.put("jumlahTanggungan", jmlTanggungan);
        map.put("ptkpTanggungan", jmlTanggungan * 4500000.0);

        map.put("gajiPokok", p.getGajiPokok());
        map.put("tunjangan", p.getTunjangan() != null ? p.getTunjangan() : 0);
        map.put("jkk", p.getJkk() != null ? p.getJkk() : 0);
        map.put("jkm", p.getJkm() != null ? p.getJkm() : 0);
        map.put("jpk", jpk);
        map.put("bruto", bruto);

        map.put("biayaJabatan", biayaJabatan);
        map.put("jht", p.getJht() != null ? p.getJht() : 0);
        map.put("jp", p.getJp() != null ? p.getJp() : 0);
        map.put("iuranPensiun", p.getIuranPensiun() != null ? p.getIuranPensiun() : 0);
        map.put("totalPengurang", totalPengurang);

        map.put("pkp", pkp);
        double sisa = pkp;
        map.put("l1_val", Math.min(sisa, 60000000));
        sisa = Math.max(0, sisa - 60000000);
        map.put("l2_val", Math.min(sisa, 190000000));
        sisa = Math.max(0, sisa - 190000000);
        map.put("l3_val", Math.min(sisa, 250000000));
        sisa = Math.max(0, sisa - 250000000);
        map.put("l4_val", Math.min(sisa, 4500000000L));
        sisa = Math.max(0, sisa - 4500000000L);
        map.put("l5_val", sisa);

        map.put("pajakNormalSetahun", pajakNormal);
        map.put("pajakFinalSetahun", pajakFinalSetahun);
        map.put("pph21Bulanan", hasil);

        return map;
    }
}
