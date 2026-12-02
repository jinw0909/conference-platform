package com.blocksquare.conference.admin.dto;

import com.blocksquare.conference.domain.common.ApplicationStatus;
import com.blocksquare.conference.domain.speaker.entity.SpeakerApplication;

import java.time.Instant;
import java.util.List;

public record AdminSpeakerApplicationDetailResponse(
        Long id,
        Long conferenceId,
        String name,
        String companyName,
        String email,
        String phone,
        List<String> socialUrls,
        String presentationContent,
        boolean privacyAgreed,
        boolean emailVerified,
        Instant emailVerifiedAt,
        ApplicationStatus status,
        Instant createdAt,
        Instant updatedAt,
        Long conferenceSpeakerId
) {

    public static AdminSpeakerApplicationDetailResponse from(
            SpeakerApplication application
    ) {
        return new AdminSpeakerApplicationDetailResponse(
                application.getId(),
                application.getConference().getId(),
                application.getName(),
                application.getCompanyName(),
                application.getEmail(),
                application.getPhone(),
                application.getSocialUrls() == null ? List.of() : List.copyOf(application.getSocialUrls()),
                application.getPresentationContent(),
                application.isPrivacyAgreed(),
                application.isEmailVerified(),
                application.getEmailVerifiedAt(),
                application.getStatus(),
                application.getCreatedAt(),
                application.getUpdatedAt(),
                application.getConferenceSpeaker() == null ? null : application.getConferenceSpeaker().getId()
        );
    }
}

