package com.blocksquare.conference.admin.controller;

import com.blocksquare.conference.admin.dto.AdminConferenceResponse;
import com.blocksquare.conference.admin.dto.ConferenceActiveRequest;
import com.blocksquare.conference.admin.dto.ConferenceCreateRequest;
import com.blocksquare.conference.admin.dto.ConferenceUpdateRequest;
import com.blocksquare.conference.admin.service.AdminConferenceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Admin Conference", description = "관리자 컨퍼런스 관리")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/conferences")
public class AdminConferenceController {

    private final AdminConferenceService conferenceService;

    @GetMapping
    public List<AdminConferenceResponse> getConferences() {
        return conferenceService.getConferences();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminConferenceResponse create(
            @Valid @RequestBody ConferenceCreateRequest request
    ) {
        return conferenceService.create(request);
    }

    @GetMapping("/{id}")
    public AdminConferenceResponse getConference(@PathVariable Long id) {
        return conferenceService.getConference(id);
    }

    @PostMapping("/{id}")
    public AdminConferenceResponse update(
            @PathVariable Long id,
            @Valid @RequestBody ConferenceUpdateRequest request
    ) {
        return conferenceService.update(id, request);
    }

    @PatchMapping("/{id}/active")
    public AdminConferenceResponse changeActive(
            @PathVariable Long id,
            @Valid @RequestBody ConferenceActiveRequest request
    ) {
        return conferenceService.changeActive(id, request);
    }


}
