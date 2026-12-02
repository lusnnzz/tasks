package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DueToday implements TaskView {
    private final Clock clock;

    public DueToday(Clock clock) {
        this.clock = clock;
    }

    @Override
    public TaskReport arrange(Projects projects) {
        Day today = clock.today();
        List<TaskRecord> due = new ArrayList<>();
        projects.forEachTask(task -> task.ifPendingDueOn(today, due::add));
        Map<String, List<TaskRecord>> sections = new LinkedHashMap<>();
        if (!due.isEmpty()) {
            sections.put("Due today", due);
        }
        return new TaskReport(sections);
    }
}
