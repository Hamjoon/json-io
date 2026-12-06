package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import com.cedarsoftware.util.ClassUtilities;

@ExtendWith(MockitoExtension.class)
class MetaUtils_loadSetDefinition_Test {

    /**
     * Mocked static version of {@link ClassUtilities}.
     */
    private MockedStatic<ClassUtilities> classUtilitiesMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test to avoid cross‑test interference.
        classUtilitiesMock = Mockito.mockStatic(ClassUtilities.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock so that other tests (or the JVM) are not affected.
        if (classUtilitiesMock != null) {
            classUtilitiesMock.close();
        }
    }

    private static Stream<Arguments> normalLineHandlingProvider() {
        return Stream.of(Arguments.of("File contains three non‑comment, non‑blank lines.", "testSet.txt", """
            apple
            banana
            cherry
            """, List.of("apple", "banana", "cherry")), Arguments.of("File contains comment lines and normal lines.", "testSetWithComments.txt", """
            # this is a comment
            dog
            
            # another comment
            cat
            """, List.of("dog", "cat")), Arguments.of("File contains blank lines interleaved with valid entries.", "testSetBlankLines.txt", """
            one
            
            two
            
            """, List.of("one", "two")), Arguments.of("File is completely empty.", "emptySet.txt", // no characters at all
        "", // empty expected list
        List.of()));
    }

    private static Stream<Arguments> exceptionHandlingProvider() {
        return Stream.of(Arguments.of("Passing null as resName triggers NullPointerException", null, new NullPointerException("simulated NPE")), Arguments.of("Non‑existent resource name", "nonexistent.txt", new RuntimeException("simulated missing file")), Arguments.of("Empty string as resource name", "", new IllegalArgumentException("simulated empty name")), Arguments.of("SecurityException while loading resource", "restricted.txt", new SecurityException("simulated security violation")));
    }

    @Test
    void loadSetDefinition_parsesFileCorrectly() {
        // GIVEN – a resource string that contains comments, blank lines and normal entries.
        String resourceContent = """
            # This is a comment line
            apple
            
            banana
            # Another comment
            cherry
            """;
        // Mock the static call that reads the resource.
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(eq("config/sample.txt"))).thenReturn(resourceContent);
        // WHEN – the method under test is invoked.
        Set<String> result = MetaUtils.loadSetDefinition("config/sample.txt");
        // THEN – the returned set contains only the non‑comment, non‑blank trimmed lines.
        assertNotNull(result, "Resulting set should never be null");
        assertEquals(3, result.size(), "Exactly three valid entries are expected");
        assertTrue(result.contains("apple"));
        assertTrue(result.contains("banana"));
        assertTrue(result.contains("cherry"));
    }

    @Test
    void loadSetDefinition_throwsIllegalArgumentExceptionWhenResourceCannotBeRead() {
        // GIVEN – the underlying utility throws an exception (simulating a missing file, I/O error, etc.).
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(eq("config/missing.txt"))).thenThrow(new RuntimeException("simulated I/O failure"));
        // WHEN / THEN – the wrapper converts it to an IllegalArgumentException with a helpful message.
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.loadSetDefinition("config/missing.txt"));
        assertTrue(ex.getMessage().contains("Error reading in config/missing.txt"), "Exception message should reference the problematic resource name");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalLineHandlingProvider")
    void loadSetDefinition_parsesLinesCorrectly(String description, String resName, String resourceContent, List<String> expectedOrder) {
        // GIVEN – a mocked resource content
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(eq(resName))).thenReturn(resourceContent);
        // WHEN – the method under test is invoked.
        Set<String> result = MetaUtils.loadSetDefinition(resName);
        // THEN – the set contains exactly the expected elements in insertion order.
        assertNotNull(result, "Resulting set must never be null");
        assertEquals(expectedOrder.size(), result.size(), "Result size does not match expected for case: " + description);
        // LinkedHashSet preserves order, so we can compare directly.
        assertEquals(new LinkedHashSet<>(expectedOrder), result, "Resulting set does not match expected order for case: " + description);
    }

    @Test
    void loadSetDefinition_eliminatesDuplicatesPreservingFirstOccurrence() {
        // GIVEN – a file with duplicate entries.
        String resourceContent = """
            alpha
            beta
            alpha   // duplicate, should be ignored
            gamma
            beta    // duplicate, should be ignored
            """;
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(eq("duplicateLines.txt"))).thenReturn(resourceContent);
        // WHEN
        Set<String> result = MetaUtils.loadSetDefinition("duplicateLines.txt");
        // THEN – duplicates are removed, order of first appearance is kept.
        List<String> expected = List.of("alpha", "beta", "gamma");
        assertEquals(new LinkedHashSet<>(expected), result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionHandlingProvider")
    void loadSetDefinition_wrapsExceptionsInIllegalArgumentException(String description, String resName, RuntimeException toThrow) {
        // GIVEN – the static utility throws the supplied exception.
        if (resName == null) {
            classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(isNull())).thenThrow(toThrow);
        } else {
            classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(eq(resName))).thenThrow(toThrow);
        }
        // WHEN / THEN – the wrapper converts it to IllegalArgumentException.
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.loadSetDefinition(resName), "Expected IllegalArgumentException for case: " + description);
        assertTrue(ex.getMessage().contains("Error reading in"), "Exception message should contain the resource name for case: " + description);
    }
}