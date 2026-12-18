package com.restaurantpos.pos_backend.dto;

import com.restaurantpos.pos_backend.entity.OrderType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CreateOrderRequest {

    @NotNull(message = "orderType must not be null")
    private OrderType orderType; // DINE_IN or TAKEAWAY

    // Required when orderType = DINE_IN, ignored otherwise
    private Double tableNumber;

    // Required when orderType = TAKEAWAY, ignored otherwise
    private String customerName;

    // Optional, sent by the website for pickup orders
    private LocalDateTime pickupTime;
    private String customerPhone;
    private String notes;

    // Set only by the website backend
    private Boolean fromWebsite;

    // Website backend only: its own id for this order. Sending the same
    // value again returns the order created the first time.
    private String externalRef;

    // Optional line items created together with the order, in one
    // transaction, so an order never shows up with only half its items.
    @Valid
    private List<AddOrderItemRequest> items;
}