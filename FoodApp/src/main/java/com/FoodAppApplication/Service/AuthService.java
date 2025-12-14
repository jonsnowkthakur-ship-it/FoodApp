package com.FoodAppApplication.Service;

import java.util.Optional;
import org.springframework.stereotype.Service;
import com.FoodAppApplication.DAOlayer.UserRepo;
import com.FoodAppApplication.Model.User;
import com.FoodAppApplication.Util.JwtUtil;
import com.FoodAppApplication.Util.PasswordUtil;

@Service
public class AuthService {
	 private final UserRepo userRepo;
	 private final JwtUtil jwtUtil;
	  

	    public AuthService(UserRepo userRepo, JwtUtil jwtUtil) {
	        this.userRepo = userRepo;
	        this.jwtUtil = jwtUtil;
	     
	    }
	    
	    // ---------------- SIGNUP ------------------

	    public Optional<User> signup(String username, String password, String role) {
	        if (userRepo.findByUsername(username) != null)
	            return Optional.empty();
	        
	        User u = new User();
	        u.setUsername(username);
	        u.setPassword_hash(PasswordUtil.hashPassword(password));  // USING UTIL CLASS
	        u.setRole(role);
	        userRepo.save(u);
	        
	        return Optional.ofNullable(userRepo.findByUsername(username));
	    }
	    // ---------------- LOGIN -------------------
	    public String login(String username, String password) throws Exception {
	        var u = userRepo.findByUsername(username);
	        if (u == null)
	            throw new Exception("Invalid credentials");
	        
	        // Compare plain password with BCrypt hash
	        if (!PasswordUtil.matchPassword(password, u.getPassword_hash()))
	            throw new Exception("Invalid credentials");

	        
	        // Generate JWT token
	        String token = jwtUtil.generateToken(u.getId(), u.getUsername(), u.getRole());
	        String jti = jwtUtil.getJti(token);
	        
	        // Store JTI for single-session restriction
	        userRepo.updateCurrentJti(u.getId(), jti);
	        
	        return token;
	    }

	    // ---------------- LOGOUT -------------------

	    public void logout(Long userId) {
	        userRepo.updateCurrentJti(userId, null);
	    }
}