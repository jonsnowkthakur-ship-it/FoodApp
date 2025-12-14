package com.FoodAppApplication.Config;
import com.FoodAppApplication.DAOlayer.UserRepo;
import com.FoodAppApplication.Util.JwtUtil;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter{	
	 private final JwtUtil jwtUtil;
	    private final UserRepo userRepo;

	    public JwtFilter(JwtUtil jwtUtil, UserRepo userRepo) {
	        this.jwtUtil = jwtUtil;
	        this.userRepo = userRepo;
	    }
	    	
	    @Override
	    protected void doFilterInternal(HttpServletRequest req,
	                                    HttpServletResponse res,
	                                    FilterChain chain) throws ServletException, IOException {
	        String header = req.getHeader("Authorization");
	        if (header != null && header.startsWith("Bearer ")) {
	            String token = header.substring(7);
	            
	            // Check if token is expired first
	            if (jwtUtil.isExpired(token)) {
	                chain.doFilter(req, res);
	                return;
	            }
	            
	            Long userId = jwtUtil.getUserId(token);
	            String jti = jwtUtil.getJti(token);
	            if (userId != null && jti != null) {
	                var userOpt = userRepo.findByIdOptional(userId);
	                if (userOpt.isPresent()) {
	                    var user = userOpt.get();
	                    String dbJti = user.getCurrentJti();
	                    if (dbJti != null && dbJti.equals(jti)) {
	                        // Token valid & matches stored jti -> set Authentication with role
	                        var auth = new UsernamePasswordAuthenticationToken(
	                                user.getUsername(),
	                                null,
	                                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole()))
	                        );
	                        SecurityContextHolder.getContext().setAuthentication(auth);
	                    }
	                }
	            }
	        }
	        chain.doFilter(req, res);
	    }
}
