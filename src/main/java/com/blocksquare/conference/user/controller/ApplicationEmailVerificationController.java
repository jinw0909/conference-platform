package com.blocksquare.conference.user.controller;

import com.blocksquare.conference.user.service.ApplicationEmailVerificationService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequiredArgsConstructor
@RequestMapping("/email-verifications")
public class ApplicationEmailVerificationController {

    private final ApplicationEmailVerificationService verificationService;

    @GetMapping("/confirm")
    public String confirm(
            @RequestParam(name = "token", required = false)
            String token,
            Model model,
            HttpServletResponse response
    ) {
        setSecurityHeaders(response);

        if (token == null
                || !token.matches("[A-Za-z0-9_-]{43}")) {

            response.setStatus(HttpStatus.BAD_REQUEST.value());

            model.addAttribute("success", false);
            model.addAttribute(
                    "message",
                    "유효하지 않은 인증 링크입니다."
            );

            return "user/verification/result";
        }

        model.addAttribute("token", token);

        return "user/verification/confirm";
    }

    @PostMapping("/confirm")
    public String verify(
            @RequestParam(name = "token", required = false)
            String token,
            Model model,
            HttpServletResponse response
    ) {
        setSecurityHeaders(response);

        try {
            verificationService.verify(token);

            model.addAttribute("success", true);
            model.addAttribute(
                    "message",
                    "이메일 인증이 완료되었습니다."
            );

        } catch (ResponseStatusException e) {

            response.setStatus(e.getStatusCode().value());

            model.addAttribute("success", false);
            model.addAttribute("message", e.getReason());
        }

        return "user/verification/result";
    }

    private void setSecurityHeaders(
            HttpServletResponse response
    ) {
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Referrer-Policy", "no-referrer");
    }
}