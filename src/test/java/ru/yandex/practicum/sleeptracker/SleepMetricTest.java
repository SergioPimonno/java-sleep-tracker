package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.sleeptracker.data.SleepQuality;
import ru.yandex.practicum.sleeptracker.data.SleepSession;
import ru.yandex.practicum.sleeptracker.service.SleepAnalisys;
import ru.yandex.practicum.sleeptracker.service.SleepMetric;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SleepMetricTest {
    private final List<SleepSession> sessions = List.of(
            new SleepSession(
                    LocalDateTime.of(2025, 10, 1, 22, 15),
                    LocalDateTime.of(2025, 10, 2, 8, 0),
                    SleepQuality.GOOD
            ),
            new SleepSession(
                    LocalDateTime.of(2025, 10, 2, 23, 0),
                    LocalDateTime.of(2025, 10, 3, 8, 0),
                    SleepQuality.NORMAL
            ),
            new SleepSession(
                    LocalDateTime.of(2025, 10, 3, 14, 30),
                    LocalDateTime.of(2025, 10, 3, 15, 20),
                    SleepQuality.NORMAL
            ),
            new SleepSession(
                    LocalDateTime.of(2025, 10, 3, 23, 30),
                    LocalDateTime.of(2025, 10, 4, 6, 20),
                    SleepQuality.BAD
            )
    );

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

    //minDur tests
    @Test
    void shouldFindShortestSession(){
        long duration = SleepAnalisys.minDurationInMinutes(sessions);
        assertEquals(50L, duration);
    }

    @Test
    void shouldReturnZeroForEmptyListByFindMin(){
        long duration = SleepAnalisys.minDurationInMinutes(List.of());
        assertEquals(0L, duration);
    }

    //maxDur tests
    @Test
    void shouldFindLongestSession(){
        long duration = SleepAnalisys.maxDurationInMinutes(sessions);
        assertEquals(585L, duration);
    }

    @Test
    void shouldReturnZeroForEmptyListByFindMax(){
        long duration = SleepAnalisys.maxDurationInMinutes(List.of());
        assertEquals(0L, duration);
    }

    //avDur tests
    @Test
    void shouldFindAverageDuration(){
        double duration = SleepAnalisys.averageDurationInMinutes(sessions);
        double manualDuration = (585 + 540 + 50 + 410) / 4.0;
        assertEquals(manualDuration, duration, 0.01);
        //System.out.println(duration - 396.25);
    }

    @Test
    void shouldReturnZeroForEmptyListByFindAv(){
        double duration = SleepAnalisys.averageDurationInMinutes(List.of());
        assertEquals(0.0, duration);
    }

    //badNights tests
    @Test
    void shouldCountOnlyBadSessions(){
        long count = SleepAnalisys.countBadSessions(sessions);
        assertEquals(1L, count);
    }

    @Test
    void shouldReturnZeroForEmptyListByFindBad(){
        long count = SleepAnalisys.countBadSessions(List.of());
        assertEquals(0L, count);
    }


}
