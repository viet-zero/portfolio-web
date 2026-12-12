package com.portfolio.repository;

import com.portfolio.entity.ServicePackage;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicePackageRepository extends JpaRepository<ServicePackage, Long> {
    Optional<ServicePackage> findByIdAndService_IdAndActiveTrue(Long packageId, Long serviceId);
}
