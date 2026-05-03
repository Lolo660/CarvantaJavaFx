package org.example.carvanta.model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public final class CredentialStore {

    private final Path dataFile;
    private final SecureRandom rng = new SecureRandom();
    private final Map<String, Account> byUsername = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    private int maxId;

    record Account(int id, String username, String displayName, String email, String saltHex, String hashHex) {
    }

    public record LoginSession(int customerId, String displayName, String username, String email) {
    }

    public CredentialStore() {
        this(Path.of("carvanta-users.txt"));
    }

    public CredentialStore(Path dataFile) {
        this.dataFile = dataFile;
        reload();
    }

    public void reload() {
        byUsername.clear();
        maxId = 0;
        if (!Files.isRegularFile(dataFile)) {
            return;
        }
        try (BufferedReader r = Files.newBufferedReader(dataFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                String[] p = line.split("\\|", -1);
                if (p.length < 5) {
                    continue;
                }
                int id = Integer.parseInt(p[0]);
                String username = p[1];
                String saltHex = p[2];
                String hashHex = p[3];
                String displayName = p[4];
                String email = p.length >= 6 ? p[5] : "";
                maxId = Math.max(maxId, id);
                byUsername.put(username, new Account(id, username, displayName, email, saltHex, hashHex));
            }
        } catch (IOException | NumberFormatException ignored) {
        }
    }

    public boolean usernameTaken(String username) {
        return byUsername.containsKey(username.trim());
    }

    public LoginSession signUp(String username, String plainPassword, String displayName, String email)
            throws IllegalArgumentException {
        String u = username.trim();
        String dn = displayName.trim();
        String em = email.trim();
        if (u.length() < 2) {
            throw new IllegalArgumentException("Username needs at least 2 characters.");
        }
        if (dn.isEmpty()) {
            throw new IllegalArgumentException("Display name is required.");
        }
        if (!looksLikeEmail(em)) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        if (plainPassword == null || plainPassword.length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        }
        if (byUsername.containsKey(u)) {
            throw new IllegalArgumentException("That username is already taken.");
        }
        String saltHex = randomSaltHex();
        String hashHex = hashPassword(plainPassword, saltHex);
        int id = maxId + 1;
        Account acc = new Account(id, u, dn, em, saltHex, hashHex);
        byUsername.put(u, acc);
        maxId = id;
        save();
        return new LoginSession(id, dn, u, em);
    }

    public Optional<LoginSession> logIn(String username, String plainPassword) {
        String u = username.trim();
        Account acc = byUsername.get(u);
        if (acc == null) {
            return Optional.empty();
        }
        String check = hashPassword(plainPassword, acc.saltHex);
        if (!constantTimeEquals(acc.hashHex, check)) {
            return Optional.empty();
        }
        return Optional.of(new LoginSession(acc.id, acc.displayName, acc.username, acc.email));
    }

    private static boolean looksLikeEmail(String value) {
        if (value.length() < 5) {
            return false;
        }
        int at = value.indexOf('@');
        if (at <= 0 || at >= value.length() - 1 || value.indexOf('@', at + 1) >= 0) {
            return false;
        }
        return value.substring(at).contains(".");
    }

    private void save() {
        try {
            Path parent = dataFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (BufferedWriter w = Files.newBufferedWriter(dataFile, StandardCharsets.UTF_8)) {
                w.write("# id|username|saltHex|hashHex|displayName|email\n");
                for (Account acc : byUsername.values()) {
                    w.write(acc.id + "|"
                            + acc.username + "|"
                            + acc.saltHex + "|"
                            + acc.hashHex + "|"
                            + acc.displayName.replace("|", "") + "|"
                            + acc.email.replace("|", ""));
                    w.newLine();
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not save accounts to " + dataFile, e);
        }
    }

    private String randomSaltHex() {
        byte[] b = new byte[16];
        rng.nextBytes(b);
        return HexFormat.of().formatHex(b);
    }

    static String hashPassword(String password, String saltHex) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(hexToBytes(saltHex));
            md.update(":".getBytes(StandardCharsets.UTF_8));
            md.update(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(md.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static byte[] hexToBytes(String hex) {
        return HexFormat.of().parseHex(hex);
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) {
            return false;
        }
        int r = 0;
        for (int i = 0; i < a.length(); i++) {
            r |= a.charAt(i) ^ b.charAt(i);
        }
        return r == 0;
    }
}
