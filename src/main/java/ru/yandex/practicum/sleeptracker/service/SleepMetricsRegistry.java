package ru.yandex.practicum.sleeptracker.service;

import java.util.List;

public class SleepMetricsRegistry {

    public static List<SleepMetric<?>> getMetrics() {
        return List.of(new SleepMetric<>("Количество сессий сна",
                        sessions -> SleepAnalisys.countSessions(sessions)),
                new SleepMetric<>("Минимальная продолжительность сна (в мин)",
                        sessions -> SleepAnalisys.minDurationInMinutes(sessions)),
                new SleepMetric<>("Максимальная продолжительность сна (в мин)",
                        sessions -> SleepAnalisys.maxDurationInMinutes(sessions)),
                new SleepMetric<>("Средняя продолжительность сна (в мин)",
                        sessions -> SleepAnalisys.averageDurationInMinutes(sessions)),
                new SleepMetric<>("Количество сессий с плохим сном",
                        sessions -> SleepAnalisys.countBadSessions(sessions)),
                new SleepMetric<>("Количество бессонных ночей",
                        sessions -> SleepAnalisys.countSleeplessNights(sessions)),
                new SleepMetric<>("Хронотип пользователя",
                        sessions -> SleepAnalisys.defineChronotype(sessions))
        );
    }
}
