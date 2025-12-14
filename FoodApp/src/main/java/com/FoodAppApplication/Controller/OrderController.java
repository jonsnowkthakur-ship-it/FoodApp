package com.FoodAppApplication.Controller;

import com.FoodAppApplication.DAOlayer.CartRepo;
import com.FoodAppApplication.DAOlayer.OrderRepo;
import com.FoodAppApplication.DAOlayer.TransactionRepo;
import com.FoodAppApplication.DAOlayer.UserRepo;
import com.FoodAppApplication.Model.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    private final CartRepo cartRepo;
    private final OrderRepo orderRepo;
    private final UserRepo userRepo;
    private final TransactionRepo txRepo;

    public OrderController(CartRepo cartRepo,
                           OrderRepo orderRepo,
                           UserRepo userRepo,
                           TransactionRepo txRepo) {
        this.cartRepo = cartRepo;
        this.orderRepo = orderRepo;
        this.userRepo = userRepo;
        this.txRepo = txRepo;
    }

    private boolean isAdmin(User user) {
        return user != null && "ADMIN".equalsIgnoreCase(user.getRole());
    }

    @PostMapping
    public ResponseEntity<?> placeOrder(Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).body("Unauthorized");
        User user = userRepo.findByUsername(auth.getName());

        List<Map<String,Object>> cart = cartRepo.getCartForUser(user.getId());
        if (cart.isEmpty()) {
            return ResponseEntity.badRequest().body("Cart empty");
        }

        double total = cart.stream()
                .mapToDouble(m ->
                        ((Number) m.get("price")).doubleValue()
                        * ((Number) m.get("quantity")).intValue()
                )
                .sum();

        Long orderId = orderRepo.createOrder(user.getId(), total);

        for (var row : cart) {
            long foodId = ((Number) row.get("food_item_id")).longValue();
            int qty = ((Number) row.get("quantity")).intValue();
            double price = ((Number) row.get("price")).doubleValue();
            orderRepo.addOrderItem(orderId, foodId, qty, price);
        }

        cartRepo.clearCartForUser(user.getId());
        txRepo.createTransaction(user.getId(), orderId, total, "PENDING");

        return ResponseEntity.ok(Map.of("orderId", orderId, "total", total));
    }

    @GetMapping("/history")
    public ResponseEntity<?> history(Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).body("Unauthorized");
        User user = userRepo.findByUsername(auth.getName());
        return ResponseEntity.ok(orderRepo.getOrdersForUser(user.getId()));
    }

    // ADMIN ONLY
    @PutMapping("/{orderId}")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long orderId,
                                               @RequestBody Map<String,Object> body,
                                               Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).body("Unauthorized");
        User user = userRepo.findByUsername(auth.getName());
        if (!isAdmin(user)) return ResponseEntity.status(403).body("Forbidden");

        String status = (String) body.get("status");
        if (status == null) {
            return ResponseEntity.badRequest().body("Missing status");
        }

        int updated = orderRepo.updateOrderStatus(orderId, status);
        if (updated == 0) return ResponseEntity.notFound().build();
        return ResponseEntity.ok("Updated");
    }
}
