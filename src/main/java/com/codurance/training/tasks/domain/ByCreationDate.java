package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class ByCreationDate implements TaskView {
    @Override
    public TaskReport arrange(Projects projects) {
        Map<Day, List<TaskRecord>> groups = new TreeMap<>();
        projects.forEachTask(task ->
                groups.computeIfAbsent(task.createdOn(), day -> new ArrayList<>()).add(task.record()));
        Map<String, List<TaskRecord>> sections = new LinkedHashMap<>();
        groups.forEach((day, records) -> sections.put(day.toString(), records));
        return new TaskReport(sections);
    }
}
