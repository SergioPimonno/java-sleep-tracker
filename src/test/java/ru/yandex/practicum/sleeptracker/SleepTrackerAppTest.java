package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SleepTrackerAppTest {
    @Test
    void shouldNotCrashWithoutArgs() {
        String[] args = new String[0];
        assertDoesNotThrow(() -> SleepTrackerApp.main(args));
    }

    @Test
    void shouldHandleWrongFilePath() {
        String[] args = {"nonexist_file.txt"};
        assertDoesNotThrow(() -> SleepTrackerApp.main(args));
    }
}