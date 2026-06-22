package com.restourant.db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Управляет пулом соединений HikariCP.
 *
 * Паттерн "Lazy Singleton" — пул создаётся ОДИН РАЗ при первом обращении.
 * Вместо того чтобы каждый раз открывать новое соединение (дорого!),
 * берём готовое из пула (быстро).
 */
public class ConnectionManager {

    // volatile — гарантирует видимость между потоками
    private static volatile HikariDataSource dataSource;

    private ConnectionManager() {} // запрещаем создавать объекты этого класса

    // ─── ПУБЛИЧНЫЕ МЕТОДЫ ────────────────────────────────────────────────────

    /** Возвращает DataSource (создаёт пул при первом вызове) */
    public static DataSource getDataSource() {
        if (dataSource == null) {
            synchronized (ConnectionManager.class) {
                // Double-checked locking — проверяем ещё раз внутри синхронизированного блока
                if (dataSource == null) {
                    dataSource = buildDataSource();
                }
            }
        }
        return dataSource;
    }

    /**
     * Главный метод для получения соединения из пула.
     * Используй в try-with-resources чтобы соединение вернулось в пул автоматически:
     *
     *   try (Connection conn = ConnectionManager.getConnection()) { ... }
     */
    public static Connection getConnection() throws SQLException {
        return getDataSource().getConnection();
    }

    /** Закрывает весь пул — вызывать при завершении программы */
    public static void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("[ConnectionManager] Пул соединений закрыт.");
        }
    }

    // ─── ПРИВАТНЫЕ МЕТОДЫ ────────────────────────────────────────────────────

    private static HikariDataSource buildDataSource() {
        Properties props = loadProperties();

        HikariConfig config = new HikariConfig();

        // Основные параметры подключения
        config.setJdbcUrl(props.getProperty("db.url"));
        config.setUsername(props.getProperty("db.username"));
        config.setPassword(props.getProperty("db.password"));

        // Параметры пула
        config.setMaximumPoolSize(
            Integer.parseInt(props.getProperty("db.pool.maximumPoolSize", "10")));
        config.setMinimumIdle(
            Integer.parseInt(props.getProperty("db.pool.minimumIdle", "2")));
        config.setConnectionTimeout(
            Long.parseLong(props.getProperty("db.pool.connectionTimeout", "30000")));

        // Тест соединения — проверяем что соединение живое перед выдачей из пула
        config.setConnectionTestQuery("SELECT 1");
        config.setPoolName("RestourantPool");

        System.out.println("[ConnectionManager] Пул соединений создан: " + config.getJdbcUrl());
        return new HikariDataSource(config);
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        // getClassLoader().getResourceAsStream ищет файл в папке resources/
        try (InputStream is = ConnectionManager.class
                .getClassLoader()
                .getResourceAsStream("application.properties")) {

            if (is == null) {
                throw new RuntimeException(
                    "Файл application.properties не найден! " +
                    "Убедись что он лежит в src/main/resources/");
            }
            props.load(is);

        } catch (IOException e) {
            throw new RuntimeException("Ошибка чтения application.properties", e);
        }
        return props;
    }
}
