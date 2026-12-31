package com.example.urlshortener.link;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ShortLinkRepository extends JpaRepository<ShortLink, Long> {

    boolean existsByShortCode(String shortCode);

    Optional<ShortLink> findByShortCode(String shortCode);

    Optional<ShortLink> findByShortCodeAndOwnerUsername(String shortCode, String username);

    @EntityGraph(attributePaths = "owner")
    List<ShortLink> findAllByOwnerUsernameOrderByCreatedAtDesc(String username);

    @EntityGraph(attributePaths = "owner")
    List<ShortLink> findAllByOwnerUsernameAndExpiresAtAfterOrderByCreatedAtDesc(
            String username, Instant now);

    @Modifying
    @Query("update ShortLink l set l.clickCount = l.clickCount + 1 where l.shortCode = :code")
    void incrementClickCount(@Param("code") String shortCode);
}
