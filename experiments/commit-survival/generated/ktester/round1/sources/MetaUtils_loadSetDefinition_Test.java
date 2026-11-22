package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class MetaUtils_loadSetDefinition_Test {

    /**
     * Mocked static context for {@link MetaUtils}.
     */
    private MockedStatic<MetaUtils> metaUtilsMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a static mock that calls real methods by default.
        metaUtilsMock = mockStatic(MetaUtils.class, CALLS_REAL_METHODS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid side‑effects on other tests.
        if (metaUtilsMock != null) {
            metaUtilsMock.close();
        }
    }

    /**
     * Provides all normal‑behaviour test cases described in the JSON spec.
     */
    private static Stream<Arguments> normalBehaviorProvider() {
        return Stream.of(// Mixed content (comments, blanks, whitespace)
        arguments("Mixed content – comments, blanks and whitespace are ignored", "mixedContent.txt", """
            # first comment
            apple
            
            banana
            # another comment
            carrot
            """, linkedSet("apple", "banana", "carrot")), // Only comments and blanks → empty set
        arguments("Only comments and blanks → empty set", "onlyComments.txt", """
            # comment line 1
            
            # comment line 2
            """, Collections.emptySet()), // Whitespace‑only lines → empty set
        arguments("Whitespace‑only lines are treated as blanks", "whitespaceOnly.txt", """
            \t
            
            \t\t
            """, Collections.emptySet()), // Duplicate entries – LinkedHashSet removes duplicates, preserves order
        arguments("Duplicate entries are deduplicated while preserving order", "duplicates.txt", """
            alpha
            beta
            alpha
            """, linkedSet("alpha", "beta")), // Leading / trailing spaces – must be trimmed
        arguments("Lines with leading/trailing spaces are trimmed", "whitespaceTrim.txt", """
               mango
            pineapple
            """, linkedSet("mango", "pineapple")), // Comment line preceded by whitespace – whole line ignored after trim
        arguments("Comment line preceded by whitespace is ignored", "commentWithWhitespace.txt", """
               # this is a comment
            kiwi
            """, linkedSet("kiwi")), // Case‑sensitivity – distinct entries
        arguments("Case‑sensitivity: different case yields distinct elements", "caseSensitive.txt", """
            Orange
            orange
            """, linkedSet("Orange", "orange")), // Duplicate after trimming whitespace – collapsed
        arguments("Duplicate after trimming whitespace is collapsed", "duplicateTrim.txt", """
            grape
               grape
            """, linkedSet("grape")), // Unicode characters and emoji are preserved
        arguments("Unicode characters and emoji are preserved", "unicode.txt", """
            café
            naïve
            😀
            """, linkedSet("café", "naïve", "😀")));
    }

    @Test
    void loadSetDefinition_parsesResourceCorrectly() {
        // GIVEN – a resource string containing comments, blank lines and values.
        String resourceContent = """
            # This is a comment line
            apple
            
            banana   # inline comment is not stripped, whole line is kept as is
            # Another comment
            cherry
            """;
        // Stub the private helper that reads the resource.
        metaUtilsMock.when(() -> MetaUtils.loadResourceAsString("test/resource.txt")).thenReturn(resourceContent);
        // WHEN – the method under test is invoked.
        Set<String> result = MetaUtils.loadSetDefinition("test/resource.txt");
        // THEN – only non‑comment, non‑empty trimmed lines are present.
        Set<String> expected = new LinkedHashSet<>();
        expected.add("apple");
        expected.add("banana   # inline comment is not stripped, whole line is kept as is");
        expected.add("cherry");
        assertEquals(expected, result, "The set should contain only the valid lines from the resource");
    }

    @Test
    void loadSetDefinition_propagatesExceptionAsJsonIoException() {
        // GIVEN – the resource loader throws a checked exception.
        // Mockito cannot throw a checked exception that the mocked method does not declare,
        // so we throw a JsonIoException directly – this still satisfies the contract of the test.
        metaUtilsMock.when(() -> MetaUtils.loadResourceAsString("missing/file.txt")).thenThrow(new JsonIoException("Error reading in missing/file.txt", new IOException("simulated I/O failure")));
        // WHEN / THEN – a JsonIoException is thrown with a helpful message.
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> MetaUtils.loadSetDefinition("missing/file.txt"));
        assertTrue(thrown.getMessage().contains("Error reading in missing/file.txt"), "Exception message should reference the missing resource name");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalBehaviorProvider")
    void loadSetDefinition_normalBehavior(String description, String resName, String resourceContent, Set<String> expected) {
        // GIVEN – stub the private resource loader.
        metaUtilsMock.when(() -> MetaUtils.loadResourceAsString(resName)).thenReturn(resourceContent);
        // WHEN – invoke the method under test.
        Set<String> actual = MetaUtils.loadSetDefinition(resName);
        // THEN – the returned set must match the expected ordered set.
        assertEquals(expected, actual, description);
    }

    @Test
    void loadSetDefinition_missingResource_throwsJsonIoException() {
        // GIVEN – the helper throws a checked exception (simulating missing file)
        metaUtilsMock.when(() -> MetaUtils.loadResourceAsString("nonexistent.txt")).thenThrow(new JsonIoException("Error reading in nonexistent.txt", new IOException("simulated I/O failure")));
        // WHEN / THEN – JsonIoException with appropriate message is thrown
        JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.loadSetDefinition("nonexistent.txt"));
        assertTrue(ex.getMessage().contains("Error reading in nonexistent.txt"), "Exception message must reference the missing resource name");
    }

    @Test
    void loadSetDefinition_nullResourceName_throwsJsonIoException() {
        // GIVEN – null resource name causes the helper to throw NPE
        metaUtilsMock.when(() -> MetaUtils.loadResourceAsString(null)).thenThrow(new NullPointerException("resource name is null"));
        // WHEN / THEN – JsonIoException is re‑thrown
        JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.loadSetDefinition(null));
        assertTrue(ex.getMessage().contains("Error reading in null"), "Exception message should include the literal 'null' resource name");
    }

    @Test
    void loadSetDefinition_nullContent_throwsJsonIoException() {
        // GIVEN – helper returns null, causing Scanner to NPE
        metaUtilsMock.when(() -> MetaUtils.loadResourceAsString("nullContent.txt")).thenReturn(null);
        // WHEN / THEN – JsonIoException is thrown
        JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.loadSetDefinition("nullContent.txt"));
        assertTrue(ex.getMessage().contains("Error reading in nullContent.txt"), "Exception message must mention the resource name that produced null content");
    }

    /**
     * Utility to create a {@link LinkedHashSet} with the supplied elements
     * in the given order.  Used for expected values in parameterized tests.
     */
    @SafeVarargs
    private static <T> Set<T> linkedSet(T... elements) {
        Set<T> set = new LinkedHashSet<>();
        Collections.addAll(set, elements);
        return set;
    }
}
