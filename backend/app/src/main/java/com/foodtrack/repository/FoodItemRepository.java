package com.foodtrack.repository;

import com.foodtrack.entity.FoodItem;
import com.foodtrack.enums.ItemType;
import com.foodtrack.enums.ItemVisibility;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public interface FoodItemRepository extends JpaRepository<FoodItem, Integer> {

    List<FoodItem> findByUserIdAndIsDeletedFalse(Integer userId);

    List<FoodItem> findByVisibilityAndIsDeletedFalse(ItemVisibility visibility);

    List<FoodItem> findByItemTypeAndVisibilityAndIsDeletedFalse(
            ItemType itemType,
            ItemVisibility visibility
    );

    Optional<FoodItem> findByBarcodeAndIsDeletedFalse(String barcode);

    List<FoodItem> findByNameContainingIgnoreCaseAndIsDeletedFalse(String name);
}