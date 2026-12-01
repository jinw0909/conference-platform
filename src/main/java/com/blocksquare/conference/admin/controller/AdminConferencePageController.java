package com.blocksquare.conference.admin.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;

@Controller
@RequestMapping("/admin/conferences")
public class AdminConferencePageController {

    @GetMapping
    public String list(Principal principal, Model model) {
        model.addAttribute("email", principal.getName());

        return "admin/conference/list";
    }
}
