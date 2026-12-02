package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

final class Project {
    private final ProjectName name;
    private final List<Task> tasks = new ArrayList<>();

    Project(ProjectName name) {
        this.name = name;
    }

    void add(Task task) {
        tasks.add(task);
    }

    void remove(Task task) {
        tasks.remove(task);
    }

    // Devuelve la tarea con ese ID o null si este proyecto no la tiene.
    Task find(TaskId id) {
        for (Task task : tasks) {
            if (task.id().equals(id)) {
                return task;
            }
        }
        return null;
    }

    void forEachTask(Consumer<Task> action) {
        for (Task task : tasks) {
            action.accept(task);
        }
    }

    void addTo(Map<String, List<TaskRecord>> sections) {
        List<TaskRecord> records = new ArrayList<>();
        for (Task task : tasks) {
            records.add(task.record());
        }
        sections.put(name.toString(), records);
    }
}
