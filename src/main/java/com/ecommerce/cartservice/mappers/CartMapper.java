package com.ecommerce.cartservice.mappers;

import com.ecommerce.cartservice.dtos.CartItemRequestDTO;
import com.ecommerce.cartservice.dtos.CartItemResponseDTO;
import com.ecommerce.cartservice.dtos.CartResponseDTO;
import com.ecommerce.cartservice.dtos.ProductResponseDTO;
import com.ecommerce.cartservice.models.Cart;
import com.ecommerce.cartservice.models.CartItems;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
public class CartMapper {
    public CartResponseDTO toResponseDTO(Cart cart) {
        if (cart == null) {
            return null;
        }
        List<CartItemResponseDTO> itemDTOs = (cart.getItems() == null) ? new ArrayList<>() :
                cart.getItems().stream()
                        .map(this::toItemResponseDTO)
                        .toList();
        return CartResponseDTO.builder()
                .userId(cart.getUserId())
                .items(itemDTOs)
                .totalAmount(cart.getTotalAmount())
                .build();
    }
    public CartItemResponseDTO toItemResponseDTO(CartItems item) {
        if (item == null) {
            return null;
        }
        return CartItemResponseDTO.builder()
                .productId(item.getProductId())
                .title(item.getTitle())
                .unitPrice(item.getUnitPrice())
                .quantity(item.getQuantity())
                .subTotal(item.getSubTotal())
                .build();
    }
    public CartItems toItem(ProductResponseDTO product, Integer quantity) {
        if (product == null || quantity == null) {
            return null;
        }

        CartItems item = CartItems.builder()
                .productId(product.getId())
                .title(product.getTitle())
                .unitPrice(product.getPrice())
                .quantity(quantity)
                .build();

        item.calculateSubTotal();
        return item;
    }
    public CartItems toEntity(ProductResponseDTO product, CartItemRequestDTO requestDTO) {
        if (product == null || requestDTO == null) {
            return null;
        }

        CartItems item = CartItems.builder()
                .productId(product.getId())
                .title(product.getTitle())
                .unitPrice(product.getPrice())
                .quantity(requestDTO.getQuantity())
                .build();

        item.calculateSubTotal();
        return item;
    }
}