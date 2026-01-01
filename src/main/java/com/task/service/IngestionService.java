package com.task.service;

import com.task.store.MinuteDedupStore;
import org.springframework.stereotype.Service;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class IngestionService {

    private final MinuteDedupStore dedupStore;
    private final ExternalHttpService externalHttpService;

    public IngestionService(MinuteDedupStore dedupStore,
                            ExternalHttpService externalHttpService) {
        this.dedupStore = dedupStore;
        this.externalHttpService = externalHttpService;
    }

    public void process(String id, String endpoint) {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Invalid id");
        }

        if (endpoint != null) {
            try {
                new URL(endpoint);
            } catch (MalformedURLException e) {
                throw new IllegalArgumentException("Invalid endpoint URL");
            }
        }

        Instant minute = Instant.now().truncatedTo(ChronoUnit.MINUTES);
        dedupStore.record(minute, id);

        if (endpoint != null) {
            externalHttpService.call(endpoint);
        }
    }
}


