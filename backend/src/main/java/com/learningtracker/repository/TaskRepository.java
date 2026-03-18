package com.learningtracker.repository;

import com.learningtracker.model.Task;
import com.learningtracker.model.Task.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByWeekIdOrderByDayAsc(Long weekId);

    List<Task> findByWeekIdAndDay(Long weekId, Task.DayOfWeek day);

    // All tasks in a given month+year across all weeks
    @Query("SELECT t FROM Task t JOIN t.week w WHERE w.month = :month AND w.year = :year")
    List<Task> findByMonthAndYear(@Param("month") int month, @Param("year") int year);

    // Count per status for a week
    @Query("SELECT t.status, COUNT(t) FROM Task t WHERE t.week.id = :weekId GROUP BY t.status")
    List<Object[]> countByStatusForWeek(@Param("weekId") Long weekId);

    // Count per status for a month
    @Query("SELECT t.status, COUNT(t) FROM Task t JOIN t.week w " +
           "WHERE w.month = :month AND w.year = :year GROUP BY t.status")
    List<Object[]> countByStatusForMonth(@Param("month") int month, @Param("year") int year);
}
