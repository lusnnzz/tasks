package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class ByDeadline implements TaskView {
    @Override
    public TaskReport arrange(Projects projects) {
        Map<Deadline, List<TaskRecord>> groups = new TreeMap<>();
        projects.forEachTask(task ->
                groups.computeIfAbsent(task.deadline(), deadline -> new ArrayList<>()).add(task.record()));
        Map<String, List<TaskRecord>> sections = new LinkedHashMap<>();
        groups.forEach((deadline, records) -> sections.put(deadline.toString(), records));
        return new TaskReport(sections);
    }
}
