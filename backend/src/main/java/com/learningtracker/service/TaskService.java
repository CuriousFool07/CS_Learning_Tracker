package com.learningtracker.service;

import com.learningtracker.dto.TaskDTO;
import com.learningtracker.model.Task;
import com.learningtracker.model.Week;
import com.learningtracker.repository.TaskRepository;
import com.learningtracker.repository.WeekRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
@Transactional
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private WeekRepository weekRepository;

    // ── Create Task ──────────────────────────────────────────

    public TaskDTO.Response createTask(TaskDTO.CreateRequest req) {
        Week week = weekRepository.findById(req.getWeekId())
                .orElseThrow(() -> new NoSuchElementException("Week not found: " + req.getWeekId()));

        Task task = new Task();
        task.setWeek(week);
        task.setTitle(req.getTitle());
        task.setDescription(req.getDescription());
        task.setDay(req.getDay());
        task.setCategory(req.getCategory() != null ? req.getCategory() : Task.TaskCategory.OTHER);
        task.setStatus(Task.TaskStatus.NOT_DONE);

        Task saved = taskRepository.save(task);
        return toResponse(saved);
    }

    // ── Get Tasks for Week ───────────────────────────────────

    public List<TaskDTO.Response> getTasksForWeek(Long weekId) {
        return taskRepository.findByWeekIdOrderByDayAsc(weekId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // ── Update Status ────────────────────────────────────────

    public TaskDTO.Response updateStatus(Long taskId, TaskDTO.UpdateStatusRequest req) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new NoSuchElementException("Task not found: " + taskId));
        task.setStatus(req.getStatus());
        return toResponse(taskRepository.save(task));
    }

    // ── Update Task (title / description / category / day) ───

    public TaskDTO.Response updateTask(Long taskId, TaskDTO.CreateRequest req) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new NoSuchElementException("Task not found: " + taskId));
        if (req.getTitle()       != null) task.setTitle(req.getTitle());
        if (req.getDescription() != null) task.setDescription(req.getDescription());
        if (req.getDay()         != null) task.setDay(req.getDay());
        if (req.getCategory()    != null) task.setCategory(req.getCategory());
        return toResponse(taskRepository.save(task));
    }

    // ── Delete Task ──────────────────────────────────────────

    public void deleteTask(Long taskId) {
        if (!taskRepository.existsById(taskId)) {
            throw new NoSuchElementException("Task not found: " + taskId);
        }
        taskRepository.deleteById(taskId);
    }

    // ── Helper ───────────────────────────────────────────────

    public TaskDTO.Response toResponse(Task t) {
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
