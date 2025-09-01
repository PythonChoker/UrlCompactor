package org.example.urlcompactor.mapper;

import org.example.urlcompactor.dto.CreateLinkResponse;
import org.example.urlcompactor.dto.LinkResponse;
import org.example.urlcompactor.entity.Link;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Component
public class LinkMapper {
    // Эта переменная уже не используется после рефракторинга, но я решил её оставить, чтобы "похвастаться", как я умею в @Value ))
    @Value("${compactor.base-url:http://localhost:8080}")
    private String baseUrl;

    public CreateLinkResponse toCreateResponse(Link l) {
        return new CreateLinkResponse(
                l.getId(),
                l.getSlug(),
                l.getTargetUrl(),
                l.getCreatedAt()
        );
    }

    public LinkResponse toResponse(Link l) {
        return new LinkResponse(
                l.getId(),
                l.getSlug(),
                l.getTargetUrl(),
                l.getCreatedAt()
        );
    }
}
