package com.foodtrack.repository;

import com.foodtrack.entity.DishIngredient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public interface DishIngredientRepository extends JpaRepository<DishIngredient, Integer> {

    List<DishIngredient> findByDishId(Integer dishId);

    List<DishIngredient> findByIngredientItemId(Integer ingredientItemId);

    void deleteByDishId(Integer dishId);
}