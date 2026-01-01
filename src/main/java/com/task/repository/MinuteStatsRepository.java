package com.task.repository;

import com.task.entity.MinuteStats;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;

public interface MinuteStatsRepository extends JpaRepository<MinuteStats, Instant> {
}