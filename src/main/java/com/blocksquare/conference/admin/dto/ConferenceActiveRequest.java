package com.blocksquare.conference.admin.dto;

import jakarta.validation.constraints.NotNull;

public record ConferenceActiveRequest(
        @NotNull
        Boolean active
) {
}
