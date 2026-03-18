package com.learningtracker.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonManagedReference;

@Entity
@Table(name = "weeks")
public class Week {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String label;

    private LocalDate startDate;

    private LocalDate endDate;

    private int month;

    private int year;

    @OneToMany(
        mappedBy = "week",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    @JsonManagedReference
    private List<Task> tasks = new ArrayList<>();

    public Week() {}

    public Long getId() { return id; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public List<Task> getTasks() { return tasks; }

    public void setTasks(List<Task> tasks) {
        this.tasks.clear();
        if (tasks != null) {
            tasks.forEach(this::addTask);
        }
    }

    public void addTask(Task task) {
        tasks.add(task);
        task.setWeek(this);
    }

    public void removeTask(Task task) {
        tasks.remove(task);
        task.setWeek(null);
    }
}