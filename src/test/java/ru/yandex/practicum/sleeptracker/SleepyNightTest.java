package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.sleeptracker.data.Chronotype;
import ru.yandex.practicum.sleeptracker.data.SleepQuality;
import ru.yandex.practicum.sleeptracker.data.SleepSession;
import ru.yandex.practicum.sleeptracker.service.SleepAnalisys;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SleepyNightTest {
    private final DateTimeFormatter format =
            DateTimeFormatter.ofPattern("dd.MM.yy HH:mm");

    private SleepSession sleep(String start, String end) {
        LocalDateTime startTime = LocalDateTime.parse(start, format);
        LocalDateTime endTime = LocalDateTime.parse(end, format);

        return new SleepSession(startTime, endTime, SleepQuality.GOOD);
    }

    @Test
    void shouldHandleEmptyLog() {
        assertEquals(0L, SleepAnalisys.countSleeplessNights(List.of()));
        assertEquals(Chronotype.PIGEON, SleepAnalisys.defineChronotype(List.of()));
    }

    //В ТЗ не обговорен случай, если пользователь спит исключительно днями. В таком случае возвращаем голубя, ведь
    //такая ситуация попадает под описание "во всех остальных случаях"
    @Test
    void shouldCountOnlyMorningSleep() {
        SleepSession morning = sleep("01.10.25 07:00", "01.10.25 11:00");
        assertEquals(1L, SleepAnalisys.countSleeplessNights(List.of(morning)));
        assertEquals(Chronotype.PIGEON, SleepAnalisys.defineChronotype(List.of(morning)));
    }

    @Test
    void shouldIgnoreMorningSleepWhenDefiningChronotype() {
        SleepSession night = sleep("01.10.25 21:00", "02.10.25 06:30");
        SleepSession morning = sleep("03.10.25 07:00", "03.10.25 11:00");

        List<SleepSession> sessions = List.of(night, morning);

        assertEquals(1L, SleepAnalisys.countSleeplessNights(sessions));
        assertEquals(Chronotype.LARK, SleepAnalisys.defineChronotype(sessions));
    }

    @Test
    void shouldCountNightAfterEveningSleep() {
        SleepSession evening = sleep("01.10.25 17:00", "01.10.25 23:00");
        assertEquals(1L, SleepAnalisys.countSleeplessNights(List.of(evening)));
    }

    @Test
    void shouldAcceptPartialNightSleep() {
        List<SleepSession> sessions = List.of(
                sleep("01.10.25 23:00", "02.10.25 03:00"),
                sleep("03.10.25 02:00", "03.10.25 07:00"));
        assertEquals(0L, SleepAnalisys.countSleeplessNights(sessions));
    }

    @Test
    void shouldIgnoreSleepOutsideNight() {
        List<SleepSession> sessions = List.of(
                sleep("01.10.25 21:00", "02.10.25 00:00"),
                sleep("02.10.25 06:00", "02.10.25 10:00")
        );
        assertEquals(1L, SleepAnalisys.countSleeplessNights(sessions));
    }

    @Test
    void shouldCountSkippedNightsAcrossNewYear() {
        List<SleepSession> sessions = List.of(
                sleep("30.12.25 23:00", "31.12.25 08:00"),
                sleep("02.01.26 23:00", "03.01.26 08:00")
        );
        assertEquals(2L, SleepAnalisys.countSleeplessNights(sessions));
    }

    @Test
    void shouldStartWithNextNightAtNoon() {
        List<SleepSession> sessions = List.of(
                sleep("01.10.25 12:00", "01.10.25 13:00"),
                sleep("01.10.25 23:00", "02.10.25 08:00")
        );
        assertEquals(0L, SleepAnalisys.countSleeplessNights(sessions));
    }

    @Test
    void shouldCombinePartsOfOneNight() {
        List<SleepSession> sessions = List.of(
                sleep("01.10.25 21:00", "02.10.25 02:00"),
                sleep("02.10.25 03:00", "02.10.25 06:30")
        );
        assertEquals(0L, SleepAnalisys.countSleeplessNights(sessions));
        assertEquals(Chronotype.LARK, SleepAnalisys.defineChronotype(sessions));
    }

    @Test
    void shouldDefineOwlAfterMidnight() {
        SleepSession night = sleep(
                "02.10.25 01:00", "02.10.25 10:00");
        assertEquals(Chronotype.OWL, SleepAnalisys.defineChronotype(List.of(night)));
    }

    @Test
    void shouldDefineLarkDespiteDaytimeSleepAndSkippedNight() {
        List<SleepSession> sessions = List.of(
                sleep("01.10.25 21:30", "02.10.25 06:30"),
                sleep("03.10.25 14:00", "03.10.25 15:00")
        );
        assertEquals(Chronotype.LARK, SleepAnalisys.defineChronotype(sessions));
    }

    @Test
    void shouldChooseChronotype() {
        List<SleepSession> sessions = List.of(
                sleep("01.10.25 23:30", "02.10.25 10:00"),
                sleep("02.10.25 21:00", "03.10.25 06:30"),
                sleep("03.10.25 23:45", "04.10.25 09:30")
        );
        assertEquals(Chronotype.OWL, SleepAnalisys.defineChronotype(sessions));
    }

    @Test
    void shouldDefinePigeonOnSameCountOfDifferentNights() {
        List<SleepSession> sessions = List.of(
                sleep("01.10.25 23:30", "02.10.25 10:00"),
                sleep("02.10.25 21:00", "03.10.25 06:30")
        );
        assertEquals(Chronotype.PIGEON, SleepAnalisys.defineChronotype(sessions));
    }

    @Test
    void shouldUseStrictTimeBorders() {
        List<SleepSession> sessions = List.of(
                sleep("01.10.25 23:00", "02.10.25 10:00"),
                sleep("02.10.25 23:30", "03.10.25 09:00"),
                sleep("03.10.25 22:00", "04.10.25 06:30"),
                sleep("04.10.25 21:30", "05.10.25 07:00")
        );

        assertEquals(Chronotype.PIGEON, SleepAnalisys.defineChronotype(sessions));

        sessions.forEach(session -> {
            Chronotype type = SleepAnalisys.defineChronotype(List.of(session));
            assertEquals(Chronotype.PIGEON, type);
        });
    }


}
