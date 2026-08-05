package com.ecommerce.cartservice.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartItems implements Serializable {
    private Long productId;
    private String title;
    private Double unitPrice;
    private Integer quantity;
    private Double subTotal;

    public void calculateSubTotal(){
        if (this.unitPrice != null && this.quantity != null) {
            this.subTotal = this.unitPrice * this.quantity;
        } else {
            this.subTotal = 0.0;
        }
       }
}
