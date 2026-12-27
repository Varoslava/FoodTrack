package com.foodtrack;

import com.foodtrack.entity.FoodItem;
import com.foodtrack.entity.User;
import com.foodtrack.enums.ItemType;
import com.foodtrack.enums.ItemVisibility;
import com.foodtrack.repository.FoodItemRepository;
import com.foodtrack.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@Transactional
class DatabaseIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FoodItemRepository foodItemRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldSaveAndReadUser() {
        User user = createUser();

        assertNotNull(user.getId());
        assertNotNull(user.getRegistrationDate());

        Integer userId = user.getId();

        entityManager.clear();

        User foundUser = userRepository.findById(userId)
                .orElseThrow();

        assertEquals("Test User", foundUser.getName());
        assertEquals(user.getEmail(), foundUser.getEmail());
        assertNotNull(foundUser.getRegistrationDate());
    }

    @Test
    void shouldSaveFoodItemWithAuditFields() {
        User user = createUser();

        FoodItem foodItem = createFoodItem(user);

        assertNotNull(foodItem.getId());
        assertNotNull(foodItem.getCreatedAt());
        assertNotNull(foodItem.getUpdatedAt());

        Integer foodItemId = foodItem.getId();

        entityManager.clear();

        FoodItem foundItem = foodItemRepository
                .findById(foodItemId)
                .orElseThrow();

        assertEquals("Apple", foundItem.getName());
        assertEquals(user.getId(), foundItem.getUser().getId());
        assertNotNull(foundItem.getCreatedAt());
        assertNotNull(foundItem.getUpdatedAt());
    }

    @Test
    void shouldPreserveAuditFieldsAfterUpdate() {
        User user = createUser();
        FoodItem foodItem = createFoodItem(user);

        Instant createdAt = foodItem.getCreatedAt();
        Instant updatedAt = foodItem.getUpdatedAt();

        foodItem.setName("Green Apple");

        foodItemRepository.saveAndFlush(foodItem);

        assertEquals(createdAt, foodItem.getCreatedAt());
        assertNotNull(foodItem.getUpdatedAt());

        assertFalse(
                foodItem.getUpdatedAt().isBefore(updatedAt)
        );

        Integer foodItemId = foodItem.getId();

        entityManager.clear();

        FoodItem foundItem = foodItemRepository
                .findById(foodItemId)
                .orElseThrow();

        assertEquals("Green Apple", foundItem.getName());
        assertEquals(createdAt, foundItem.getCreatedAt());
        assertEquals(
                foodItem.getUpdatedAt(),
                foundItem.getUpdatedAt()
        );
    }

    private User createUser() {
        User user = new User();

        user.setName("Test User");
        user.setEmail(UUID.randomUUID() + "@example.com");
        user.setPasswordHash("test-password-hash");

        return userRepository.saveAndFlush(user);
    }

    private FoodItem createFoodItem(User user) {
        FoodItem foodItem = new FoodItem();

        foodItem.setUser(user);
        foodItem.setName("Apple");
        foodItem.setItemType(ItemType.PRODUCT);
        foodItem.setVisibility(ItemVisibility.PRIVATE);
        foodItem.setCalories(new BigDecimal("52.00"));
        foodItem.setProtein(new BigDecimal("0.30"));
        foodItem.setFat(new BigDecimal("0.20"));
        foodItem.setCarbs(new BigDecimal("14.00"));
        foodItem.setQuantity(new BigDecimal("100.00"));

        return foodItemRepository.saveAndFlush(foodItem);
    }
}