package com.ecommerce.cartservice.mappers;

import com.ecommerce.cartservice.dtos.CartItemRequestDTO;
import com.ecommerce.cartservice.dtos.CartItemResponseDTO;
import com.ecommerce.cartservice.dtos.CartResponseDTO;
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
    public CartItems toEntity(CartItemRequestDTO requestDTO) {
        if (requestDTO == null) {
            return null;
        }
        CartItems item = CartItems.builder()
                .productId(requestDTO.getProductId())
                .title(requestDTO.getTitle())
                .unitPrice(requestDTO.getUnitPrice())
                .quantity(requestDTO.getQuantity())
                .build();
        item.calculateSubTotal();
        return item;
    }
}