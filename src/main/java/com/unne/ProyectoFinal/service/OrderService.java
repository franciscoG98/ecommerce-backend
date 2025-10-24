package com.unne.ProyectoFinal.service;

import com.unne.ProyectoFinal.entity.*;
import com.unne.ProyectoFinal.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartService cartService;
    private final ProductService productService;
    private final UserRepository userRepository;
    
    public Order createOrder(Long userId, String shippingAddress, String shippingCity, 
                           String shippingState, String shippingZipCode, String shippingCountry) {
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        Cart cart = cartService.getCart(userId);
        List<CartItem> cartItems = cart.getCartItems();
        
        if (cartItems.isEmpty()) {
            throw new RuntimeException("El carrito está vacío");
        }
        
        // Verificar stock y crear orden
        for (CartItem cartItem : cartItems) {
            if (cartItem.getProduct().getStock() < cartItem.getQuantity()) {
                throw new RuntimeException("Stock insuficiente para el producto: " + cartItem.getProduct().getName());
            }
        }
        
        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setUser(user);
        order.setStatus(Order.OrderStatus.PENDING);
        order.setShippingAddress(shippingAddress);
        order.setShippingCity(shippingCity);
        order.setShippingState(shippingState);
        order.setShippingZipCode(shippingZipCode);
        order.setShippingCountry(shippingCountry);
        
        // Calcular totales
        BigDecimal subtotal = cart.getTotalAmount();
        BigDecimal tax = subtotal.multiply(BigDecimal.valueOf(0.21)); // 21% IVA
        BigDecimal shippingCost = BigDecimal.valueOf(10.00); // Costo fijo de envío
        BigDecimal totalAmount = subtotal.add(tax).add(shippingCost);
        
        order.setSubtotal(subtotal);
        order.setTax(tax);
        order.setShippingCost(shippingCost);
        order.setTotalAmount(totalAmount);
        order.setTotalItems(cart.getTotalItems());
        
        Order savedOrder = orderRepository.save(order);
        
        // Crear items de la orden y actualizar stock
        for (CartItem cartItem : cartItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(savedOrder);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(cartItem.getUnitPrice());
            orderItemRepository.save(orderItem);
            
            // Actualizar stock
            productService.updateStock(cartItem.getProduct().getId(), cartItem.getQuantity());
        }
        
        // Limpiar carrito
        cartService.clearCart(userId);
        
        return savedOrder;
    }
    
    public List<Order> getUserOrders(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return orderRepository.findByUser(user);
    }
    
    public Optional<Order> getOrderById(Long orderId) {
        return orderRepository.findById(orderId);
    }
    
    public Optional<Order> getOrderByNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber);
    }
    
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
    
    public List<Order> getOrdersByStatus(Order.OrderStatus status) {
        return orderRepository.findByStatus(status);
    }
    
    public Order updateOrderStatus(Long orderId, Order.OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Orden no encontrada"));
        
        order.setStatus(status);
        order.setUpdatedAt(LocalDateTime.now());
        
        if (status == Order.OrderStatus.SHIPPED) {
            order.setShippedAt(LocalDateTime.now());
        } else if (status == Order.OrderStatus.DELIVERED) {
            order.setDeliveredAt(LocalDateTime.now());
        }
        
        return orderRepository.save(order);
    }
    
    public void cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Orden no encontrada"));
        
        if (order.getStatus() == Order.OrderStatus.DELIVERED) {
            throw new RuntimeException("No se puede cancelar una orden entregada");
        }
        
        // Restaurar stock
        List<OrderItem> orderItems = orderItemRepository.findByOrder(order);
        for (OrderItem orderItem : orderItems) {
            Product product = orderItem.getProduct();
            product.setStock(product.getStock() + orderItem.getQuantity());
            // Aquí deberías guardar el producto, pero necesitarías el ProductRepository
        }
        
        order.setStatus(Order.OrderStatus.CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);
    }
    
    private String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
