package com.blocksquare.conference.admin.controller;

import com.blocksquare.conference.admin.dto.AdminSpeakerApplicationSummaryResponse;
import com.blocksquare.conference.admin.service.SpeakerService;
import com.blocksquare.conference.domain.common.ApplicationStatus;
import com.blocksquare.conference.global.dto.PageResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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
    public PageResponse<AdminSpeakerApplicationSummaryResponse> getAllApplications(
            @RequestParam(required = false) ApplicationStatus status,
            @ParameterObject
            @PageableDefault(size = 20) Pageable pageable
    ) {

        return speakerService.getAllApplications(
                status,
                PageRequest.of(pageable.getPageNumber(), pageable.getPageSize())
        );
    }
}