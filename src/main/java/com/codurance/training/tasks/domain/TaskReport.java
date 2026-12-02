package com.codurance.training.tasks.domain;

import java.util.List;
import java.util.Map;

/** Registro de solo lectura: título de cada grupo y sus tareas, listo para que la infraestructura lo muestre. */
public final class TaskReport {
    private final Map<String, List<TaskRecord>> sections;

    TaskReport(Map<String, List<TaskRecord>> sections) {
        this.sections = sections;
    }

    public Map<String, List<TaskRecord>> sections() {
        return sections;
    }
}
