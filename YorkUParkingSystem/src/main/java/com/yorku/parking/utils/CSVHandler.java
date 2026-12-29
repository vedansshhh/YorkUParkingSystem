package com.yorku.parking.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

/**
 * Shared helpers for reading and writing the CSV data files.
 */
public final class CSVHandler {

    private CSVHandler() {}

    public static List<String> readRows(String file) throws IOException {
        return Files.readAllLines(Path.of(file));
    }

    /** Replaces the file's contents. Throws if the file can't be written. */
    public static void writeRows(String file, List<String> rows) throws IOException {
        Files.write(Path.of(file), rows);
    }

    /** Adds a row on its own line, even if the file doesn't end with a newline. */
    public static void appendRow(String file, String row) throws IOException {
        Path path = Path.of(file);
        String existing = Files.exists(path) ? Files.readString(path) : "";
        String separator = existing.isEmpty() || existing.endsWith("\n") ? "" : System.lineSeparator();
        Files.writeString(path, separator + row + System.lineSeparator(),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}
