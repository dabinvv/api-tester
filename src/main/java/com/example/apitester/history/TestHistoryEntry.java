package com.example.apitester.history;

public class TestHistoryEntry {
    private long runId;
    private boolean passed;
    private Long durationMs;
    private String error;

    public long getRunId() { return runId; }
    public boolean isPassed() { return passed; }
    public Long getDurationMs() { return durationMs; }
    public String getError() { return error; }
}