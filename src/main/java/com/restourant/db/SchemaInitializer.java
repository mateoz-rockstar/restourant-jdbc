package com.restourant.db;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * При запуске читает schema.sql из resources/ и выполняет его.
 *
 * schema.sql содержит DROP + CREATE TABLE + тестовые данные,
 * поэтому каждый запуск начинается с чистого листа.
 */
public class SchemaInitializer {

    public static void initialize() {
        String sql = readSqlFile();

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(sql);
            System.out.println("[SchemaInitializer] Схема успешно создана, тестовые данные загружены.");

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при создании схемы БД: " + e.getMessage(), e);
        }
    }

    private static String readSqlFile() {
        try (InputStream is = SchemaInitializer.class
                .getClassLoader()
                .getResourceAsStream("schema.sql")) {

            if (is == null) {
                throw new RuntimeException("schema.sql не найден в resources/!");
            }

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(is, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }

        } catch (IOException e) {
            throw new RuntimeException("Ошибка чтения schema.sql", e);
        }
    }
}
