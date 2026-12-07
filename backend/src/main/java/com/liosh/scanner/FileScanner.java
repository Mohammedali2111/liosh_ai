package com.liosh.scanner;

import com.liosh.model.Finding;
import com.liosh.model.Severity;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.stream.Stream;

public class FileScanner {

    private static final Set<String> SKIP_DIRS = Set.of(".git", "node_modules", "target");

    private static final Set<String> SKIP_EXT = Set.of(
            ".png", ".jpg", ".jpeg", ".gif", ".ico", ".pdf", ".zip", ".jar",
            ".class", ".exe", ".dll", ".woff", ".woff2", ".ttf", ".mp4", ".mp3");

    private static final int MIN_TOKEN_LENGTH = 20;
    private static final double ENTROPY_THRESHOLD = 4.5;

    public List<Finding> scanFile(Path file, List<Rule> rules) {
        List<Finding> findings = new ArrayList<>();
        List<String> lines;
        try {
            lines = Files.readAllLines(file);
        } catch (IOException e) {
            return findings; // unreadable or binary file: skip it
        }

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            boolean ruleMatched = false;

            for (Rule rule : rules) {
                Matcher m = rule.pattern().matcher(line);
                if (m.find()) {
                    ruleMatched = true;
                    findings.add(new Finding(rule.id(), rule.name(), rule.severity(),
                            file.toString(), i + 1, mask(m.group())));
                }
            }

            // Entropy check only if no rule already caught this line
            if (!ruleMatched) {
                for (String token : line.split("[^A-Za-z0-9+/=_-]+")) {
                    if (token.length() >= MIN_TOKEN_LENGTH
                            && EntropyChecker.entropy(token) > ENTROPY_THRESHOLD) {
                        findings.add(new Finding("HIGH_ENTROPY", "High-entropy string",
                                Severity.MEDIUM, file.toString(), i + 1, mask(token)));
                    }
                }
            }
        }
        return findings;
    }

    private boolean isSkipped(Path root, Path file) {
        Path relative = root.relativize(file);
        for (Path part : relative) {
            if (SKIP_DIRS.contains(part.toString())) {
                return true;
            }
        }
        return false;
    }

    private boolean isBinary(Path file) {
        String name = file.getFileName().toString().toLowerCase();
        int dot = name.lastIndexOf('.');
        return dot >= 0 && SKIP_EXT.contains(name.substring(dot));
    }

    public List<Finding> scanFolder(Path root, List<Rule> rules) {
        List<Finding> findings = new ArrayList<>();
        try (Stream<Path> paths = Files.walk(root)) {
            paths.filter(Files::isRegularFile)
                    .filter(p -> !isSkipped(root, p))
                    .filter(p -> !isBinary(p))
                    .forEach(p -> findings.addAll(scanFile(p, rules)));
        } catch (IOException e) {
            System.out.println("Could not read folder: " + root);
        }
        return findings;
    }

    static String mask(String s) {
        return s.length() <= 4 ? "****" : s.substring(0, 4) + "****";
    }
}