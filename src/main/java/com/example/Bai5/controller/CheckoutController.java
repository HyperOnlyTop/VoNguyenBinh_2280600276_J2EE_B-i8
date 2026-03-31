package com.example.Bai5.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.example.Bai5.service.OrderService;
import com.example.Bai5.service.CartService;
import com.example.Bai5.service.AccountService;
import com.example.Bai5.model.Order;
import com.example.Bai5.model.OrderDetail;
import com.example.Bai5.model.CartItem;
import com.example.Bai5.model.Account;
import jakarta.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private CartService cartService;

    @Autowired
    private AccountService accountService;

    private Account getCurrentAccount() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            String username = auth.getName();
            return accountService.findByLoginName(username);
        }
        return null;
    }

    @GetMapping
    public String checkout(HttpSession session, Model model) {
        List<CartItem> cartItems = cartService.getCartItems(session);
        Long cartTotal = cartService.getCartTotal(session);

        if (cartItems.isEmpty()) {
            return "redirect:/cart";
        }

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("cartTotal", cartTotal);
        model.addAttribute("totalQuantity", cartService.getTotalQuantity(session));
        return "checkout/form";
    }

    @PostMapping
    public String processCheckout(
            @RequestParam("customerName") String customerName,
            @RequestParam("customerEmail") String customerEmail,
            @RequestParam("customerPhone") String customerPhone,
            @RequestParam("shippingAddress") String shippingAddress,
            HttpSession session,
            Model model) {

        List<CartItem> cartItems = cartService.getCartItems(session);
        if (cartItems.isEmpty()) {
            return "redirect:/cart";
        }

        try {
            // Get current account
            Account account = getCurrentAccount();
            if (account == null) {
                model.addAttribute("error", "User not authenticated");
                model.addAttribute("cartItems", cartItems);
                model.addAttribute("cartTotal", cartService.getCartTotal(session));
                return "checkout/form";
            }
            
            // Create order from cart
            Order order = orderService.createOrderFromCart(session, customerName, customerEmail, 
                                                          customerPhone, shippingAddress, account);
            
            // Redirect to order confirmation
            return "redirect:/checkout/confirmation/" + order.getId();
        } catch (Exception e) {
            model.addAttribute("error", "Error processing order: " + e.getMessage());
            model.addAttribute("cartItems", cartItems);
            model.addAttribute("cartTotal", cartService.getCartTotal(session));
            return "checkout/form";
        }
    }

    @GetMapping("/confirmation/{id}")
    public String confirmation(@PathVariable("id") Long orderId, Model model) {
        Order order = orderService.getOrderById(orderId);
        if (order == null) {
            return "redirect:/products";
        }

        List<OrderDetail> orderDetails = orderService.getOrderDetails(orderId);
        model.addAttribute("order", order);
        model.addAttribute("orderDetails", orderDetails);
        return "checkout/confirmation";
    }

    @GetMapping("/orders")
    public String listOrders(Model model) {
        Account account = getCurrentAccount();
        List<Order> orders = new java.util.ArrayList<>();
        
        if (account != null) {
            orders = orderService.getOrdersByAccount(account);
        }
        
        model.addAttribute("orders", orders);
        return "checkout/orders";
    }

    @GetMapping("/orders/{id}")
    public String viewOrder(@PathVariable("id") Long orderId, Model model) {
        Order order = orderService.getOrderById(orderId);
        if (order == null) {
            return "redirect:/checkout/orders";
        }

        List<OrderDetail> orderDetails = orderService.getOrderDetails(orderId);
        model.addAttribute("order", order);
        model.addAttribute("orderDetails", orderDetails);
        return "checkout/order-detail";
    }

    @PostMapping("/orders/{id}/cancel")
    public String cancelOrder(@PathVariable("id") Long orderId) {
        orderService.cancelOrder(orderId);
        return "redirect:/checkout/orders";
    }
}
