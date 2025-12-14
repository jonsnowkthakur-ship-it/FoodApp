package com.FoodAppApplication.Controller;

import com.FoodAppApplication.DAOlayer.UserRepo;
import com.FoodAppApplication.Model.AuthRequest;
import com.FoodAppApplication.Model.AuthResponse;
import com.FoodAppApplication.Model.User;
import com.FoodAppApplication.Service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserRepo userRepo;

    public AuthController(AuthService authService, UserRepo userRepo) {
        this.authService = authService;
        this.userRepo = userRepo;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody AuthRequest req) {
        var created = authService.signup(req.username, req.password, "USER");
        if (created.isEmpty()) {
            return ResponseEntity.badRequest().body("Username already taken");
        }
        return ResponseEntity.ok("User created");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthRequest req) {
        try {
            String token = authService.login(req.username, req.password);
            return ResponseEntity.ok(new AuthResponse(token));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(e.getMessage());
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(Authentication auth) {
        if (auth == null) {
            return ResponseEntity.status(401).body("Not authenticated");
        }
        User u = userRepo.findByUsername(auth.getName());
        if (u == null) {
            return ResponseEntity.badRequest().body("User not found");
        }
        authService.logout(u.getId());
        return ResponseEntity.ok("Logged out");
    }
}
