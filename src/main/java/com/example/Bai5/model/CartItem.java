package com.example.Bai5.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {
    private Long productId;
    private String productName;
    private Long price;
    private String image;
    private Integer quantity;
    private Long categoryId;
    private String categoryName;

    public Long getTotalPrice() {
        return price * quantity;
    }
}
