package com.learningtracker.dto;

public class ProgressDTO {
    private long totalTasks;
    private long completed;
    private long partiallyDone;
    private long notDone;
    private double completionPercentage;
    private double effectivePercentage;

    public ProgressDTO() {}

    public ProgressDTO(long totalTasks, long completed, long partiallyDone,
                       long notDone, double completionPercentage, double effectivePercentage) {
        this.totalTasks = totalTasks;
        this.completed = completed;
        this.partiallyDone = partiallyDone;
        this.notDone = notDone;
        this.completionPercentage = completionPercentage;
        this.effectivePercentage = effectivePercentage;
    }

    public long getTotalTasks()                           { return totalTasks; }
    public void setTotalTasks(long totalTasks)            { this.totalTasks = totalTasks; }

    public long getCompleted()                            { return completed; }
    public void setCompleted(long completed)              { this.completed = completed; }

    public long getPartiallyDone()                        { return partiallyDone; }
    public void setPartiallyDone(long partiallyDone)      { this.partiallyDone = partiallyDone; }

    public long getNotDone()                              { return notDone; }
    public void setNotDone(long notDone)                  { this.notDone = notDone; }

    public double getCompletionPercentage()               { return completionPercentage; }
    public void setCompletionPercentage(double pct)       { this.completionPercentage = pct; }

    public double getEffectivePercentage()                { return effectivePercentage; }
    public void setEffectivePercentage(double pct)        { this.effectivePercentage = pct; }
}
