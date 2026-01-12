package com.pajakin.pajakin.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import com.pajakin.pajakin.service.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @PostMapping("/login")
    public String prosesLogin(@RequestParam String username, @RequestParam String password,HttpSession session, Model model) {
        try {
            com.pajakin.pajakin.models.User user = userService.login(username, password);
            session.setAttribute("userTerlogin", user);
            return "redirect:/dashboard";

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "login";
        }
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new com.pajakin.pajakin.models.User());
        return "register";
    }

    @PostMapping("/register")
    public String prosesRegister(@Valid @ModelAttribute("user") com.pajakin.pajakin.models.User user,
            BindingResult result) {
        if (result.hasErrors())
            return "register";
        try {
            userService.register(user);
            return "redirect:/login";
        } catch (Exception e) {
            return "register";
        }
    }

    @GetMapping("/profile")
    public String profile(HttpSession session){
        if(session.getAttribute("userTerlogin") == null){
            return "redirect:/login";
        }
        return "profile";
    }

    @GetMapping("/profile/delete")
    public String hapusAkun(HttpSession session){
        com.pajakin.pajakin.models.User user = (com.pajakin.pajakin.models.User) session.getAttribute("userTerlogin");
        if(user != null){
            userService.deleteUser(user.getId());
            session.invalidate();
        }
        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session){
        session.invalidate();
        return "redirect:/login";
    }
}