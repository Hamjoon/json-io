package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import com.cedarsoftware.util.ClassUtilities;

@ExtendWith(MockitoExtension.class)
class MetaUtils_loadSetDefinition_Test {

    /**
     * Mocked static helper for {@link ClassUtilities}.
     */
    private MockedStatic<ClassUtilities> classUtilitiesMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test to avoid cross‑test interference.
        classUtilitiesMock = Mockito.mockStatic(ClassUtilities.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock.
        classUtilitiesMock.close();
    }

    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(// Normal behavior – mix of lines, comments, blanks
        Arguments.of("testSetDefinition1.txt", "# comment line\n" + "alpha\n" + // blank line
        "\n" + // trailing spaces
        "beta   \n" + // comment after whitespace
        "   # another comment\n" + "   gamma   \n", Arrays.asList("alpha", "beta", "gamma"), "File contains a mix of normal lines, comment lines, and blank lines."), // Leading/trailing whitespace and whitespace‑prefixed comments
        Arguments.of("testSetDefinition2.txt", "   first   \n" + "second\n" + "   # comment\n" + "   third   \n", Arrays.asList("first", "second", "third"), "Lines have leading/trailing whitespace and comments preceded by whitespace."), // Duplicate entries – LinkedHashSet removes duplicates
        Arguments.of("testSetDefinition3.txt", "once\n" + "twice\n" + // duplicate
        "once\n" + "three\n", Arrays.asList("once", "twice", "three"), "File contains duplicate entries; duplicates are eliminated."), // Empty file
        Arguments.of("emptySetDefinition.txt", "", Collections.emptyList(), "Empty file (no lines) should result in an empty set."), // Only comments and blanks
        Arguments.of("commentsOnly.txt", "# comment 1\n" + "# comment 2\n" + "\n" + "   # indented comment\n", Collections.emptyList(), "File contains only comment lines and blank lines."), // Unicode and special characters
        Arguments.of("unicodeSet.txt", "café\n" + "naïve\n" + "こんにちは\n" + "😀\n", Arrays.asList("café", "naïve", "こんにちは", "😀"), "File includes Unicode characters and emojis."), // Windows CRLF line endings
        Arguments.of("windowsLines.txt", "winAlpha\r\n" + "winBeta\r\n" + "winGamma\r\n", Arrays.asList("winAlpha", "winBeta", "winGamma"), "File uses Windows style CRLF line endings."), // UTF‑8 BOM handling (BOM is \uFEFF)
        Arguments.of("bomSet.txt", "\uFEFFbomFirst\n" + "bomSecond\n", Arrays.asList("\uFEFFbomFirst", "bomSecond"), "File starts with a UTF‑8 Byte Order Mark."), // Large file (1000 distinct lines)
        Arguments.of("largeSet.txt", generateLargeFileContent(1000), generateLargeFileExpected(1000), "Large file with 1000 distinct lines; order must be preserved."));
    }

    /**
     * Helper to generate a large file content string (line‑separated).
     */
    private static String generateLargeFileContent(int lines) {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= lines; i++) {
            sb.append("line").append(i).append('\n');
        }
        return sb.toString();
    }

    /**
     * Helper to generate the expected list for the large file.
     */
    private static List<String> generateLargeFileExpected(int lines) {
        List<String> list = new ArrayList<>(lines);
        for (int i = 1; i <= lines; i++) {
            list.add("line" + i);
        }
        return list;
    }

    private static Stream<Arguments> errorCasesProvider() {
        return Stream.of(Arguments.of("nonexistent_resource.txt", new RuntimeException("I/O failure"), "Missing resource should cause IllegalArgumentException"), Arguments.of("restricted_resource.txt", new SecurityException("Access denied"), "SecurityException should be wrapped"), Arguments.of("runtimeErrorResource.txt", new IllegalStateException("Unexpected state"), "Unexpected RuntimeException should be wrapped"));
    }

    @Test
    void loadSetDefinition_parsesFileCorrectly() {
        // GIVEN
        final String resName = "config/test.txt";
        final String fileContents = "# This is a comment line\n" + "valueOne\n" + // blank line should be ignored
        "\n" + // leading/trailing whitespace should be trimmed
        "   valueTwo   \n" + // comment after whitespace should be ignored
        "   # another comment\n" + "valueThree\n";
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenReturn(fileContents);
        // WHEN
        Set<String> result = MetaUtils.loadSetDefinition(resName);
        // THEN
        assertNotNull(result, "Resulting set must not be null");
        // LinkedHashSet preserves insertion order, so we can assert the exact order.
        Set<String> expected = new LinkedHashSet<>();
        expected.add("valueOne");
        expected.add("valueTwo");
        expected.add("valueThree");
        assertEquals(expected, result, "The set should contain only the non‑comment, non‑blank lines in order");
    }

    @Test
    void loadSetDefinition_throwsIllegalArgumentExceptionWhenResourceCannotBeRead() {
        // GIVEN
        final String resName = "config/missing.txt";
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenThrow(new RuntimeException("I/O failure"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.loadSetDefinition(resName), "Method should wrap any exception in an IllegalArgumentException");
        assertTrue(ex.getMessage().contains(resName), "Exception message should contain the resource name for easier debugging");
    }

    /* --------------------------------------------------------------
     *  Normal / happy‑path scenarios (parameterized)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("normalCasesProvider")
    void loadSetDefinition_normalBehavior(String resName, String fileContents, List<String> expected, String description) {
        // GIVEN
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenReturn(fileContents);
        // WHEN
        Set<String> result = MetaUtils.loadSetDefinition(resName);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertEquals(new LinkedHashSet<>(expected), result, "The set should contain only the expected non‑comment, non‑blank trimmed lines in insertion order");
    }

    /* --------------------------------------------------------------
     *  Error / exceptional scenarios (parameterized)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("errorCasesProvider")
    void loadSetDefinition_errorHandling(String resName, RuntimeException toThrow, String description) {
        // GIVEN
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenThrow(toThrow);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.loadSetDefinition(resName), "Method should wrap any exception in IllegalArgumentException");
        assertTrue(ex.getMessage().contains(resName), "Exception message should contain the resource name for easier debugging");
    }

    /* --------------------------------------------------------------
     *  Specific edge‑case tests that cannot be expressed with the
     *  generic providers above.
     * -------------------------------------------------------------- */
    @Test
    void loadSetDefinition_nullResourceName() {
        // GIVEN
        String resName = null;
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenThrow(new NullPointerException("null name"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.loadSetDefinition(resName));
        assertTrue(ex.getMessage().contains("null"), "Exception message should indicate a problem with the resource name");
    }

    @Test
    void loadSetDefinition_emptyStringResourceName() {
        // GIVEN
        String resName = "";
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenThrow(new IllegalArgumentException("empty name"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.loadSetDefinition(resName));
        assertTrue(ex.getMessage().contains(resName), "Exception message should contain the (empty) resource name");
    }

    @Test
    void loadSetDefinition_whitespaceOnlyResourceName() {
        // GIVEN
        String resName = "   ";
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenThrow(new IllegalArgumentException("blank name"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.loadSetDefinition(resName));
        assertTrue(ex.getMessage().contains(resName.trim()), "Exception message should reference the problematic resource name");
    }

    @Test
    void loadSetDefinition_nullContentReturned() {
        // GIVEN
        String resName = "nullContentResource.txt";
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenReturn(// simulate buggy loader
        null);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.loadSetDefinition(resName));
        assertTrue(ex.getMessage().contains(resName), "Exception message should contain the resource name when content is null");
    }
}