package com.FoodAppApplication.Model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class FoodDTO {
	public Long id;
    @NotBlank public String name;
    public String description;
    @NotNull @Positive public Double price;
}
