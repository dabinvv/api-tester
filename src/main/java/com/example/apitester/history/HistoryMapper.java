package com.example.apitester.history;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface HistoryMapper {

    @Update("""
            CREATE TABLE IF NOT EXISTS test_run (
                id          INTEGER PRIMARY KEY,
                started_at  TEXT    NOT NULL,
                duration_ms INTEGER NOT NULL
            )
            """)
    void createRunTable();

    @Update("""
            CREATE TABLE IF NOT EXISTS test_result (
                id          INTEGER PRIMARY KEY,
                run_id      INTEGER NOT NULL REFERENCES test_run(id),
                test_name   TEXT    NOT NULL,
                passed      INTEGER NOT NULL,
                duration_ms INTEGER,
                error       TEXT
            )
            """)
    void createResultTable();

    @Insert("INSERT INTO test_run (started_at, duration_ms) VALUES (#{startedAt}, #{durationMs})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertRun(TestRunRow run);

    @Insert("""
            INSERT INTO test_result (run_id, test_name, passed, duration_ms, error)
            VALUES (#{runId}, #{testName}, #{passed},
                    #{durationMs,jdbcType=INTEGER}, #{error,jdbcType=VARCHAR})
            """)
    void insertResult(@Param("runId") long runId,
                      @Param("testName") String testName,
                      @Param("passed") boolean passed,
                      @Param("durationMs") Long durationMs,
                      @Param("error") String error);

    @Select("""
            SELECT r.id, r.started_at, r.duration_ms,
                   SUM(t.passed)            AS passed,
                   COUNT(*) - SUM(t.passed) AS failed
            FROM test_run r
            JOIN test_result t ON t.run_id = r.id
            GROUP BY r.id, r.started_at, r.duration_ms
            ORDER BY r.id DESC
            LIMIT 20
            """)
    List<RunSummary> findRecentRuns();

    @Select("""
            SELECT run_id, passed, duration_ms, error
            FROM test_result
            WHERE test_name = #{name}
            ORDER BY run_id DESC
            LIMIT 20
            """)
    List<TestHistoryEntry> findByTestName(String name);
}