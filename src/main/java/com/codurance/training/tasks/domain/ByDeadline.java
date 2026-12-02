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
        projects.forEachTask(task -> {
            Deadline key = task.deadline();
            if (!groups.containsKey(key)) {
                groups.put(key, new ArrayList<>());
            }
            groups.get(key).add(task.record());
        });
        Map<String, List<TaskRecord>> sections = new LinkedHashMap<>();
        for (Map.Entry<Deadline, List<TaskRecord>> group : groups.entrySet()) {
            sections.put(group.getKey().toString(), group.getValue());
        }
        return new TaskReport(sections);
    }
}
