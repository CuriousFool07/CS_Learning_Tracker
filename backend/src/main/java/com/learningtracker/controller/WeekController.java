package com.learningtracker.controller;

import com.learningtracker.dto.ProgressDTO;
import com.learningtracker.dto.WeekDTO;
import com.learningtracker.service.WeekService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/weeks")
@CrossOrigin(origins = "*")
public class WeekController {

    @Autowired
    private WeekService weekService;

    // POST /api/weeks  — create new week
    @PostMapping
    public ResponseEntity<WeekDTO.Response> createWeek(@RequestBody WeekDTO.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(weekService.createWeek(req));
    }

    // GET /api/weeks  — all weeks (sorted newest first)
    @GetMapping
    public ResponseEntity<List<WeekDTO.Response>> getAllWeeks() {
        return ResponseEntity.ok(weekService.getAllWeeks());
    }

    // GET /api/weeks/current  — latest week
    @GetMapping("/current")
    public ResponseEntity<?> getCurrentWeek() {
        try {
            return ResponseEntity.ok(weekService.getCurrentWeek());
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // GET /api/weeks/{id}  — week with all tasks
    @GetMapping("/{id}")
    public ResponseEntity<?> getWeek(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(weekService.getWeekById(id));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // DELETE /api/weeks/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteWeek(@PathVariable Long id) {
        try {
            weekService.deleteWeek(id);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // GET /api/weeks/{id}/progress
    @GetMapping("/{id}/progress")
    public ResponseEntity<ProgressDTO> getWeeklyProgress(@PathVariable Long id) {
        return ResponseEntity.ok(weekService.getWeeklyProgress(id));
    }

    // GET /api/weeks/progress/monthly?month=5&year=2026
    @GetMapping("/progress/monthly")
    public ResponseEntity<ProgressDTO> getMonthlyProgress(
            @RequestParam int month,
            @RequestParam int year) {
        return ResponseEntity.ok(weekService.getMonthlyProgress(month, year));
    }

    @GetMapping("/streak")
    public int getStudyStreak() {
        return weekService.calculateStudyStreak();
    }
}
