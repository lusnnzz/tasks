package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.is;

public final class GroupedViewsTest {
    private final StubClock clock = new StubClock("2026-11-29");
    private final Projects projects = new Projects(clock);

    @Test
    public void by_creation_date_orders_groups_chronologically() {
        projects.addProject(new ProjectName("p"));
        clock.setToday("2026-11-30");
        projects.addTask(new ProjectName("p"), new TaskDescription("later"));
        clock.setToday("2026-11-29");
        projects.addTask(new ProjectName("p"), new TaskDescription("earlier"));

        TaskReport report = projects.report(new ByCreationDate());

        assertThat(new ArrayList<>(report.sections().keySet()), contains("2026-11-29", "2026-11-30"));
        assertThat(report.sections().get("2026-11-29").get(0).description(), is("earlier"));
    }

    @Test
    public void by_deadline_puts_tasks_without_deadline_in_the_last_group() {
        projects.addProject(new ProjectName("p"));
        projects.addTask(new ProjectName("p"), new TaskDescription("undated"));
        projects.addTask(new ProjectName("p"), new TaskDescription("dated"));
        projects.deadline(new TaskId("2"), new Day("2026-12-01"));

        TaskReport report = projects.report(new ByDeadline());

        assertThat(new ArrayList<>(report.sections().keySet()), contains("2026-12-01", "No deadline"));
        assertThat(report.sections().get("No deadline").get(0).description(), is("undated"));
    }
}
