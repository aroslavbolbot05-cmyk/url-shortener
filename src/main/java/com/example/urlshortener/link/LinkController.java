package com.example.urlshortener.link;

import com.example.urlshortener.openapi.OpenApiConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/links")
@Tag(name = "Links")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class LinkController {

    private final LinkService linkService;

    public LinkController(LinkService linkService) {
        this.linkService = linkService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a short link")
    public LinkResponse create(
            Principal principal, @Valid @RequestBody CreateLinkRequest request) {
        return linkService.create(principal.getName(), request);
    }

    @GetMapping
    @Operation(summary = "All links of the current user with statistics")
    public List<LinkResponse> findAll(Principal principal) {
        return linkService.findAll(principal.getName());
    }

    @GetMapping("/active")
    @Operation(summary = "Active links of the current user with statistics")
    public List<LinkResponse> findActive(Principal principal) {
        return linkService.findActive(principal.getName());
    }

    @GetMapping("/{shortCode:[A-Za-z0-9]{6,8}}")
    @Operation(summary = "One link with statistics")
    public LinkResponse findOne(Principal principal, @PathVariable String shortCode) {
        return linkService.findOne(principal.getName(), shortCode);
    }

    @PutMapping("/{shortCode}")
    @Operation(summary = "Edit a link")
    public LinkResponse update(
            Principal principal,
            @PathVariable String shortCode,
            @Valid @RequestBody UpdateLinkRequest request) {
        return linkService.update(principal.getName(), shortCode, request);
    }

    @DeleteMapping("/{shortCode}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a link")
    public void delete(Principal principal, @PathVariable String shortCode) {
        linkService.delete(principal.getName(), shortCode);
    }
}
