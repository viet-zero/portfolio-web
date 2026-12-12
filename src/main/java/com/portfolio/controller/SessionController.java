package com.portfolio.controller;

import com.portfolio.auth.AccountResponse;
import com.portfolio.entity.User;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SessionController {
    @GetMapping("/api/auth/csrf")
    public Map<String, String> csrfToken(@RequestAttribute("_csrf") CsrfToken csrfToken) {
        return Map.of("token", csrfToken.getToken());
    }

    @GetMapping("/api/auth/me")
    public AccountResponse currentAccount(@AuthenticationPrincipal User user) {
        return new AccountResponse(user.getId(), user.getFullName(), user.getEmail(), user.getStatus().name());
    }
}
