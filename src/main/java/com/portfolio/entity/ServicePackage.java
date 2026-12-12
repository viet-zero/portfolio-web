package com.portfolio.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "service_packages")
public class ServicePackage {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_id", nullable = false)
    private ServiceListing service;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(name = "delivery_days", nullable = false)
    private int deliveryDays;

    @Column(name = "revision_limit", nullable = false)
    private int revisionLimit;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    protected ServicePackage() { }
    public ServicePackage(String name, String description, BigDecimal price, int deliveryDays, int revisionLimit) {
        this.name = name; this.description = description; this.price = price;
        this.deliveryDays = deliveryDays; this.revisionLimit = revisionLimit;
    }
    void setService(ServiceListing service) { this.service = service; }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public int getDeliveryDays() { return deliveryDays; }
    public int getRevisionLimit() { return revisionLimit; }
    public boolean isActive() { return active; }
}
