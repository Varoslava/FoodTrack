package com.foodtrack.repository;

import com.foodtrack.entity.PublicationRequest;
import com.foodtrack.enums.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public interface PublicationRequestRepository extends JpaRepository<PublicationRequest, Integer> {

    List<PublicationRequest> findByStatusOrderByCreatedAtAsc(RequestStatus status);

    List<PublicationRequest> findByAuthorIdOrderByCreatedAtDesc(Integer authorId);

    Optional<PublicationRequest> findFirstByFoodItemIdAndStatus(
            Integer foodItemId,
            RequestStatus status
    );
}