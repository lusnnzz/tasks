package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class ProjectsTest {
    private final Projects projects = new Projects(new StubClock("2026-11-30"));

    @Test
    public void assigns_sequential_ids_across_projects() {
        projects.addProject(new ProjectName("a"));
        projects.addProject(new ProjectName("b"));
        projects.addTask(new ProjectName("a"), new TaskDescription("first"));
        projects.addTask(new ProjectName("b"), new TaskDescription("second"));

        TaskReport report = projects.report(new ByProject());

        assertThat(first(report, 0).id(), is("1"));
        assertThat(first(report, 1).id(), is("2"));
    }

    @Test
    public void checks_and_unchecks_a_task() {
        projects.addProject(new ProjectName("a"));
        projects.addTask(new ProjectName("a"), new TaskDescription("first"));

        projects.check(new TaskId("1"));
        assertThat(firstTask().done(), is(true));

        projects.uncheck(new TaskId("1"));
        assertThat(firstTask().done(), is(false));
    }

    @Test(expected = TaskListException.class)
    public void rejects_tasks_for_unknown_projects() {
        projects.addTask(new ProjectName("nowhere"), new TaskDescription("lost"));
    }

    @Test(expected = TaskListException.class)
    public void rejects_checking_unknown_tasks() {
        projects.check(new TaskId("99"));
    }

    @Test(expected = TaskListException.class)
    public void rejects_a_custom_id_that_is_already_taken() {
        projects.addProject(new ProjectName("a"));
        projects.addTask(new ProjectName("a"), new TaskId("x"), new TaskDescription("first"));
        projects.addTask(new ProjectName("a"), new TaskId("x"), new TaskDescription("second"));
    }

    @Test
    public void deletes_a_task_permanently() {
        projects.addProject(new ProjectName("a"));
        projects.addTask(new ProjectName("a"), new TaskDescription("first"));
        projects.addTask(new ProjectName("a"), new TaskDescription("second"));

        projects.delete(new TaskId("1"));

        assertThat(projects.report(new ByProject()).sections().get("a").size(), is(1));
        assertThat(firstTask().description(), is("second"));
    }

    @Test(expected = TaskListException.class)
    public void rejects_deleting_unknown_tasks() {
        projects.delete(new TaskId("99"));
    }

    private TaskRecord firstTask() {
        return first(projects.report(new ByProject()), 0);
    }

    private static TaskRecord first(TaskReport report, int sectionIndex) {
        return new java.util.ArrayList<>(report.sections().values()).get(sectionIndex).get(0);
    }
}
