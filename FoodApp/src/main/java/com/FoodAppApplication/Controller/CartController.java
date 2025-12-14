package com.FoodAppApplication.Controller;

import com.FoodAppApplication.DAOlayer.CartRepo;
import com.FoodAppApplication.DAOlayer.UserRepo;
import com.FoodAppApplication.Model.CartDTO;
import com.FoodAppApplication.Model.User;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartRepo cartRepo;
    private final UserRepo userRepo;

    public CartController(CartRepo cartRepo, UserRepo userRepo) {
        this.cartRepo = cartRepo;
        this.userRepo = userRepo;
    }

    @PostMapping
    public ResponseEntity<?> addToCart(@Valid @RequestBody CartDTO dto,
                                       Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).body("Unauthorized");
        User user = userRepo.findByUsername(auth.getName());
        cartRepo.addOrUpdateCartItem(user.getId(), dto.foodItemId, dto.quantity);
        return ResponseEntity.ok("Added to cart");
    }

    @DeleteMapping("/{itemId}")
    public ResponseEntity<?> removeFromCart(@PathVariable Long itemId,
                                            Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).body("Unauthorized");
        cartRepo.removeCartItem(itemId); // itemId is cart_items.id
        return ResponseEntity.ok("Removed");
    }

    @GetMapping
    public ResponseEntity<?> viewCart(Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).body("Unauthorized");
        User user = userRepo.findByUsername(auth.getName());
        return ResponseEntity.ok(cartRepo.getCartForUser(user.getId()));
    }
}
