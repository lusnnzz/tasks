package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class Day implements Comparable<Day> {
    private final LocalDate date;

    public Day(LocalDate date) {
        this.date = date;
    }

    public Day(String isoDate) {
        try {
            this.date = LocalDate.parse(isoDate);
        } catch (DateTimeParseException e) {
            throw new TaskListException("Invalid date \"" + isoDate + "\": use the format yyyy-MM-dd.");
        }
    }

    @Override
    public int compareTo(Day other) {
        return date.compareTo(other.date);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Day && date.equals(((Day) other).date);
    }

    @Override
    public int hashCode() {
        return date.hashCode();
    }

    @Override
    public String toString() {
        return date.toString();
    }
}
