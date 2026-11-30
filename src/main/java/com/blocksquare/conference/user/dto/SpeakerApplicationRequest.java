package com.blocksquare.conference.user.dto;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.util.List;

public record SpeakerApplicationRequest(
        @NotBlank(message = "성함을 입력해주세요.")
        @Size(max = 100)
        String name,

        @NotBlank(message = "회사/프로젝트명을 입력해주세요.")
        @Size(max = 200)
        String companyName,

        @NotBlank(message = "이메일을 입력해주세요.")
        @Email(message = "올바른 이메일을 입력해주세요.")
        @Size(max = 255)
        String email,

        @NotBlank(message = "연락처를 입력해주세요.")
        @Size(max = 30)
        String phone,

        @ArraySchema(
                arraySchema = @Schema(
                        description = "소셜 미디어 링크 목록 (선택사항)",
                        example = """
                        [
                          "https://www.linkedin.com/in/example",
                          "https://www.facebook.com/example"
                        ]
                        """
                ),
                schema = @Schema(
                        type = "string",
                        example = "https://www.linkedin.com/in/example"
                ),
                maxItems = 5,
                uniqueItems = true
        )
        @Size(max = 5, message = "소셜 미디어 링크는 최대 5개까지 등록할 수 있습니다.")
        List<
                @NotBlank(message = "소셜 미디어 링크를 입력해주세요.")
                @Size(max = 1000)
                @Pattern(
                        regexp = "^https?://\\S+$",
                        message = "올바른 소셜 미디어 URL을 입력해주세요."
                )
                String
        > socialUrls,

        @NotBlank(message = "강연 주제 및 내용을 입력해주세요.")
        @Size(max = 5000)
        String presentationContent,

        @AssertTrue(message = "개인정보 수집 및 이용에 동의해주세요.")
        boolean privacyAgreed

) {
}
