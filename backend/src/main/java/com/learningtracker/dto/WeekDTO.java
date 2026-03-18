package com.learningtracker.dto;

import java.time.LocalDate;
import java.util.List;

public class WeekDTO {

    public static class CreateRequest {
        private String label;
        private LocalDate startDate;
        private LocalDate endDate;
        private int month;
        private int year;

        public CreateRequest() {}

        public String getLabel()                      { return label; }
        public void setLabel(String label)            { this.label = label; }

        public LocalDate getStartDate()               { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

        public LocalDate getEndDate()                 { return endDate; }
        public void setEndDate(LocalDate endDate)     { this.endDate = endDate; }

        public int getMonth()                         { return month; }
        public void setMonth(int month)               { this.month = month; }

        public int getYear()                          { return year; }
        public void setYear(int year)                 { this.year = year; }
    }

    public static class Response {
        private Long id;
        private String label;
        private LocalDate startDate;
        private LocalDate endDate;
        private int month;
        private int year;
        private List<TaskDTO.Response> tasks;

        public Response() {}

        public Response(Long id, String label, LocalDate startDate, LocalDate endDate,
                        int month, int year, List<TaskDTO.Response> tasks) {
            this.id = id;
            this.label = label;
            this.startDate = startDate;
            this.endDate = endDate;
            this.month = month;
            this.year = year;
            this.tasks = tasks;
        }

        public Long getId()                               { return id; }
        public void setId(Long id)                        { this.id = id; }

        public String getLabel()                          { return label; }
        public void setLabel(String label)                { this.label = label; }

        public LocalDate getStartDate()                   { return startDate; }
        public void setStartDate(LocalDate startDate)     { this.startDate = startDate; }

        public LocalDate getEndDate()                     { return endDate; }
        public void setEndDate(LocalDate endDate)         { this.endDate = endDate; }

        public int getMonth()                             { return month; }
        public void setMonth(int month)                   { this.month = month; }

        public int getYear()                              { return year; }
        public void setYear(int year)                     { this.year = year; }

        public List<TaskDTO.Response> getTasks()          { return tasks; }
        public void setTasks(List<TaskDTO.Response> tasks){ this.tasks = tasks; }
    }
}
