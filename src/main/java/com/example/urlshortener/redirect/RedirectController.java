package com.example.urlshortener.redirect;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.net.URI;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public short addresses. They are intentionally not versioned to stay short.
 */
@RestController
@Tag(name = "Redirect")
public class RedirectController {

    private final RedirectService redirectService;

    public RedirectController(RedirectService redirectService) {
        this.redirectService = redirectService;
    }

    @GetMapping("/{shortCode:[A-Za-z0-9]{6,8}}")
    @Operation(summary = "Follow a short link")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
        URI target = URI.create(redirectService.resolve(shortCode).toASCIIString());
        // 302 without caching: every click must reach the server to be counted.
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(target)
                .cacheControl(CacheControl.noStore())
                .build();
    }
}
