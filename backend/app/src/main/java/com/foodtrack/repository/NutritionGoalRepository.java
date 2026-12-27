package com.foodtrack.repository;

import com.foodtrack.entity.NutritionGoal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public interface NutritionGoalRepository extends JpaRepository<NutritionGoal, Integer> {

    List<NutritionGoal> findByUserIdOrderByStartDateDesc(Integer userId);

    Optional<NutritionGoal> findFirstByUserIdOrderByStartDateDesc(Integer userId);
}