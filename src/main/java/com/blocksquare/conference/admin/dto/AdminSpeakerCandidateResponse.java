package com.blocksquare.conference.admin.dto;

import com.blocksquare.conference.domain.speaker.entity.Speaker;

public record AdminSpeakerCandidateResponse(
        Long id,
        String name,
        String englishName
) {
    public static AdminSpeakerCandidateResponse from(Speaker speaker) {
        return new AdminSpeakerCandidateResponse(speaker.getId(), speaker.getName(), speaker.getEnglishName());
    }
}
