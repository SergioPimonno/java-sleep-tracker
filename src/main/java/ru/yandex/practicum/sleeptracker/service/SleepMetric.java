package ru.yandex.practicum.sleeptracker.service;

import ru.yandex.practicum.sleeptracker.data.SleepSession;

import java.util.List;
import java.util.function.Function;

public class SleepMetric<T> {
    private final String functionName;
    private final Function<List<SleepSession>, T> function;

    public SleepMetric(String functionName, Function<List<SleepSession>, T> function) {
        this.functionName = functionName;
        this.function = function;
    }

    public String getFunctionName() {
        return functionName;
    }

    public T execute(List<SleepSession> sessions) {
        return function.apply(sessions);
    }
}
