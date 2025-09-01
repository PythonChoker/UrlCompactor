package org.example.urlcompactor.service;

import org.example.urlcompactor.entity.Link;
import org.example.urlcompactor.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.urlcompactor.repository.LinkRepository;
import org.springframework.stereotype.Service;

import java.net.URI;

@Service
@RequiredArgsConstructor
public class RedirectService {
    private final LinkRepository repo;

    public URI resolve(String slug) {
        Link link = repo.findBySlug(slug)
                .orElseThrow(() -> new NotFoundException("Slug not found: " + slug));

        return URI.create(link.getTargetUrl());
    }
}
