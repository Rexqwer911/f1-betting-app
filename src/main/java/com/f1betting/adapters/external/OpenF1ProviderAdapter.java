package com.f1betting.adapters.external;

import com.f1betting.modules.events.domain.Driver;
import com.f1betting.modules.events.domain.Session;
import com.f1betting.modules.events.ports.outgoing.EventProviderPort;
import com.f1betting.shared.dto.FilterDTO;
import com.f1betting.shared.exceptions.ExternalProviderException;
import com.f1betting.shared.exceptions.SessionNotFoundException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Component
public class OpenF1ProviderAdapter implements EventProviderPort {

    private static final Logger log = LoggerFactory.getLogger(OpenF1ProviderAdapter.class);
    private static final int MAX_RETRIES = 4;
    private static final long RETRY_DELAY_MS = 500;

    private final RestClient restClient;

    public OpenF1ProviderAdapter(
            RestClient.Builder restClientBuilder,
            @Value("${f1betting.provider.base-url}") String baseUrl
    ) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
    }

    private <T> T getWithRetry(String uri, Class<T> responseType) {
        return getWithRetry(uri, responseType, true);
    }

    private <T> T getWithRetry(String uri, Class<T> responseType, boolean throwOn404) {
        int attempt = 0;
        long delay = RETRY_DELAY_MS;
        while (true) {
            log.debug("--> GET {}", uri);
            long start = System.currentTimeMillis();
            try {
                ResponseEntity<T> response = restClient.get()
                        .uri(uri)
                        .exchange((req, resp) -> {
                            int status = resp.getStatusCode().value();
                            if (status == 200) {
                                T body = resp.bodyTo(responseType);
                                return ResponseEntity.ok(body);
                            }
                            if (status == 404) {
                                log.warn("<-- GET {} | status=404 | {}ms", uri, System.currentTimeMillis() - start);
                                if (throwOn404) {
                                    throw new SessionNotFoundException("Not found: " + uri);
                                }
                                return ResponseEntity.status(404).body(null);
                            }
                            if (status == 429) {
                                throw new ExternalProviderException("HTTP 429 from provider", null);
                            }
                            throw new ExternalProviderException("HTTP " + status + " from provider", null);
                        });

                assert response != null;
                log.debug("<-- GET {} | status={} | {}ms", uri, response.getStatusCode().value(), System.currentTimeMillis() - start);
                return response.getBody();

            } catch (ExternalProviderException e) {
                if (attempt < MAX_RETRIES && e.getMessage() != null && e.getMessage().contains("429")) {
                    attempt++;
                    log.warn("Rate limited by provider (attempt {}/{}), retrying in {}ms…", attempt, MAX_RETRIES, delay);
                    sleep(delay);
                    delay *= 2;
                } else {
                    log.error("<-- GET {} | FAILED: {}", uri, e.getMessage());
                    throw e;
                }
            } catch (SessionNotFoundException e) {
                throw e;
            } catch (Exception e) {
                log.error("<-- GET {} | FAILED: {}", uri, e.getMessage());
                throw e;
            }
        }
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public List<Session> findSessions(FilterDTO filter) {
        log.info("Fetching sessions [year={}, country={}, sessionType={}]",
                filter.year(), filter.country(), filter.sessionType());
        try {
            UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromPath("/sessions");
            if (filter.year() != null) {
                uriBuilder.queryParam("year", filter.year());
            }
            if (filter.country() != null && !filter.country().isBlank()) {
                uriBuilder.queryParam("country_name", filter.country());
            }
            if (filter.sessionType() != null && !filter.sessionType().isBlank()) {
                uriBuilder.queryParam("session_type", filter.sessionType());
            }

            OpenF1SessionResponse[] responses = getWithRetry(uriBuilder.toUriString(), OpenF1SessionResponse[].class);

            if (responses == null) {
                log.info("No sessions returned from provider");
                return Collections.emptyList();
            }

            List<Session> sessions = Arrays.stream(responses)
                    .map(r -> new Session(
                            String.valueOf(r.session_key()),
                            r.year(),
                            r.country_name(),
                            r.session_type()
                    ))
                    .toList();
            log.info("Found {} session(s) from provider", sessions.size());
            return sessions;
        } catch (ExternalProviderException e) {
            throw e;
        } catch (Exception e) {
            throw new ExternalProviderException("Failed to fetch sessions from OpenF1: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Driver> findDrivers(String sessionId) {
        log.info("Fetching drivers for sessionId={}", sessionId);
        try {
            sleep(400); // stay under 3 req/sec limit
            OpenF1DriverResponse[] responses = getWithRetry(
                    "/drivers?session_key=" + sessionId, OpenF1DriverResponse[].class, false);

            if (responses == null || responses.length == 0) {
                log.info("No drivers returned for sessionId={}, verifying session exists", sessionId);
                OpenF1SessionResponse[] sessions = getWithRetry(
                        "/sessions?session_key=" + sessionId, OpenF1SessionResponse[].class, true);
                if (sessions == null || sessions.length == 0) {
                    throw new SessionNotFoundException("Session not found: " + sessionId);
                }
                log.info("Session {} exists but has no drivers", sessionId);
                return Collections.emptyList();
            }

            List<Driver> drivers = Arrays.stream(responses)
                    .map(r -> new Driver(r.name_acronym(), r.full_name()))
                    .toList();
            log.info("Found {} driver(s) for sessionId={}", drivers.size(), sessionId);
            return drivers;
        } catch (SessionNotFoundException | ExternalProviderException e) {
            throw e;
        } catch (Exception e) {
            throw new ExternalProviderException("Failed to fetch drivers from OpenF1: " + e.getMessage(), e);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record OpenF1SessionResponse(
            int session_key,
            int year,
            String country_name,
            String session_type
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record OpenF1DriverResponse(
            String name_acronym,
            String full_name
    ) {}
}

