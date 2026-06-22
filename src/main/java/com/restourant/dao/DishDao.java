package com.restourant.dao;

import com.restourant.db.ConnectionManager;
import com.restourant.model.Dish;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO для таблицы restourant.dishes.
 */
public class DishDao {

    // ─── CREATE ──────────────────────────────────────────────────────────────

    public int insert(Dish dish) throws SQLException {
        String sql = "INSERT INTO restourant.dishes (dish_name, weight, calories, price) " +
                     "VALUES (?, ?, ?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, dish.getName());
            ps.setBigDecimal(2, dish.getWeight());
            ps.setInt(3, dish.getCalories());
            ps.setBigDecimal(4, dish.getPrice());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    dish.setId(id);
                    return id;
                }
            }
            throw new SQLException("id блюда не получен");
        }
    }

    // ─── READ ─────────────────────────────────────────────────────────────────

    public List<Dish> findAll() throws SQLException {
        String sql = "SELECT dish_id, dish_name, weight, calories, price " +
                     "FROM restourant.dishes ORDER BY dish_id";
        List<Dish> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt  = conn.createStatement();
             ResultSet rs    = stmt.executeQuery(sql)) {

            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    public Optional<Dish> findById(int id) throws SQLException {
        String sql = "SELECT dish_id, dish_name, weight, calories, price " +
                     "FROM restourant.dishes WHERE dish_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    // ─── UPDATE ───────────────────────────────────────────────────────────────

    public boolean update(Dish dish) throws SQLException {
        String sql = "UPDATE restourant.dishes " +
                     "SET dish_name = ?, weight = ?, calories = ?, price = ? " +
                     "WHERE dish_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, dish.getName());
            ps.setBigDecimal(2, dish.getWeight());
            ps.setInt(3, dish.getCalories());
            ps.setBigDecimal(4, dish.getPrice());
            ps.setInt(5, dish.getId());

            return ps.executeUpdate() > 0;
        }
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM restourant.dishes WHERE dish_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ─── МАППИНГ ──────────────────────────────────────────────────────────────

    private Dish mapRow(ResultSet rs) throws SQLException {
        return new Dish(
            rs.getInt("dish_id"),
            rs.getString("dish_name"),
            rs.getBigDecimal("weight"),
            rs.getInt("calories"),
            rs.getBigDecimal("price")
        );
    }
}
