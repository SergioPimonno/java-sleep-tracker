package ru.yandex.practicum.sleeptracker;

import java.util.List;

public class SleepMetricsRegistry {

    public static List<SleepMetric<?>> getMetrics(){
        return List.of(new SleepMetric<>("Количество сессий сна",
                sessions -> SleepAnalisys.countSessions(sessions))
        );
    }
}
