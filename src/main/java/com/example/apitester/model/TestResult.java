package com.example.apitester.model;

import java.util.List;

public record TestResult(String testName, List<AssertionOutcome> outcomes, String error, Long durationMs) {

    public static TestResult completed(String testName, List<AssertionOutcome> outcomes) {
        return new TestResult(testName, outcomes, null, null);
    }

    public static TestResult completed(String testName, List<AssertionOutcome> outcomes, long durationMs) {
        return new TestResult(testName, outcomes, null, durationMs);
    }

    public static TestResult errored(String testName, String error) {
        return new TestResult(testName, List.of(), error, null);
    }

    public boolean passed() {
        return error == null && outcomes.stream().allMatch(AssertionOutcome::passed);
    }
}