package ru.yandex.practicum.sleeptracker;

import java.util.List;

public class SleepAnalisys {

    public static int countSessions(List<SleepSession> sessions){
        return sessions.size();
    }

    public static long maxDurationInMinutes(List<SleepSession> sessions){
        return sessions.stream()
                .mapToLong(session -> session.getDurationInMinutes())
                .max()
                .orElse(0L);
    }

    public static long minDurationInMinutes(List<SleepSession> sessions){
        return sessions.stream()
                .mapToLong(session -> session.getDurationInMinutes())
                .min()
                .orElse(0L);
    }

    public static double averageDurationInMinutes(List<SleepSession> sessions){
        return sessions.stream()
                .mapToLong(session -> session.getDurationInMinutes())
                .average()
                .orElse(0.0);
    }

    public static long countBadSessions(List<SleepSession> sessions){
        return sessions.stream()
                .filter(session -> session.getQuality() == SleepQuality.BAD)
                .count();
    }

    public static boolean checkSleeplessNight(List<SleepSession> sessions){

        return true;
    }
}
