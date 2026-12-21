package com.foodtrack.entity;

import com.foodtrack.enums.AccountStatus;
import com.foodtrack.enums.UserRole;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false, columnDefinition = "user_role")
    private UserRole role = UserRole.User;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false, columnDefinition = "account_status")
    private AccountStatus status = AccountStatus.Active;

    @Generated(event = EventType.INSERT)
    @Column(
            name = "registration_date",
            nullable = false,
            insertable = false,
            updatable = false
    )
    private Instant registrationDate;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY)
    private UserProfile profile;

    @OneToMany(mappedBy = "user")
    private List<NutritionGoal> nutritionGoals = new ArrayList<>();

    @OneToMany(mappedBy = "user")
    private List<FoodItem> foodItems = new ArrayList<>();

    @OneToMany(mappedBy = "user")
    private List<UserSession> sessions = new ArrayList<>();

    @OneToMany(mappedBy = "user")
    private List<FoodDiary> diaries = new ArrayList<>();
}
