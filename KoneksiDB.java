package salwa.util;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.HexFormat;
import java.util.Properties;

public final class KoneksiDB {
    private KoneksiDB() {}

    public static Connection getConnection() throws Exception {
        Properties prop = new Properties();
        Path configPath = Path.of(System.getProperty("salwa.config", "database.properties"));
        if (!Files.isRegularFile(configPath)) {
            throw new IllegalStateException("File konfigurasi tidak ditemukan: " + configPath.toAbsolutePath());
        }
        try (InputStream in = Files.newInputStream(configPath)) {
            prop.load(in);
        }
        String url = prop.getProperty("url");
        String user = prop.getProperty("user");
        String password = prop.getProperty("password");
        if (url == null || url.isBlank() || user == null || user.isBlank() || password == null) {
            throw new IllegalStateException("Lengkapi url, user, dan password pada database.properties");
        }
        return DriverManager.getConnection(url, user, password);
    }

    public static String hashSHA256(String plainText) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] digest = md.digest(plainText.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(digest);
    }
}
