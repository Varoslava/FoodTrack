package com.foodtrack.repository;

import com.foodtrack.entity.DeletionRequest;
import com.foodtrack.enums.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public interface DeletionRequestRepository extends JpaRepository<DeletionRequest, Integer> {

    List<DeletionRequest> findByStatusOrderByCreatedAtAsc(RequestStatus status);

    List<DeletionRequest> findByAuthorIdOrderByCreatedAtDesc(Integer authorId);

    Optional<DeletionRequest> findFirstByFoodItemIdAndStatus(
            Integer foodItemId,
            RequestStatus status
    );
}