package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.jupiter.api.Assertions.*;
import java.util.regex.PatternSyntaxException;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_Test {

    /**
     * Holds a reference to the private static {@code BASE_ALIAS_MAPPINGS} field of {@link ReadOptionsBuilder}.
     */
    private static Map<String, String> baseAliasMap;

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field via reflection once for the whole test suite.
        Field f = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) f.get(null);
        baseAliasMap = map;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default map content used by many tests.
        baseAliasMap.clear();
        baseAliasMap.put("com.example.Foo", "FooAlias");
        baseAliasMap.put("com.example.Bar", "BarAlias");
        baseAliasMap.put("org.test.Baz", "BazAlias");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up to avoid cross‑test contamination.
        baseAliasMap.clear();
    }

    @Test
    void removeMatchingSingleAlias() {
        // Given a pattern that matches only the Foo alias.
        String pattern = "Foo*";
        // When
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern);
        // Then
        assertEquals(2, baseAliasMap.size(), "Only one entry should have been removed");
        assertFalse(baseAliasMap.containsValue("FooAlias"), "FooAlias should have been removed");
        assertTrue(baseAliasMap.containsValue("BarAlias"), "BarAlias should remain");
        assertTrue(baseAliasMap.containsValue("BazAlias"), "BazAlias should remain");
    }

    @Test
    void removeMatchingAllAliases() {
        // Given a pattern that matches every alias.
        String pattern = "*Alias";
        // When
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern);
        // Then
        assertTrue(baseAliasMap.isEmpty(), "All alias values should have been removed");
    }

    @Test
    void removeMatchingNone() {
        // Given a pattern that matches no alias.
        String pattern = "NonExisting*";
        // When
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern);
        // Then
        assertEquals(3, baseAliasMap.size(), "No entries should have been removed");
        assertTrue(baseAliasMap.containsValue("FooAlias"));
        assertTrue(baseAliasMap.containsValue("BarAlias"));
        assertTrue(baseAliasMap.containsValue("BazAlias"));
    }

    @Test
    void removeMatchingEntriesWildcardPattern() {
        // Arrange: map values are fully‑qualified class names.
        baseAliasMap.clear();
        baseAliasMap.put("k1", "com.example.Foo");
        baseAliasMap.put("k2", "com.example.Bar");
        baseAliasMap.put("k3", "org.test.Baz");
        // Pattern that should match the first two values.
        String pattern = "com.example.*";
        // Act
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern);
        // Assert
        assertEquals(1, baseAliasMap.size(), "Two entries should have been removed");
        assertFalse(baseAliasMap.containsValue("com.example.Foo"));
        assertFalse(baseAliasMap.containsValue("com.example.Bar"));
        assertTrue(baseAliasMap.containsValue("org.test.Baz"));
    }

    @Test
    void removeMatchingExactString() {
        // Arrange: a single exact value to be removed.
        baseAliasMap.clear();
        baseAliasMap.put("kA", "ExactMatchClass");
        baseAliasMap.put("kB", "OtherClass");
        String pattern = "ExactMatchClass";
        // Act
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern);
        // Assert
        assertEquals(1, baseAliasMap.size(), "Only the exact match should be removed");
        assertFalse(baseAliasMap.containsValue("ExactMatchClass"));
        assertTrue(baseAliasMap.containsValue("OtherClass"));
    }

    @Test
    void removeMatchingNoEntries() {
        // Pattern that does not match any current values.
        String pattern = "com.unmatched.*";
        // Act
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern);
        // Assert – map should stay untouched.
        assertEquals(3, baseAliasMap.size());
        assertTrue(baseAliasMap.containsValue("FooAlias"));
        assertTrue(baseAliasMap.containsValue("BarAlias"));
        assertTrue(baseAliasMap.containsValue("BazAlias"));
    }

    @Test
    void nullPatternThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.removePermanentAliasTypeNamesMatching(null), "Passing null should result in NPE");
    }

    @Test
    void emptyPatternMatchesNothing() {
        // Empty pattern matches only the empty string, which we do not have.
        String pattern = "";
        // Act
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern);
        // Assert – map unchanged.
        assertEquals(3, baseAliasMap.size());
        assertTrue(baseAliasMap.containsValue("FooAlias"));
        assertTrue(baseAliasMap.containsValue("BarAlias"));
        assertTrue(baseAliasMap.containsValue("BazAlias"));
    }

    @Test
    void patternWithEscapedRegexCharactersDoesNotMatch() {
        // Arrange: value that would match a regular‑expression pattern but not the wildcard conversion.
        baseAliasMap.clear();
        baseAliasMap.put("k1", "com.example.Foo");
        // wildcardToRegexString treats '[' and ']' literally.
        String pattern = "com.example.[Ff]oo";
        // Act
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern);
        // Assert – entry should remain.
        assertEquals(1, baseAliasMap.size());
        assertTrue(baseAliasMap.containsValue("com.example.Foo"));
    }

    @Test
    void caseSensitivePatternDoesNotMatch() {
        // Arrange: values are lower‑case.
        baseAliasMap.clear();
        baseAliasMap.put("k1", "com.example.Foo");
        // Upper‑case, should not match.
        String pattern = "COM.EXAMPLE.*";
        // Act
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern);
        // Assert – map unchanged.
        assertEquals(1, baseAliasMap.size());
        assertTrue(baseAliasMap.containsValue("com.example.Foo"));
    }

    @Test
    void multipleKeysWithSameMatchingValueAreAllRemoved() {
        // Arrange: two different keys map to the same alias value.
        baseAliasMap.clear();
        baseAliasMap.put("k1", "shared.Class");
        baseAliasMap.put("k2", "shared.Class");
        baseAliasMap.put("k3", "other.Class");
        String pattern = "shared.Class";
        // Act
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern);
        // Assert – both entries with the shared value are removed.
        assertEquals(1, baseAliasMap.size());
        assertFalse(baseAliasMap.containsValue("shared.Class"));
        assertTrue(baseAliasMap.containsValue("other.Class"));
    }

    @Test
    void invalidRegexPatternThrowsPatternSyntaxException() {
        // The pattern "[unclosed" becomes an invalid regex after wildcard conversion.
        String pattern = "[unclosed";
        assertThrows(PatternSyntaxException.class, () -> ReadOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern), "Malformed pattern should cause PatternSyntaxException");
    }
}
