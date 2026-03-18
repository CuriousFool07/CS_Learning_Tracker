package com.learningtracker.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "tasks")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "week_id", nullable = false)
    @JsonIgnore
    private Week week;

    @Column(nullable = false)
    private String title;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DayOfWeek day;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status = TaskStatus.NOT_DONE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskCategory category = TaskCategory.OTHER;

    public enum DayOfWeek {
        MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY
    }

    public enum TaskStatus {
        COMPLETED, PARTIALLY_DONE, NOT_DONE
    }

    public enum TaskCategory {
        DSA, BACKEND, CS_FUNDAMENTALS, PROJECT, OTHER
    }

    public Task() {}

    public Task(Long id, Week week, String title, String description,
                DayOfWeek day, TaskStatus status, TaskCategory category) {
        this.id = id;
        this.week = week;
        this.title = title;
        this.description = description;
        this.day = day;
        this.status = status;
        this.category = category;
    }

    public Long getId()                         { return id; }
    public void setId(Long id)                  { this.id = id; }

    public Week getWeek()                       { return week; }
    public void setWeek(Week week)              { this.week = week; }

    public String getTitle()                    { return title; }
    public void setTitle(String title)          { this.title = title; }

    public String getDescription()              { return description; }
    public void setDescription(String desc)     { this.description = desc; }

    public DayOfWeek getDay()                   { return day; }
    public void setDay(DayOfWeek day)           { this.day = day; }

    public TaskStatus getStatus()               { return status; }
    public void setStatus(TaskStatus status)    { this.status = status; }

    public TaskCategory getCategory()           { return category; }
    public void setCategory(TaskCategory cat)   { this.category = cat; }
}
