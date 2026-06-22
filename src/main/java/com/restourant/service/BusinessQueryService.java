package com.restourant.service;

import com.restourant.db.ConnectionManager;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BusinessQueryService {
    // 1.4 средний чек по ресторанам
    public void printAverageCheckByRestaurant() throws SQLException {
        String sql = """
        SELECT
            r.restourant_name                       AS ресторан,
            COUNT(DISTINCT o.order_id)              AS заказов,
            COUNT(dio.dish_id)                      AS блюд_продано,
            ROUND(AVG(d.price), 2)                  AS средний_чек
        FROM restourant.restourants r
        LEFT JOIN restourant.orders o
            ON o.restourant_id = r.restourant_id
        LEFT JOIN restourant.dishes_in_order dio
            ON dio.order_id = o.order_id
        LEFT JOIN restourant.dishes d
            ON d.dish_id = dio.dish_id
        GROUP BY r.restourant_id, r.restourant_name
        ORDER BY средний_чек DESC NULLS LAST
        """;

        System.out.println("\n1.4: Средний чек по ресторанам\n");

        // Заголовок таблицы
        System.out.printf("%-20s | %-10s | %-12s | %-12s%n",
                "Ресторан", "Заказов", "Блюд продано", "Средний чек");
        System.out.println("----------------------------------------------------------------");

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt  = conn.createStatement();
             ResultSet rs    = stmt.executeQuery(sql)) {

            while (rs.next()) {
                BigDecimal avg = rs.getBigDecimal("средний_чек");
                System.out.printf("%-20s | %10d | %12d | %12s₽%n",
                        rs.getString("ресторан"),
                        rs.getInt("заказов"),
                        rs.getInt("блюд_продано"),
                        avg != null ? avg.toPlainString() : "нет данных"
                );
            }
        }
    }

    // 1.5
    public int placeOrderWithDishes(int clientId, Integer courierId,
                                    int restaurantId, List<Integer> dishIds)
            throws SQLException {

        String checkDishSql  = "SELECT COUNT(*) FROM restourant.dishes WHERE dish_id = ?";

        String insertOrderSql = """
            INSERT INTO restourant.orders
                (client_id, courier_id, restourant_id, status)
            VALUES (?, ?, ?, 'Принят')
            """;
        String insertDishSql = """
            INSERT INTO restourant.dishes_in_order (dish_id, order_id)
            VALUES (?, ?)
            """;

        try (Connection conn = ConnectionManager.getConnection()) {
            conn.setAutoCommit(false);

            try {
                for (int dishId : dishIds) {
                    try (PreparedStatement ps = conn.prepareStatement(checkDishSql)) {
                        ps.setInt(1, dishId);
                        try (ResultSet rs = ps.executeQuery()) {
                            rs.next();
                            if (rs.getInt(1) == 0) {
                                conn.rollback();
                                throw new SQLException(
                                    "Блюдо с id = " + dishId + " не существует! " +
                                    "Весь заказ отменён");
                            }
                        }
                    }
                }

                int orderId;
                try (PreparedStatement ps = conn.prepareStatement(
                        insertOrderSql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, clientId);
                    if (courierId != null) {
                        ps.setInt(2, courierId);
                    } else {
                        ps.setNull(2, Types.INTEGER);
                    }
                    ps.setInt(3, restaurantId);
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("id заказа не получен");
                        orderId = keys.getInt(1);
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(insertDishSql)) {
                    for (int dishId : dishIds) {
                        ps.setInt(1, dishId);
                        ps.setInt(2, orderId);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                conn.commit();
                System.out.println("Заказ #" + orderId +
                                   " создан с блюдами: " + dishIds);
                return orderId;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
