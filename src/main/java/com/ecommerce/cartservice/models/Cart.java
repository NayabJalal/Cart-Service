package com.ecommerce.cartservice.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@RedisHash("Cart")
public class Cart implements Serializable {
    @Id
    private String userId;

    @Builder.Default
    private List<CartItems> items = new ArrayList<>();

    @Builder.Default
    private Double totalAmount = 0.0;

    @TimeToLive
    @Builder.Default
    private Long timeout = 604800L; // 7 days in seconds

    public Cart(String userId) {
        this.userId = userId;
        this.items = new ArrayList<>();
        this.totalAmount = 0.0;
        this.timeout = 604800L;
    }

    public void recalculateTotalAmount() {
        if (this.items == null) {
            this.items = new ArrayList<>();
        }

        this.totalAmount = this.items.stream()
                .mapToDouble(item -> {
                    item.calculateSubTotal();
                    return item.getSubTotal() != null ? item.getSubTotal() : 0.0;
                })
                .sum();
    }
}
