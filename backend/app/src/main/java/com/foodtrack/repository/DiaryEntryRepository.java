package com.foodtrack.repository;

import com.foodtrack.entity.DiaryEntry;
import com.foodtrack.enums.MealType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public interface DiaryEntryRepository extends JpaRepository<DiaryEntry, Integer> {

    List<DiaryEntry> findByDiaryId(Integer diaryId);

    List<DiaryEntry> findByDiaryIdAndMealType(Integer diaryId, MealType mealType);

    void deleteByDiaryId(Integer diaryId);
}