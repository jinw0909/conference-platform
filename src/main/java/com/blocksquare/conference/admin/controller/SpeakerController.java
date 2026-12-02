package com.blocksquare.conference.admin.controller;

import com.blocksquare.conference.admin.dto.AdminSpeakerApplicationDetailResponse;
import com.blocksquare.conference.admin.dto.AdminSpeakerApplicationSummaryResponse;
import com.blocksquare.conference.admin.dto.AdminSpeakerCandidateResponse;
import com.blocksquare.conference.admin.dto.SpeakerApplicationApproveRequest;
import com.blocksquare.conference.admin.service.SpeakerService;
import com.blocksquare.conference.domain.common.ApplicationStatus;
import com.blocksquare.conference.global.dto.PageResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Admin Speaker Application",
        description = "관리자 연사 신청 관리"
)
@RestController
@RequiredArgsConstructor
@RequestMapping(
        "/api/admin/conferences/{conferenceId}/speaker-applications"
)
public class SpeakerController {

    private final SpeakerService speakerService;

    @GetMapping
    public PageResponse<AdminSpeakerApplicationSummaryResponse> getApplications(
            @PathVariable Long conferenceId,
            @RequestParam(required = false) ApplicationStatus status,
            @ParameterObject
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return speakerService.getApplications(
                conferenceId,
                status,
                PageRequest.of(pageable.getPageNumber(), pageable.getPageSize())
        );
    }

    @GetMapping("/{id}")
    public AdminSpeakerApplicationDetailResponse getApplication(
            @PathVariable Long conferenceId,
            @PathVariable Long id
    ) {
        return speakerService.getApplication(
                conferenceId,
                id
        );
    }

    @PostMapping("/{id}/approve")
    public AdminSpeakerApplicationDetailResponse approve(
            @PathVariable Long conferenceId,
            @PathVariable Long id,
            @Valid @RequestBody SpeakerApplicationApproveRequest request
    ) {
        return speakerService.approve(
                conferenceId,
                id,
                request
        );
    }

    @PostMapping("/{id}/reject")
    public AdminSpeakerApplicationDetailResponse reject(
            @PathVariable Long conferenceId,
            @PathVariable Long id
    ) {
        return speakerService.reject(
                conferenceId,
                id
        );
    }

    @GetMapping("/{id}/speaker-candidates")
    public List<AdminSpeakerCandidateResponse> getSpeakerCandidates(
            @PathVariable Long conferenceId,
            @PathVariable Long id,
            @RequestParam(required = false) String name
    ) {
        return speakerService.getSpeakerCandidates(
                conferenceId,
                id
        );
    }
}