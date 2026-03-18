package com.learningtracker.repository;

import com.learningtracker.model.Week;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WeekRepository extends JpaRepository<Week, Long> {

    List<Week> findByYearOrderByStartDateDesc(int year);

    List<Week> findByMonthAndYearOrderByStartDateAsc(int month, int year);

    @Query("SELECT DISTINCT w.year FROM Week w ORDER BY w.year DESC")
    List<Integer> findDistinctYears();

    Optional<Week> findTopByOrderByStartDateDesc();
}
