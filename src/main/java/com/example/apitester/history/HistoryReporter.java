package com.example.apitester.history;

import java.io.PrintStream;
import java.util.List;

public class HistoryReporter {

    private final PrintStream out;

    public HistoryReporter(PrintStream out) {
        this.out = out;
    }

    public void printRuns(List<RunSummary> runs) {
        if (runs.isEmpty()) {
            out.println("No history yet. Run your tests with --save first.");
            return;
        }
        out.printf("%-6s %-18s %-7s %-7s %s%n", "Run", "Started", "Passed", "Failed", "Total time");
        for (RunSummary r : runs) {
            out.printf("#%-5d %-18s %-7d %-7d %d ms%n",
                    r.getId(), r.getStartedAt(), r.getPassed(), r.getFailed(), r.getDurationMs());
        }
    }

    public void printTest(String name, List<TestHistoryEntry> entries) {
        if (entries.isEmpty()) {
            out.println("No history for test: " + name);
            return;
        }
        out.printf("%-6s %-7s %-9s %s%n", "Run", "Result", "Time", "Reason");
        for (TestHistoryEntry e : entries) {
            out.printf("#%-5d %-7s %-9s %s%n",
                    e.getRunId(),
                    e.isPassed() ? "PASS" : "FAIL",
                    e.getDurationMs() == null ? "-" : e.getDurationMs() + " ms",
                    e.getError() == null ? "" : e.getError());
        }
    }
}