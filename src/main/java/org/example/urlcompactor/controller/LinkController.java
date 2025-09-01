package org.example.urlcompactor.controller;

import org.example.urlcompactor.dto.CreateLinkRequest;
import org.example.urlcompactor.dto.CreateLinkResponse;
import org.example.urlcompactor.dto.LinkResponse;
import org.example.urlcompactor.entity.Link;
import org.example.urlcompactor.mapper.LinkMapper;
import org.example.urlcompactor.service.LinkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/links")
@RequiredArgsConstructor
public class LinkController {
    private final LinkService service;
    private final LinkMapper mapper;

    @PostMapping
    public ResponseEntity<CreateLinkResponse> create(@Valid @RequestBody CreateLinkRequest req) {
        Link saved = service.create(req.targetUrl(), req.customSlug());
        CreateLinkResponse body = mapper.toCreateResponse(saved);

        return ResponseEntity
                .created(URI.create("/" + saved.getSlug()))
                .body(body);
    }

    @GetMapping("/{id}")
    public LinkResponse getById(@PathVariable UUID id) {
        return mapper.toResponse(service.getById(id));
    }

    @GetMapping("/slug/{slug}")
    public LinkResponse getBySlug(@PathVariable String slug) {
        return mapper.toResponse(service.getBySlug(slug));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
