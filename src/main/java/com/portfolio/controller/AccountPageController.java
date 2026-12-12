package com.portfolio.controller;

import com.portfolio.auth.AccountService;
import com.portfolio.auth.RegisterRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class AccountPageController {
    private final AccountService accountService;

    public AccountPageController(AccountService accountService) { this.accountService = accountService; }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute RegisterRequest registerRequest,
                           BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) return "register";
        try {
            accountService.register(registerRequest);
            return "redirect:/login?registered";
        } catch (ResponseStatusException ex) {
            model.addAttribute("registrationError", ex.getReason());
            return "register";
        }
    }
}
