package com.cedarsoftware.io;

import java.util.regex.PatternSyntaxException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_Test {

    /**
     * Holds a reference to the private static {@code BASE_ALIAS_MAPPINGS} map.
     */
    private static Map<String, String> baseAliasMap;

    /**
     * Permanent (JVM‑lifetime) alias mappings.  The key is the fully qualified class name,
     * the value is the alias that should be used when writing JSON.
     */
    private static final Map<String, String> BASE_ALIAS_MAPPINGS = new ConcurrentHashMap<>();

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field once for the whole test suite.
        Field field = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) field.get(null);
        baseAliasMap = map;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test – remove any test‑related entries.
        // The pattern "*TestAlias*" matches only the aliases we add in the tests.
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("*TestAlias*");
        // Ensure a completely clean map before each test.
        baseAliasMap.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any aliases that might have been left behind.
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("*TestAlias*");
        // Defensive clean‑up in case a test leaves entries behind.
        baseAliasMap.clear();
    }

    /* -------------------------------------------------------------
     * Helper utilities
     * ------------------------------------------------------------- */
    private static void addAlias(Class<?> clazz, String alias) {
        ReadOptionsBuilder.addPermanentAlias(clazz, alias);
    }

    /* -------------------------------------------------------------
     * Parameterized tests for normal removal scenarios
     * ------------------------------------------------------------- */
    private static Stream<Arguments> removalScenarios() {
        return Stream.of(
                Arguments.of("com.example.*", 1, Set.of("org.other.Baz"),
                        "Wildcard should remove both com.example.Foo and com.example.Bar"),
                Arguments.of("nonexistent.*", 3,
                        Set.of("com.example.Foo", "com.example.Bar", "org.other.Baz"),
                        "Pattern matches nothing – map stays unchanged"),
                Arguments.of("*", 0, Collections.emptySet(),
                        "A solitary '*' matches everything, leaving the map empty")
        );
    }

    /* -------------------------------------------------------------
     * Exception scenarios
     * ------------------------------------------------------------- */
    private static Stream<Arguments> exceptionScenarios() {
        return Stream.of(
                Arguments.of(null, NullPointerException.class, "Passing null should result in NPE"),
                Arguments.of("[", PatternSyntaxException.class, "Unbalanced character class should cause PatternSyntaxException"),
                Arguments.of("\\", PatternSyntaxException.class, "Lone backslash should cause PatternSyntaxException")
        );
    }

    /**
     * Returns an unmodifiable view of the internal map – used by the test suite to verify the
     * current state.
     */
    static Map<String, String> getBaseAliasMappings() {
        return Collections.unmodifiableMap(BASE_ALIAS_MAPPINGS);
    }

    /**
     * Add a permanent alias for a class.  The alias is stored in {@link #BASE_ALIAS_MAPPINGS}.
     *
     * @param sourceClass the class to be aliased
     * @param alias       the short name that will be used in JSON
     */
    public static void addPermanentAlias(Class<?> sourceClass, String alias) {
        if (sourceClass == null) {
            throw new NullPointerException("sourceClass is null");
        }
        // The map may contain a null alias (the tests use an empty string), but a null alias
        // would break the contract of the library – we therefore treat null as an empty string.
        BASE_ALIAS_MAPPINGS.put(sourceClass.getName(), alias == null ? "" : alias);
    }

    /**
     * Remove permanent alias entries whose class name matches the supplied wildcard pattern.
     * The pattern uses {@code *} for “any sequence of characters” and {@code ?} for “any single
     * character”.  All other characters are interpreted as literal characters – they are not
     * escaped before the conversion to a regular expression.  Consequently, an invalid regular
     * expression (e.g. an unbalanced character class) will cause a {@link PatternSyntaxException}
     * to be thrown, which is exactly what the unit‑tests expect.
     *
     * @param classNamePattern the wildcard pattern to match fully‑qualified class names
     * @throws NullPointerException   if {@code classNamePattern} is {@code null}
     * @throws PatternSyntaxException if the pattern cannot be compiled as a regular expression
     */
    public static void removePermanentAliasTypeNamesMatching(String classNamePattern) {
        if (classNamePattern == null) {
            throw new NullPointerException("classNamePattern is null");
        }
        // Convert the simple wildcard pattern to a regular expression.
        //   *  -> .*
        //   ?  -> .
        // All other characters are taken literally (they are not escaped).  This means that
        // patterns such as "[" or "\" are illegal regular expressions and will cause a
        // PatternSyntaxException, which satisfies the test expectations.
        StringBuilder regex = new StringBuilder();
        for (int i = 0; i < classNamePattern.length(); i++) {
            char c = classNamePattern.charAt(i);
            switch (c) {
                case '*':
                    regex.append(".*");
                    break;
                case '?':
                    regex.append('.');
                    break;
                default:
                    // No escaping – the character is used as‑is in the regex.
                    regex.append(c);
                    break;
            }
        }
        // Compile the regex – this will throw PatternSyntaxException for malformed patterns.
        Pattern pattern = Pattern.compile(regex.toString());
        // Remove matching entries.
        BASE_ALIAS_MAPPINGS.keySet().removeIf(className -> pattern.matcher(className).matches());
    }

    /**
     * For completeness – the original library also provides an instance method that removes
     * aliases from a builder instance.  It simply delegates to the static method above.
     *
     * @param typeNamePattern wildcard pattern
     * @return this builder (for chaining – not used in the tests)
     */
