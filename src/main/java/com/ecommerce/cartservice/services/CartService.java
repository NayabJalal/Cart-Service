package com.ecommerce.cartservice.services;

import com.ecommerce.cartservice.clients.ProductClient;
import com.ecommerce.cartservice.dtos.CartItemRequestDTO;
import com.ecommerce.cartservice.dtos.CartResponseDTO;
import com.ecommerce.cartservice.dtos.ProductResponseDTO;
import com.ecommerce.cartservice.exceptions.CartItemNotFoundException;
import com.ecommerce.cartservice.exceptions.CartNotFoundException;
import com.ecommerce.cartservice.mappers.CartMapper;
import com.ecommerce.cartservice.models.Cart;
import com.ecommerce.cartservice.models.CartItems;
import com.ecommerce.cartservice.repositories.CartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService implements ICartService {

    private final CartRepository cartRepository;
    private final CartMapper cartMapper;
    private final ProductClient productClient;

    @Override
    public CartResponseDTO getCart(String userId) {
        Cart cart = getOrCreateCart(userId);
        return cartMapper.toResponseDTO(cart);
    }

    @Override
    public CartResponseDTO addItemToCart(String userId, CartItemRequestDTO itemRequest) {
        // 1. Fetch official details securely from product-service
        ProductResponseDTO product = productClient.getProductById(itemRequest.getProductId());

        Cart cart = getOrCreateCart(userId);
        Optional<CartItems> existingItem = findCartItem(cart, itemRequest.getProductId());

        if (existingItem.isPresent()) {
            CartItems item = existingItem.get();
            item.setQuantity(item.getQuantity() + itemRequest.getQuantity());
            item.setUnitPrice(product.getPrice()); // Always sync latest price
            item.calculateSubTotal();
        } else {
            CartItems newItem = cartMapper.toItem(product, itemRequest.getQuantity());
            cart.getItems().add(newItem);
        }

        return saveAndMap(cart);
    }

    @Override
    public CartResponseDTO updateItemQuantity(String userId, Long productId, Integer quantity) {
        Cart cart = getCartOrThrow(userId);

        CartItems item = findCartItem(cart, productId)
                .orElseThrow(() -> new CartItemNotFoundException("Product not found in cart with ID: " + productId));

        // Sync price during quantity update
        ProductResponseDTO product = productClient.getProductById(productId);
        item.setUnitPrice(product.getPrice());
        item.setQuantity(quantity);
        item.calculateSubTotal();

        return saveAndMap(cart);
    }

    @Override
    public CartResponseDTO removeItemFromCart(String userId, Long productId) {
        Cart cart = getCartOrThrow(userId);

        boolean removed = cart.getItems().removeIf(item -> item.getProductId().equals(productId));

        if (!removed) {
            throw new CartItemNotFoundException("Product not found in cart with ID: " + productId);
        }

        return saveAndMap(cart);
    }

    @Override
    public void clearCart(String userId) {
        Cart cart = getCartOrThrow(userId);

        cart.getItems().clear();
        cart.recalculateTotalAmount();

        cartRepository.save(cart);
    }

    // ---------------- PRIVATE HELPER METHODS ----------------

    private Cart getOrCreateCart(String userId) {
        return cartRepository.findById(userId)
                .orElseGet(() -> new Cart(userId));
    }

    private Cart getCartOrThrow(String userId) {
        return cartRepository.findById(userId)
                .orElseThrow(() -> new CartNotFoundException("Cart not found for user: " + userId));
    }

    private Optional<CartItems> findCartItem(Cart cart, Long productId) {
        return cart.getItems().stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst();
    }

    private CartResponseDTO saveAndMap(Cart cart) {
        cart.recalculateTotalAmount();
        Cart savedCart = cartRepository.save(cart);
        return cartMapper.toResponseDTO(savedCart);
    }
}