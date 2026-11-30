package com.blocksquare.conference.admin.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record ConferenceUpdateRequest(

        @Schema(example = "AI x SOFTWAVE")
        @NotBlank
        @Size(max = 200)
        String name,

        @Schema(example = "2026")
        @NotNull
        @Min(1000)
        @Max(9999)
        Integer year
) {
}
