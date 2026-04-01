package com.voting.app.cache;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.voting.app.dto.response.CandidateResponse;
import com.voting.app.dto.response.ElectionResultsResponse;
import com.voting.app.dto.response.ElectionSummaryResponse;
import com.voting.app.dto.response.VoterResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.function.Supplier;

@Slf4j
@Service
public class CacheService {

    private final Cache<String, Page<ElectionSummaryResponse>> electionsCache =
            Caffeine.newBuilder()
                    .maximumSize(500)
                    .expireAfterWrite(Duration.ofMinutes(2))
                    .build();

    private final Cache<String, ElectionResultsResponse> resultsCache =
            Caffeine.newBuilder()
                    .maximumSize(100)
                    .expireAfterWrite(Duration.ofMinutes(5))
                    .build();

    private final Cache<String, Page<VoterResponse>> votersCache =
            Caffeine.newBuilder()
                    .maximumSize(50)
                    .expireAfterWrite(Duration.ofMinutes(5))
                    .build();

    private final Cache<String, Page<CandidateResponse>> candidatesCache =
            Caffeine.newBuilder()
                    .maximumSize(50)
                    .expireAfterWrite(Duration.ofMinutes(5))
                    .build();

    public Page<ElectionSummaryResponse> getOrFetchElections(String key,
                                                              Supplier<Page<ElectionSummaryResponse>> fetcher) {
        return electionsCache.get(key, k -> fetcher.get());
    }

    public ElectionResultsResponse getOrFetchResults(String key,
                                                      Supplier<ElectionResultsResponse> fetcher) {
        return resultsCache.get(key, k -> fetcher.get());
    }

    public Page<VoterResponse> getOrFetchVoters(String key, Supplier<Page<VoterResponse>> fetcher) {
        return votersCache.get(key, k -> fetcher.get());
    }

    public Page<CandidateResponse> getOrFetchCandidates(String key,
                                                         Supplier<Page<CandidateResponse>> fetcher) {
        return candidatesCache.get(key, k -> fetcher.get());
    }
}

