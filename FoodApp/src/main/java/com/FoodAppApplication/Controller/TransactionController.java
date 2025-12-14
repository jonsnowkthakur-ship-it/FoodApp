package com.FoodAppApplication.Controller;

import com.FoodAppApplication.DAOlayer.TransactionRepo;
import com.FoodAppApplication.DAOlayer.UserRepo;
import com.FoodAppApplication.Model.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transaction")
public class TransactionController {

    private final TransactionRepo txRepo;
    private final UserRepo userRepo;

    public TransactionController(TransactionRepo txRepo, UserRepo userRepo) {
        this.txRepo = txRepo;
        this.userRepo = userRepo;
    }

    @GetMapping("/history")
    public ResponseEntity<?> history(Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).body("Unauthorized");
        User user = userRepo.findByUsername(auth.getName());
        return ResponseEntity.ok(txRepo.getTransactionsForUser(user.getId()));
    }
}
