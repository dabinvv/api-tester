package com.example.apitester.cli;

import com.example.apitester.exception.CliException;

import java.nio.file.Path;

public final class CliHandler {

    public static final String USAGE = """
            Usage: java -jar api-tester.jar [options] <tests.json>

            Options:
              -h, --help     Show this help and exit
                  --no-color Disable colored output
                        --save     Save this run to the history database
                        --history  Show recent runs (no test file needed)
                        --test-history <name>
                                    Show recent results of one test
                        --db <file>
                                    History database (default: api-tester-history.db)

            Exit codes:
              0  all tests passed
              1  at least one test failed
              2  invalid usage or invalid test file
            """;

    private CliHandler() {
    }

    public static CliOptions parse(String[] args) {
        Path file = null;
        boolean help = false;
        boolean color = colorSupportedByDefault();
        boolean save = false;
        boolean history = false;
        String testHistory = null;
        Path database = Path.of("api-tester-history.db");

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "--save" -> save = true;
                case "--history" -> history = true;
                case "--test-history" -> testHistory = valueAfter(args, i++);
                case "--db" -> database = Path.of(valueAfter(args, i++));
                case "-h", "--help" -> help = true;
                case "--no-color" -> color = false;
                default -> {
                    if (arg.startsWith("-")) {
                        throw new CliException("Unknown option: " + arg);
                    }
                    if (file != null) {
                        throw new CliException("Only one test file can be given");
                    }
                    file = Path.of(arg);
                }
            }
        }

    if (!help && !history && testHistory == null && file == null) {
        throw new CliException("Missing test file");
    }
    return new CliOptions(file, help, color, save, history, testHistory, database);
}

private static String valueAfter(String[] args, int i) {
    if (i + 1 >= args.length) {
        throw new CliException(args[i] + " needs a value");
    }
    return args[i + 1];
}

    /** Color only when attached to a terminal and the NO_COLOR convention isn't set. */
    private static boolean colorSupportedByDefault() {
        return System.getenv("NO_COLOR") == null && System.console() != null;
    }
}
