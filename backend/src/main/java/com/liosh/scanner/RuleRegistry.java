package com.liosh.scanner;

import com.liosh.model.Severity;

import java.util.List;
import java.util.regex.Pattern;

public class RuleRegistry {

    public static List<Rule> getRules() {
        return List.of(
                new Rule("AWS_KEY", "AWS access key", Severity.CRITICAL,
                        Pattern.compile("AKIA[0-9A-Z]{16}"),
                        "Rotate the key and load it from the environment."),
                new Rule("GH_TOKEN", "GitHub token", Severity.CRITICAL,
                        Pattern.compile("ghp_[A-Za-z0-9]{36}"),
                        "Revoke the token in GitHub settings."),
                new Rule("PRIVATE_KEY", "Private key in repo", Severity.CRITICAL,
                        Pattern.compile("-----BEGIN (RSA |EC |OPENSSH )?PRIVATE KEY-----"),
                        "Remove it and generate a new key pair."),
                new Rule("HARDCODED_PASSWORD", "Hardcoded password", Severity.HIGH,
                        Pattern.compile("(?i)(password|passwd|pwd)\\s*[=:]\\s*[\"'][^\"']{4,}[\"']"),
                        "Read the password from an environment variable."),
                new Rule("DB_URL_CREDENTIALS", "Database URL with credentials", Severity.HIGH,
                        Pattern.compile("(?i)(mysql|postgresql|mongodb)://[^\\s:/@]+:[^\\s@]+@"),
                        "Remove credentials from the URL and use environment variables."),
                new Rule("SLACK_TOKEN", "Slack token", Severity.CRITICAL,
                        Pattern.compile("xox[baprs]-[0-9A-Za-z-]{10,}"),
                        "Revoke the token in Slack and load it from the environment."),
                new Rule("GOOGLE_API_KEY", "Google API key", Severity.HIGH,
                        Pattern.compile("AIza[0-9A-Za-z_-]{35}"),
                        "Restrict or regenerate the key in Google Cloud and load it from the environment."),
                new Rule("STRIPE_SECRET_KEY", "Stripe secret key", Severity.CRITICAL,
                        Pattern.compile("sk_live_[0-9A-Za-z]{24,}"),
                        "Roll the key in the Stripe dashboard and load it from the environment."),
                new Rule("JWT_TOKEN", "JSON Web Token", Severity.MEDIUM,
                        Pattern.compile("eyJ[A-Za-z0-9_-]{10,}\\.eyJ[A-Za-z0-9_-]{10,}\\.[A-Za-z0-9_-]{10,}"),
                        "Remove the token from the code. Tokens should be created at runtime, not stored."),
                new Rule("GENERIC_SECRET", "Hardcoded API key or secret", Severity.HIGH,
                        Pattern.compile("(?i)(api[_-]?key|secret|token)\\s*[=:]\\s*[\"'][A-Za-z0-9_\\-/+=]{16,}[\"']"),
                        "Move the value to an environment variable.")
        );
    }
}