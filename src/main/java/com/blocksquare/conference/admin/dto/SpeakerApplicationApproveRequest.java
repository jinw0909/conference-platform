package com.blocksquare.conference.admin.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;

public record SpeakerApplicationApproveRequest(
        @Schema(description = "기존 연사 ID. 신규 연사 등록 시 null")
        @Positive
        Long speakerId
) {
}
