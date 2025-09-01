package org.example.urlcompactor.dto;

import jakarta.validation.constraints.*;

public record CreateLinkRequest(
        @NotBlank @Size(max = 4096)
        String targetUrl,

        // optional custom slug
        @Size(min = 4, max = 32)
        @Pattern(regexp = "^[A-Za-z0-9]+$")
        String customSlug
) {}