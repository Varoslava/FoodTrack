package com.foodtrack.repository;

import com.foodtrack.entity.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserSessionRepository extends JpaRepository<UserSession, Integer> {

    Optional<UserSession> findByTokenId(String tokenId);

    long deleteByUserId(Integer userId);
}