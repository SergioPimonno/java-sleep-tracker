package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.sleeptracker.data.SleepQuality;
import ru.yandex.practicum.sleeptracker.data.SleepSession;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SleepSessionTest {

    @Test
    void shouldCountMinutesOfDaytimeSleep() {
        LocalDateTime start = LocalDateTime.of(2025, 10, 3, 14, 30);
        LocalDateTime end = LocalDateTime.of(2025, 10, 3, 15, 20);
        SleepSession session = new SleepSession(start, end, SleepQuality.NORMAL);

        long minutes = session.getDurationInMinutes();
        assertEquals(50L, minutes);
    }

    @Test
    void shouldCountMinutesAcrossMidnight() {
        LocalDateTime start = LocalDateTime.of(2025, 10, 1, 22, 30);
        LocalDateTime end = LocalDateTime.of(2025, 10, 2, 5, 15);
        SleepSession session = new SleepSession(start, end, SleepQuality.NORMAL);

        long minutes = session.getDurationInMinutes();
        assertEquals(405L, minutes);
    }

}
