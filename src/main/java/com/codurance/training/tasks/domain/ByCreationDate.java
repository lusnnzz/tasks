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
        projects.forEachTask(task -> {
            Day key = task.createdOn();
            if (!groups.containsKey(key)) {
                groups.put(key, new ArrayList<>());
            }
            groups.get(key).add(task.record());
        });
        Map<String, List<TaskRecord>> sections = new LinkedHashMap<>();
        for (Map.Entry<Day, List<TaskRecord>> group : groups.entrySet()) {
            sections.put(group.getKey().toString(), group.getValue());
        }
        return new TaskReport(sections);
    }
}
