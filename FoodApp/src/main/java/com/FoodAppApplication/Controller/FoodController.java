package com.FoodAppApplication.Controller;

import com.FoodAppApplication.DAOlayer.FoodRepo;
import com.FoodAppApplication.DAOlayer.UserRepo;
import com.FoodAppApplication.Model.FoodDTO;
import com.FoodAppApplication.Model.User;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class FoodController {

    private final FoodRepo foodRepo;
    private final UserRepo userRepo;

    public FoodController(FoodRepo foodRepo, UserRepo userRepo) {
        this.foodRepo = foodRepo;
        this.userRepo = userRepo;
    }

    // helper
    private boolean isAdmin(User user) {
        return user != null && "ADMIN".equalsIgnoreCase(user.getRole());
    }

    // Public / any authenticated user can view food
    @GetMapping("/food")
    public ResponseEntity<?> listFood() {
        return ResponseEntity.ok(foodRepo.listAll());
    }

    // Admin: create
    @PostMapping("/food")
    public ResponseEntity<?> createFood(@Valid @RequestBody FoodDTO dto,
                                        Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).body("Unauthorized");
        User user = userRepo.findByUsername(auth.getName());
        if (!isAdmin(user)) return ResponseEntity.status(403).body("Forbidden");

        Long id = foodRepo.createFood(dto.name, dto.description, dto.price, user.getId());
        return ResponseEntity.ok("Food created with id " + id);
    }

    // Admin: update
    @PutMapping("/food/{id}")
    public ResponseEntity<?> updateFood(@PathVariable Long id,
                                        @Valid @RequestBody FoodDTO dto,
                                        Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).body("Unauthorized");
        User user = userRepo.findByUsername(auth.getName());
        if (!isAdmin(user)) return ResponseEntity.status(403).body("Forbidden");

        int updated = foodRepo.updateFood(id, dto.name, dto.description, dto.price);
        if (updated == 0) return ResponseEntity.notFound().build();
        return ResponseEntity.ok("Updated");
    }

    // Admin: delete
    @DeleteMapping("/food/{id}")
    public ResponseEntity<?> deleteFood(@PathVariable Long id,
                                        Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).body("Unauthorized");
        User user = userRepo.findByUsername(auth.getName());
        if (!isAdmin(user)) return ResponseEntity.status(403).body("Forbidden");

        int deleted = foodRepo.deleteFood(id);
        if (deleted == 0) return ResponseEntity.notFound().build();
        return ResponseEntity.ok("Deleted");
    }
}
