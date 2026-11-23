package com.foodtrack.entity;

import com.foodtrack.enums.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "food_item")
@Getter
@Setter
@NoArgsConstructor
public class FoodItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, length = 255)
    private String name;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "item_type", nullable = false, columnDefinition = "item_type")
    private ItemType itemType;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false, columnDefinition = "item_visibility")
    private ItemVisibility visibility = ItemVisibility.Private;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal calories;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal protein;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal fat;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal carbs;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal quantity;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 100)
    private String barcode;

    @Column(name = "external_id", length = 255)
    private String externalId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "creation_type", columnDefinition = "creation_type")
    private CreationType creationType;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "publication_status", nullable = false, columnDefinition = "publication_status")
    private PublicationStatus publicationStatus = PublicationStatus.NotSubmitted;

    @Column(name = "is_deleted", nullable = false)
    private boolean isDeleted = false;

    @Column(name = "deleted_at")
    private OffsetDateTime deletedAt;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @OneToMany(mappedBy = "dish")
    private List<DishIngredient> ingredients = new ArrayList<>();

    @OneToMany(mappedBy = "ingredientItem")
    private List<DishIngredient> usedInDishes = new ArrayList<>();

    @OneToMany(mappedBy = "foodItem")
    private List<PublicationRequest> publicationRequests = new ArrayList<>();

    @OneToMany(mappedBy = "foodItem")
    private List<DeletionRequest> deletionRequests = new ArrayList<>();

    @OneToMany(mappedBy = "foodItem")
    private List<DiaryEntry> diaryEntries = new ArrayList<>();
}