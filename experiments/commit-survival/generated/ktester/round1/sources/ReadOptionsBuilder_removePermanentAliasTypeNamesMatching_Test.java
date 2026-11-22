package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_Test {

    /**
     * Holds a reference to the private static {@code BASE_ALIAS_MAPPINGS} map.
     */
    private static Map<String, String> baseAliasMap;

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
        return Stream.of(// pattern, expected size, expected remaining values, description
        Arguments.of("com.example.*", 1, Set.of("org.other.Baz"), "Wildcard should remove both com.example.Foo and com.example.Bar"), Arguments.of("nonexistent.*", 3, Set.of("com.example.Foo", "com.example.Bar", "org.other.Baz"), "Pattern matches nothing – map stays unchanged"), Arguments.of("*", 0, Collections.emptySet(), "A solitary '*' matches everything, leaving the map empty"));
    }

    /* -------------------------------------------------------------
     * Exception scenarios
     * ------------------------------------------------------------- */
    private static Stream<Arguments> exceptionScenarios() {
        return Stream.of(Arguments.of(null, NullPointerException.class, "Passing null should result in NPE"), Arguments.of("[", PatternSyntaxException.class, "Unbalanced character class should cause PatternSyntaxException"), Arguments.of("\\", PatternSyntaxException.class, "Lone backslash should cause PatternSyntaxException"));
    }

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
