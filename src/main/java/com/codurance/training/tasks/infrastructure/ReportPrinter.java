package com.codurance.training.tasks.infrastructure;

import com.codurance.training.tasks.domain.TaskRecord;
import com.codurance.training.tasks.domain.TaskReport;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;

final class ReportPrinter {
    private final PrintWriter out;

    ReportPrinter(PrintWriter out) {
        this.out = out;
    }

    void print(TaskReport report) {
        for (Map.Entry<String, List<TaskRecord>> section : report.sections().entrySet()) {
            out.println(section.getKey());
            for (TaskRecord task : section.getValue()) {
                out.printf("    [%c] %s: %s%n", (task.done() ? 'x' : ' '), task.id(), task.description());
            }
            out.println();
        }
    }
}
