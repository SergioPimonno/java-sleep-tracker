package ru.yandex.practicum.sleeptracker.service;

import ru.yandex.practicum.sleeptracker.data.Chronotype;
import ru.yandex.practicum.sleeptracker.data.SleepQuality;
import ru.yandex.practicum.sleeptracker.data.SleepSession;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class SleepAnalisys {

    public static int countSessions(List<SleepSession> sessions) {
        return sessions.size();
    }

    public static long maxDurationInMinutes(List<SleepSession> sessions) {
        return sessions.stream()
                .mapToLong(session -> session.getDurationInMinutes())
                .max()
                .orElse(0L);
    }

    public static long minDurationInMinutes(List<SleepSession> sessions) {
        return sessions.stream()
                .mapToLong(session -> session.getDurationInMinutes())
                .min()
                .orElse(0L);
    }

    public static double averageDurationInMinutes(List<SleepSession> sessions) {
        return sessions.stream()
                .mapToLong(session -> session.getDurationInMinutes())
                .average()
                .orElse(0.0);
    }

    public static long countBadSessions(List<SleepSession> sessions) {
        return sessions.stream()
                .filter(session -> session.getQuality() == SleepQuality.BAD)
                .count();
    }

    private static Stream<LocalDate> nightDates(SleepSession session) {
        LocalDateTime start = session.getStart();
        LocalDateTime end = session.getEnd();

        if (!start.isBefore(end)) return Stream.empty();

        LocalDate firstDate = start.toLocalDate();
        LocalDate secondDate = end.toLocalDate();

        long daysBetween = Duration.between(firstDate.atTime(0, 0),
                secondDate.atTime(0, 0)).toDays();
        long numberOfDates = daysBetween + 1;

        //допустим, человек спал несколько суток, нужносделать поток дат от начала до конца,
        //чтобы проверить, попали ли мы в ночь или нет
        Stream<LocalDate> dates = Stream.iterate(firstDate, date -> date.plusDays(1))
                .limit(numberOfDates);

        return dates.filter(date -> {
            LocalDateTime nightStart = date.atTime(0, 0);
            LocalDateTime nightEnd = date.atTime(6, 0);

            boolean startedBeforeSix = start.isBefore(nightEnd);
            boolean endedAfterMidnight = end.isAfter(nightStart);

            return startedBeforeSix && endedAfterMidnight;
        });
    }

    private static Map<LocalDate, List<SleepSession>> groupByNight(List<SleepSession> sessions) {
        Map<LocalDate, List<SleepSession>> nights = new HashMap<>();

        sessions.forEach(session -> {
            Stream<LocalDate> dates = nightDates(session);
            dates.forEach(date -> {
                if (!nights.containsKey(date)) {
                    nights.put(date, new ArrayList<>());
                }
                List<SleepSession> nightSessions = nights.get(date);
                nightSessions.add(session);
            });
        });
        return nights;
    }

    public static long countSleeplessNights(List<SleepSession> sessions) {
        if (sessions.isEmpty()) return 0L;

        LocalDateTime start = sessions.get(0).getStart();
        LocalDate firstNight = start.toLocalDate();
        if (start.getHour() >= 12) firstNight = firstNight.plusDays(1);

        LocalDate lastNight = sessions.get(sessions.size() - 1)
                .getEnd()
                .toLocalDate();

        if (lastNight.isBefore(firstNight)) return 1L;

        Duration duration = Duration.between(firstNight.atTime(0, 0), lastNight.atTime(0, 0));
        long totalNights = duration.toDays() + 1;
        long sleepyNights = groupByNight(sessions).size();
        return totalNights - sleepyNights;
    }

    private static Chronotype getNightType(LocalDate date, List<SleepSession> night) {
        SleepSession firstSession = night.get(0);
        SleepSession lastSession = night.get(night.size() - 1);

        LocalDateTime start = firstSession.getStart();
        LocalDateTime end = lastSession.getEnd();

        LocalDate evening = date.minusDays(1);

        boolean fellAsleepLate = start.isAfter(evening.atTime(23, 0));
        boolean wokeUpLate = end.isAfter(date.atTime(9, 0));

        if (fellAsleepLate && wokeUpLate) return Chronotype.OWL;

        boolean fellAsleepEarly = start.isBefore(evening.atTime(22, 0));
        boolean wokeUpEarly = end.isBefore(date.atTime(7, 0));

        if (fellAsleepEarly && wokeUpEarly) return Chronotype.LARK;

        return Chronotype.PIGEON;
    }

    private static long countNightsOfType(List<Chronotype> types, Chronotype target) {
        return types.stream().filter(type -> type == target).count();
    }

    public static Chronotype defineChronotype(List<SleepSession> sessions) {
        Map<LocalDate, List<SleepSession>> nights = groupByNight(sessions);
        List<Chronotype> types = nights.keySet().stream()
                .map(date -> {
                    List<SleepSession> night = nights.get(date);
                    return getNightType(date, night);
                }).toList();

        long owls = countNightsOfType(types, Chronotype.OWL);
        long larks = countNightsOfType(types, Chronotype.LARK);
        long pigeons = countNightsOfType(types, Chronotype.PIGEON);

        if (owls > larks && owls > pigeons) {
            return Chronotype.OWL;
        }
        if (larks > owls && larks > pigeons) {
            return Chronotype.LARK;
        }
        return Chronotype.PIGEON;
    }

}
