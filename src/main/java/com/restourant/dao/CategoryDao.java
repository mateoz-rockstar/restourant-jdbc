package com.restourant.dao;

import com.restourant.db.ConnectionManager;
import com.restourant.model.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO (Data Access Object) — весь SQL для таблицы restourant.categories здесь.
 * Бизнес-логика (Main, сервисы) не знает про SQL — она работает только с DAO.
 *
 * Задание 1.1: выполняем полный цикл CRUD через этот класс.
 */
public class CategoryDao {

    // ─── CREATE ──────────────────────────────────────────────────────────────
    /**
     * Вставляет новую категорию в БД и заполняет category.id сгенерированным значением.
     *
     * Ключевой момент: Statement.RETURN_GENERATED_KEYS говорит драйверу
     * вернуть автосгенерированный id после INSERT.
     */
    public int insert(Category category) throws SQLException {
        String sql = "INSERT INTO restourant.categories (category_name) VALUES (?)";

        // try-with-resources: conn и ps закроются автоматически
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) { // ← флаг для получения id

            ps.setString(1, category.getName()); // подставляем ? = название
            ps.executeUpdate();                   // выполняем INSERT

            // Читаем сгенерированный id
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    category.setId(id); // обновляем объект
                    return id;
                }
            }
            throw new SQLException("INSERT выполнен, но id не вернулся");
        }
    }

    // ─── READ: все записи ────────────────────────────────────────────────────
    /**
     * Возвращает все категории отсортированные по id.
     * Используем Statement (не PreparedStatement) — нет пользовательских данных.
     */
    public List<Category> findAll() throws SQLException {
        String sql = "SELECT category_id, category_name " +
                     "FROM restourant.categories ORDER BY category_id";
        List<Category> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt  = conn.createStatement();
             ResultSet rs    = stmt.executeQuery(sql)) {

            while (rs.next()) {
                result.add(mapRow(rs)); // строка ResultSet → объект Category
            }
        }
        return result;
    }

    // ─── READ: по id ─────────────────────────────────────────────────────────
    /**
     * Optional<Category> — либо категория найдена, либо пусто.
     * Намного лучше чем возвращать null.
     */
    public Optional<Category> findById(int id) throws SQLException {
        String sql = "SELECT category_id, category_name " +
                     "FROM restourant.categories WHERE category_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id); // ? = id

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                    ? Optional.of(mapRow(rs))
                    : Optional.empty();
            }
        }
    }

    // ─── UPDATE ───────────────────────────────────────────────────────────────
    /**
     * Обновляет название категории.
     * executeUpdate() возвращает количество затронутых строк:
     * > 0 → обновление прошло, 0 → такого id нет.
     */
    public boolean update(Category category) throws SQLException {
        String sql = "UPDATE restourant.categories " +
                     "SET category_name = ? WHERE category_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, category.getName()); // SET category_name = ?
            ps.setInt(2, category.getId());      // WHERE category_id = ?

            return ps.executeUpdate() > 0; // true = обновлено
        }
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM restourant.categories WHERE category_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0; // true = удалено, false = не найдено
        }
    }

    // ─── МАППИНГ строки ResultSet → объект ───────────────────────────────────
    /**
     * mapRow вызывается для каждой строки ResultSet.
     * Извлекаем значения по имени столбца — безопаснее чем по индексу.
     */
    private Category mapRow(ResultSet rs) throws SQLException {
        return new Category(
            rs.getInt("category_id"),
            rs.getString("category_name")
        );
    }
}
