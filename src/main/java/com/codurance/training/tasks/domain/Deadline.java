package com.codurance.training.tasks.domain;

import java.util.Objects;

public final class Deadline implements Comparable<Deadline> {
    private static final Deadline NONE = new Deadline();

    private final Day day;

    public Deadline(Day day) {
        this.day = Objects.requireNonNull(day);
    }

    private Deadline() {
        this.day = null;
    }

    public static Deadline none() {
        return NONE;
    }

    /** Los plazos con fecha van ordenados por fecha; la ausencia de plazo va siempre al final. */
    @Override
    public int compareTo(Deadline other) {
        if (day == null) {
            return other.day == null ? 0 : 1;
        }
        if (other.day == null) {
            return -1;
        }
        return day.compareTo(other.day);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Deadline && Objects.equals(day, ((Deadline) other).day);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(day);
    }

    @Override
    public String toString() {
        return day == null ? "No deadline" : day.toString();
    }
}
