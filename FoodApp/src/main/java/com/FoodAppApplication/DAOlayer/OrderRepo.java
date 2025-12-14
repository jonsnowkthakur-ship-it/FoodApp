package com.FoodAppApplication.DAOlayer;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

@Repository
public class OrderRepo {
	 private final JdbcTemplate jdbc;
	    public OrderRepo(JdbcTemplate jdbc){ this.jdbc = jdbc; }

	    public Long createOrder(Long userId, double total){
	        String sql = "INSERT INTO orders (user_id, total_price, status) VALUES (?, ?, ?)";
	        KeyHolder kh = new GeneratedKeyHolder();
	        jdbc.update(conn -> {
	            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
	            ps.setLong(1, userId);
	            ps.setDouble(2, total);
	            ps.setString(3, "CREATED");
	            return ps;
	        }, kh);
	        return kh.getKey().longValue();
	    }

	    public int addOrderItem(Long orderId, Long foodItemId, int qty, double priceAtOrder){
	        String sql = "INSERT INTO order_items (order_id, food_item_id, quantity, price_at_order) VALUES (?, ?, ?, ?)";
	        return jdbc.update(sql, orderId, foodItemId, qty, priceAtOrder);
	    }

	    public List<Map<String,Object>> getOrdersForUser(Long userId){
	        String sql = "SELECT id, order_time, total_price, status FROM orders WHERE user_id = ? ORDER BY order_time DESC";
	        return jdbc.queryForList(sql, userId);
	    }

	    public int updateOrderStatus(Long orderId, String status){
	        String sql = "UPDATE orders SET status = ? WHERE id = ?";
	        return jdbc.update(sql, status, orderId);
	    }

	    public Map<String,Object> getOrderById(Long id){
	        return jdbc.queryForMap("SELECT id, user_id, order_time, total_price, status FROM orders WHERE id = ?", id);
	    }

	    public List<Map<String,Object>> getOrderItems(Long orderId) {
	        String sql = "SELECT oi.id, oi.food_item_id, fi.name, oi.quantity, oi.price_at_order " +
	                "FROM order_items oi JOIN food_items fi ON fi.id = oi.food_item_id WHERE oi.order_id = ?";
	        return jdbc.queryForList(sql, orderId);
	    }
}
