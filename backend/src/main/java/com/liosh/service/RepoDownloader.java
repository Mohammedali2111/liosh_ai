package com.liosh.service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.Comparator;

public class RepoDownloader {

    private static final Pattern REPO_URL = Pattern.compile(
            "^https://github\\.com/([A-Za-z0-9_.-]+)/([A-Za-z0-9_.-]+)$");

    public static String[] parseRepoUrl(String url) {
        if (url == null) {
            throw new IllegalArgumentException("URL is required");
        }
        Matcher m = REPO_URL.matcher(url.trim());
        if (!m.matches()) {
            throw new IllegalArgumentException("Only https://github.com/owner/repo is allowed");
        }
        return new String[] { m.group(1), m.group(2) };
    }

    public static Path downloadZip(String url) throws IOException, InterruptedException {
        String[] parts = parseRepoUrl(url);
        String zipUrl = "https://github.com/" + parts[0] + "/" + parts[1] + "/archive/HEAD.zip";

        HttpClient client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(30))
                .build();

        HttpRequest request = HttpRequest.newBuilder(URI.create(zipUrl))
                .timeout(Duration.ofSeconds(60))
                .GET()
                .build();

        Path zipFile = Files.createTempFile("liosh-", ".zip");
        HttpResponse<Path> response = client.send(request, HttpResponse.BodyHandlers.ofFile(zipFile));

        if (response.statusCode() != 200) {
            Files.deleteIfExists(zipFile);
            throw new IOException("Download failed. HTTP status: " + response.statusCode());
        }
        return zipFile;
    }

    public static Path unzip(Path zipFile) throws IOException {
        Path root = Files.createTempDirectory("liosh-repo-").toRealPath();
        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(zipFile))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                Path out = root.resolve(entry.getName()).normalize();
                if (!out.startsWith(root)) {
                    throw new IOException("Unsafe zip entry: " + entry.getName());
                }
                if (entry.isDirectory()) {
                    Files.createDirectories(out);
                } else {
                    Files.createDirectories(out.getParent());
                    Files.copy(zis, out, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
        return root;
    }

    public static void deleteFolder(Path folder) {
        try (var paths = Files.walk(folder)) {
            paths.sorted(Comparator.reverseOrder()).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException ignored) {
                }
            });
        } catch (IOException ignored) {
        }
    }
}