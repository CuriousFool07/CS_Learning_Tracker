package com.learningtracker.controller;

import com.learningtracker.dto.TaskDTO;
import com.learningtracker.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*")
public class TaskController {

    @Autowired
    private TaskService taskService;

    // POST /api/tasks  — add task to a week
    @PostMapping
    public ResponseEntity<TaskDTO.Response> createTask(@RequestBody TaskDTO.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.createTask(req));
    }

    // GET /api/tasks?weekId=1
    @GetMapping
    public ResponseEntity<List<TaskDTO.Response>> getTasksForWeek(@RequestParam Long weekId) {
        return ResponseEntity.ok(taskService.getTasksForWeek(weekId));
    }

    // PATCH /api/tasks/{id}/status  — update status only
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long id,
            @RequestBody TaskDTO.UpdateStatusRequest req) {
        try {
            return ResponseEntity.ok(taskService.updateStatus(id, req));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // PUT /api/tasks/{id}  — update task details
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTask(
            @PathVariable Long id,
            @RequestBody TaskDTO.CreateRequest req) {
        try {
            return ResponseEntity.ok(taskService.updateTask(id, req));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // DELETE /api/tasks/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTask(@PathVariable Long id) {
        try {
            taskService.deleteTask(id);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
