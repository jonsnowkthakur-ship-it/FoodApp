package com.FoodAppApplication.DAOlayer;


import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;

@Repository
public class TransactionRepo {
	 private final JdbcTemplate jdbc;
	    public TransactionRepo(JdbcTemplate jdbc){ this.jdbc = jdbc; }

	    public int createTransaction(Long userId, Long orderId, double amount, String status){
	        String sql = "INSERT INTO transactions (user_id, order_id, amount, status) VALUES (?, ?, ?, ?)";
	        return jdbc.update(sql, userId, orderId, amount, status);
	    }

	    public List<Map<String,Object>> getTransactionsForUser(Long userId){
	        String sql = "SELECT id, order_id, amount, transaction_time, status FROM transactions WHERE user_id = ? ORDER BY transaction_time DESC";
	        return jdbc.queryForList(sql, userId);
	    }
}
