package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.*;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_Test {

    /**
     * Holds a copy of the original static map so we can restore it after each test.
     */
    private static Map<String, String> originalAliasMap;

    /**
     * Cached reflective access to the private static field.
     */
//     private static final Field BASE_ALIAS_MAPPINGS_FIELD;

    @BeforeAll
    static void setupBeforeAll() {
        // Capture the state of the static map once for the whole test run.
        originalAliasMap = new HashMap<>(getBaseAliasMap());
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure each test starts with a clean copy of the original map.
        setBaseAliasMap(originalAliasMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the map to the original state after each test to avoid side‑effects.
        setBaseAliasMap(originalAliasMap);
    }

    /**
     * Provides test data for the parameterised removal tests.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>pattern – the wildcard pattern passed to the method under test</li>
     *   <li>initialKeys – a {@link Set} of keys to pre‑populate {@code BASE_ALIAS_MAPPINGS}</li>
     *   <li>expectedRemaining – a {@link Set} of keys that must remain after removal</li>
     *   <li>expectedException – the exception class expected (or {@code null} if none)</li>
     * </ul>
     */
    private static Stream<Arguments> removalScenarios() {
        Set<String> commonKeys = Set.of("com.example.MyService", "com.example.AnotherService", "com.example.MyRepo", "org.other.OtherClass");
        return Stream.of(// Matching behavior – wildcard in the middle
        Arguments.of("com.example.*Service", commonKeys, Set.of("com.example.MyRepo", "org.other.OtherClass"), null), // Matching behavior – wildcard at the beginning
        Arguments.of("*Service", commonKeys, Set.of("com.example.MyRepo", "org.other.OtherClass"), null), // Exact match removal
        Arguments.of("com.example.MyService", commonKeys, Set.of("com.example.AnotherService", "com.example.MyRepo", "org.other.OtherClass"), null), // Pattern matches nothing
        Arguments.of("non.existent.*", commonKeys, commonKeys, null), // Wildcard that matches all entries
        Arguments.of("*", commonKeys, Set.of(), null), // Empty pattern string – matches only the empty string, so nothing is removed
        Arguments.of("", commonKeys, commonKeys, null), // Case‑sensitivity verification (no removal)
        Arguments.of("COM.EXAMPLE.*SERVICE", commonKeys, commonKeys, null), // Multiple wildcard segments
        Arguments.of("com.*.*Repo", commonKeys, Set.of("com.example.MyService", "com.example.AnotherService", "org.other.OtherClass"), null), // Special regex characters treated literally (no removal)
        Arguments.of("com.example.MyService$", commonKeys, commonKeys, null), // Null pattern – should propagate NPE
        Arguments.of(null, commonKeys, null, NullPointerException.class), // Invalid regex after conversion – should propagate PatternSyntaxException
        Arguments.of("[InvalidPattern", commonKeys, null, PatternSyntaxException.class));
    }

    /**
     * Replaces the current map with the supplied one (used for restoring state).
     */
    private static void setBaseAliasMap(Map<String, String> map) {
        try {
            // The field is a reference to a mutable map; we clear it and putAll the supplied entries.
            Map<String, String> target = getBaseAliasMap();
            target.clear();
            target.putAll(map);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    @Test
    void testRemoveMatchingWildcardPattern() {
        // Arrange – add a few permanent aliases
        WriteOptionsBuilder.addPermanentAlias(String.class, "StrAlias");
        WriteOptionsBuilder.addPermanentAlias(Integer.class, "IntAlias");
        WriteOptionsBuilder.addPermanentAlias(java.util.Date.class, "DateAlias");
        assertTrue(getBaseAliasMap().containsKey(String.class.getName()));
        assertTrue(getBaseAliasMap().containsKey(Integer.class.getName()));
        assertTrue(getBaseAliasMap().containsKey(java.util.Date.class.getName()));
        // Act – remove all aliases whose class name starts with "java.util."
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("java.util.*");
        // Assert – only the java.util.Date entry should be gone
        assertTrue(getBaseAliasMap().containsKey(String.class.getName()));
        assertTrue(getBaseAliasMap().containsKey(Integer.class.getName()));
        assertFalse(getBaseAliasMap().containsKey(java.util.Date.class.getName()));
    }

    @Test
    void testRemoveExactClassName() {
        // Arrange – add a permanent alias for the builder class itself
        WriteOptionsBuilder.addPermanentAlias(WriteOptionsBuilder.class, "BuilderAlias");
        assertTrue(getBaseAliasMap().containsKey(WriteOptionsBuilder.class.getName()));
        // Act – remove using the exact fully‑qualified class name (no wildcards)
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.cedarsoftware.io.WriteOptionsBuilder");
        // Assert – the entry should be removed
        assertFalse(getBaseAliasMap().containsKey(WriteOptionsBuilder.class.getName()));
    }

    @Test
    void testRemoveWithNoMatchesLeavesMapUntouched() {
        // Arrange – add a known alias
        WriteOptionsBuilder.addPermanentAlias(Boolean.class, "BoolAlias");
        assertTrue(getBaseAliasMap().containsKey(Boolean.class.getName()));
        // Act – attempt to remove using a pattern that matches nothing
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("non.existent.*");
        // Assert – the original entry must still be present
        assertTrue(getBaseAliasMap().containsKey(Boolean.class.getName()));
    }

    @ParameterizedTest(name = "[{index}] pattern=''{0}''")
    @MethodSource("removalScenarios")
    void testRemovePermanentAliasTypeNamesMatching(String pattern, Set<String> initialKeys, Set<String> expectedRemaining, Class<? extends Throwable> expectedException) {
        // --------------------------------------------------------------
        // Arrange – populate the static map with synthetic entries.
        // --------------------------------------------------------------
        Map<String, String> map = getBaseAliasMap();
        map.clear();
        int aliasCounter = 0;
        for (String key : initialKeys) {
            map.put(key, "alias" + aliasCounter++);
        }
        // --------------------------------------------------------------
        // Act & Assert – either expect an exception or verify the map state.
        // --------------------------------------------------------------
        if (expectedException != null) {
            // The method is expected to throw; verify the exact type.
            assertThrows(expectedException, () -> WriteOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern), () -> "Expected exception " + expectedException.getSimpleName() + " for pattern: " + pattern);
        } else {
            // Normal execution – no exception expected.
            assertDoesNotThrow(() -> WriteOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern), () -> "Unexpected exception for pattern: " + pattern);
            // Verify that only the expected keys remain.
            Set<String> actualKeys = new HashSet<>(getBaseAliasMap().keySet());
            assertEquals(expectedRemaining, actualKeys, () -> "After applying pattern '" + pattern + "' the remaining keys differ.");
        }
    }

    /**
     * Returns the current map instance held in {@code WriteOptionsBuilder.BASE_ALIAS_MAPPINGS}.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, String> getBaseAliasMap() {
        try {
            return (Map<String, String>) BASE_ALIAS_MAPPINGS_FIELD.get(null);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}