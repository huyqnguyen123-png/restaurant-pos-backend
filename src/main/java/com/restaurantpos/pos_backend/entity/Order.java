package com.restaurantpos.pos_backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.ToString;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_type", nullable = false, length = 20)
    private OrderType orderType;

    @Column(name = "table_number")
    private Double tableNumber;

    @Column(name = "customer_name")
    private String customerName;

    // Takeaway orders from the website: when the customer will pick it up,
    // their phone number and a note for the whole order. All optional.
    @Column(name = "pickup_time")
    private LocalDateTime pickupTime;

    @Column(name = "customer_phone", length = 50)
    private String customerPhone;

    @Column(name = "notes", length = 1000)
    private String notes;

    // True for pickup orders placed on the website. Until a staff member
    // confirms one (confirmedAt set), the app highlights it as new.
    // Boolean (not boolean) because rows created before this column
    // existed hold NULL, which counts as false.
    @Column(name = "from_website")
    private Boolean fromWebsite;

    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    // Id the website backend gives each pickup order ("web-order-42"), so
    // a retried push finds the existing order instead of creating a copy.
    @Column(name = "external_ref", unique = true, length = 100)
    private String externalRef;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status = OrderStatus.OPEN;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderDivider> dividers = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}