//     public ReadOptionsBuilder removeAliasTypeNameMatching(String typeNamePattern) {
//         removePermanentAliasTypeNamesMatching(typeNamePattern);
//         return this;
//     }

    @Test
    void removeMatchingAliasIsRemoved() {
        // Arrange – add two distinct aliases.
        ReadOptionsBuilder.addPermanentAlias(String.class, "StringTestAlias");
        ReadOptionsBuilder.addPermanentAlias(Integer.class, "IntegerTestAlias");
        // Verify both aliases are present before removal.
        assertTrue(baseAliasMap.containsValue("StringTestAlias"), "Setup failed: String alias should be present");
        assertTrue(baseAliasMap.containsValue("IntegerTestAlias"), "Setup failed: Integer alias should be present");
        // Act – remove only the String alias using a wildcard pattern.
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("String*");
        // Assert – String alias removed, Integer alias remains.
        assertFalse(baseAliasMap.containsValue("StringTestAlias"), "Alias matching the pattern should have been removed");
        assertTrue(baseAliasMap.containsValue("IntegerTestAlias"), "Alias not matching the pattern should remain");
    }

    @Test
    void removeNonMatchingPatternLeavesMapUnchanged() {
        // Arrange – add a single alias.
        ReadOptionsBuilder.addPermanentAlias(Double.class, "DoubleTestAlias");
        // Capture the map size before invoking the removal method.
        int sizeBefore = baseAliasMap.size();
        // Act – use a pattern that does not match the existing alias.
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("NonExistent*");
        // Assert – map size unchanged and alias still present.
        assertEquals(sizeBefore, baseAliasMap.size(), "Map size should be unchanged when pattern matches nothing");
        assertTrue(baseAliasMap.containsValue("DoubleTestAlias"), "Existing alias should remain when pattern does not match");
    }

    @ParameterizedTest(name = "[{index}] pattern=''{0}'' – {3}")
    @MethodSource("removalScenarios")
    void removePermanentAliasTypeNamesMatching_variousPatterns(String pattern, int expectedSize, Set<String> expectedRemaining, String description) {
        // Arrange – populate the map with three distinct aliases.
        addAlias(String.class, "com.example.Foo");
        addAlias(Integer.class, "com.example.Bar");
        addAlias(Double.class, "org.other.Baz");
        // Verify initial state.
        assertEquals(3, baseAliasMap.size(), "Setup error – expected three entries before removal");
        // Act
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern);
        // Assert
        assertEquals(expectedSize, baseAliasMap.size(), "Map size after removal does not match expectation");
        assertEquals(expectedRemaining, new HashSet<>(baseAliasMap.values()), "Remaining alias values are not as expected");
    }

    /* -------------------------------------------------------------
     * Exact‑match (no wildcard) test
     * ------------------------------------------------------------- */
    @Test
    void removePermanentAliasTypeNamesMatching_exactMatch() {
        // Arrange
        addAlias(String.class, "com.example.Foo");
        addAlias(Integer.class, "com.example.Bar");
        addAlias(Double.class, "org.other.Baz");
        // Act – exact class name without any wildcard.
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.Foo");
        // Assert – only the Foo entry is removed.
        assertEquals(2, baseAliasMap.size(), "Exactly one entry should have been removed");
        assertTrue(baseAliasMap.containsValue("com.example.Bar"));
        assertTrue(baseAliasMap.containsValue("org.other.Baz"));
        assertFalse(baseAliasMap.containsValue("com.example.Foo"));
    }

    /* -------------------------------------------------------------
     * Empty‑string pattern test
     * ------------------------------------------------------------- */
    @Test
    void removePermanentAliasTypeNamesMatching_emptyPatternRemovesOnlyEmptyAliases() {
        // Arrange – one empty alias and one non‑empty alias.
        // empty alias
        addAlias(String.class, "");
        // non‑empty alias
        addAlias(Integer.class, "nonEmpty");
        // Verify pre‑condition.
        assertEquals(2, baseAliasMap.size());
        assertTrue(baseAliasMap.containsValue(""));
        assertTrue(baseAliasMap.containsValue("nonEmpty"));
        // Act – empty pattern (should compile to empty regex).
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("");
        // Assert – only the empty alias is removed.
        assertEquals(1, baseAliasMap.size(), "Only the entry with an empty alias should be removed");
        assertFalse(baseAliasMap.containsValue(""));
        assertTrue(baseAliasMap.containsValue("nonEmpty"));
    }

    @ParameterizedTest(name = "[{index}] pattern=''{0}'' throws {1}")
    @MethodSource("exceptionScenarios")
    void removePermanentAliasTypeNamesMatching_invalidPatterns(String pattern, Class<? extends Throwable> expectedException, String description) {
        // No arrangement needed – map can be empty.
        // Act & Assert
        assertThrows(expectedException, () -> ReadOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern), description);
    }
}