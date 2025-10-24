package com.unne.ProyectoFinal.controller;

import com.unne.ProyectoFinal.entity.Order;
import com.unne.ProyectoFinal.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Órdenes", description = "API para gestión de órdenes de compra")
public class OrderController {
    
    private final OrderService orderService;
    
    @Operation(summary = "Crear nueva orden", description = "Crea una nueva orden de compra desde el carrito del usuario")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Orden creada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Carrito vacío o datos de envío inválidos")
    })
    @PostMapping("/{userId}")
    public ResponseEntity<Order> createOrder(
            @Parameter(description = "ID del usuario") @PathVariable Long userId,
            @Parameter(description = "Dirección de envío") @RequestParam String shippingAddress,
            @Parameter(description = "Ciudad de envío") @RequestParam String shippingCity,
            @Parameter(description = "Estado/Provincia de envío") @RequestParam String shippingState,
            @Parameter(description = "Código postal") @RequestParam String shippingZipCode,
            @Parameter(description = "País de envío") @RequestParam String shippingCountry) {
        return ResponseEntity.ok(orderService.createOrder(userId, shippingAddress, 
                shippingCity, shippingState, shippingZipCode, shippingCountry));
    }
    
    @Operation(summary = "Obtener órdenes del usuario", description = "Retorna todas las órdenes de un usuario específico")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de órdenes del usuario")
    })
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> getUserOrders(
            @Parameter(description = "ID del usuario") @PathVariable Long userId) {
        return ResponseEntity.ok(orderService.getUserOrders(userId));
    }
    
    @Operation(summary = "Obtener orden por ID", description = "Retorna una orden específica por su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Orden encontrada"),
            @ApiResponse(responseCode = "404", description = "Orden no encontrada")
    })
    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrderById(
            @Parameter(description = "ID de la orden") @PathVariable Long orderId) {
        return orderService.getOrderById(orderId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @Operation(summary = "Obtener orden por número", description = "Retorna una orden específica por su número de orden")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Orden encontrada"),
            @ApiResponse(responseCode = "404", description = "Orden no encontrada")
    })
    @GetMapping("/number/{orderNumber}")
    public ResponseEntity<Order> getOrderByNumber(
            @Parameter(description = "Número de la orden") @PathVariable String orderNumber) {
        return orderService.getOrderByNumber(orderNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @Operation(summary = "Obtener todas las órdenes", description = "Retorna todas las órdenes del sistema (solo administradores)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de todas las órdenes")
    })
    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }
    
    @Operation(summary = "Obtener órdenes por estado", description = "Retorna órdenes filtradas por estado")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de órdenes con el estado especificado")
    })
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Order>> getOrdersByStatus(
            @Parameter(description = "Estado de la orden") @PathVariable Order.OrderStatus status) {
        return ResponseEntity.ok(orderService.getOrdersByStatus(status));
    }
    
    @Operation(summary = "Actualizar estado de orden", description = "Actualiza el estado de una orden")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Estado de orden actualizado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Orden no encontrada")
    })
    @PutMapping("/{orderId}/status")
    public ResponseEntity<Order> updateOrderStatus(
            @Parameter(description = "ID de la orden") @PathVariable Long orderId,
            @Parameter(description = "Nuevo estado de la orden") @RequestParam Order.OrderStatus status) {
        return ResponseEntity.ok(orderService.updateOrderStatus(orderId, status));
    }
    
    @Operation(summary = "Cancelar orden", description = "Cancela una orden y restaura el stock")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Orden cancelada exitosamente"),
            @ApiResponse(responseCode = "400", description = "No se puede cancelar una orden entregada"),
            @ApiResponse(responseCode = "404", description = "Orden no encontrada")
    })
    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<Void> cancelOrder(
            @Parameter(description = "ID de la orden") @PathVariable Long orderId) {
        orderService.cancelOrder(orderId);
        return ResponseEntity.noContent().build();
    }
}