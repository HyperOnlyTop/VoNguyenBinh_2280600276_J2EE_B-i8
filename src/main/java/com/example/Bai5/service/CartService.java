package com.example.Bai5.service;

import org.springframework.stereotype.Service;
import com.example.Bai5.model.CartItem;
import com.example.Bai5.model.Product;
import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CartService {

    private static final String CART_SESSION_KEY = "cart";

    /**
     * Get cart from session
     */
    public Map<Long, CartItem> getCart(HttpSession session) {
        Map<Long, CartItem> cart = (Map<Long, CartItem>) session.getAttribute(CART_SESSION_KEY);
        if (cart == null) {
            cart = new HashMap<>();
        }
        return cart;
    }

    /**
     * Add product to cart or update quantity if already exists
     */
    public void addToCart(HttpSession session, Product product, int quantity) {
        Map<Long, CartItem> cart = getCart(session);
        
        Long productId = product.getId();
        if (cart.containsKey(productId)) {
            // Product already in cart, increase quantity
            CartItem cartItem = cart.get(productId);
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
        } else {
            // New product to add to cart
            CartItem cartItem = new CartItem();
            cartItem.setProductId(product.getId());
            cartItem.setProductName(product.getName());
            cartItem.setPrice(product.getPrice());
            cartItem.setImage(product.getImage());
            cartItem.setQuantity(quantity);
            if (product.getCategory() != null) {
                cartItem.setCategoryId((long) product.getCategory().getId());
                cartItem.setCategoryName(product.getCategory().getName());
            }
            cart.put(productId, cartItem);
        }
        
        session.setAttribute(CART_SESSION_KEY, cart);
    }

    /**
     * Remove product from cart
     */
    public void removeFromCart(HttpSession session, Long productId) {
        Map<Long, CartItem> cart = getCart(session);
        cart.remove(productId);
        session.setAttribute(CART_SESSION_KEY, cart);
    }

    /**
     * Update quantity of product in cart
     */
    public void updateQuantity(HttpSession session, Long productId, int quantity) {
        Map<Long, CartItem> cart = getCart(session);
        if (cart.containsKey(productId)) {
            if (quantity <= 0) {
                cart.remove(productId);
            } else {
                cart.get(productId).setQuantity(quantity);
            }
            session.setAttribute(CART_SESSION_KEY, cart);
        }
    }

    /**
     * Get all items in cart as list
     */
    public List<CartItem> getCartItems(HttpSession session) {
        return getCart(session).values().stream().collect(Collectors.toList());
    }

    /**
     * Get total items count in cart
     */
    public int getCartSize(HttpSession session) {
        return getCart(session).size();
    }

    /**
     * Get total quantity of all items in cart
     */
    public int getTotalQuantity(HttpSession session) {
        return getCart(session).values().stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    /**
     * Calculate total price of cart
     */
    public Long getCartTotal(HttpSession session) {
        return getCart(session).values().stream()
                .mapToLong(CartItem::getTotalPrice)
                .sum();
    }

    /**
     * Clear entire cart
     */
    public void clearCart(HttpSession session) {
        session.removeAttribute(CART_SESSION_KEY);
    }
}
