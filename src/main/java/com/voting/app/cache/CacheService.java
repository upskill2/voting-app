package com.voting.app.cache;

import com.github.benmanes.caffeine.cache.AsyncCache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.voting.app.dto.response.ElectionResultsResponse;
import com.voting.app.dto.response.ElectionSummaryResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Supplier;

/**
 * Manual Caffeine-backed cache service.
 * Uses AsyncCache so duplicate in-flight requests for the same key are coalesced.
 * Eviction is fully TTL-driven — no manual @CacheEvict annotations needed.
 */
@Slf4j
@Service
public class CacheService {

    /** Voter-facing elections list — short TTL, stale after vote/mutation within 2 min at most. */
    private final AsyncCache<String, Page<ElectionSummaryResponse>> electionsCache =
            Caffeine.newBuilder()
                    .maximumSize(500)
                    .expireAfterWrite(Duration.ofMinutes(2))
                    .buildAsync();

    /** Admin vote tally — slightly longer TTL, updated on next request after expiry. */
    private final AsyncCache<String, ElectionResultsResponse> resultsCache =
            Caffeine.newBuilder()
                    .maximumSize(100)
                    .expireAfterWrite(Duration.ofMinutes(5))
                    .buildAsync();

    public Page<ElectionSummaryResponse> getOrFetchElections(String key,
                                                              Supplier<Page<ElectionSummaryResponse>> fetcher) {
        try {
            return electionsCache
                    .get(key, (k, exec) -> CompletableFuture.supplyAsync(fetcher, exec))
                    .join();
        } catch (CompletionException e) {
            electionsCache.synchronous().invalidate(key);
            log.warn("Error loading elections cache for key '{}': {}", key, e.getMessage());
            return unwrapAndRethrow(e);
        }
    }

    public ElectionResultsResponse getOrFetchResults(String key,
                                                      Supplier<ElectionResultsResponse> fetcher) {
        try {
            return resultsCache
                    .get(key, (k, exec) -> CompletableFuture.supplyAsync(fetcher, exec))
                    .join();
        } catch (CompletionException e) {
            resultsCache.synchronous().invalidate(key);
            log.warn("Error loading results cache for key '{}': {}", key, e.getMessage());
            return unwrapAndRethrow(e);
        }
    }

    /** Unwraps CompletionException so domain exceptions reach the GlobalExceptionHandler. */
    @SuppressWarnings("unchecked")
    private <T> T unwrapAndRethrow(CompletionException e) {
        Throwable cause = e.getCause();
        if (cause instanceof RuntimeException re) throw re;
        throw e;
    }
}

