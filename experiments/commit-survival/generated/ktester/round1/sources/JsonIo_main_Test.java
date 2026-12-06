package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonIo_main_Test {

    /**
     * Original {@code System.out} saved before the test suite runs.
     */
    private static PrintStream originalOut;

    /**
     * Buffer that captures everything written to {@code System.out} during a test.
     */
    private ByteArrayOutputStream capturedOut;

    /**
     * A {@code PrintStream} that writes into {@link #capturedOut}.
     */
    private PrintStream testOut;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the real System.out so we can restore it later.
        originalOut = System.out;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh buffer for each test and redirect System.out to it.
        capturedOut = new ByteArrayOutputStream();
        testOut = new PrintStream(capturedOut, true, StandardCharsets.UTF_8);
        System.setOut(testOut);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore System.out after each test to avoid side‑effects on other tests.
        System.setOut(originalOut);
        // Close the test stream.
        testOut.close();
    }

    /**
     * Supplies the argument arrays required by {@link #testMainHandlesVariousArgumentArrays}.
     *
     * @return a stream of {@link Arguments} where each entry consists of:
     *         <ul>
     *           <li>a {@code String[]} to pass to {@code JsonIo.main}</li>
     *           <li>a short description for the test case</li>
     *         </ul>
     */
    private static Stream<Arguments> provideMainArguments() {
        // 1. null argument array
        Arguments nullArgs = Arguments.of(null, "null array");
        // 2. empty array
        Arguments emptyArgs = Arguments.of(new String[0], "empty array");
        // 3. single non‑empty argument
        Arguments singleArg = Arguments.of(new String[] { "arg" }, "single non‑empty argument");
        // 4. array containing a null element
        Arguments arrayWithNull = Arguments.of(new String[] { null }, "array with single null element");
        // 5. array containing an empty string
        Arguments arrayWithEmptyString = Arguments.of(new String[] { "" }, "array with empty string");
        // 6. array with typical command‑line looking strings
        Arguments cmdLikeArgs = Arguments.of(new String[] { "-Ddebug=true", "--config=path/to/file", "   " }, "command‑line‑style arguments");
        // 7. larger array (10 elements) – to show that size does not matter
        Arguments tenArgs = Arguments.of(new String[] { "a1", "a2", "a3", "a4", "a5", "a6", "a7", "a8", "a9", "a10" }, "ten arguments");
        // 8. very large array (100 elements) – stress test for argument count
        String[] hundred = new String[100];
        for (int i = 0; i < hundred.length; i++) {
            hundred[i] = "arg" + (i + 1);
        }
        Arguments hundredArgs = Arguments.of(hundred, "hundred arguments");
        return Stream.of(nullArgs, emptyArgs, singleArg, arrayWithNull, arrayWithEmptyString, cmdLikeArgs, tenArgs, hundredArgs);
    }

    @Test
    @DisplayName("JsonIo.main prints supported conversions JSON")
    void testMainPrintsSupportedConversions() {
        // GIVEN – no special pre‑conditions; the method uses default arguments.
        // WHEN – invoke the main method with an empty argument array.
        assertDoesNotThrow(() -> JsonIo.main(new String[0]), "JsonIo.main should not throw any exception");
        // THEN – capture the output and verify it contains the expected markers.
        String output = capturedOut.toString(StandardCharsets.UTF_8);
        assertNotNull(output, "Captured output should not be null");
        assertFalse(output.isEmpty(), "Captured output should not be empty");
        // The method prints two lines: a description and the JSON string.
        // Verify that both are present.
        assertTrue(output.contains("json-io supported conversions (source type to target types):"), "Output should contain the description line");
        // The JSON is produced by JsonIo.toJson; it must start with '[' or '{'.
        // A simple sanity check is that the output contains a '[' character (list of conversions).
        assertTrue(output.contains("[") || output.contains("{"), "Output should contain JSON data (a '[' or '{' character)");
    }

    /**
     * Parameterized test that runs {@link JsonIo#main(String[])} with a wide range of
     * argument arrays (including {@code null}) and checks the printed output.
     *
     * @param args        the argument array supplied to {@code main}
     * @param description a short description used only for readability of the test case
     */
    @ParameterizedTest(name = "[{index}] args: {1}")
    @MethodSource("provideMainArguments")
    void testMainHandlesVariousArgumentArrays(String[] args, String description) {
        // GIVEN – the test harness already redirects System.out to {@link #capturedOut}.
        // WHEN – invoke the main method with the supplied arguments.
        assertDoesNotThrow(() -> JsonIo.main(args), () -> "JsonIo.main should not throw for args: " + description);
        // THEN – verify the captured output.
        String output = capturedOut.toString(StandardCharsets.UTF_8);
        assertNotNull(output, "Captured output should not be null");
        assertFalse(output.isEmpty(), "Captured output should not be empty");
        // The method prints a description line followed by a JSON string.
        assertTrue(output.contains("json-io supported conversions (source type to target types):"), "Output should contain the description line");
        // Simple sanity check that JSON data is present – it must start with '[' or '{'.
        assertTrue(output.contains("[") || output.contains("{"), "Output should contain JSON data (a '[' or '{' character)");
    }
}
