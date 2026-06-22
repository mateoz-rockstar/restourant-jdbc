package com.restourant.dao;

import com.restourant.db.ConnectionManager;
import com.restourant.model.Client;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO для таблицы restourant.client.
 *
 * Задание 1.2: метод findByAddress(String address) — аналог findByEmail из PDF,
 * но адаптирован под твою схему (у клиентов нет email, есть адрес).
 */
public class ClientDao {

    // ─── CREATE ──────────────────────────────────────────────────────────────

    public int insert(Client client) throws SQLException {
        String sql = "INSERT INTO restourant.client (full_name, client_address) VALUES (?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, client.getFullName());
            ps.setString(2, client.getAddress());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    client.setId(id);
                    return id;
                }
            }
            throw new SQLException("id клиента не получен");
        }
    }

    // ─── READ: все ───────────────────────────────────────────────────────────

    public List<Client> findAll() throws SQLException {
        String sql = "SELECT client_id, full_name, client_address " +
                     "FROM restourant.client ORDER BY client_id";
        List<Client> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt  = conn.createStatement();
             ResultSet rs    = stmt.executeQuery(sql)) {

            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    // ─── READ: по id ─────────────────────────────────────────────────────────

    public Optional<Client> findById(int id) throws SQLException {
        String sql = "SELECT client_id, full_name, client_address " +
                     "FROM restourant.client WHERE client_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    // ─── ЗАДАНИЕ 1.2: поиск по адресу ────────────────────────────────────────
    /**
     * Находит клиента по адресу доставки.
     *
     * Почему PreparedStatement с ?, а не конкатенация строк?
     *
     * ОПАСНО (SQL-injection):
     *   "SELECT ... WHERE client_address = '" + address + "'"
     *   Если address = "' OR '1'='1" — злоумышленник получит всех клиентов!
     *
     * БЕЗОПАСНО (PreparedStatement):
     *   ps.setString(1, address) — драйвер экранирует строку,
     *   она будет воспринята буквально, а не как SQL-код.
     */
    public Optional<Client> findByAddress(String address) throws SQLException {
        // ? — плейсхолдер, значение подставляется безопасно через setString
        String sql = "SELECT client_id, full_name, client_address " +
                     "FROM restourant.client WHERE client_address = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, address); // подставляем адрес вместо ?

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    // ─── UPDATE ───────────────────────────────────────────────────────────────

    public boolean update(Client client) throws SQLException {
        String sql = "UPDATE restourant.client " +
                     "SET full_name = ?, client_address = ? WHERE client_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, client.getFullName());
            ps.setString(2, client.getAddress());
            ps.setInt(3, client.getId());

            return ps.executeUpdate() > 0;
        }
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM restourant.client WHERE client_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ─── МАППИНГ ──────────────────────────────────────────────────────────────

    private Client mapRow(ResultSet rs) throws SQLException {
        return new Client(
            rs.getInt("client_id"),
            rs.getString("full_name"),
            rs.getString("client_address")
        );
    }
}
