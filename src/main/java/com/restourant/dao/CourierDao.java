package com.restourant.dao;

import com.restourant.db.ConnectionManager;
import com.restourant.model.Courier;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO для таблицы restourant.couriers.
 *
 * Задание 1.3: метод batchInsert — массовая вставка курьеров за один раз.
 * Намного быстрее чем вызывать insert() в цикле:
 *   10 курьеров batch = ~5 мс
 *   10 отдельных INSERT = ~50 мс
 */
public class CourierDao {

    // ─── CREATE: один курьер ─────────────────────────────────────────────────

    public int insert(Courier courier) throws SQLException {
        String sql = "INSERT INTO restourant.couriers " +
                     "(courier_name, work_area, transport) VALUES (?, ?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, courier.getName());
            ps.setString(2, courier.getWorkArea());
            ps.setString(3, courier.getTransport());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    courier.setId(id);
                    return id;
                }
            }
            throw new SQLException("id курьера не получен");
        }
    }

    // ─── CREATE: BATCH — Задание 1.3 ─────────────────────────────────────────
    /**
     * Массовая вставка списка курьеров ОДНИМ запросом к БД.
     *
     * Принцип работы batch:
     * 1. conn.setAutoCommit(false) — отключаем авто-коммит, начинаем транзакцию
     * 2. ps.addBatch() — добавляем строку в "пакет" (в память, не в БД!)
     * 3. ps.executeBatch() — отправляем весь пакет в БД одним ударом
     * 4. conn.commit() — подтверждаем транзакцию
     * 5. conn.rollback() в catch — если что-то пошло не так, откатываем всё
     *
     * @return количество вставленных строк
     */
    public int batchInsert(List<Courier> couriers) throws SQLException {
        String sql = "INSERT INTO restourant.couriers " +
                     "(courier_name, work_area, transport) VALUES (?, ?, ?)";

        try (Connection conn = ConnectionManager.getConnection()) {
            conn.setAutoCommit(false); // ← вся вставка — одна транзакция

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                for (Courier courier : couriers) {
                    ps.setString(1, courier.getName());
                    ps.setString(2, courier.getWorkArea());
                    ps.setString(3, courier.getTransport());
                    ps.addBatch(); // ← в пакет! (НЕ выполняем сразу)
                }

                int[] results = ps.executeBatch(); // ← один запрос для всех строк
                conn.commit();                      // ← подтверждаем

                // Суммируем результаты (каждый элемент = кол-во вставленных строк)
                int total = 0;
                for (int r : results) total += r;
                return total;

            } catch (SQLException e) {
                conn.rollback(); // ← ошибка — откатываем всё
                throw e;
            }
        }
    }

    // ─── READ ─────────────────────────────────────────────────────────────────

    public List<Courier> findAll() throws SQLException {
        String sql = "SELECT courier_id, courier_name, work_area, transport " +
                     "FROM restourant.couriers ORDER BY courier_id";
        List<Courier> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt  = conn.createStatement();
             ResultSet rs    = stmt.executeQuery(sql)) {

            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    public Optional<Courier> findById(int id) throws SQLException {
        String sql = "SELECT courier_id, courier_name, work_area, transport " +
                     "FROM restourant.couriers WHERE courier_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    // ─── UPDATE ───────────────────────────────────────────────────────────────

    public boolean update(Courier courier) throws SQLException {
        String sql = "UPDATE restourant.couriers " +
                     "SET courier_name = ?, work_area = ?, transport = ? " +
                     "WHERE courier_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, courier.getName());
            ps.setString(2, courier.getWorkArea());
            ps.setString(3, courier.getTransport());
            ps.setInt(4, courier.getId());

            return ps.executeUpdate() > 0;
        }
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM restourant.couriers WHERE courier_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ─── МАППИНГ ──────────────────────────────────────────────────────────────

    private Courier mapRow(ResultSet rs) throws SQLException {
        return new Courier(
            rs.getInt("courier_id"),
            rs.getString("courier_name"),
            rs.getString("work_area"),
            rs.getString("transport")
        );
    }
}
