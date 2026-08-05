package com.ecommerce.cartservice.services;

import com.ecommerce.cartservice.dtos.CartItemRequestDTO;
import com.ecommerce.cartservice.dtos.CartResponseDTO;

public interface ICartService {

    CartResponseDTO getCart(String userId);

    CartResponseDTO addItemToCart(String userId, CartItemRequestDTO itemRequest);

    CartResponseDTO updateItemQuantity(String userId, Long productId, Integer quantity);

    CartResponseDTO removeItemFromCart(String userId, Long productId);

    void clearCart(String userId);
}