package org.example.urlcompactor.controller;

import org.example.urlcompactor.service.RedirectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequiredArgsConstructor
public class RedirectController {
    private final RedirectService redirectService;

    @GetMapping("/{slug}")
    public ResponseEntity<Void> redirect(@PathVariable String slug) {
        URI target = redirectService.resolve(slug);
        return ResponseEntity.status(302).location(target).build();
    }
}
