package com.unne.ProyectoFinal.controller;

import com.unne.ProyectoFinal.entity.Cart;
import com.unne.ProyectoFinal.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Carrito", description = "API para gestión del carrito de compras")
public class CartController {
    
    private final CartService cartService;
    
    @Operation(summary = "Obtener carrito", description = "Obtiene el carrito de compras de un usuario")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Carrito obtenido exitosamente")
    })
    @GetMapping("/{userId}")
    public ResponseEntity<Cart> getCart(
            @Parameter(description = "ID del usuario") @PathVariable Long userId) {
        return ResponseEntity.ok(cartService.getCart(userId));
    }
    
    @Operation(summary = "Agregar producto al carrito", description = "Agrega un producto al carrito de compras")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Producto agregado al carrito exitosamente"),
            @ApiResponse(responseCode = "400", description = "Producto no disponible o stock insuficiente")
    })
    @PostMapping("/{userId}/add")
    public ResponseEntity<Cart> addItemToCart(
            @Parameter(description = "ID del usuario") @PathVariable Long userId,
            @Parameter(description = "ID del producto") @RequestParam Long productId,
            @Parameter(description = "Cantidad a agregar") @RequestParam Integer quantity) {
        return ResponseEntity.ok(cartService.addItemToCart(userId, productId, quantity));
    }
    
    @Operation(summary = "Actualizar cantidad en carrito", description = "Actualiza la cantidad de un producto en el carrito")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cantidad actualizada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Stock insuficiente")
    })
    @PutMapping("/{userId}/update")
    public ResponseEntity<Cart> updateCartItemQuantity(
            @Parameter(description = "ID del usuario") @PathVariable Long userId,
            @Parameter(description = "ID del producto") @RequestParam Long productId,
            @Parameter(description = "Nueva cantidad") @RequestParam Integer quantity) {
        return ResponseEntity.ok(cartService.updateCartItemQuantity(userId, productId, quantity));
    }
    
    @Operation(summary = "Eliminar producto del carrito", description = "Elimina un producto del carrito de compras")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Producto eliminado del carrito exitosamente")
    })
    @DeleteMapping("/{userId}/remove")
    public ResponseEntity<Cart> removeItemFromCart(
            @Parameter(description = "ID del usuario") @PathVariable Long userId,
            @Parameter(description = "ID del producto") @RequestParam Long productId) {
        return ResponseEntity.ok(cartService.removeItemFromCart(userId, productId));
    }
    
    @Operation(summary = "Limpiar carrito", description = "Elimina todos los productos del carrito")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Carrito limpiado exitosamente")
    })
    @DeleteMapping("/{userId}/clear")
    public ResponseEntity<Void> clearCart(
            @Parameter(description = "ID del usuario") @PathVariable Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.noContent().build();
    }
}