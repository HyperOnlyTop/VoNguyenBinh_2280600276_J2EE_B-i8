package com.example.Bai5.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.Bai5.model.Order;
import com.example.Bai5.model.OrderDetail;
import com.example.Bai5.model.CartItem;
import com.example.Bai5.model.Account;
import com.example.Bai5.repository.OrderRepository;
import com.example.Bai5.repository.OrderDetailRepository;
import com.example.Bai5.repository.ProductRepository;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderDetailRepository orderDetailRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CartService cartService;

    /**
     * Create order from cart items
     */
    public Order createOrderFromCart(HttpSession session, String customerName, String customerEmail, 
                                     String customerPhone, String shippingAddress, Account account) {
        List<CartItem> cartItems = cartService.getCartItems(session);
        Long cartTotal = cartService.getCartTotal(session);

        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }

        // Create order
        Order order = new Order();
        order.setAccount(account);
        order.setOrderDate(LocalDateTime.now());
        order.setTotalAmount(cartTotal);
        order.setStatus("PENDING");
        order.setCustomerName(customerName);
        order.setCustomerEmail(customerEmail);
        order.setCustomerPhone(customerPhone);
        order.setShippingAddress(shippingAddress);

        Order savedOrder = orderRepository.save(order);

        // Create order details from cart items
        for (CartItem cartItem : cartItems) {
            OrderDetail orderDetail = new OrderDetail();
            orderDetail.setOrder(savedOrder);
            
            // Get product from database
            var product = productRepository.findById(cartItem.getProductId()).orElse(null);
            if (product != null) {
                orderDetail.setProduct(product);
                orderDetail.setQuantity(cartItem.getQuantity());
                orderDetail.setUnitPrice(cartItem.getPrice());
                orderDetail.setTotalPrice(cartItem.getTotalPrice());
                orderDetailRepository.save(orderDetail);
            }
        }

        // Clear cart after order is created
        cartService.clearCart(session);

        return savedOrder;
    }

    /**
     * Get all orders
     */
    public List<Order> getAllOrders() {
        List<Order> orders = orderRepository.findAllByOrderByIdDesc();
        return orders != null ? orders : new java.util.ArrayList<>();
    }

    /**
     * Get orders by account
     */
    public List<Order> getOrdersByAccount(Account account) {
        List<Order> orders = orderRepository.findByAccountOrderByIdDesc(account);
        return orders != null ? orders : new java.util.ArrayList<>();
    }

    /**
     * Get order by ID with details
     */
    public Order getOrderById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    /**
     * Get order details
     */
    public List<OrderDetail> getOrderDetails(Long orderId) {
        return orderDetailRepository.findByOrderId(orderId);
    }

    /**
     * Update order status
     */
    public void updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order != null) {
            order.setStatus(status);
            orderRepository.save(order);
        }
    }

    /**
     * Cancel order
     */
    public void cancelOrder(Long orderId) {
        updateOrderStatus(orderId, "CANCELLED");
    }

    /**
     * Delete order and its details
     */
    public void deleteOrder(Long orderId) {
        orderDetailRepository.deleteAll(orderDetailRepository.findByOrderId(orderId));
        orderRepository.deleteById(orderId);
    }
}
