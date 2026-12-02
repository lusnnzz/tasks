package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class TaskIdTest {
    @Test
    public void accepts_letters_and_digits() {
        assertThat(new TaskId("Abc123"), is(new TaskId("Abc123")));
    }

    @Test(expected = TaskListException.class)
    public void rejects_spaces() {
        new TaskId("two words");
    }

    @Test(expected = TaskListException.class)
    public void rejects_special_characters() {
        new TaskId("task-1");
    }

    @Test(expected = TaskListException.class)
    public void rejects_empty_ids() {
        new TaskId("");
    }
}
