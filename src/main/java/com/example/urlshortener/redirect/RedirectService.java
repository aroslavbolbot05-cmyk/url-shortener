package com.example.urlshortener.redirect;

import com.example.urlshortener.common.ApiException;
import com.example.urlshortener.link.ShortLink;
import com.example.urlshortener.link.ShortLinkRepository;
import java.net.URI;
import java.time.Clock;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Resolves short codes and counts clicks.
 */
@Service
public class RedirectService {

    private final ShortLinkRepository linkRepository;
    private final Clock clock;

    public RedirectService(ShortLinkRepository linkRepository, Clock clock) {
        this.linkRepository = linkRepository;
        this.clock = clock;
    }

    @Transactional
    public URI resolve(String shortCode) {
        ShortLink link = linkRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Link not found"));
        if (link.isExpired(clock.instant())) {
            throw new ApiException(HttpStatus.GONE, "Link has expired");
        }
        linkRepository.incrementClickCount(shortCode);
        return URI.create(link.getOriginalUrl());
    }
}
