package com.blocksquare.conference.admin.controller;

import com.blocksquare.conference.admin.dto.AdminSpeakerApplicationSummaryResponse;
import com.blocksquare.conference.admin.service.SpeakerService;
import com.blocksquare.conference.domain.common.ApplicationStatus;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Admin Speaker Application")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/speaker-applications")
public class AdminSpeakerApplicationController {

    private final SpeakerService speakerService;

    @GetMapping
    public List<AdminSpeakerApplicationSummaryResponse> getAllApplications(
            @RequestParam(required = false) ApplicationStatus status
    ) {

        return speakerService.getAllApplications(status);
    }
}