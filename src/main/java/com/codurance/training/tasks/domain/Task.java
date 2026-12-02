package com.codurance.training.tasks.domain;

import java.util.List;

public final class Task {
    private final TaskId id;
    private final TaskDescription description;
    private final Day createdOn;
    private Deadline deadline = Deadline.none();
    private boolean done;

    Task(TaskId id, TaskDescription description, Day createdOn) {
        this.id = id;
        this.description = description;
        this.createdOn = createdOn;
    }

    void check() {
        done = true;
    }

    void uncheck() {
        done = false;
    }

    void dueOn(Day day) {
        deadline = new Deadline(day);
    }

    // Si la tarea está pendiente y vence ese día, añade su registro a la lista.
    void addIfPendingDueOn(Day day, List<TaskRecord> records) {
        if (!done && deadline.equals(new Deadline(day))) {
            records.add(record());
        }
    }

    Day createdOn() {
        return createdOn;
    }

    Deadline deadline() {
        return deadline;
    }

    TaskId id() {
        return id;
    }

    TaskRecord record() {
        return new TaskRecord(id.toString(), description.toString(), done);
    }
}
