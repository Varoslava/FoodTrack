package com.foodtrack.repository;

import com.foodtrack.entity.ManagerInvitation;
import com.foodtrack.enums.InvitationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ManagerInvitationRepository extends JpaRepository<ManagerInvitation, Integer> {

    Optional<ManagerInvitation> findByInvitationCodeHash(String invitationCodeHash);

    boolean existsByInvitationCodeHash(String invitationCodeHash);

    long countByStatus(InvitationStatus status);
}