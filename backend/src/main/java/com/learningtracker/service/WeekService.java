package com.learningtracker.service;

import com.learningtracker.dto.ProgressDTO;
import com.learningtracker.dto.TaskDTO;
import com.learningtracker.dto.WeekDTO;
import com.learningtracker.model.Task;
import com.learningtracker.model.Week;
import com.learningtracker.model.Task.DayOfWeek;
import com.learningtracker.repository.TaskRepository;
import com.learningtracker.repository.WeekRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import java.time.LocalDate;

@Service
@Transactional
public class WeekService {

    @Autowired
    private WeekRepository weekRepository;

    @Autowired
    private TaskRepository taskRepository;

    // ── Create Week ──────────────────────────────────────────

    public WeekDTO.Response createWeek(WeekDTO.CreateRequest req) {
        Week week = new Week();
        week.setLabel(req.getLabel());
        week.setStartDate(req.getStartDate());
        week.setEndDate(req.getEndDate());
        week.setMonth(req.getMonth());
        week.setYear(req.getYear());
        Week saved = weekRepository.save(week);
        return toResponse(saved);
    }

    // ── Get All Weeks ────────────────────────────────────────

    public List<WeekDTO.Response> getAllWeeks() {
        return weekRepository.findAll().stream()
                .sorted((a, b) -> b.getStartDate().compareTo(a.getStartDate()))
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── Get Week by ID (with tasks) ──────────────────────────

    public WeekDTO.Response getWeekById(Long id) {
        Week week = weekRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Week not found: " + id));
        List<Task> tasks = taskRepository.findByWeekIdOrderByDayAsc(id);
        week.setTasks(tasks);
        return toResponse(week);
    }

    // ── Get Current (latest) Week ────────────────────────────

// ── Get Current Week (based on today's date) ───────────────

    public WeekDTO.Response getCurrentWeek() {
    
        LocalDate today = LocalDate.now();
    
        Week week = weekRepository.findAll()
                .stream()
                .filter(w -> !today.isBefore(w.getStartDate()) &&
                             !today.isAfter(w.getEndDate()))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("No current week found"));
    
        List<Task> tasks = taskRepository.findByWeekIdOrderByDayAsc(week.getId());
        week.setTasks(tasks);
        autoMarkOverdueTasks(week);
        taskRepository.saveAll(week.getTasks());
        return toResponse(week);
    }

    // CountStreak
    public int calculateStudyStreak() {

    List<Task> tasks = taskRepository.findAll();

    Map<LocalDate, Boolean> dayCompleted = new HashMap<>();

    for (Task t : tasks) {

        if (t.getStatus() == Task.TaskStatus.COMPLETED) {

            LocalDate date = t.getWeek().getStartDate()
                    .plusDays(t.getDay().ordinal());

            dayCompleted.put(date, true);
        }
    }

    int streak = 0;
    LocalDate day = LocalDate.now();

    while (Boolean.TRUE.equals(dayCompleted.get(day))) {
        streak++;
        day = day.minusDays(1);
    }

    return streak;
    }

    // Auto Update missed Tasks
    private void autoMarkOverdueTasks(Week week) {

    LocalDate todayDate = LocalDate.now();

    Task.DayOfWeek todayDay =
            Task.DayOfWeek.valueOf(todayDate.getDayOfWeek().name());

    for (Task task : week.getTasks()) {

        if (task.getStatus() == Task.TaskStatus.NOT_DONE) {

            if (task.getDay().compareTo(todayDay) < 0) {

                task.setStatus(Task.TaskStatus.NOT_DONE); 
                // change to MISSED later if you add that enum
            }
        }
    }
    }
    // ── Delete Week ──────────────────────────────────────────

    public void deleteWeek(Long id) {
        if (!weekRepository.existsById(id)) {
            throw new NoSuchElementException("Week not found: " + id);
        }
        weekRepository.deleteById(id);
    }

    // ── Weekly Progress ──────────────────────────────────────

    public ProgressDTO getWeeklyProgress(Long weekId) {
        List<Object[]> rows = taskRepository.countByStatusForWeek(weekId);
        return buildProgress(rows);
    }

    // ── Monthly Progress ─────────────────────────────────────

    public ProgressDTO getMonthlyProgress(int month, int year) {
        List<Object[]> rows = taskRepository.countByStatusForMonth(month, year);
        return buildProgress(rows);
    }

    // ── Helpers ──────────────────────────────────────────────

    private ProgressDTO buildProgress(List<Object[]> rows) {
        long completed = 0, partial = 0, notDone = 0;
        for (Object[] row : rows) {
            Task.TaskStatus status = (Task.TaskStatus) row[0];
            long count = (Long) row[1];
            switch (status) {
                case COMPLETED      -> completed = count;
                case PARTIALLY_DONE -> partial   = count;
                case NOT_DONE       -> notDone    = count;
            }
        }
        long total = completed + partial + notDone;
        double completionPct   = total == 0 ? 0 : (completed * 100.0 / total);
        double effectivePct    = total == 0 ? 0 : ((completed + partial * 0.5) * 100.0 / total);
        return new ProgressDTO(total, completed, partial, notDone,
                Math.round(completionPct * 10.0) / 10.0,
                Math.round(effectivePct  * 10.0) / 10.0);
    }

    public WeekDTO.Response toResponse(Week week) {
        List<TaskDTO.Response> taskResponses = week.getTasks() == null ? List.of() :
                week.getTasks().stream().map(this::taskToResponse).collect(Collectors.toList());
        return new WeekDTO.Response(
                week.getId(), week.getLabel(),
                week.getStartDate(), week.getEndDate(),
                week.getMonth(), week.getYear(),
                taskResponses
        );
    }

    private TaskDTO.Response taskToResponse(Task t) {
        return new TaskDTO.Response(
                t.getId(),
                t.getWeek().getId(),
                t.getTitle(),
                t.getDescription(),
                t.getDay(),
                t.getStatus(),
                t.getCategory()
        );
    }
}
