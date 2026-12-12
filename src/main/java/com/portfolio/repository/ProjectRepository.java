package com.portfolio.repository;

import com.portfolio.entity.Project;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    Optional<Project> findByIdAndOwner_Id(Long id, Long ownerId);
}
