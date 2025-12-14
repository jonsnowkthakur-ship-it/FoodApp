package com.FoodAppApplication.DAOlayer;


import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.FoodAppApplication.Model.User;

import org.springframework.dao.EmptyResultDataAccessException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

@Repository
public class UserRepo {
	 private final JdbcTemplate jdbc;
	    public UserRepo(JdbcTemplate jdbc) { this.jdbc = jdbc; }

	    public int save(User u) {
	        String sql = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, ?)";
	        return jdbc.update(sql, u.getUsername(), u.getPassword_hash(), u.getRole());
	    }

	    public Optional<User> findByIdOptional(Long id) {
	        try {
	            String sql = "SELECT id, username, password_hash, role, current_jti FROM users WHERE id = ?";
	            return Optional.of(jdbc.queryForObject(sql, (rs, rn) -> mapRow(rs), id));
	        } catch (EmptyResultDataAccessException ex) {
	            return Optional.empty();
	        }
	    }

	    public User findByUsername(String username) {
	        try {
	            String sql = "SELECT id, username, password_hash, role, current_jti FROM users WHERE username = ?";
	            return jdbc.queryForObject(sql, (rs, rn) -> mapRow(rs), username);
	        } catch (EmptyResultDataAccessException ex) {
	            return null;
	        }
	    }

	    private User mapRow(ResultSet rs) throws SQLException {
	        User u = new User();
	        u.setId(rs.getLong("id"));
	        u.setUsername(rs.getString("username"));
	        u.setPassword_hash(rs.getString("password_hash"));
	        u.setRole(rs.getString("role"));
	        u.setCurrentJti(rs.getString("current_jti"));
	        return u;
	    }

	    public int updateCurrentJti(Long userId, String jti) {
	        String sql = "UPDATE users SET current_jti = ? WHERE id = ?";
	        return jdbc.update(sql, jti, userId);
	    }
}