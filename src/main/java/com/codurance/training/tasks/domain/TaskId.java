package com.codurance.training.tasks.domain;

import java.util.regex.Pattern;

public final class TaskId {
    private static final Pattern VALID = Pattern.compile("[A-Za-z0-9]+");

    private final String value;

    public TaskId(String value) {
        if (!VALID.matcher(value).matches()) {
            throw new TaskListException("Invalid task ID \"" + value + "\": only letters and digits are allowed.");
        }
        this.value = value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof TaskId && value.equals(((TaskId) other).value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}
