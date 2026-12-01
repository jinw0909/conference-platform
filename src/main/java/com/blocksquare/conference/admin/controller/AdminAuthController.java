package com.blocksquare.conference.admin.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;

@Controller
@RequestMapping("/admin")
public class AdminAuthController {

    @GetMapping("/login")
    public String login(Principal principal) {

        if (principal != null) {
            return "redirect:/admin/dashboard";
        }

        return "admin/auth/login";
    }

    @GetMapping
    public String index() {
        return "redirect:/admin/dashboard";
    }
}
