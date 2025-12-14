package com.FoodAppApplication.DAOlayer;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CartRepo {

    private final JdbcTemplate jdbc;

    public CartRepo(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public int addOrUpdateCartItem(Long userId, Long foodItemId, int qty) {
        String select = "SELECT id, quantity FROM cart_items WHERE user_id = ? AND food_item_id = ?";
        var rows = jdbc.queryForList(select, userId, foodItemId);  // ← MUST be both params

        if (rows.isEmpty()) {
            String insert = "INSERT INTO cart_items (user_id, food_item_id, quantity) VALUES (?,?,?)";
            return jdbc.update(insert, userId, foodItemId, qty);
        } else {
            int current = ((Number) rows.get(0).get("quantity")).intValue();
            Long id = ((Number) rows.get(0).get("id")).longValue();
            String update = "UPDATE cart_items SET quantity = ? WHERE id = ?";
            return jdbc.update(update, current + qty, id);
        }
    }

    public List<Map<String,Object>> getCartForUser(Long userId) {
        String sql = "SELECT ci.id, ci.food_item_id, fi.name, fi.price, ci.quantity " +
                     "FROM cart_items ci JOIN food_items fi ON fi.id = ci.food_item_id " +
                     "WHERE ci.user_id = ?";
        return jdbc.queryForList(sql, userId);
    }

    public int removeCartItem(Long id) {
        String sql = "DELETE FROM cart_items WHERE id = ?";
        return jdbc.update(sql, id);
    }

    public int clearCartForUser(Long userId) {
        String sql = "DELETE FROM cart_items WHERE user_id = ?";
        return jdbc.update(sql, userId);
    }
}
