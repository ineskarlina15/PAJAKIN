package com.pajakin.pajakin.service;

import java.time.LocalDate;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.pajakin.pajakin.models.Laporan;
import com.pajakin.pajakin.models.Pph21;
import com.pajakin.pajakin.repository.LaporanRepository;
import com.pajakin.pajakin.repository.Pph21Repository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LaporanService {
    private final LaporanRepository laporanRepository;
    private final Pph21Repository pph21Repository;

    public Map<String, Object> getDataRegisterGaji(String bulan, Integer tahun) {
        Map<String, Object> data = new HashMap<>();

        List<Pph21> listPph = pph21Repository.findByBulanPajakAndTahunPajak(bulan, tahun);
        data.put("listPph", listPph);

        double totalGajiPokok = listPph.stream().mapToDouble(p -> p.getPegawai().getGajiPokok()).sum();
        double totalTunjangan = listPph.stream()
                .mapToDouble(p -> p.getPegawai().getTunjangan() != null ? p.getPegawai().getTunjangan() : 0).sum();

        double totalJkk = listPph.stream()
                .mapToDouble(p -> p.getPegawai().getJkk() != null ? p.getPegawai().getJkk() : 0).sum();
        double totalJkm = listPph.stream()
                .mapToDouble(p -> p.getPegawai().getJkm() != null ? p.getPegawai().getJkm() : 0).sum();
        double totalJpkPersh = listPph.stream()
                .mapToDouble(p -> p.getPegawai().getGajiPokok() * 0.06).sum();
        double totalJhtPersh = listPph.stream().mapToDouble(p -> p.getPegawai().getGajiPokok() * 0.037).sum();

        // 3. Hitung Total Tunjangan BPJS (Penjumlahan komponen di atas)
        double totalTunjanganBpjs = totalJkk + totalJkm + totalJpkPersh + totalJhtPersh;

        double totalBebanGaji = totalGajiPokok + totalTunjangan + totalTunjanganBpjs;

        double totalPajak = listPph.stream().mapToDouble(Pph21::getPph21Bulanan).sum();

        double totalBpjsTk = listPph.stream().mapToDouble(p -> {
            double gajpok = p.getPegawai().getGajiPokok();

            double jkk = p.getPegawai().getJkk() != null ? p.getPegawai().getJkk() : 0;
            double jkm = p.getPegawai().getJkm() != null ? p.getPegawai().getJkm() : 0;

            // A. Komponen Perusahaan (6% JPK + 3,7% JHT + JKK + JKM)
            double porsiPerusahaan = jkk + jkm + (gajpok * 0.06) + (gajpok * 0.037);

            // B. Komponen Pegawai (3% JPK + 2% JHT + JKK + JKM)
            double porsiPegawai = jkk + jkm + (gajpok * 0.03) + (gajpok * 0.02);

            return porsiPerusahaan + porsiPegawai;
        }).sum();

        double totalPotonganAkumulatif = totalPajak + totalBpjsTk;
        double totalThp = totalBebanGaji - totalBpjsTk - totalPajak; // Gaji yang diterima karyawan

        data.put("totalGajiPokok", totalGajiPokok);
        data.put("totalTunjangan", totalTunjangan);
        data.put("totalJkk", totalJkk);
        data.put("totalJkm", totalJkm);
        data.put("totalJpk", totalJpkPersh);
        data.put("totalJhtPersh", totalJhtPersh);
        data.put("totalTunjanganBpjs", totalTunjanganBpjs);
        data.put("totalBebanGaji", totalBebanGaji);
        data.put("totalPajak", totalPajak);
        data.put("totalPotongan", totalPotonganAkumulatif);
        data.put("totalThp", totalThp);
        data.put("totalBpjsTk", totalBpjsTk);
        data.put("liabilitasPph21", totalPajak);

        return data;
    }

    @Transactional
    public void prosesJurnalAkumulatifBulanan(String bulan, Integer tahun) {
        // 1. Ambil data total yang sudah dihitung oleh method getDataRegisterGaji
        Map<String, Object> dataTotal = getDataRegisterGaji(bulan, tahun);

        // 2. Ekstrak nilai total akumulasi
        double totalBebanGaji = (double) dataTotal.get("totalBebanGaji");
        double totalPajak = (double) dataTotal.get("totalPajak");
        double totalBpjs = (double) dataTotal.get("totalBpjsTk");

        if (totalBebanGaji <= 0) return;
        // 3. Buat Nomor Referensi Unik Per Bulan (Contoh: JRNL-DESEMBER-2025)
        String noRefBulanan = "JRNL-" + bulan.toUpperCase() + "-" + tahun;


        // 4. Panggil method pencatatan jurnal dengan data akumulasi
        // Kita gunakan nama "Seluruh Pegawai" sebagai identitas kolektif
        catatJurnalPph21("Seluruh Pegawai", totalBebanGaji, totalPajak, totalBpjs, noRefBulanan, bulan, tahun);
    }

    @Transactional
    public void catatJurnalPph21(String namaPegawai, double totalBebanGaji, double nominalPajak, double totalBpjs,
            String noRef, String bulan,
            Integer tahun) {

        // Di dalam file LaporanRepository.java
        laporanRepository.deleteByNomorReferensi(noRef);
        LocalDate tanggalJurnal = tentukanTanggalJurnal(bulan, tahun);

        double utangGaji = totalBebanGaji - nominalPajak - totalBpjs;

        simpanBarisJurnal(tanggalJurnal, noRef, "Beban Gaji", totalBebanGaji, 0.0,
                "Beban gaji bruto: " + namaPegawai, bulan, tahun);

        simpanBarisJurnal(tanggalJurnal, noRef, "Utang BPJS Ketenagakerjaan", 0.0, totalBpjs,
                "Iuran BPJS (Persh + Kary): " + namaPegawai, bulan, tahun);

        simpanBarisJurnal(tanggalJurnal, noRef, "Utang PPh Pasal 21", 0.0, nominalPajak,
                "Potongan pajak: " + namaPegawai, bulan, tahun);

        simpanBarisJurnal(tanggalJurnal, noRef, "Utang Gaji", 0.0, utangGaji,
                "Gaji neto (THP): " + namaPegawai, bulan, tahun);
    }

    // Helper Method untuk menyimpan baris jurnal (Clean Code)
    private void simpanBarisJurnal(LocalDate tgl, String ref, String akun, double debit, double kredit, String ket,
            String bulan, Integer tahun) {
        Laporan baris = new Laporan();
        baris.setTanggalJurnal(tgl);
        baris.setNomorReferensi(ref);
        baris.setNamaAkun(akun);
        baris.setDebit(debit);
        baris.setKredit(kredit);
        baris.setKeterangan(ket);

        baris.setBulan(bulan);
        baris.setTahun(tahun);
        laporanRepository.save(baris);
    }

    private LocalDate tentukanTanggalJurnal(String bulan, Integer tahun) {
        Map<String, Integer> mapBulan = new HashMap<>();
        mapBulan.put("JANUARI", 1);
        mapBulan.put("FEBRUARI", 2);
        mapBulan.put("MARET", 3);
        mapBulan.put("APRIL", 4);
        mapBulan.put("MEI", 5);
        mapBulan.put("JUNI", 6);
        mapBulan.put("JULI", 7);
        mapBulan.put("AGUSTUS", 8);
        mapBulan.put("SEPTEMBER", 9);
        mapBulan.put("OKTOBER", 10);
        mapBulan.put("NOVEMBER", 11);
        mapBulan.put("DESEMBER", 12);

        int angkaBulan = mapBulan.getOrDefault(bulan.toUpperCase(), LocalDate.now().getMonthValue());
        return LocalDate.of(tahun, angkaBulan, 1).with(java.time.temporal.TemporalAdjusters.lastDayOfMonth());
    }

    public List<Laporan> ambilSemuaLaporan() {
        return laporanRepository.findAll();
    }
}