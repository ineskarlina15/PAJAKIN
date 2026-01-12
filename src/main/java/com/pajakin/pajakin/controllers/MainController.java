package com.pajakin.pajakin.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.pajakin.pajakin.repository.PegawaiRepository;
import com.pajakin.pajakin.repository.Pph21Repository;

import org.springframework.ui.Model;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class MainController {
    private final PegawaiRepository pegawaiRepository;
    private final Pph21Repository pph21Repository;

    @GetMapping("/dashboard")
    public String viewDashboard(Model model) {
        Long totalPegawai = pegawaiRepository.count();

        Double totalPajakVal = pph21Repository.getTotalPph21();
        if(totalPajakVal == null){
            totalPajakVal = 0.0;
        } 

        model.addAttribute("totalPegawai", totalPegawai);
        model.addAttribute("totalPajak", totalPajakVal);

        return "dashboard";
    }
}
