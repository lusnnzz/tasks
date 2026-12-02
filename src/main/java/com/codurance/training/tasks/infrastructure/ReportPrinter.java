package com.codurance.training.tasks.infrastructure;

import com.codurance.training.tasks.domain.TaskRecord;
import com.codurance.training.tasks.domain.TaskReport;
import java.io.PrintWriter;

final class ReportPrinter {
    private final PrintWriter out;

    ReportPrinter(PrintWriter out) {
        this.out = out;
    }

    void print(TaskReport report) {
        report.sections().forEach((title, tasks) -> {
            out.println(title);
            for (TaskRecord task : tasks) {
                out.printf("    [%c] %s: %s%n", (task.done() ? 'x' : ' '), task.id(), task.description());
            }
            out.println();
        });
    }
}
