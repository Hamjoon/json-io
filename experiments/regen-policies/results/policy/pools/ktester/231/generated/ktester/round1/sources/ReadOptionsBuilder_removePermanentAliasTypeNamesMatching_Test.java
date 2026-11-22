package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.Set;
import java.util.regex.PatternSyntaxException;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_Test {

    /**
     * Holds a reference to the private static {@code BASE_ALIAS_MAPPINGS} map so we can reset it between tests.
     */
    private static Map<String, String> baseAliasMap;

    /**
     * Dummy classes used as sources for permanent aliases.
     */
    static class DummySource1 {
    }

    static class DummySource2 {
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static map via reflection once.
        Field f = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        f.setAccessible(true);
        //noinspection unchecked
        baseAliasMap = (Map<String, String>) f.get(null);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        baseAliasMap.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up after each test as a safety net.
        baseAliasMap.clear();
    }

    /**
     * Populates {@code BASE_ALIAS_MAPPINGS} with three deterministic entries:
     * <ul>
     *   <li>"com.example.Foo" → "com.example.Foo"</li>
     *   <li>"com.example.Bar" → "com.example.Bar"</li>
     *   <li>"org.test.Baz"    → "org.test.Baz"</li>
     * </ul>
     * The key (class name) is irrelevant for the removal logic – only the values are examined.
     */
    private void populateStandardAliases() {
        ReadOptionsBuilder.addPermanentAlias(DummySource1.class, "com.example.Foo");
        ReadOptionsBuilder.addPermanentAlias(DummySource2.class, "com.example.Bar");
        // a third distinct class – using an anonymous class to avoid extra dummy declarations
        ReadOptionsBuilder.addPermanentAlias(new Object() {
        }.getClass(), "org.test.Baz");
    }

    /**
     * Returns the current set of alias values stored in {@code BASE_ALIAS_MAPPINGS}.
     */
    private Set<String> currentAliasValues() {
        return Set.copyOf(baseAliasMap.values());
    }

    /**
     * Helper that checks whether a given alias value is present in the internal alias map.
     */
    private boolean aliasExists(String alias) {
        return baseAliasMap.containsValue(alias);
    }

    @Test
    void removeMatchingAlias_isRemoved() {
        // Arrange: add two permanent aliases.
        ReadOptionsBuilder.addPermanentAlias(DummySource1.class, "com.example.AliasOne");
        ReadOptionsBuilder.addPermanentAlias(DummySource2.class, "com.example.AliasTwo");
        // Verify both are present via the internal map.
        assertTrue(aliasExists("com.example.AliasOne"));
        assertTrue(aliasExists("com.example.AliasTwo"));
        // Act: remove aliases matching the wildcard pattern "*AliasOne".
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("*AliasOne");
        // Assert: the first alias is gone, the second remains.
        assertFalse(aliasExists("com.example.AliasOne"));
        assertTrue(aliasExists("com.example.AliasTwo"));
    }

    @Test
    void removeNonMatchingAlias_leavesMapUnchanged() {
        // Arrange: add a single permanent alias.
        ReadOptionsBuilder.addPermanentAlias(DummySource1.class, "org.sample.MyAlias");
        assertTrue(aliasExists("org.sample.MyAlias"));
        // Act: invoke removal with a pattern that matches nothing.
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("does.not.match.*");
        // Assert: the alias is still present.
        assertTrue(aliasExists("org.sample.MyAlias"));
    }

    @ParameterizedTest(name = "[{index}] pattern=''{0}'' → expectedSize={2}")
    @CsvSource({ // group: removePermanentAliasTypeNamesMatching
    // group: removePermanentAliasTypeNamesMatching_additional
    "'com.example.*',   'org.test.Baz',                1", // group: removePermanentAliasTypeNamesMatching_additional
    "'net.*',           'com.example.Foo;com.example.Bar;org.test.Baz', 3", // group: removePermanentAliasTypeNamesMatching_additional
    "'*',               '',                            0", // group: removePermanentAliasTypeNamesMatching_additional
    "'com.example.Fo?', 'com.example.Bar;org.test.Baz', 2", "'org.test.Baz',    'com.example.Foo;com.example.Bar', 2", "'com.*.*',         'org.test.Baz',                1", "'com.example.Foo.Bar', 'com.example.Foo;com.example.Bar;org.test.Baz', 3", "'',                'com.example.Foo;com.example.Bar;org.test.Baz', 3" })
    void removeAliasPattern_variations(String pattern, String expectedValuesCsv, int expectedSize) {
        // Arrange
        populateStandardAliases();
        // Act
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern);
        // Assert
        Set<String> actualValues = currentAliasValues();
        assertEquals(expectedSize, actualValues.size(), () -> "Expected map size " + expectedSize + " after applying pattern '" + pattern + "'");
        // Build expected set (empty string means no expected values)
        Set<String> expectedValues = expectedValuesCsv.isEmpty() ? Set.of() : Set.of(expectedValuesCsv.split(";"));
        assertEquals(expectedValues, actualValues, () -> "Alias values after pattern '" + pattern + "' do not match expected set");
    }

    @Test
    void removeAliasPattern_nullPattern_throwsNullPointerException() {
        populateStandardAliases();
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.removePermanentAliasTypeNamesMatching(null), "Passing a null pattern should result in NullPointerException");
    }

    @Test
    void removeAliasPattern_invalidRegex_throwsPatternSyntaxException() {
        populateStandardAliases();
        // The single backslash becomes an illegal regex after wildcard conversion.
        assertThrows(PatternSyntaxException.class, () -> ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("\\"), "A solitary backslash should cause PatternSyntaxException");
    }

    @Test
    void removeAliasPattern_wildcardWithNullMapValue_throwsNullPointerException() {
        // Insert a null alias value directly into the map.
        baseAliasMap.put("some.Class", null);
        // Also add normal entries to see that the NPE originates from the null value.
        populateStandardAliases();
        // The wildcard "*" matches everything, so the predicate will be evaluated on the null entry.
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("*"), "When a null value exists in the map, wildcard removal should throw NPE");
    }
}
