package com.codurance.training.tasks.domain;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

public final class Projects {
    private final Map<ProjectName, Project> projects = new LinkedHashMap<>();
    private final Clock clock;
    private long lastId = 0;

    public Projects(Clock clock) {
        this.clock = clock;
    }

    public void addProject(ProjectName name) {
        projects.put(name, new Project(name));
    }

    public void addTask(ProjectName projectName, TaskDescription description) {
        Project project = project(projectName);
        advanceToFreeId();
        project.add(new Task(currentId(), description, clock.today()));
    }

    public void addTask(ProjectName projectName, TaskId id, TaskDescription description) {
        Project project = project(projectName);
        if (find(id).isPresent()) {
            throw new TaskListException("A task with an ID of " + id + " already exists.");
        }
        project.add(new Task(id, description, clock.today()));
    }

    public void check(TaskId id) {
        task(id).check();
    }

    public void uncheck(TaskId id) {
        task(id).uncheck();
    }

    public void deadline(TaskId id, Day day) {
        task(id).dueOn(day);
    }

    public void delete(TaskId id) {
        Task task = task(id);
        projects.values().forEach(project -> project.remove(task));
    }

    public TaskReport report(TaskView view) {
        return view.arrange(this);
    }

    void forEachProject(Consumer<Project> action) {
        projects.values().forEach(action);
    }

    void forEachTask(Consumer<Task> action) {
        projects.values().forEach(project -> project.forEachTask(action));
    }

    private Project project(ProjectName name) {
        Project project = projects.get(name);
        if (project == null) {
            throw new TaskListException("Could not find a project with the name \"" + name + "\".");
        }
        return project;
    }

    private Task task(TaskId id) {
        return find(id).orElseThrow(() -> new TaskListException("Could not find a task with an ID of " + id + "."));
    }

    private Optional<Task> find(TaskId id) {
        for (Project project : projects.values()) {
            Optional<Task> task = project.find(id);
            if (task.isPresent()) {
                return task;
            }
        }
        return Optional.empty();
    }

    private void advanceToFreeId() {
        do {
            lastId++;
        } while (find(currentId()).isPresent());
    }

    private TaskId currentId() {
        return new TaskId(String.valueOf(lastId));
    }
}
