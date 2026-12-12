package com.portfolio.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "order_deliveries")
public class OrderDelivery {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private MarketplaceOrder order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_user_id", nullable = false)
    private User seller;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(name = "delivery_number", nullable = false)
    private int deliveryNumber;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected OrderDelivery() { }
    public OrderDelivery(MarketplaceOrder order, User seller, String message, int deliveryNumber) {
        this.order=order; this.seller=seller; this.message=message; this.deliveryNumber=deliveryNumber;
    }
    @PrePersist void onCreate() { createdAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public Long getOrderId() { return order.getId(); }
    public String getMessage() { return message; }
    public int getDeliveryNumber() { return deliveryNumber; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
