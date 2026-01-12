package com.pajakin.pajakin.controllers;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Arrays;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.pajakin.pajakin.models.Laporan;
import com.pajakin.pajakin.repository.LaporanRepository;
import com.pajakin.pajakin.service.LaporanService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class LaporanController {
    private final LaporanRepository laporanRepository;
    private final LaporanService laporanService;

    @GetMapping("/laporan")
    public String lihatLaporan(Model model, @RequestParam(defaultValue = "Januari") String bulan,
            @RequestParam(defaultValue = "2025") Integer tahun) {
        // 1. Ambil data dari Service (Konsep: Memanggil Method dari Object lain)
        Map<String, Object> dataRegister = laporanService.getDataRegisterGaji(bulan, tahun);

        // 2. Masukkan ke Model (Konsep: Menitipkan data ke objek Model agar bisa dibaca  HTML)
        model.addAllAttributes(dataRegister);
        model.addAttribute("bulanTerpilih", bulan);
        model.addAttribute("tahunTerpilih", tahun);

        // 3. Return (Konsep: Mengembalikan teks nama file HTML)
        return lihatRegisterGaji(model, bulan, tahun);
    }

    @GetMapping("/laporan/jurnal")
    public String lihatJurnal(@RequestParam(required = false) String bulan,
            @RequestParam(required = false) Integer tahun,
            Model model) {
        // Jika parameter null, gunakan tahun sekarang
        String bulanSekarang = (bulan == null || bulan.isEmpty()) ? "Januari" : bulan;
        int tahunSekarang = (tahun == null) ? 2025 : tahun;

        laporanService.prosesJurnalAkumulatifBulanan(bulanSekarang, tahunSekarang);

        // Di LaporanController.java method lihatJurnal
        List<Laporan> listJurnal = laporanRepository.findByBulanIgnoreCaseAndTahun(bulanSekarang, tahunSekarang);
        model.addAttribute("listJurnal", listJurnal);
        model.addAttribute("bulanTerpilih", bulanSekarang);
        model.addAttribute("tahunTerpilih", tahunSekarang);
        return "laporan/jurnal";
    }

    // menampilkan buku besar
    @GetMapping("/laporan/buku-besar")
    public String lihatBukuBesar(Model model, @RequestParam(required = false) String akun) {
        model.addAttribute("active", "laporan");

        List<String> daftarAkunManual = Arrays.asList(
            "Beban Gaji", 
            "Utang BPJS Ketenagakerjaan", 
            "Utang PPh Pasal 21", 
            "Utang Gaji"
        );

        model.addAttribute("daftarAkun", daftarAkunManual);

        if (akun != null && !akun.isEmpty()) {
            List<Laporan> detailJurnal = laporanRepository.findByNamaAkunOrderByTanggalJurnalAscIdAsc(akun);

            model.addAttribute("selectedAkun", akun);
            model.addAttribute("detailJurnal", detailJurnal);

            String nomorAkun = "-";
            if (akun.contains("Beban Gaji"))
                nomorAkun = "5101";
            else if (akun.contains("Utang BPJS Ketenagakerjaan"))
                nomorAkun = "2102";
            else if (akun.contains("Utang Ph Pasal 21"))
                nomorAkun = "2103";
            else if (akun.contains("Utang Gaji"))
                nomorAkun = "2101";

            model.addAttribute("nomorAkun", nomorAkun);

            double totalDebit = detailJurnal.stream().mapToDouble(Laporan::getDebit).sum();
            double totalKredit = detailJurnal.stream().mapToDouble(Laporan::getKredit).sum();
            model.addAttribute("saldoAkhir", totalDebit - totalKredit);
        }
        return "laporan/buku-besar";
    }

    @GetMapping("/laporan/register-gaji")
    public String lihatRegisterGaji(Model model, @RequestParam(defaultValue = "Januari") String bulan,
            @RequestParam(defaultValue = "2025") Integer tahun) {
        model.addAttribute("active", "laporan");
        model.addAttribute("bulanTerpilih", bulan);
        model.addAttribute("tahunTerpilih", tahun);

        Map<String, Object> dataRegister = laporanService.getDataRegisterGaji(bulan, tahun);
        model.addAllAttributes(dataRegister);

        return "laporan/register-gaji";
    }

}
