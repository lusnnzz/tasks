package com.codurance.training.tasks;

import com.codurance.training.tasks.domain.Clock;
import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import org.junit.Test;

import static java.lang.System.lineSeparator;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class ApplicationTest {
    private static final String PROMPT = "> ";
    private static final String TODAY = "2026-11-30";

    @Test
    public void shows_nothing_when_there_are_no_projects() {
        assertThat(run("view by project"), is(PROMPT + PROMPT));
    }

    @Test
    public void shows_projects_with_their_tasks() {
        String output = run(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "add task secrets Destroy all humans.",
                "add project training",
                "add task training Four Elements of Simple Design",
                "view by project");

        assertThat(output, is(prompts(6) + lines(
                "secrets",
                "    [ ] 1: Eat more donuts.",
                "    [ ] 2: Destroy all humans.",
                "",
                "training",
                "    [ ] 3: Four Elements of Simple Design",
                "") + PROMPT));
    }

    @Test
    public void checks_and_unchecks_tasks() {
        String output = run(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "add task secrets Destroy all humans.",
                "check 1",
                "view by project",
                "uncheck 1",
                "view by project");

        assertThat(output, is(prompts(5) + lines(
                "secrets",
                "    [x] 1: Eat more donuts.",
                "    [ ] 2: Destroy all humans.",
                "") + prompts(2) + lines(
                "secrets",
                "    [ ] 1: Eat more donuts.",
                "    [ ] 2: Destroy all humans.",
                "") + PROMPT));
    }

    @Test
    public void reports_a_missing_project_when_adding_a_task() {
        assertThat(run("add task nowhere Something"), is(PROMPT
                + lines("Could not find a project with the name \"nowhere\".") + PROMPT));
    }

    @Test
    public void reports_a_missing_task_when_checking_or_unchecking() {
        assertThat(run("check 7", "uncheck 7"), is(PROMPT
                + lines("Could not find a task with an ID of 7.") + PROMPT
                + lines("Could not find a task with an ID of 7.") + PROMPT));
    }

    @Test
    public void sets_a_deadline_on_an_existing_task() {
        String output = run(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "deadline 1 2026-12-01");

        assertThat(output, is(prompts(4)));
    }

    @Test
    public void reports_a_missing_task_when_setting_a_deadline() {
        assertThat(run("deadline 7 2026-12-01"), is(PROMPT
                + lines("Could not find a task with an ID of 7.") + PROMPT));
    }

    @Test
    public void rejects_deadlines_with_an_invalid_date() {
        String output = run(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "deadline 1 tomorrow");

        assertThat(output, is(prompts(3)
                + lines("Invalid date \"tomorrow\": use the format yyyy-MM-dd.") + PROMPT));
    }

    @Test
    public void today_lists_pending_tasks_due_today() {
        String output = run(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "add task secrets Destroy all humans.",
                "add task secrets Take a nap.",
                "deadline 1 2026-11-30",
                "deadline 2 2026-12-01",
                "today");

        assertThat(output, is(prompts(7) + lines(
                "Due today",
                "    [ ] 1: Eat more donuts.",
                "") + PROMPT));
    }

    @Test
    public void today_leaves_out_tasks_that_are_done() {
        String output = run(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "deadline 1 2026-11-30",
                "check 1",
                "today");

        assertThat(output, is(prompts(6)));
    }

    @Test
    public void today_shows_nothing_when_no_task_is_due() {
        assertThat(run("today"), is(PROMPT + PROMPT));
    }

    @Test
    public void tasks_can_have_custom_alphanumeric_ids() {
        String output = run(
                "add project secrets",
                "add task secrets --id=donuts Eat more donuts.",
                "add task secrets Destroy all humans.",
                "check donuts",
                "view by project");

        assertThat(output, is(prompts(5) + lines(
                "secrets",
                "    [x] donuts: Eat more donuts.",
                "    [ ] 1: Destroy all humans.",
                "") + PROMPT));
    }

    @Test
    public void sequential_ids_skip_the_ones_taken_by_custom_ids() {
        String output = run(
                "add project secrets",
                "add task secrets --id=1 Custom.",
                "add task secrets Generated.",
                "view by project");

        assertThat(output, is(prompts(4) + lines(
                "secrets",
                "    [ ] 1: Custom.",
                "    [ ] 2: Generated.",
                "") + PROMPT));
    }

    @Test
    public void rejects_custom_ids_with_spaces_or_special_characters() {
        String output = run(
                "add project secrets",
                "add task secrets --id=my-id Something.");

        assertThat(output, is(prompts(2)
                + lines("Invalid task ID \"my-id\": only letters and digits are allowed.") + PROMPT));
    }

    @Test
    public void rejects_duplicate_custom_ids() {
        String output = run(
                "add project secrets",
                "add task secrets --id=a First.",
                "add task secrets --id=a Second.");

        assertThat(output, is(prompts(3)
                + lines("A task with an ID of a already exists.") + PROMPT));
    }

    @Test
    public void deletes_a_task() {
        String output = run(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "add task secrets Destroy all humans.",
                "delete 1",
                "view by project");

        assertThat(output, is(prompts(5) + lines(
                "secrets",
                "    [ ] 2: Destroy all humans.",
                "") + PROMPT));
    }

    @Test
    public void deleted_ids_are_not_reused() {
        String output = run(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "delete 1",
                "add task secrets Destroy all humans.",
                "view by project");

        assertThat(output, is(prompts(5) + lines(
                "secrets",
                "    [ ] 2: Destroy all humans.",
                "") + PROMPT));
    }

    @Test
    public void reports_a_missing_task_when_deleting() {
        assertThat(run("delete 7"), is(PROMPT
                + lines("Could not find a task with an ID of 7.") + PROMPT));
    }

    @Test
    public void views_tasks_grouped_by_creation_date() {
        String output = run(new ScriptedClock("2026-11-29", "2026-11-28", "2026-11-29"),
                "add project secrets",
                "add task secrets Eat more donuts.",
                "add task secrets Destroy all humans.",
                "add project training",
                "add task training Four Elements of Simple Design",
                "view by date");

        assertThat(output, is(prompts(6) + lines(
                "2026-11-28",
                "    [ ] 2: Destroy all humans.",
                "",
                "2026-11-29",
                "    [ ] 1: Eat more donuts.",
                "    [ ] 3: Four Elements of Simple Design",
                "") + PROMPT));
    }

    @Test
    public void views_tasks_grouped_by_deadline_with_undated_tasks_last() {
        String output = run(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "add task secrets Destroy all humans.",
                "add task secrets Take a nap.",
                "deadline 1 2026-12-02",
                "deadline 3 2026-12-01",
                "view by deadline");

        assertThat(output, is(prompts(7) + lines(
                "2026-12-01",
                "    [ ] 3: Take a nap.",
                "",
                "2026-12-02",
                "    [ ] 1: Eat more donuts.",
                "",
                "No deadline",
                "    [ ] 2: Destroy all humans.",
                "") + PROMPT));
    }

    @Test
    public void reports_unknown_views() {
        assertThat(run("view by mood"), is(PROMPT
                + lines("I don't know what the command \"view by mood\" is.") + PROMPT));
    }

    @Test
    public void the_old_show_command_is_gone() {
        assertThat(run("show"), is(PROMPT
                + lines("I don't know what the command \"show\" is.") + PROMPT));
    }

    @Test
    public void shows_help() {
        assertThat(run("help"), is(PROMPT + lines(
                "Commands:",
                "  view by date",
                "  view by deadline",
                "  view by project",
                "  add project <project name>",
                "  add task <project name> [--id=<task ID>] <task description>",
                "  check <task ID>",
                "  uncheck <task ID>",
                "  deadline <task ID> <date>",
                "  delete <task ID>",
                "  today",
                "") + PROMPT));
    }

    @Test
    public void reports_unknown_commands() {
        assertThat(run("dance"), is(PROMPT
                + lines("I don't know what the command \"dance\" is.") + PROMPT));
    }

    private static String run(String... commands) {
        return run(new ScriptedClock(TODAY), commands);
    }

    private static String run(Clock clock, String... commands) {
        StringBuilder input = new StringBuilder();
        for (String command : commands) {
            input.append(command).append(lineSeparator());
        }
        input.append("quit").append(lineSeparator());
        StringWriter output = new StringWriter();
        new TaskList(new BufferedReader(new StringReader(input.toString())), new PrintWriter(output), clock).run();
        return output.toString();
    }

    private static String prompts(int count) {
        StringBuilder prompts = new StringBuilder();
        for (int i = 0; i < count; i++) {
            prompts.append(PROMPT);
        }
        return prompts.toString();
    }

    private static String lines(String... lines) {
        StringBuilder text = new StringBuilder();
        for (String line : lines) {
            text.append(line).append(lineSeparator());
        }
        return text.toString();
    }
}
