package com.task.service;

import com.task.entity.MinuteStats;
import com.task.repository.MinuteStatsRepository;
import com.task.store.MinuteDedupStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
public class AggregationScheduler {

    private static final Logger log =
            LoggerFactory.getLogger(AggregationScheduler.class);

    private final MinuteDedupStore dedupStore;
    private final MinuteStatsRepository repository;

    public AggregationScheduler(MinuteDedupStore dedupStore,
                                MinuteStatsRepository repository) {
        this.dedupStore = dedupStore;
        this.repository = repository;
    }

    @Scheduled(fixedRate = 60000)
    public void aggregate() {

        Instant minute = Instant.now()
                .minus(1, ChronoUnit.MINUTES)
                .truncatedTo(ChronoUnit.MINUTES);

        int count = dedupStore.count(minute);

        log.info("{} -> {} unique ids", minute, count);

        repository.save(new MinuteStats(minute, count));

        dedupStore.clear(minute);
    }
}
