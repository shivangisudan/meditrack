package com.airtribe.meditrack.util;

import com.airtribe.meditrack.exception.PersistenceException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Small CSV helper used for the persistence bonus.
 *
 * <p>Both directions use try-with-resources, so the reader and the writer are
 * always closed. Values that contain a comma, a quote or a newline are quoted and
 * their inner quotes are doubled; {@link #parseLine(String)} splits with a
 * {@code String.split} pattern that ignores commas inside quotes.</p>
 */
public final class CSVUtil {

    private static final String SPLIT_PATTERN = ",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)";

    private CSVUtil() {
        // utility class
    }

    /**
     * Writes a CSV file with try-with-resources, replacing the file atomically.
     *
     * @param path   where to write
     * @param header the column names
     * @param rows   one array per record, same length as the header
     */
    public static void write(Path path, String[] header, List<String[]> rows) {
        Path parent = path.toAbsolutePath().getParent();
        try {
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path temp = path.resolveSibling(path.getFileName() + ".tmp");
            try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                writer.write(String.join(",", escapeAll(header)));
                writer.newLine();
                for (String[] row : rows) {
                    writer.write(String.join(",", escapeAll(row)));
                    writer.newLine();
                }
            }
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new PersistenceException("Could not write CSV file " + path, ex);
        }
    }

    /**
     * Reads a CSV file and checks its header before returning the rows.
     *
     * @param path           the file to read
     * @param expectedHeader the column names the file must start with
     * @return one array per record
     */
    public static List<String[]> read(Path path, String[] expectedHeader) {
        List<String[]> rows = new ArrayList<>();
        if (!Files.exists(path)) {
            return rows;
        }
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line = reader.readLine();
            if (line == null) {
                return rows;
            }
            String[] header = parseLine(line);
            if (expectedHeader != null && !Arrays.equals(header, expectedHeader)) {
                throw new PersistenceException(
                        "Unexpected header in " + path + ": " + String.join(",", header), null);
            }
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                rows.add(parseLine(line));
            }
        } catch (IOException ex) {
            throw new PersistenceException("Could not read CSV file " + path, ex);
        }
        return rows;
    }

    /** Splits one CSV line, keeping commas that sit inside double quotes. */
    /**
     * Splits one CSV line on commas, keeping commas inside quotes.
     *
     * @param line the raw line
     * @return the fields, in order
     */
    public static String[] parseLine(String line) {
        String[] parts = line.split(SPLIT_PATTERN, -1);
        for (int i = 0; i < parts.length; i++) {
            parts[i] = unescape(parts[i]);
        }
        return parts;
    }

    private static String[] escapeAll(String[] values) {
        String[] escaped = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            escaped[i] = escape(values[i]);
        }
        return escaped;
    }

    /**
     * Quotes a value when it contains a comma or a quote.
     *
     * @param value the raw value
     * @return the value as it is written to the file
     */
    public static String escape(String value) {
        String safe = value == null ? "" : value;
        if (safe.contains(",") || safe.contains("\"") || safe.contains("\n")) {
            return "\"" + safe.replace("\"", "\"\"") + "\"";
        }
        return safe;
    }

    /**
     * Removes the quoting added by {@link #escape(String)}.
     *
     * @param value the value as read from the file
     * @return the raw value
     */
    public static String unescape(String value) {
        String trimmed = value.trim();
        if (trimmed.length() >= 2 && trimmed.startsWith("\"") && trimmed.endsWith("\"")) {
            return trimmed.substring(1, trimmed.length() - 1).replace("\"\"", "\"");
        }
        return trimmed;
    }

    /** Joins a list into one CSV cell using a pipe, so lists survive a round trip. */
    /**
     * Joins a list into one CSV field, separated by a pipe.
     *
     * @param values the values to join
     * @return the joined field
     */
    public static String joinList(List<String> values) {
        return values == null || values.isEmpty() ? "" : String.join("|", values);
    }

    /**
     * Splits a pipe separated CSV field back into a list.
     *
     * @param value the field as read from the file
     * @return the values, in order
     */
    public static List<String> splitList(String value) {
        List<String> result = new ArrayList<>();
        if (value == null || value.trim().isEmpty()) {
            return result;
        }
        for (String part : value.split("\\|")) {
            if (!part.trim().isEmpty()) {
                result.add(part.trim());
            }
        }
        return result;
    }
}
