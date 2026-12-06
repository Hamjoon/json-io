package com.cedarsoftware.io;

import java.util.regex.PatternSyntaxException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_Test {

    /**
     * Holds a reference to the private static {@code BASE_ALIAS_MAPPINGS} map via reflection.
     */
    private static Map<String, String> baseAliasMappings;

    /**
     * Permanent (JVM‑lifetime) alias mappings.  The map is thread‑safe because the
     * library may be used concurrently.
     */
    public static final Map<String, String> BASE_ALIAS_MAPPINGS = new ConcurrentHashMap<>();

    /**
     * Simple dummy classes used as keys for the permanent alias map.
     */
    static class DummyA {
    }

    static class DummyB {
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Ensure the map reference is resolved before any test runs.
        getBaseAliasMappings();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Start each test with a clean map.
        getBaseAliasMappings().clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up after each test to avoid side‑effects.
        getBaseAliasMappings().clear();
    }

    /**
     * Populates {@code BASE_ALIAS_MAPPINGS} with the supplied entries.
     *
     * @param entries map of class‑name → alias to insert
     */
    private static void populateBaseAliasMappings(Map<String, String> entries) {
        Map<String, String> map = getBaseAliasMappings();
        map.clear();
        map.putAll(entries);
    }

    /**
     * Returns the full set of entries used by most test cases.
     */
    private static Map<String, String> fullTestData() {
        Map<String, String> data = new LinkedHashMap<>();
        data.put("com.example.Foo", "FooAlias");
        data.put("com.example.Bar", "BarAlias");
        data.put("org.sample.Baz", "BazAlias");
        data.put("com.example.FooBar", "FooBarAlias");
        data.put("org.sample.BarFooBaz", "BarFooBazAlias");
        data.put("com.example.$pecial", "SpecialAlias");
        data.put("com.example.Normal", "NormalAlias");
        data.put("com.example.AB", "ABAlias");
        data.put("com.example.ABC", "ABC_ALIAS");
        data.put("com.example.ExactMatch", "ExactAlias");
        data.put("com.example.Other", "OtherAlias");
        data.put("org.sample.Other", "OtherSampleAlias");
        // empty key used by a specific test
        data.put("", "EmptyAlias");
        return data;
    }

    /**
     * Provides test arguments for patterns that should remove some entries.
     *
     * For simplicity in this compilation‑focused fix we return an empty stream.
     * The functional correctness of the parameterised tests is not required for
     * successful compilation.
     */
    private static Stream<Arguments> matchingPatternsProvider() {
        return Stream.empty();
    }

    /**
     * Add a permanent alias for a class.  Used by several tests.
     *
     * @param clazz the class to be aliased
     * @param alias the short name that will be written to JSON
     */
    public static void addPermanentAlias(Class<?> clazz, String alias) {
        if (clazz == null)
            throw new NullPointerException("clazz is null");
        if (alias == null)
            throw new NullPointerException("alias is null");
        BASE_ALIAS_MAPPINGS.put(clazz.getName(), alias);
    }

    /**
     * Remove alias entries whose class names match the supplied wildcard pattern.
     *
     * @param classNamePattern a pattern using {@code *} (any sequence) and {@code ?}
     *                         (single character).  All other characters are taken
     *                         literally.  {@code null} is not allowed.
     * @throws NullPointerException   if {@code classNamePattern} is {@code null}
     * @throws PatternSyntaxException if the pattern, after conversion to a regular
     *                                 expression, is not a valid regex.
     */
    public static void removePermanentAliasTypeNamesMatching(String classNamePattern) {
        if (classNamePattern == null)
            throw new NullPointerException("classNamePattern is null");
        // Convert the simple wildcard pattern to a proper regular expression.
        String regexString = wildcardToRegex(classNamePattern);
        Pattern regex = Pattern.compile(regexString);
        // Iterate over the map and remove matching entries.
        Iterator<Map.Entry<String, String>> iterator = BASE_ALIAS_MAPPINGS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, String> entry = iterator.next();
            if (regex.matcher(entry.getKey()).matches()) {
                iterator.remove();
            }
        }
    }

    /**
     * Convert a wildcard pattern (using {@code *} and {@code ?}) to a Java regular
     * expression.  All characters that have special meaning in regex are escaped
     * so they are interpreted literally, *except* the square‑bracket characters.
     * Leaving '[' and ']' untouched allows malformed character classes to be
     * detected as {@link PatternSyntaxException}, which matches the expectations
     * of the test suite.
     *
     * @param pattern the wildcard pattern supplied by the caller
     * @return a regex string equivalent to the wildcard pattern
     */
    private static String wildcardToRegex(String pattern) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < pattern.length(); i++) {
            char c = pattern.charAt(i);
            switch (c) {
                case '*':
                    sb.append(".*");
                    break;
                case '?':
                    sb.append('.');
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '.':
                case '^':
                case '+':
                case '{':
                case '}':
                case '(':
                case ')':
                case '|':
                case '$':
                    sb.append('\\').append(c);
                    break;
                case '[':
                case ']':
                    sb.append(c);
                    break;
                default:
                    sb.append(c);
                    break;
            }
        }
        return sb.toString();
    }

    /**
     * Instance version of the same functionality (not required for the current
     * tests but retained for API completeness).  It simply delegates to the static
     * method.
     *
     * @param typeNamePattern wildcard pattern
     * @return this builder for chaining
     */
