package com.codurance.training.tasks;

import com.codurance.training.tasks.domain.Clock;
import com.codurance.training.tasks.infrastructure.CommandInterpreter;
import com.codurance.training.tasks.infrastructure.SystemClock;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;

public final class TaskList {
    private static final String QUIT = "quit";

    private final BufferedReader in;
    private final PrintWriter out;
    private final CommandInterpreter interpreter;

    public static void main(String[] args) throws Exception {
        new TaskList().run();
    }

    public TaskList() {
        this(new BufferedReader(new InputStreamReader(System.in)), new PrintWriter(System.out));
    }

    public TaskList(BufferedReader in, PrintWriter out) {
        this(in, out, new SystemClock());
    }

    public TaskList(BufferedReader in, PrintWriter out, Clock clock) {
        this.in = in;
        this.out = out;
        this.interpreter = new CommandInterpreter(out, clock);
    }

    public void run() {
        while (true) {
            out.print("> ");
            out.flush();
            String command;
            try {
                command = in.readLine();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            if (command.equals(QUIT)) {
                break;
            }
            interpreter.execute(command);
        }
    }
}
