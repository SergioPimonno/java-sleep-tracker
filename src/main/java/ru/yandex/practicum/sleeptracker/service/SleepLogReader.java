package ru.yandex.practicum.sleeptracker.service;

import ru.yandex.practicum.sleeptracker.data.SleepQuality;
import ru.yandex.practicum.sleeptracker.data.SleepSession;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;

public class SleepLogReader {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.uu HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);

    public List<SleepSession> read(Path path) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(path.toFile(), StandardCharsets.UTF_8))) {
            return reader.lines()
                    .filter(line -> !line.isBlank())
                    .map(line -> parseSession(line.startsWith("\uFEFF") ? line.substring(1) : line))
                    .toList();
        } catch (UncheckedIOException e) {
            throw e.getCause();
        }
    }

    private SleepSession parseSession(String line) {
        String[] fields = line.split(";", -1);

        if (fields.length != 3) throw new IllegalArgumentException("Ожидалось 3 поля: " + line);

        LocalDateTime start;
        LocalDateTime end;
        SleepQuality quality;

        try {
            start = LocalDateTime.parse(fields[0].strip(), FORMATTER);
            end = LocalDateTime.parse(fields[1].strip(), FORMATTER);
            quality = SleepQuality.valueOf(fields[2].strip());

        } catch (DateTimeParseException | IllegalArgumentException e) {
            throw new IllegalArgumentException("Некорректная запись сна: " + line);
        }
        if (end.isBefore(start)) throw new IllegalArgumentException("Пробуждение раньше засыпания: " + line);

        return new SleepSession(start, end, quality);
    }
}
