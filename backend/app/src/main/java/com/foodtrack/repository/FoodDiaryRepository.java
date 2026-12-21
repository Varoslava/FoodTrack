package com.foodtrack.repository;

import com.foodtrack.entity.FoodDiary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FoodDiaryRepository extends JpaRepository<FoodDiary, Integer> {

    Optional<FoodDiary> findByUserIdAndDate(Integer userId, LocalDate date);

    List<FoodDiary> findByUserIdOrderByDateDesc(Integer userId);
}