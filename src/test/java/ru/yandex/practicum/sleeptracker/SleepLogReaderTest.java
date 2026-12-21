package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.sleeptracker.data.SleepQuality;
import ru.yandex.practicum.sleeptracker.data.SleepSession;
import ru.yandex.practicum.sleeptracker.service.SleepLogReader;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SleepLogReaderTest {
    private final SleepLogReader sleepLogReader = new SleepLogReader();

    private static Path tempDir;

    @BeforeAll
    static void setup() throws IOException {
        tempDir = Files.createTempDirectory("sleep_tracker_test");
    }

    private Path createLog(String data) throws IOException {
        Path path = tempDir.resolve("sleep_log.txt");

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path.toFile(), StandardCharsets.UTF_8))) {
            writer.write(data);
        }

        return path;
    }

    @Test
    void shouldReadSleepSession() throws IOException {
        Path log = createLog("01.10.25 22:15;02.10.25 08:00;GOOD");

        List<SleepSession> sessions = sleepLogReader.read(log);

        assertEquals(1, sessions.size());
        assertEquals(585L, sessions.get(0).getDurationInMinutes());
        assertEquals(SleepQuality.GOOD, sessions.get(0).getQuality());
    }

    @Test
    void shouldReturnEmptyListForEmptyFile() throws IOException {
        Path log = createLog("");
        List<SleepSession> sessions = sleepLogReader.read(log);
        assertTrue(sessions.isEmpty());
    }

    @Test
    void shouldRejectWrongQuality() throws IOException {
        Path log = createLog("01.10.25 22:15;02.10.25 08:00;OTHER");
        assertThrows(IllegalArgumentException.class, () -> sleepLogReader.read(log));
    }

    @Test
    void shouldRejectEndBeforeStart() throws IOException {
        Path log = createLog("02.10.25 23:00;02.10.25 08:00;NORMAL");
        assertThrows(IllegalArgumentException.class, () -> sleepLogReader.read(log));
    }


    @AfterAll
    static void shutdown() throws IOException {
        if (tempDir != null) {
            Files.deleteIfExists(tempDir.resolve("sleep_log.txt"));
            Files.deleteIfExists(tempDir);
        }
    }


    @Test
    void shouldDeclineInvalidDateFormat() throws IOException {
        Path log = createLog("не дата;02.10.25 08:00;GOOD");
        assertThrows(IllegalArgumentException.class, () -> sleepLogReader.read(log));
    }

    @Test
    void shouldDeclineInvalidTimeFormat() throws IOException {
        Path log = createLog("01.10.25 не:время;02.10.25 08:00;GOOD");
        assertThrows(IllegalArgumentException.class, () -> sleepLogReader.read(log));
    }

    @Test
    void shouldReadFileWithBom() throws IOException {
        Path log = createLog(
                "\uFEFF01.10.25 22:15;02.10.25 08:00;GOOD");

        List<SleepSession> sessions = sleepLogReader.read(log);

        assertEquals(1, sessions.size());
        assertEquals(585L, sessions.get(0).getDurationInMinutes());
    }
}
