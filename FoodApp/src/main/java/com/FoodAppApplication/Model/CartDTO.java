package com.FoodAppApplication.Model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class CartDTO {
	 @NotNull public Long foodItemId;
	 @NotNull @Positive public Integer quantity;
}
