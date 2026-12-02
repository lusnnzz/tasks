package com.codurance.training.tasks.domain;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ByProject implements TaskView {
    @Override
    public TaskReport arrange(Projects projects) {
        Map<String, List<TaskRecord>> sections = new LinkedHashMap<>();
        projects.forEachProject(project -> project.addTo(sections));
        return new TaskReport(sections);
    }
}
