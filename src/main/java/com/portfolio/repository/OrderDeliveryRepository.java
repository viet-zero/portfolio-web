package com.portfolio.repository;

import com.portfolio.entity.OrderDelivery;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderDeliveryRepository extends JpaRepository<OrderDelivery, Long> {
    List<OrderDelivery> findByOrder_IdOrderByCreatedAtAsc(Long orderId);
}
