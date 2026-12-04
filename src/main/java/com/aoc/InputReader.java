package com.aoc;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

public class InputReader {

    /** Map met de resources in het project; inputs worden hier gelezen en opgeslagen. */
    private static final Path RESOURCES_DIR = Path.of("src", "main", "resources");

    /**
     * Leest de puzzelinput. Volgorde:
     * <ol>
     * <li>het bestand in src/main/resources, als het bestaat en niet leeg is;</li>
     * <li>anders downloaden van adventofcode.com en daar opslaan;</li>
     * <li>lukt dat niet, dan via het classpath (bijv. als je niet vanuit de
     * projectmap draait).</li>
     * </ol>
     * Mislukt alles, dan volgt een lege lijst, zodat de parts "No input" geven.
     */
    public static List<String> readInput(int day, int year) {
        String relativePath = String.format("aoc%d/inputs/day%02d.txt", year, day);
        Path inputFile = RESOURCES_DIR.resolve(relativePath);
        try {
            if (Files.isRegularFile(inputFile) && Files.size(inputFile) > 0) {
                return Files.readAllLines(inputFile, StandardCharsets.UTF_8);
            }
            if (Files.isDirectory(RESOURCES_DIR)) {
                return InputDownloader.download(year, day, inputFile);
            }
        } catch (IOException e) {
            System.err.println("Could not get input for " + year + " day " + day + ": " + e.getMessage());
        }
        try {
            return readResource(relativePath);
        } catch (IllegalArgumentException e) {
            return List.of();
        }
    }

    public static List<String> readExample(int day, int year) {
        return readResource(String.format("aoc%d/examples/day%02d.txt", year, day));
    }

    public static List<String> readResource(String path) {
        try (InputStream inputStream = InputReader.class.getClassLoader().getResourceAsStream(path)) {
            if (inputStream == null) {
                throw new IllegalArgumentException("File not found: " + path);
            }
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.toList());
            }
        } catch (IOException e) {
            throw new RuntimeException("Error reading input file: " + path, e);
        }
    }
}
