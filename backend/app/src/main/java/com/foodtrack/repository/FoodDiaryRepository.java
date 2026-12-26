package com.foodtrack.repository;

import com.foodtrack.entity.FoodDiary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import java.time.Instant;

@Repository
public interface FoodDiaryRepository extends JpaRepository<FoodDiary, Integer> {

    Optional<FoodDiary> findByUserIdAndDate(Integer userId, Instant date);

    List<FoodDiary> findByUserIdOrderByDateDesc(Integer userId);
}