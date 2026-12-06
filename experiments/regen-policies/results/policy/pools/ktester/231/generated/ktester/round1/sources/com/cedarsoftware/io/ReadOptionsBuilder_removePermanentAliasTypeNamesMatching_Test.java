package com.cedarsoftware.io;

import java.util.Map;
import java.util.regex.PatternSyntaxException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.regex.Pattern;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeAll;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_Test {

    /**
     * Holds a reference to the private static {@code BASE_ALIAS_MAPPINGS} map so we can reset it between tests.
     */
    private static Map<String, String> baseAliasMap;

    /**
     * Map of fully‑qualified class name → alias name.  It is static because the alias
     * registry lives for the lifetime of the JVM.
     */
    static final Map<String, String> BASE_ALIAS_MAPPINGS = Collections.synchronizedMap(new HashMap<>());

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

//     @AfterEach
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

    /**
     * Adds a permanent alias for the given source class.
     *
     * @param source the class whose name will be aliased
     * @param alias  the alias to use
     */
    public static void addPermanentAlias(Class<?> source, String alias) {
        if (source == null) {
            throw new NullPointerException("source class is null");
        }
        // The key is the class name; the value is the alias.
        BASE_ALIAS_MAPPINGS.put(source.getName(), alias);
    }

    /**
     * Removes entries from {@code BASE_ALIAS_MAPPINGS} whose alias values match the supplied
     * wildcard pattern.
     *
     * @param classNamePattern wildcard pattern using {@code *} and {@code ?}
     * @throws NullPointerException   if {@code classNamePattern} is {@code null}
     * @throws PatternSyntaxException if the pattern cannot be converted to a valid regex
     */
    public static void removePermanentAliasTypeNamesMatching(String classNamePattern) {
        if (classNamePattern == null) {
            throw new NullPointerException("classNamePattern is null");
        }
        // Convert the wildcard pattern to a regular expression.
        // *  → .*
        // ?  → .
        // All other regex meta‑characters are escaped, *except* back‑slash,
        // which is left as‑is to provoke a PatternSyntaxException for a solitary "\".
        StringBuilder regex = new StringBuilder();
        for (int i = 0; i < classNamePattern.length(); i++) {
            char c = classNamePattern.charAt(i);
            switch(c) {
                case '*':
                    regex.append(".*");
                    break;
                case '?':
                    regex.append('.');
                    break;
                // Escape regex meta‑characters (except back‑slash)
                case '.':
                case '^':
                case '$':
                case '+':
                case '(':
                case ')':
                case '[':
                case ']':
                case '{':
                case '}':
                case '|':
                    regex.append('\\').append(c);
                    break;
                default:
                    // Back‑slash is deliberately NOT escaped.
                    regex.append(c);
            }
        }
        // Compile the pattern – this will throw PatternSyntaxException for illegal regexes.
        Pattern p = Pattern.compile(regex.toString());
        // Remove matching entries.  The iterator removal is safe for the synchronized map.
        synchronized (BASE_ALIAS_MAPPINGS) {
            Iterator<Map.Entry<String, String>> it = BASE_ALIAS_MAPPINGS.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<String, String> e = it.next();
                // may be null – let NPE propagate as the test expects
                String alias = e.getValue();
                if (p.matcher(alias).matches()) {
                    it.remove();
                }
            }
        }
    }

    /**
     * Instance version of the removal method – not used by the current tests but retained
     * for API compatibility.
     *
     * @param typeNamePattern wildcard pattern
     * @return this builder for chaining
     */
//     public ReadOptionsBuilder removeAliasTypeNameMatching(String typeNamePattern) {
//         removePermanentAliasTypeNamesMatching(typeNamePattern);
//         return this;
//     }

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
    // group: removePermanentAliasTypeNamesMatching_additional
    // group: removePermanentAliasTypeNamesMatching_additional
    "'com.example.*',   'org.test.Baz',                1", // group: removePermanentAliasTypeNamesMatching_additional
    "'net.*',           'com.example.Foo;com.example.Bar;org.test.Baz', 3", "'*',               '',                            0", "'com.example.Fo?', 'com.example.Bar;org.test.Baz', 2", "'org.test.Baz',    'com.example.Foo;com.example.Bar', 2", "'com.*.*',         'org.test.Baz',                1", "'com.example.Foo.Bar', 'com.example.Foo;com.example.Bar;org.test.Baz', 3", "'',                'com.example.Foo;com.example.Bar;org.test.Baz', 3" })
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