package com.blocksquare.conference.admin.dto;

import com.blocksquare.conference.domain.conference.entity.Conference;

public record AdminConferenceResponse(
        Long id,
        String name,
        String slug,
        Integer year,
        boolean active
) {
    public static AdminConferenceResponse from(Conference conference) {
        return new AdminConferenceResponse(
                conference.getId(),
                conference.getName(),
                conference.getSlug(),
                conference.getYear(),
                conference.isActive()
        );
    }
}
