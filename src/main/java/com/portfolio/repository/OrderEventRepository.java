package com.portfolio.repository;

import com.portfolio.entity.OrderEvent;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderEventRepository extends JpaRepository<OrderEvent, Long> {
    List<OrderEvent> findByOrder_IdOrderByCreatedAtAsc(Long orderId);
}
