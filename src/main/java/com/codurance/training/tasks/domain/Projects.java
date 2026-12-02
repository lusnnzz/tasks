package com.codurance.training.tasks.domain;

import java.util.LinkedHashMap;
import java.util.Map;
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
        if (find(id) != null) {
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
        for (Project project : projects.values()) {
            project.remove(task);
        }
    }

    public TaskReport report(TaskView view) {
        return view.arrange(this);
    }

    void forEachProject(Consumer<Project> action) {
        for (Project project : projects.values()) {
            action.accept(project);
        }
    }

    void forEachTask(Consumer<Task> action) {
        for (Project project : projects.values()) {
            project.forEachTask(action);
        }
    }

    private Project project(ProjectName name) {
        Project project = projects.get(name);
        if (project == null) {
            throw new TaskListException("Could not find a project with the name \"" + name + "\".");
        }
        return project;
    }

    private Task task(TaskId id) {
        Task task = find(id);
        if (task == null) {
            throw new TaskListException("Could not find a task with an ID of " + id + ".");
        }
        return task;
    }

    // Busca la tarea en todos los proyectos; devuelve null si no existe.
    private Task find(TaskId id) {
        for (Project project : projects.values()) {
            Task task = project.find(id);
            if (task != null) {
                return task;
            }
        }
        return null;
    }

    private void advanceToFreeId() {
        lastId++;
        while (find(currentId()) != null) {
            lastId++;
        }
    }

    private TaskId currentId() {
        return new TaskId(String.valueOf(lastId));
    }
}
