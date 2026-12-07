package com.cryptiva;

import javax.crypto.SecretKey;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class VaultDatabase {
    private static final String DB_URL = "jdbc:sqlite:cryptiva.db";

    private VaultDatabase() {}

    public static void init() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    full_name TEXT NOT NULL,
                    email TEXT NOT NULL UNIQUE,
                    salt TEXT NOT NULL,
                    password_hash TEXT NOT NULL
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS credentials (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_email TEXT NOT NULL,
                    website TEXT NOT NULL,
                    username TEXT NOT NULL,
                    password TEXT NOT NULL,
                    category TEXT NOT NULL,
                    notes TEXT NOT NULL DEFAULT '',
                    health TEXT NOT NULL DEFAULT 'Strong',
                    added_label TEXT NOT NULL DEFAULT 'Saved',
                    favorite INTEGER NOT NULL DEFAULT 0,
                    trashed INTEGER NOT NULL DEFAULT 0,
                    deleted_date TEXT,
                    FOREIGN KEY (user_email) REFERENCES users(email) ON DELETE CASCADE
                );
            """);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize SQLite database", e);
        }
    }

    public static void saveUser(String fullName, String email, String masterPassword) {
        String salt = CryptoService.generateSalt();
        String hash = CryptoService.hashMasterPassword(masterPassword, salt);
        String sql = "INSERT INTO users(full_name, email, salt, password_hash) VALUES(?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, salt);
            ps.setString(4, hash);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save user", e);
        }
    }

    public static void updateMasterPassword(String email, String newPassword) {
        String newSalt = CryptoService.generateSalt();
        String newHash = CryptoService.hashMasterPassword(newPassword, newSalt);
        String sql = "UPDATE users SET salt = ?, password_hash = ? WHERE email = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newSalt);
            ps.setString(2, newHash);
            ps.setString(3, email);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update master password", e);
        }
    }

    public static boolean userExists(String email) {
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check user", e);
        }
    }

    public static record UserRow(String fullName, String email, String salt, String passwordHash) {}

    public static UserRow findUser(String email) {
        String sql = "SELECT full_name, email, salt, password_hash FROM users WHERE email = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new UserRow(
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("salt"),
                        rs.getString("password_hash")
                    );
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load user", e);
        }
    }

    public static void saveVault(String userEmail, List<App.Credential> vault, SecretKey vaultKey) {
        String deleteSql = "DELETE FROM credentials WHERE user_email = ?";
        String insertSql = """
            INSERT INTO credentials(
                user_email, website, username, password, category,
                notes, health, added_label, favorite, trashed, deleted_date
            )
            VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            conn.setAutoCommit(false);
            try (PreparedStatement del = conn.prepareStatement(deleteSql)) {
                del.setString(1, userEmail);
                del.executeUpdate();
            }
            try (PreparedStatement ins = conn.prepareStatement(insertSql)) {
                for (App.Credential c : vault) {
                    ins.setString(1, userEmail);
                    ins.setString(2, c.website());
                    ins.setString(3, c.username());
                    ins.setString(4, CryptoService.encrypt(c.password(), vaultKey));
                    ins.setString(5, c.category());
                    ins.setString(6, c.notes() != null ? c.notes() : "");
                    ins.setString(7, c.health() != null ? c.health() : "Strong");
                    ins.setString(8, c.addedLabel() != null ? c.addedLabel() : "Saved");
                    ins.setInt(9, c.favorite() ? 1 : 0);
                    ins.setInt(10, c.trashed() ? 1 : 0);
                    ins.setString(11, c.deletedDate());
                    ins.addBatch();
                }
                ins.executeBatch();
            }
            conn.commit();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save vault", e);
        }
    }

    public static List<App.Credential> loadVault(String userEmail, SecretKey vaultKey) {
        String sql = """
            SELECT website, username, password, category,
                   notes, health, added_label, favorite, trashed, deleted_date
            FROM credentials WHERE user_email = ? ORDER BY id ASC
        """;
        List<App.Credential> list = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userEmail);
            try (ResultSet rs = ps.executeQuery()) {
                int idx = 1;
                while (rs.next()) {
                    String decryptedPass = CryptoService.decrypt(rs.getString("password"), vaultKey);
                    list.add(new App.Credential(
                        "db-" + (idx++),
                        rs.getString("website"),
                        rs.getString("username"),
                        decryptedPass,
                        rs.getString("category"),
                        rs.getString("notes"),
                        rs.getString("health"),
                        rs.getString("added_label"),
                        rs.getInt("favorite") == 1,
                        rs.getInt("trashed") == 1,
                        rs.getString("deleted_date")
                    ));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load vault", e);
        }
    }
}