package com.portfolio.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private MarketplaceOrder order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id")
    private ServiceListing service;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "package_id")
    private ServicePackage servicePackage;

    @Column(name = "service_title_snapshot", nullable = false, length = 180)
    private String serviceTitleSnapshot;

    @Column(name = "package_name_snapshot", nullable = false, length = 80)
    private String packageNameSnapshot;

    @Column(nullable = false)
    private int quantity = 1;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "delivery_days_snapshot", nullable = false)
    private int deliveryDaysSnapshot;

    @Column(name = "revision_limit_snapshot", nullable = false)
    private int revisionLimitSnapshot;

    protected OrderItem() { }
    public String getServiceTitleSnapshot() { return serviceTitleSnapshot; }
    public String getPackageNameSnapshot() { return packageNameSnapshot; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getDeliveryDaysSnapshot() { return deliveryDaysSnapshot; }
    public int getRevisionLimitSnapshot() { return revisionLimitSnapshot; }
    public OrderItem(MarketplaceOrder order, ServiceListing service, ServicePackage servicePackage) {
        this.order = order; this.service = service; this.servicePackage = servicePackage;
        this.serviceTitleSnapshot = service.getTitle(); this.packageNameSnapshot = servicePackage.getName();
        this.unitPrice = servicePackage.getPrice(); this.deliveryDaysSnapshot = servicePackage.getDeliveryDays();
        this.revisionLimitSnapshot = servicePackage.getRevisionLimit();
    }
}
