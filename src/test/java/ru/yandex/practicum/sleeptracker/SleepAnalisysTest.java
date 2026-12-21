package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.sleeptracker.data.SleepQuality;
import ru.yandex.practicum.sleeptracker.data.SleepSession;
import ru.yandex.practicum.sleeptracker.service.SleepAnalisys;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SleepAnalisysTest {
    @Test
    void shouldReturnZeroForEmptyList() {
        List<SleepSession> sessions = List.of();
        int count = SleepAnalisys.countSessions(sessions);
        assertEquals(0, count);
    }

    @Test
    void shouldCountDifferentTimeSessionsCorrectly() {
        SleepSession night = new SleepSession(
                LocalDateTime.of(2025, 10, 2, 23, 0),
                LocalDateTime.of(2025, 10, 3, 8, 0),
                SleepQuality.GOOD
        );

        SleepSession day = new SleepSession(
                LocalDateTime.of(2025, 10, 3, 14, 30),
                LocalDateTime.of(2025, 10, 3, 15, 20),
                SleepQuality.NORMAL
        );

        SleepSession nextNight = new SleepSession(
                LocalDateTime.of(2025, 10, 3, 23, 30),
                LocalDateTime.of(2025, 10, 4, 6, 20),
                SleepQuality.BAD
        );

        List<SleepSession> sessions = List.of(night, day, nextNight);

        int count = SleepAnalisys.countSessions(sessions);
        assertEquals(3, count);
    }
}
