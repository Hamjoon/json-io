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
     * Original System.out saved so it can be restored after each test.
     */
    private static PrintStream originalOut;

    /**
     * Captures the output produced by {@link JsonIo#main(String[])}.
     */
    private ByteArrayOutputStream outContent;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the real System.out for later restoration.
        originalOut = System.out;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Redirect System.out to an in‑memory stream before each test.
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original System.out after each test to avoid side effects.
        System.setOut(originalOut);
    }

    /**
     * Supplies the argument sets for {@link #testMainHandlesVariousArgumentArrays(String[], String)}.
     */
    private static Stream<Arguments> provideMainArguments() {
        return Stream.of(// --- MainMethodTests -------------------------------------------------
        Arguments.of(null, "null argument array – method should handle gracefully"), Arguments.of(new String[] {}, "empty argument array – normal execution"), Arguments.of(new String[] { "--help" }, "non‑empty argument array – arguments are ignored"), // --- MainMethodAdditionalTests --------------------------------------
        Arguments.of(new String[] { null }, "single‑element array containing null"), Arguments.of(new String[] { "", "   " }, "array with empty and whitespace‑only strings"), Arguments.of(generateLargeArgsArray(50), "large argument array (50 elements) – size must not affect output"));
    }

    /**
     * Helper that creates a {@code String[]} of the given size filled with dummy values.
     *
     * @param size number of elements
     * @return a new {@code String[]} containing {@code "--opt{i}"} strings
     */
    private static String[] generateLargeArgsArray(int size) {
        String[] arr = new String[size];
        for (int i = 0; i < size; i++) {
            arr[i] = "--opt" + i;
        }
        return arr;
    }

    @Test
    void testMainPrintsSupportedConversions() {
        // Arrange
        String[] args = {};
        // Act
        JsonIo.main(args);
        String output = outContent.toString(StandardCharsets.UTF_8);
        // Assert
        assertNotNull(output, "The output should not be null.");
        assertTrue(output.contains("json-io supported conversions"), "The output should contain the header line indicating supported conversions.");
        // The JSON printed by the method is pretty‑printed, so it should contain at least one opening brace.
        assertTrue(output.contains("{"), "The printed JSON should contain an opening brace '{'.");
    }

    /**
     * Parameterized test that covers all scenarios described in the JSON test‑case document.
     *
     * <p>Each argument set represents a different shape of the {@code args} array:
     * <ul>
     *   <li>{@code null} – the method must tolerate a null reference.</li>
     *   <li>empty array – normal execution path.</li>
     *   <li>array with {@code null} element, empty strings, whitespace strings, or many elements – the method must ignore them.</li>
     * </ul>
     * </p>
     *
     * @param args        the command‑line arguments to pass to {@link JsonIo#main(String[])}
     * @param description textual description used only for readability of the test report
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("provideMainArguments")
    void testMainHandlesVariousArgumentArrays(String[] args, String description) {
        // Act
        JsonIo.main(args);
        String output = outContent.toString(StandardCharsets.UTF_8);
        // Assert – the method must not throw and must always print the header and a JSON object.
        assertNotNull(output, "Output should never be null.");
        assertTrue(output.contains("json-io supported conversions"), "Header line must be present regardless of args: " + description);
        assertTrue(output.contains("{"), "Printed JSON must contain an opening brace regardless of args: " + description);
    }
}
