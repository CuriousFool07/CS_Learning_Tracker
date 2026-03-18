package com.learningtracker.dto;

import com.learningtracker.model.Task;

public class TaskDTO {

    public static class CreateRequest {
        private Long weekId;
        private String title;
        private String description;
        private Task.DayOfWeek day;
        private Task.TaskCategory category;

        public CreateRequest() {}

        public Long getWeekId()                         { return weekId; }
        public void setWeekId(Long weekId)              { this.weekId = weekId; }

        public String getTitle()                        { return title; }
        public void setTitle(String title)              { this.title = title; }

        public String getDescription()                  { return description; }
        public void setDescription(String description)  { this.description = description; }

        public Task.DayOfWeek getDay()                  { return day; }
        public void setDay(Task.DayOfWeek day)          { this.day = day; }

        public Task.TaskCategory getCategory()          { return category; }
        public void setCategory(Task.TaskCategory cat)  { this.category = cat; }
    }

    public static class UpdateStatusRequest {
        private Task.TaskStatus status;

        public UpdateStatusRequest() {}

        public Task.TaskStatus getStatus()              { return status; }
        public void setStatus(Task.TaskStatus status)   { this.status = status; }
    }

    public static class Response {
        private Long id;
        private Long weekId;
        private String title;
        private String description;
        private Task.DayOfWeek day;
        private Task.TaskStatus status;
        private Task.TaskCategory category;

        public Response() {}

        public Response(Long id, Long weekId, String title, String description,
                        Task.DayOfWeek day, Task.TaskStatus status, Task.TaskCategory category) {
            this.id = id;
            this.weekId = weekId;
            this.title = title;
            this.description = description;
            this.day = day;
            this.status = status;
            this.category = category;
        }

        public Long getId()                             { return id; }
        public void setId(Long id)                      { this.id = id; }

        public Long getWeekId()                         { return weekId; }
        public void setWeekId(Long weekId)              { this.weekId = weekId; }

        public String getTitle()                        { return title; }
        public void setTitle(String title)              { this.title = title; }

        public String getDescription()                  { return description; }
        public void setDescription(String description)  { this.description = description; }

        public Task.DayOfWeek getDay()                  { return day; }
        public void setDay(Task.DayOfWeek day)          { this.day = day; }

        public Task.TaskStatus getStatus()              { return status; }
        public void setStatus(Task.TaskStatus status)   { this.status = status; }

        public Task.TaskCategory getCategory()          { return category; }
        public void setCategory(Task.TaskCategory cat)  { this.category = cat; }
    }
}
