package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.logging.Handler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import java.util.logging.StreamHandler;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonIo_main_Test {

    /**
     * Captures the log output produced by {@link JsonIo#main(String[])}
     */
    private static ByteArrayOutputStream logCapture;

    private static Handler testHandler;

    private static Logger jsonIoLogger;

    @BeforeAll
    static void setupBeforeAll() {
        // Set up a logger handler that writes to an in‑memory stream.
        logCapture = new ByteArrayOutputStream();
        testHandler = new StreamHandler(logCapture, new SimpleFormatter());
        jsonIoLogger = Logger.getLogger(JsonIo.class.getName());
        // Prevent duplicate output to the console.
        jsonIoLogger.setUseParentHandlers(false);
        jsonIoLogger.addHandler(testHandler);
        // Ensure the logger records INFO level messages (the default is fine, but be explicit).
        jsonIoLogger.setLevel(java.util.logging.Level.INFO);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Clear any previous log content before each test.
        logCapture.reset();
    }

    @AfterEach
    void teardownAfterEach() {
        // Flush the handler so that any buffered log records are written to the stream.
        testHandler.flush();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clean up the logger configuration.
        jsonIoLogger.removeHandler(testHandler);
        testHandler.close();
    }

    /**
     * Supplies a wide range of argument arrays to the parameterised test.
     */
    private static Stream<Arguments> provideArgumentArrays() {
        return Stream.of(Arguments.of("empty array", new String[] {}), Arguments.of("non‑empty array", new String[] { "foo", "bar" }), Arguments.of("null array reference", null), Arguments.of("array containing null element", new String[] { null, "test" }), Arguments.of("large array (1000 elements)", new String[1000]), Arguments.of("unicode & control characters", new String[] { "αβγ", "\n\t" }));
    }

    @Test
    void testMainProducesSupportedConversionsLog() {
        // Act – invoke the focal method.
        JsonIo.main(new String[0]);
        // Flush the handler to make sure all log messages are in the stream.
        testHandler.flush();
        // Convert captured bytes to a string.
        String logged = logCapture.toString(StandardCharsets.UTF_8);
        // Assert that the expected informational messages are present.
        assertTrue(logged.contains("json-io supported conversions"), "Log should contain the header about supported conversions");
        // The JSON representation of the supported conversions should start with a '[' or '{'.
        assertTrue(logged.contains("[") || logged.contains("{"), "Log should contain a JSON representation of the supported conversions");
    }

    /* -------------------------------------------------------------
     *  Parameterised tests – verify that the method works for many
     *  different argument arrays (the implementation completely
     *  ignores the argument values).
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: args = {1}")
    @MethodSource("provideArgumentArrays")
    void testMainProducesSupportedConversionsLog_ForVariousArgs(String description, String[] args) {
        // Act – invoke the focal method.
        JsonIo.main(args);
        // Flush the handler to make sure all log messages are in the stream.
        testHandler.flush();
        // Convert captured bytes to a string.
        String logged = logCapture.toString(StandardCharsets.UTF_8);
        // -----------------------------------------------------------------
        // Common expectations for *all* argument variations
        // -----------------------------------------------------------------
        assertTrue(logged.contains("json-io supported conversions"), "Log should contain the header about supported conversions");
        // The JSON representation should be non‑empty and start with '[' or '{'.
        // We locate the second INFO line (the JSON) by searching for the first '[' or '{'.
        int jsonStart = logged.indexOf('[');
        if (jsonStart == -1) {
            jsonStart = logged.indexOf('{');
        }
        assertTrue(jsonStart > 0, "Log should contain a JSON representation of the supported conversions");
        String jsonPart = logged.substring(jsonStart).trim();
        assertFalse(jsonPart.isEmpty(), "Extracted JSON part must not be empty");
        assertTrue(jsonPart.startsWith("[") || jsonPart.startsWith("{"), "JSON should start with '[' or '{'");
        // No exception should have been thrown – the test would have failed already.
    }

    @Test
    void testMainProducesPrettyPrintedJson() {
        JsonIo.main(new String[0]);
        testHandler.flush();
        String logged = logCapture.toString(StandardCharsets.UTF_8);
        // The JSON string is the second INFO line – it must contain line breaks.
        assertTrue(logged.contains("\n"), "Pretty‑printed JSON should contain at least one newline character");
        // Also check that there is indentation (two spaces after a newline is typical).
        assertTrue(logged.matches("(?s).*\\n\\s{2,}.*"), "Pretty‑printed JSON should contain indentation spaces after a newline");
    }

    @Test
    void testMainDoesNotEmitTypeMetadata() {
        JsonIo.main(new String[0]);
        testHandler.flush();
        String logged = logCapture.toString(StandardCharsets.UTF_8);
        assertFalse(logged.contains("@type"), "JSON output must not contain the '@type' field when showTypeInfoNever() is used");
    }

    @Test
    void testMainEmitsValidJsonThatCanBeParsed() throws Exception {
        JsonIo.main(new String[0]);
        testHandler.flush();
        String logged = logCapture.toString(StandardCharsets.UTF_8);
        // Extract the JSON part (same technique as in the parameterised test).
        int jsonStart = logged.indexOf('[');
        if (jsonStart == -1) {
            jsonStart = logged.indexOf('{');
        }
        assertTrue(jsonStart > 0, "Log should contain a JSON representation");
        String json = logged.substring(jsonStart).trim();
        // Use Jackson's ObjectMapper to verify syntactic validity.
        ObjectMapper mapper = new ObjectMapper();
        assertDoesNotThrow(() -> mapper.readTree(json), "The JSON string logged by JsonIo.main must be syntactically valid");
    }
}