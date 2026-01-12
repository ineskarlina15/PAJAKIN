package com.pajakin.pajakin.controllers;

import org.springframework.ui.Model;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;

import com.pajakin.pajakin.models.MasterPtkp;
import com.pajakin.pajakin.models.Pegawai;
import com.pajakin.pajakin.repository.MasterPtkpRepository;
import com.pajakin.pajakin.service.PegawaiService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequestMapping("/pegawai")
@RequiredArgsConstructor
public class PegawaiController {
    private final PegawaiService pegawaiService;
    private final MasterPtkpRepository masterPtkpRepository;

    private List<MasterPtkp> getSortedPtkpList(){
        List<MasterPtkp> list = masterPtkpRepository.findAll();

        List<String> urutanPola = Arrays.asList("TK","K","K/I");

        return list.stream().sorted((a,b)->{
            String kodeA = a.getKodePtkp();
            String kodeB = b.getKodePtkp();

            int katA =kodeA.startsWith("K/I") ? 2 : (kodeA.startsWith("K") ? 1 : 0);
            int katB = kodeB.startsWith("K/I") ? 2 : (kodeB.startsWith("K") ? 1 : 0);

            if(katA != katB){
                return Integer.compare(katA, katB);
            }

            return kodeA.compareTo(kodeB);
        }).collect(Collectors.toList());
    }

    @GetMapping
    public String index(Model model, @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "nama") String sort) {
        model.addAttribute("active", "pegawai");
        if (keyword != null && !keyword.isEmpty()) {
            model.addAttribute("pegawaiList", pegawaiService.searchPegawai(keyword));
        } else {
            model.addAttribute("pegawaiList", pegawaiService.getAllPegawai(sort));
        }
        return "pegawai/index";
    }

    @GetMapping("/tambah")
    public String tambah(Model model) {
        Pegawai pegawaiBaru = new Pegawai();

        model.addAttribute("pegawai", pegawaiBaru);
        model.addAttribute("listPtkp", masterPtkpRepository.findAll());
        return "pegawai-form";
    }

    @PostMapping("/simpan")
    public String simpan(@Valid @ModelAttribute("pegawai") Pegawai pegawai, BindingResult result, Model model, RedirectAttributes ra) {
        System.out.println("Data yang diterima: " + pegawai.getNama() + " - " + pegawai.getGajiPokok());

        if (result.hasErrors()) {
            model.addAttribute("listPtkp", masterPtkpRepository.findAll());
            return "pegawai-form";
        }
        try {
            if(pegawai.getMasterPtkp() != null && !pegawai.getMasterPtkp().getKodePtkp().startsWith("K/I")){
                pegawai.setGajiIstri(0.0);
            }

            pegawaiService.simpanPegawai(pegawai);
            ra.addFlashAttribute("successMsg", "Pegawai berhasil disimpan");
            return "redirect:/pegawai";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("listPtkp", masterPtkpRepository.findAll());
            return "pegawai-form";
        }
    }

    @GetMapping("/hapus/{id}")
    public String hapus(@PathVariable Long id, RedirectAttributes ra) {
        try {

            pegawaiService.deletePegawai(id);
            ra.addFlashAttribute("successMsg", "Pegawai berhasil dihapus");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Gagal menghapus: " + e.getMessage());
        }
        return "redirect:/pegawai";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) throws Exception {
        Pegawai pegawai = pegawaiService.getById(id);
        model.addAttribute("pegawai", pegawai);
        model.addAttribute("listPtkp", masterPtkpRepository.findAll());
        return "pegawai-form";
    }
}
