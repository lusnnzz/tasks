package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class DayTest {
    @Test
    public void parses_iso_dates() {
        assertThat(new Day("2026-12-01").toString(), is("2026-12-01"));
    }

    @Test
    public void orders_days_chronologically() {
        assertThat(new Day("2026-12-01").compareTo(new Day("2026-12-02")) < 0, is(true));
    }

    @Test(expected = TaskListException.class)
    public void rejects_text_that_is_not_a_date() {
        new Day("tomorrow");
    }

    @Test(expected = TaskListException.class)
    public void rejects_dates_that_do_not_exist() {
        new Day("2026-02-30");
    }
}
