package com.accenture.franchises.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record NameRequest(
        @NotBlank(message = "Name cannot be blank")
        String name
) {
}