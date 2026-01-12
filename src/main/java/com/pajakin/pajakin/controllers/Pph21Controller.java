package com.pajakin.pajakin.controllers;

import java.util.Map;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import lombok.RequiredArgsConstructor;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;

import com.pajakin.pajakin.models.Pegawai;
import com.pajakin.pajakin.service.PegawaiService;
import com.pajakin.pajakin.service.Pph21Service;

@Controller
@RequestMapping("/pph21")
@RequiredArgsConstructor
public class Pph21Controller {
    private final Pph21Service pph21Service;
    private final PegawaiService pegawaiService;

    @ModelAttribute("allPegawai")
    public List<Pegawai> addAllPegawai() {
        return pegawaiService.getAllPegawai("nama"); 
    }

    @GetMapping("/proses")
    public String prosesHitungPajak(@RequestParam Long pegawaiId, @RequestParam String bulan, @RequestParam Integer tahun) {
        return "redirect:/pph21/hitung/" + pegawaiId + "?bulan=" + bulan + "&tahun=" + tahun;
    }

    @GetMapping("/hitung/{id}")
    public String hitungPph21(@PathVariable Long id, @RequestParam String bulan, @RequestParam Integer tahun,
            Model model) {
        try {
            // Data dihitung dan jurnal dicatat secara otomatis di Service
            Map<String, Object> rincian = pph21Service.hitungDanSimpanPph21(id, bulan, tahun);

            model.addAttribute("rincian", rincian);
            return "pph21-detail"; // Akan membuka halaman rincian pajak
        } catch (Exception e) {
            return "redirect:/pegawai?error=" + e.getMessage();
        }
    }
}