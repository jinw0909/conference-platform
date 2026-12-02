package com.blocksquare.conference.admin.dto;

import com.blocksquare.conference.domain.common.ApplicationStatus;
import com.blocksquare.conference.domain.speaker.entity.SpeakerApplication;

import java.time.Instant;

public record AdminSpeakerApplicationSummaryResponse(
        Long id,
        Long conferenceId,
        String conferenceName,
        String name,
        String companyName,
        String email,
        boolean emailVerified,
        ApplicationStatus status,
        Instant createdAt
) {

    public static AdminSpeakerApplicationSummaryResponse from(
            SpeakerApplication application
    ) {
        return new AdminSpeakerApplicationSummaryResponse(
                application.getId(),
                application.getConference().getId(),
                application.getConference().getName(),
                application.getName(),
                application.getCompanyName(),
                application.getEmail(),
                application.isEmailVerified(),
                application.getStatus(),
                application.getCreatedAt()
        );
    }
}
