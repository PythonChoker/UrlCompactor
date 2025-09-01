package org.example.urlcompactor.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.urlcompactor.entity.Link;
import org.example.urlcompactor.repository.LinkRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LinkService {
    private final LinkRepository repository;
    private final SlugGenerator slugGenerator;

    @Value("${compactor.slug.length:7}")
    private int slugLen;

    @Value("${compactor.slug.max-retries:5}")
    private int maxRetries;

    @Transactional
    public Link create(String targetUrl, String customSlug)
    {
        String slug = (customSlug != null && !customSlug.isBlank())
                ? customSlug.trim()
                : generateUniqueSlug(slugLen);

        if(repository.existsBySlug(slug))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Slug already exists");
        Link newLink = new Link();
        newLink.setSlug(slug);
        newLink.setTargetUrl(targetUrl);
        newLink.setCreatedAt(Instant.now());

        return repository.save(newLink);
    }

    @Transactional
    public void delete(UUID id)
    {
        if (!repository.existsById(id))
            throw notFound("Link", id.toString());

        repository.deleteById(id);
    }

    public Link getById(UUID id)
    {
        return repository.findById(id).orElseThrow(() -> notFound("Link", id.toString()));
    }

    public Link getBySlug(String slug)
    {
        return repository.findBySlug(slug).orElseThrow(() -> notFound("Link", slug));
    }

    private String generateUniqueSlug(int len) {
        for (int i = 0; i < maxRetries; i++) {
            String candidate = slugGenerator.generate(len);
            if (!repository.existsBySlug(candidate))
                return candidate;
        }

        String longer = slugGenerator.generate(len + 1);

        if (!repository.existsBySlug(longer))
            return longer;

        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Cannot allocate slug");
    }

    private static ResponseStatusException notFound(String what, String id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, what + " not found: " + id);
    }
}
