package org.example.urlcompactor.dto;

import java.time.Instant;
import java.util.UUID;

public record LinkResponse(
        UUID id,
        String slug,
        String targetUrl,
        Instant createdAt
) {}
