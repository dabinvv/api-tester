package com.example.apitester.history;

public class RunSummary {
    private long id;
    private String startedAt;
    private int passed;
    private int failed;
    private long durationMs;

    public long getId() { return id; }
    public String getStartedAt() { return startedAt; }
    public int getPassed() { return passed; }
    public int getFailed() { return failed; }
    public long getDurationMs() { return durationMs; }
}