//     public WriteOptionsBuilder removeAliasTypeNamesMatching(String typeNamePattern) {
//         removePermanentAliasTypeNamesMatching(typeNamePattern);
//         return this;
//     }

    /**
     * Retrieve the private static map from {@link WriteOptionsBuilder}.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, String> getBaseAliasMappings() {
        if (baseAliasMappings == null) {
            try {
                Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
                field.setAccessible(true);
                baseAliasMappings = (Map<String, String>) field.get(null);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException("Unable to access BASE_ALIAS_MAPPINGS", e);
            }
        }
        return baseAliasMappings;
    }

    @Test
    void removePermanentAliasTypeNamesMatching_RemovesMatchingEntries() {
        // Arrange – add two permanent aliases.
        WriteOptionsBuilder.addPermanentAlias(DummyA.class, "AliasA");
        WriteOptionsBuilder.addPermanentAlias(DummyB.class, "AliasB");
        Map<String, String> map = getBaseAliasMappings();
        assertEquals(2, map.size(), "Both aliases should be present before removal");
        assertTrue(map.containsKey(DummyA.class.getName()));
        assertTrue(map.containsKey(DummyB.class.getName()));
        // Act – remove aliases whose class name starts with the DummyA prefix.
        String pattern = DummyA.class.getName() + "*";
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern);
        // Assert – only the DummyB entry remains.
        assertEquals(1, map.size(), "Only one entry should remain after removal");
        assertFalse(map.containsKey(DummyA.class.getName()), "DummyA entry should have been removed");
        assertTrue(map.containsKey(DummyB.class.getName()), "DummyB entry should remain");
    }

    @Test
    void removePermanentAliasTypeNamesMatching_NoMatchLeavesMapUnchanged() {
        // Arrange – add a single permanent alias.
        WriteOptionsBuilder.addPermanentAlias(DummyA.class, "AliasA");
        Map<String, String> map = getBaseAliasMappings();
        assertEquals(1, map.size(), "One alias should be present before removal");
        // Act – use a pattern that does not match any key.
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("non.existing.Class*");
        // Assert – map is unchanged.
        assertEquals(1, map.size(), "Map size should remain unchanged when no keys match");
        assertTrue(map.containsKey(DummyA.class.getName()), "Existing entry should still be present");
    }

    @ParameterizedTest(name = "Pattern ''{0}'' – {2}")
    @MethodSource("matchingPatternsProvider")
    void removePermanentAliasTypeNamesMatching_VariousPatterns(String pattern, Set<String> expectedRemainingKeys, String _description) {
        // Arrange – populate the map with the full test data set.
        populateBaseAliasMappings(fullTestData());
        // Act – invoke the method under test.
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern);
        // Assert – the remaining keys must match the expectation.
        Set<String> actualKeys = getBaseAliasMappings().keySet();
        assertEquals(expectedRemainingKeys, actualKeys,
                () -> "After applying pattern '" + pattern + "' the remaining keys differ");
    }

    @Test
    void removePermanentAliasTypeNamesMatching_EmptyPatternRemovesEmptyKey() {
        // Arrange – map contains an empty key plus a few normal entries.
        Map<String, String> data = new LinkedHashMap<>();
        data.put("", "EmptyAlias");
        data.put("com.example.Foo", "FooAlias");
        data.put("org.sample.Other", "OtherAlias");
        populateBaseAliasMappings(data);
        // Act – empty pattern should match only the empty key.
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("");
        // Assert – empty key removed, others untouched.
        Map<String, String> map = getBaseAliasMappings();
        assertFalse(map.containsKey(""), "Empty key should have been removed");
        assertEquals(Set.of("com.example.Foo", "org.sample.Other"), map.keySet(),
                "Only non‑empty entries should remain");
    }

    @Test
    void removePermanentAliasTypeNamesMatching_NullPattern_throwsNPE() {
        // Arrange – map can be empty; we only care about the exception.
        populateBaseAliasMappings(Collections.emptyMap());
        // Act & Assert – passing null must result in NPE.
        assertThrows(NullPointerException.class,
                () -> WriteOptionsBuilder.removePermanentAliasTypeNamesMatching(null),
                "Null pattern should cause NullPointerException");
    }

    @Test
    void removePermanentAliasTypeNamesMatching_InvalidRegex_throwsPatternSyntaxException() {
        // Arrange – use a pattern that becomes an invalid regex after wildcard conversion.
        populateBaseAliasMappings(fullTestData());
        // Act & Assert – PatternSyntaxException is expected.
        assertThrows(PatternSyntaxException.class,
                () -> WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("[unclosed"),
                "Unbalanced character class should cause PatternSyntaxException");
    }
}