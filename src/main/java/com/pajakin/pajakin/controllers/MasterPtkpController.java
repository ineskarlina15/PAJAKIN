package com.pajakin.pajakin.controllers;

import com.pajakin.pajakin.service.MasterPtkpService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/ptkp")
@RequiredArgsConstructor
public class MasterPtkpController {

    private final MasterPtkpService ptkpService;

    @GetMapping
    public String listPtkp(Model model) {
        model.addAttribute("listPtkp", ptkpService.getAllPtkp());
        return "ptkp/index";
    }
}