package com.aoc;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

/**
 * Downloadt de persoonlijke puzzelinput van adventofcode.com met de sessie-cookie
 * uit ~/.config/aoc/session en slaat die op, zodat elke input maar een keer wordt
 * opgehaald.
 */
public class InputDownloader {

    private static final Path SESSION_FILE = Path.of(System.getProperty("user.home"), ".config", "aoc", "session");

    // adventofcode.com vraagt om een User-Agent waaraan de afzender herkenbaar is
    private static final String USER_AGENT = "github.com/RoelfPrakken/aoc via Java HttpClient";

    private InputDownloader() {
    }

    /**
     * Downloadt de input voor het gegeven jaar en de gegeven dag, schrijft die naar
     * target en geeft de regels terug.
     *
     * @throws IOException als de cookie ontbreekt, de download mislukt of het
     *                     bestand niet geschreven kan worden
     */
    public static List<String> download(int year, int day, Path target) throws IOException {
        if (!Files.isReadable(SESSION_FILE)) {
            throw new IOException("No session cookie found in " + SESSION_FILE);
        }
        String session = Files.readString(SESSION_FILE).strip();

        URI uri = URI.create("https://adventofcode.com/" + year + "/day/" + day + "/input");
        HttpRequest request = HttpRequest.newBuilder(uri)
                .header("Cookie", "session=" + session)
                .header("User-Agent", USER_AGENT)
                .timeout(Duration.ofSeconds(15))
                .build();

        HttpResponse<String> response;
        try (HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build()) {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Download of " + uri + " interrupted", e);
        }

        if (response.statusCode() != 200) {
            // 404: puzzel nog niet open (opent om 06:00 Nederlandse tijd)
            // 400/500: cookie verlopen of ongeldig, haal een nieuwe uit de browser
            throw new IOException("Download of " + uri + " failed with HTTP " + response.statusCode()
                    + ": " + response.body().strip());
        }

        Files.createDirectories(target.getParent());
        Files.writeString(target, response.body());
        System.out.println("Downloaded input for " + year + " day " + day + " to " + target);
        return response.body().lines().toList();
    }
}
