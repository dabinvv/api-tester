package com.example.apitester.history;

public class TestRunRow {
    private Long id;
    private final String startedAt;
    private final long durationMs;

    public TestRunRow(String startedAt, long durationMs) {
        this.startedAt = startedAt;
        this.durationMs = durationMs;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStartedAt() { return startedAt; }
    public long getDurationMs() { return durationMs; }
}