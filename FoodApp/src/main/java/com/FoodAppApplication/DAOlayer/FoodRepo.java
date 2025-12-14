package com.FoodAppApplication.DAOlayer;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
@Repository
public class FoodRepo {
	    private final JdbcTemplate jdbc;
	    public FoodRepo(JdbcTemplate jdbc) { this.jdbc = jdbc; }

	    public Long createFood(String name, String desc, double price, Long createdBy) {
	        String sql = "INSERT INTO food_items (name, description, price, created_by) VALUES (?, ?, ?, ?)";
	        KeyHolder keyHolder = new GeneratedKeyHolder();
	        jdbc.update(conn -> {
	            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
	            ps.setString(1, name);
	            ps.setString(2, desc);
	            ps.setDouble(3, price);
	            if (createdBy == null) ps.setNull(4, java.sql.Types.BIGINT);
	            else ps.setLong(4, createdBy);
	            return ps;
	        }, keyHolder);
	        return keyHolder.getKey().longValue();
	    }

	    public int updateFood(Long id, String name, String desc, double price) {
	        String sql = "UPDATE food_items SET name = ?, description = ?, price = ? WHERE id = ?";
	        return jdbc.update(sql, name, desc, price, id);
	    }

	    public int deleteFood(Long id) {
	        String sql = "DELETE FROM food_items WHERE id = ?";
	        return jdbc.update(sql, id);
	    }

	    public List<Map<String,Object>> listAll() {
	        String sql = "SELECT id, name, description, price, created_by FROM food_items";
	        return jdbc.queryForList(sql);
	    }

	    public Map<String,Object> findById(Long id) {
	        String sql = "SELECT id, name, description, price, created_by FROM food_items WHERE id = ?";
	        return jdbc.queryForMap(sql, id);
	    }
	}
