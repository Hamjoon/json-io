package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_Test {

    /**
     * Holds a reference to the private static {@code BASE_ALIAS_MAPPINGS} field.
     */
    private static Map<String, String> baseAliasMappings;

    /**
     * Obtain the private static map via reflection once for the whole test suite.
     */
    @BeforeAll
    static void setupBeforeAll() throws Exception {
        Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        f.setAccessible(true);
        // The field is static, so we pass {@code null} as the instance.
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) f.get(null);
        // Ensure we have a mutable map (the implementation is a ConcurrentHashMap).
        baseAliasMappings = map;
    }

    /**
     * Clear the map before each test to guarantee isolation.
     */
    @BeforeEach
    void setupBeforeEach() {
        baseAliasMappings.clear();
    }

    /**
     * Scenarios where entries are expected to be removed.
     */
    private static Stream<Arguments> removalScenarios() {
        return Stream.of(// Basic removal with wildcard pattern
        Arguments.of("com.foo.*", mapOf("com.foo.Foo", "FooAlias", "com.foo.Bar", "BarAlias", "org.other.Qux", "QuxAlias"), setOf("org.other.Qux")), // Exact name match removal
        Arguments.of("org.other.Qux", mapOf("org.other.Qux", "QuxAlias"), Collections.emptySet()), // Remove all entries with universal wildcard
        Arguments.of("*", mapOf("com.foo.A", "A", "org.bar.B", "B", "net.baz.C", "C"), Collections.emptySet()), // Pattern with multiple wildcards and dot literal
        Arguments.of("com.*.Bar", mapOf("com.foo.Bar", "FooBar", "com.baz.Bar", "BazBar", "com.foo.Baz", "FooBaz", "org.other.Qux", "Qux"), setOf("com.foo.Baz", "org.other.Qux")), // Pattern with question‑mark wildcard
        Arguments.of("com.foo.?ar", mapOf("com.foo.Bar", "BarAlias", "com.foo.Baz", "BazAlias", "org.other.Qux", "QuxAlias"), setOf("com.foo.Baz", "org.other.Qux")));
    }

    /**
     * Scenarios where the map should stay unchanged (no matches or empty map).
     */
    private static Stream<Arguments> noRemovalScenarios() {
        return Stream.of(// No matching keys
        Arguments.of("net.*", mapOf("com.foo.Foo", "FooAlias", "com.foo.Bar", "BarAlias", "org.test.Baz", "BazAlias")), // Empty map handling
        Arguments.of("*", Collections.emptyMap()), // Case‑sensitive pattern does not match
        Arguments.of("COM.FOO.*", mapOf("com.foo.A", "A", "com.foo.B", "B")), // Empty string pattern results in no removal
        Arguments.of("", mapOf("com.foo.A", "A", "com.foo.B", "B", "org.other.C", "C")), // Pattern with leading/trailing whitespace does not match
        Arguments.of(" com.foo.* ", mapOf("com.foo.A", "A", "com.foo.B", "B")));
    }

    @Test
    void removeMatchingAliases_areRemovedFromBaseMap() {
        // GIVEN – populate the static map with a few entries
        baseAliasMappings.put("com.example.Foo", "FooAlias");
        baseAliasMappings.put("com.example.Bar", "BarAlias");
        baseAliasMappings.put("org.test.Baz", "BazAlias");
        // WHEN – remove all aliases whose class name starts with "com.example."
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");
        // THEN – only the non‑matching entry should remain
        assertEquals(1, baseAliasMappings.size(), "Exactly one entry should remain after removal");
        assertTrue(baseAliasMappings.containsKey("org.test.Baz"), "The entry that does not match the pattern must stay");
        assertFalse(baseAliasMappings.containsKey("com.example.Foo"), "Matching entry should have been removed");
        assertFalse(baseAliasMappings.containsKey("com.example.Bar"), "Matching entry should have been removed");
    }

    @Test
    void removeNonMatchingPattern_leavesMapUnchanged() {
        // GIVEN – populate the static map with a few entries
        baseAliasMappings.put("com.example.Foo", "FooAlias");
        baseAliasMappings.put("com.example.Bar", "BarAlias");
        baseAliasMappings.put("org.test.Baz", "BazAlias");
        // Capture a snapshot of the map content before invoking the method
        Map<String, String> before = new ConcurrentHashMap<>(baseAliasMappings);
        // WHEN – use a pattern that matches nothing
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("non.existing.*");
        // THEN – the map must be unchanged
        assertEquals(before, baseAliasMappings, "Map should remain unchanged when pattern matches no keys");
    }

    /**
     * Parameterized test for patterns that *do* remove entries.
     *
     * @param pattern          the wildcard pattern passed to the method
     * @param initialEntries   map entries to seed {@code BASE_ALIAS_MAPPINGS} with
     * @param expectedKeysLeft keys that are expected to remain after removal
     */
    @ParameterizedTest(name = "[{index}] pattern=''{0}'' – expected keys left: {2}")
    @MethodSource("removalScenarios")
    void removeMatchingEntries(String pattern, Map<String, String> initialEntries, Set<String> expectedKeysLeft) {
        // GIVEN – seed the static map
        baseAliasMappings.putAll(initialEntries);
        // WHEN
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern);
        // THEN – verify only the expected keys remain
        assertEquals(expectedKeysLeft.size(), baseAliasMappings.size(), "Unexpected number of entries after removal");
        for (String key : expectedKeysLeft) {
            assertTrue(baseAliasMappings.containsKey(key), "Expected key '" + key + "' to remain after removal");
        }
    }

    /**
     * Parameterized test for patterns that *do not* match any entry, or for empty maps.
     *
     * @param pattern        the wildcard pattern passed to the method
     * @param initialEntries map entries to seed {@code BASE_ALIAS_MAPPINGS} with
     */
    @ParameterizedTest(name = "[{index}] pattern=''{0}'' – map should stay unchanged")
    @MethodSource("noRemovalScenarios")
    void patternMatchesNothingOrEmptyMap(String pattern, Map<String, String> initialEntries) {
        // GIVEN – seed the static map
        baseAliasMappings.putAll(initialEntries);
        Map<String, String> before = new HashMap<>(baseAliasMappings);
        // WHEN
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern);
        // THEN – map must be unchanged
        assertEquals(before, baseAliasMappings, "Map should remain unchanged when pattern matches no keys");
    }

    /**
     * Test that a {@code null} pattern propagates a {@link NullPointerException}.
     */
    @Test
    void nullPattern_throwsNullPointerException() {
        // GIVEN – some entries (they are irrelevant because the NPE occurs before map access)
        baseAliasMappings.put("com.example.Foo", "FooAlias");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.removePermanentAliasTypeNamesMatching(null), "Method should throw NPE when pattern is null");
    }

    /**
     * Test that an invalid wildcard pattern triggers {@link PatternSyntaxException}.
     */
    @Test
    void invalidWildcardPattern_throwsPatternSyntaxException() {
        // GIVEN – any map content; the exception occurs during regex compilation
        baseAliasMappings.put("com.example.Foo", "FooAlias");
        // WHEN / THEN
        assertThrows(PatternSyntaxException.class, () -> WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("["), "Invalid wildcard pattern should result in PatternSyntaxException");
    }

    /**
     * Utility to create a mutable {@link Map} from var‑args.
     */
    @SafeVarargs
    private static Map<String, String> mapOf(Object... keyValues) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            String key = (String) keyValues[i];
            String value = (String) keyValues[i + 1];
            map.put(key, value);
        }
        return map;
    }

    /**
     * Utility to create an immutable {@link Set} from var‑args.
     */
    @SafeVarargs
    private static Set<String> setOf(String... values) {
        return new LinkedHashSet<>(Arrays.asList(values));
    }
}