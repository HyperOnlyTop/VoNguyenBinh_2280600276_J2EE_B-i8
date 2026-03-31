package com.example.Bai5.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.example.Bai5.service.CartService;
import com.example.Bai5.service.ProductService;
import com.example.Bai5.model.Product;
import com.example.Bai5.model.CartItem;
import jakarta.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        List<CartItem> cartItems = cartService.getCartItems(session);
        model.addAttribute("cartItems", cartItems);
        model.addAttribute("cartTotal", cartService.getCartTotal(session));
        model.addAttribute("totalQuantity", cartService.getTotalQuantity(session));
        return "cart/view";
    }

    @PostMapping("/add/{id}")
    public String addToCart(
            @PathVariable("id") Long productId,
            @RequestParam(value = "quantity", defaultValue = "1") int quantity,
            HttpSession session) {
        Product product = productService.getProductById(productId);
        if (product != null && quantity > 0) {
            cartService.addToCart(session, product, quantity);
        }
        return "redirect:/cart";
    }

    @GetMapping("/add/{id}")
    public String addToCartGet(
            @PathVariable("id") Long productId,
            @RequestParam(value = "quantity", defaultValue = "1") int quantity,
            HttpSession session) {
        Product product = productService.getProductById(productId);
        if (product != null && quantity > 0) {
            cartService.addToCart(session, product, quantity);
        }
        return "redirect:/cart";
    }

    @PostMapping("/update/{id}")
    public String updateQuantity(
            @PathVariable("id") Long productId,
            @RequestParam("quantity") int quantity,
            HttpSession session) {
        cartService.updateQuantity(session, productId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/remove/{id}")
    public String removeFromCart(
            @PathVariable("id") Long productId,
            HttpSession session) {
        cartService.removeFromCart(session, productId);
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    public String clearCart(HttpSession session) {
        cartService.clearCart(session);
        return "redirect:/cart";
    }
}
