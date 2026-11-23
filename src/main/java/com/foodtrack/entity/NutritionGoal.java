package com.foodtrack.entity;

import com.foodtrack.enums.CalculationMethod;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "nutrition_goal")
@Getter
@Setter
@NoArgsConstructor
public class NutritionGoal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "calories_goal", nullable = false, precision = 8, scale = 2)
    private BigDecimal caloriesGoal;

    @Column(name = "protein_goal", nullable = false, precision = 8, scale = 2)
    private BigDecimal proteinGoal;

    @Column(name = "fat_goal", nullable = false, precision = 8, scale = 2)
    private BigDecimal fatGoal;

    @Column(name = "carbs_goal", nullable = false, precision = 8, scale = 2)
    private BigDecimal carbsGoal;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "calculation_method", nullable = false, columnDefinition = "calculation_method")
    private CalculationMethod calculationMethod;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;
}