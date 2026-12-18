package com.restaurantpos.pos_backend.controller;

import com.restaurantpos.pos_backend.dto.*;
import com.restaurantpos.pos_backend.entity.OrderStatus;
import com.restaurantpos.pos_backend.entity.PaymentMethod;
import com.restaurantpos.pos_backend.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        OrderResponse created = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<OrderSummaryResponse>> getOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) PaymentMethod paymentMethod) {
        return ResponseEntity.ok(orderService.getOrderSummaries(status, paymentMethod));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrder(id));
    }

    // Staff confirm a new website order after reviewing it
    @PutMapping("/{id}/confirm")
    public ResponseEntity<OrderResponse> confirmOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.confirmOrder(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrderResponse> updateOrderInfo(
            @PathVariable Long id,
            @Valid @RequestBody UpdateOrderInfoRequest request) {
        return ResponseEntity.ok(orderService.updateOrderInfo(id, request));
    }

    @PostMapping("/{id}/items")
    public ResponseEntity<OrderResponse> addItem(
            @PathVariable Long id,
            @Valid @RequestBody AddOrderItemRequest request) {
        return ResponseEntity.ok(orderService.addItem(id, request));
    }

    @PutMapping("/{id}/items/{itemId}")
    public ResponseEntity<OrderResponse> updateItemQuantity(
            @PathVariable Long id,
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateOrderItemRequest request) {
        return ResponseEntity.ok(orderService.updateItemQuantity(id, itemId, request));
    }

    @PutMapping("/{id}/items/{itemId}/notes")
    public ResponseEntity<OrderResponse> updateItemNotes(
            @PathVariable Long id,
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateOrderItemNotesRequest request) {
        return ResponseEntity.ok(orderService.updateItemNotes(id, itemId, request.getNotes()));
    }

    @DeleteMapping("/{id}/items/{itemId}")
    public ResponseEntity<OrderResponse> removeItem(
            @PathVariable Long id,
            @PathVariable Long itemId) {
        return ResponseEntity.ok(orderService.removeItem(id, itemId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/dividers")
    public ResponseEntity<OrderResponse> addDivider(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.addDivider(id));
    }

    @DeleteMapping("/{id}/dividers/{dividerId}")
    public ResponseEntity<OrderResponse> removeDivider(
            @PathVariable Long id,
            @PathVariable Long dividerId) {
        return ResponseEntity.ok(orderService.removeDivider(id, dividerId));
    }
}