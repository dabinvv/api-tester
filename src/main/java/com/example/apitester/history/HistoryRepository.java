package com.example.apitester.history;

import com.example.apitester.model.AssertionOutcome;
import com.example.apitester.model.TestResult;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class HistoryRepository {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final SqlSessionFactory factory;

    public HistoryRepository(Path databaseFile) {
        UnpooledDataSource dataSource = new UnpooledDataSource(
                "org.sqlite.JDBC", "jdbc:sqlite:" + databaseFile, null, null);
        Configuration config = new Configuration(
                new Environment("default", new JdbcTransactionFactory(), dataSource));
        config.setMapUnderscoreToCamelCase(true);
        config.addMapper(HistoryMapper.class);
        factory = new SqlSessionFactoryBuilder().build(config);

        try (SqlSession session = factory.openSession(true)) {
            HistoryMapper mapper = session.getMapper(HistoryMapper.class);
            mapper.createRunTable();
            mapper.createResultTable();
        }
    }

    public void save(List<TestResult> results, long elapsedMs) {
        try (SqlSession session = factory.openSession()) {
            HistoryMapper mapper = session.getMapper(HistoryMapper.class);
            TestRunRow run = new TestRunRow(LocalDateTime.now().format(TIME), elapsedMs);
            mapper.insertRun(run);
            for (TestResult result : results) {
                mapper.insertResult(run.getId(), result.testName(), result.passed(),
                        result.durationMs(), failureReason(result));
            }
            session.commit();
        }
    }

    public List<RunSummary> recentRuns() {
        try (SqlSession session = factory.openSession()) {
            return session.getMapper(HistoryMapper.class).findRecentRuns();
        }
    }

    public List<TestHistoryEntry> historyOf(String testName) {
        try (SqlSession session = factory.openSession()) {
            return session.getMapper(HistoryMapper.class).findByTestName(testName);
        }
    }

    private static String failureReason(TestResult result) {
        if (result.passed()) {
            return null;
        }
        if (result.error() != null) {
            return result.error();
        }
        return result.outcomes().stream()
                .filter(o -> !o.passed())
                .map(AssertionOutcome::message)
                .collect(Collectors.joining("; "));
    }
}