package com.portfolio.repository;

import com.portfolio.entity.ServiceListing;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceListingRepository extends JpaRepository<ServiceListing, Long> {
    List<ServiceListing> findByStatusAndCategory_IdOrderByCreatedAtDesc(ServiceListing.Status status, Long categoryId);
    List<ServiceListing> findByStatusOrderByCreatedAtDesc(ServiceListing.Status status);
    Optional<ServiceListing> findByIdAndSeller_Id(Long id, Long sellerId);
    List<ServiceListing> findBySeller_IdOrderByCreatedAtDesc(Long sellerId);
    Optional<ServiceListing> findByIdAndStatus(Long id, ServiceListing.Status status);
}
