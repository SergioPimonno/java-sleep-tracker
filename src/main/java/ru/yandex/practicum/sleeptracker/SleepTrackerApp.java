package ru.yandex.practicum.sleeptracker;

import ru.yandex.practicum.sleeptracker.data.SleepSession;
import ru.yandex.practicum.sleeptracker.service.SleepLogReader;
import ru.yandex.practicum.sleeptracker.service.SleepMetricsRegistry;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class SleepTrackerApp {

    public static void main(String[] args) {
        //test noFile
        if (args.length == 0 || args[0].isBlank()) {
            System.out.println("Для запуска программы укажите путь к файлу с логом сна.");
            return;
        }

        SleepLogReader sleepLogReader = new SleepLogReader();

        //test wrong path
        try {
            List<SleepSession> sessions = sleepLogReader.read(Path.of(args[0]));

            SleepMetricsRegistry.getMetrics().forEach(metric ->
                    System.out.println(metric.getFunctionName() + ": " + metric.execute(sessions)));
        } catch (IOException e) {
            System.out.println("Не удалось прочитать файл " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}