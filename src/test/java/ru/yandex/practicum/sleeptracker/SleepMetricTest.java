package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SleepMetricTest {
    @Test
    void shouldCalculateMetricsWithDifferentOutputFormat(){
        SleepSession session = new SleepSession(
                LocalDateTime.of(2025, 10, 3, 14, 30),
                LocalDateTime.of(2025, 10, 3, 15, 20),
                SleepQuality.NORMAL);
        List<SleepSession> sessions = List.of(session);

        List<SleepMetric<?>> metrics = List.of(
                new SleepMetric<>("Количество сессий сна",
                        list -> SleepAnalisys.countSessions(list)),
                new SleepMetric<>("Качество первой сессии",
                        list -> list.get(0).getQuality())
        );

        List<?> metricsOutput = metrics.stream()
                .map(metric -> metric.execute(sessions))
                .toList();

        assertEquals(List.of(1, SleepQuality.NORMAL), metricsOutput);
    }
}
