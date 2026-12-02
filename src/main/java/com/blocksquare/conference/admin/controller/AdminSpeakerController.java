package com.blocksquare.conference.admin.controller;

import com.blocksquare.conference.admin.dto.AdminSpeakerCandidateResponse;
import com.blocksquare.conference.admin.service.SpeakerService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Admin Speaker", description = "관리자 등록 연사 관리")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/speakers")
public class AdminSpeakerController {

    private final SpeakerService speakerService;

    @GetMapping
    public List<AdminSpeakerCandidateResponse> searchSpeakers(
            @RequestParam String name
    ) {
        return speakerService.searchSpeakers(name);
    }
}