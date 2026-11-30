package com.blocksquare.conference.admin.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.*;
import jakarta.validation.constraints.Size;

public record ConferenceCreateRequest(

        @Schema(example = "AI x SOFTWAVE")
        @NotBlank
        @Size(max = 200)
        String name,

        @Schema(example = "aixsoftwave-2026")
        @NotBlank
        @Size(max = 100)
        @Pattern(
                regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$",
                message = "slug는 영문 소문자, 숫자, 하이픈만 사용할 수 있습니다."
        )
        String slug,

        @Schema(example = "2026")
        @NotNull
        @Min(1000)
        @Max(9999)
        Integer year

) {
}
