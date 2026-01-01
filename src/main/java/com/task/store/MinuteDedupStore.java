package com.task.store;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class MinuteDedupStore {

    private final ConcurrentHashMap<Instant, Set<String>> store =
            new ConcurrentHashMap<>();

    public void record(Instant minute, String id) {
        store.computeIfAbsent(minute, k -> ConcurrentHashMap.newKeySet())
                .add(id);
    }

    public int count(Instant minute) {
        return store.getOrDefault(minute, Set.of()).size();
    }

    public void clear(Instant minute) {
        store.remove(minute);
    }
}

