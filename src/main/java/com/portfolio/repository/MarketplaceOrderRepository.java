package com.portfolio.repository;

import com.portfolio.entity.MarketplaceOrder;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MarketplaceOrderRepository extends JpaRepository<MarketplaceOrder, Long> {
    List<MarketplaceOrder> findByBuyer_IdOrSeller_IdOrderByCreatedAtDesc(Long buyerId, Long sellerId);

    @Query("select o from MarketplaceOrder o where o.id = :orderId and (o.buyer.id = :userId or o.seller.id = :userId)")
    Optional<MarketplaceOrder> findVisibleToUser(@Param("orderId") Long orderId, @Param("userId") Long userId);
}
