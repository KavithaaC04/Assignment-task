package com.task.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "minute_stats")
public class MinuteStats {
    @Id
    @Column(name = "minute_start")
    private Instant minuteStart;

    @Column(name = "unique_id_count")
    private int uniqueIdCount;


    protected MinuteStats() {}

    public MinuteStats(Instant minuteStart, int uniqueIdCount) {
        this.minuteStart = minuteStart;
        this.uniqueIdCount = uniqueIdCount;
    }
}
