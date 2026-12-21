package ru.yandex.practicum.sleeptracker;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class SleepTrackerApp {

    public static void main(String[] args) {
        SleepLogReader sleepLogReader = new SleepLogReader();

        try {
            List<SleepSession> sessions = sleepLogReader.read(Path.of("sleep_log.txt"));
        } catch (IOException e) {

        }
    }
}