package com.portfolio.repository;

import com.portfolio.entity.Review;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewRepository extends JpaRepository<Review,Long> {
    boolean existsByOrder_Id(Long orderId);
    Optional<Review> findByOrder_Id(Long orderId);
    Optional<Review> findByOrder_IdAndReviewer_Id(Long orderId,Long reviewerId);
    List<Review> findByReviewedUser_IdAndStatusOrderByCreatedAtDesc(Long reviewedUserId,Review.Status status);
    long countByReviewedUser_IdAndStatus(Long reviewedUserId,Review.Status status);
    @Query("select coalesce(avg(r.rating),0.0) from Review r where r.reviewedUser.id=:userId and r.status=:status")
    Double averageRating(@Param("userId") Long userId,@Param("status") Review.Status status);
}
