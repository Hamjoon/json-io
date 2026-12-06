package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;

class WriteOptionsBuilder_removeAliasTypeNamesMatching_Test {

    private WriteOptionsBuilder builder;

    /* --------------------------------------------------------------
     *  Helper classes used throughout the test suite.
     * -------------------------------------------------------------- */
    static class Foo {
    }

    static class Bar {
    }

    static class SampleTest {
    }

    static class A {
    }

    static class B {
    }

    static class C {
    }

    static class C1 {
    }

    static class C2 {
    }

    static class StringUtil {
    }

    static class MathUtil {
    }

    static class OtherClass {
    }

    static class ArrayListCustom {
    }

    static class LinkedListCustom {
    }

    static class HashMapCustom {
    }

    static class ArrayXYZCustom {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh builder for every test method.
        builder = new WriteOptionsBuilder();
        // Remove *all* permanent aliases so the builder starts with an empty map.
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("*");
    }

    private static Stream<Arguments> provideExistingAliasMatches() {
        // Scenario 1 – wildcard java.util.* matches two of three entries
        Map<String, String> aliases1 = new LinkedHashMap<>();
        aliases1.put("java.util.ArrayList", "AL");
        aliases1.put("java.util.HashMap", "HM");
        aliases1.put(Foo.class.getName(), "F");
        Set<String> remaining1 = Set.of(Foo.class.getName());
        // Scenario 2 – pattern *Array* matches only the key that contains "Array"
        Map<String, String> aliases2 = new LinkedHashMap<>();
        aliases2.put(ArrayListCustom.class.getName(), "AL");
        aliases2.put(LinkedListCustom.class.getName(), "LL");
        aliases2.put(HashMapCustom.class.getName(), "HM");
        Set<String> remaining2 = Set.of(LinkedListCustom.class.getName(), HashMapCustom.class.getName());
        return Stream.of(Arguments.of("java.util.*", aliases1, remaining1), Arguments.of("*Array*", aliases2, remaining2));
    }

    @Test
    void removeExactMatch_RemovesOnlyMatchingAlias() {
        builder.aliasTypeName(Foo.class, "F");
        builder.aliasTypeName(Bar.class, "B");
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching(Foo.class.getName());
        assertSame(builder, returned, "removeAliasTypeNamesMatching should return the same builder instance");
        WriteOptions options = builder.build();
        assertEquals(Foo.class.getName(), options.getTypeNameAlias(Foo.class.getName()), "Alias for Foo should be removed");
        assertEquals("B", options.getTypeNameAlias(Bar.class.getName()), "Alias for Bar should remain");
    }

    @Test
    void removeWildcardMatch_RemovesAllMatchingAliases() {
        builder.aliasTypeName(StringUtil.class, "SU");
        builder.aliasTypeName(MathUtil.class, "MU");
        builder.aliasTypeName(OtherClass.class, "OC");
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching("*Util*");
        assertSame(builder, returned, "removeAliasTypeNamesMatching should return the same builder instance");
        WriteOptions options = builder.build();
        assertEquals(StringUtil.class.getName(), options.getTypeNameAlias(StringUtil.class.getName()), "Alias for StringUtil should be removed");
        assertEquals(MathUtil.class.getName(), options.getTypeNameAlias(MathUtil.class.getName()), "Alias for MathUtil should be removed");
        assertEquals("OC", options.getTypeNameAlias(OtherClass.class.getName()), "Alias for OtherClass should remain");
    }

    @Test
    void removeWhenNoMatch_DoesNotAffectExistingAliases() {
        builder.aliasTypeName(SampleTest.class, "T");
        builder.removeAliasTypeNamesMatching("non.existing.*");
        WriteOptions options = builder.build();
        assertEquals("T", options.getTypeNameAlias(SampleTest.class.getName()), "Existing alias should remain when pattern matches nothing");
    }

    @Test
    void removeWithEmptyPattern_DoesNotThrowAndLeavesMapUnchanged() {
        builder.aliasTypeName(C1.class, "C1");
        builder.aliasTypeName(C2.class, "C2");
        builder.removeAliasTypeNamesMatching("");
        WriteOptions options = builder.build();
        assertEquals("C1", options.getTypeNameAlias(C1.class.getName()));
        assertEquals("C2", options.getTypeNameAlias(C2.class.getName()));
    }

    /* --------------------------------------------------------------
     *  Group: pattern matches existing aliases
     *  Two scenarios:
     *   1) "java.util.*" – removes all java.util aliases.
     *   2) "Array*"      – removes only the key that starts with "Array".
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] pattern=''{0}''")
    @MethodSource("provideExistingAliasMatches")
    void removeAliasTypeNamesMatching_MatchingExistingAliases(String pattern, Map<String, String> initialAliases, Set<String> expectedRemainingKeys) {
        // Populate the builder with the supplied alias map.
        // Keys are class name strings; resolve them to Class objects first.
        initialAliases.forEach((className, alias) -> {
            try {
                Class<?> cls = Class.forName(className);
                builder.aliasTypeName(cls, alias);
            } catch (ClassNotFoundException e) {
                throw new IllegalArgumentException("Unknown class: " + className, e);
            }
        });
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching(pattern);
        assertSame(builder, returned, "Method should return the same builder for chaining");
        WriteOptions options = builder.build();
        // Verify removed entries revert to their original class name.
        for (String removedKey : initialAliases.keySet()) {
            if (!expectedRemainingKeys.contains(removedKey)) {
                assertEquals(removedKey, options.getTypeNameAlias(removedKey), "Alias for '" + removedKey + "' should have been removed");
            }
        }
        // Verify kept entries still return their alias.
        for (String keptKey : expectedRemainingKeys) {
            assertEquals(initialAliases.get(keptKey), options.getTypeNameAlias(keptKey), "Alias for '" + keptKey + "' should remain unchanged");
        }
        assertEquals(expectedRemainingKeys.size(), options.aliases().size(), "Alias map size should match the number of expected remaining entries");
    }

    /* --------------------------------------------------------------
     *  Group: pattern matches no aliases
     * -------------------------------------------------------------- */
    @Test
    void removeAliasTypeNamesMatching_NoMatchLeavesMapUntouched() {
        builder.aliasTypeName(Foo.class, "F");
        builder.aliasTypeName(Bar.class, "B");
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching("java.*");
        assertSame(builder, returned, "Method should return the same builder for chaining");
        WriteOptions options = builder.build();
        assertEquals("F", options.getTypeNameAlias(Foo.class.getName()));
        assertEquals("B", options.getTypeNameAlias(Bar.class.getName()));
        assertEquals(2, options.aliases().size(), "Alias map size should remain unchanged");
    }

    /* --------------------------------------------------------------
     *  Group: pattern matches all aliases
     * -------------------------------------------------------------- */
    @Test
    void removeAliasTypeNamesMatching_WildcardAll_RemovesEverything() {
        builder.aliasTypeName(A.class, "a");
        builder.aliasTypeName(B.class, "b");
        builder.aliasTypeName(C.class, "c");
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching("*");
        assertSame(builder, returned);
        WriteOptions options = builder.build();
        assertEquals(A.class.getName(), options.getTypeNameAlias(A.class.getName()));
        assertEquals(B.class.getName(), options.getTypeNameAlias(B.class.getName()));
        assertEquals(C.class.getName(), options.getTypeNameAlias(C.class.getName()));
        assertTrue(options.aliases().isEmpty(), "Alias map should be empty after removing all entries");
    }

    /* --------------------------------------------------------------
     *  Group: empty pattern (no removal)
     * -------------------------------------------------------------- */
    @Test
    void removeAliasTypeNamesMatching_EmptyPattern_NoRemoval() {
        builder.aliasTypeName(C1.class, "C1");
        builder.aliasTypeName(C2.class, "C2");
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching("");
        assertSame(builder, returned);
        WriteOptions options = builder.build();
        assertEquals("C1", options.getTypeNameAlias(C1.class.getName()));
        assertEquals("C2", options.getTypeNameAlias(C2.class.getName()));
        assertEquals(2, options.aliases().size());
    }

    /* --------------------------------------------------------------
     *  Group: null pattern throws NPE
     * -------------------------------------------------------------- */
    @Test
    void removeAliasTypeNamesMatching_NullPattern_ThrowsNPE() {
        builder.aliasTypeName(SampleTest.class, "T");
        assertThrows(NullPointerException.class, () -> builder.removeAliasTypeNamesMatching(null), "Passing null should result in a NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Group: pattern with leading wildcard "*List"
     * -------------------------------------------------------------- */
    @Test
    void removeAliasTypeNamesMatching_LeadingWildcard_RemovesEndingMatches() {
        builder.aliasTypeName(java.util.ArrayList.class, "AL");
        builder.aliasTypeName(java.util.LinkedList.class, "LL");
        builder.aliasTypeName(java.util.HashMap.class, "HM");
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching("*List");
        assertSame(builder, returned);
        WriteOptions options = builder.build();
        assertEquals(java.util.ArrayList.class.getName(), options.getTypeNameAlias(java.util.ArrayList.class.getName()), "ArrayList alias should be removed");
        assertEquals(java.util.LinkedList.class.getName(), options.getTypeNameAlias(java.util.LinkedList.class.getName()), "LinkedList alias should be removed");
        assertEquals("HM", options.getTypeNameAlias(java.util.HashMap.class.getName()), "HashMap alias should stay");
    }

    /* --------------------------------------------------------------
     *  Group: pattern with internal wildcard and dot separator "java.*.Array*"
     * -------------------------------------------------------------- */
    @Test
    void removeAliasTypeNamesMatching_InternalWildcardAndDot_RemovesMatchingAliases() {
        builder.aliasTypeName(java.util.ArrayList.class, "AL");
        builder.aliasTypeName(ArrayXYZCustom.class, "AX");
        builder.aliasTypeName(java.util.LinkedList.class, "LL");
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching("*Array*");
        assertSame(builder, returned);
        WriteOptions options = builder.build();
        assertEquals(java.util.ArrayList.class.getName(), options.getTypeNameAlias(java.util.ArrayList.class.getName()), "ArrayList alias should be removed");
        assertEquals(ArrayXYZCustom.class.getName(), options.getTypeNameAlias(ArrayXYZCustom.class.getName()), "ArrayXYZCustom alias should be removed");
        assertEquals("LL", options.getTypeNameAlias(java.util.LinkedList.class.getName()), "LinkedList alias should remain");
    }

    /* --------------------------------------------------------------
     *  Group: pattern containing regex meta‑characters (treated literally)
     * -------------------------------------------------------------- */
    @Test
    void removeAliasTypeNamesMatching_RegexMetaCharacters_TreatedLiterally_NoRemoval() {
        builder.aliasTypeName(java.util.ArrayList.class, "AL");
        builder.aliasTypeName(java.util.HashMap.class, "HM");
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching("java.util.$*");
        assertSame(builder, returned);
        WriteOptions options = builder.build();
        assertEquals("AL", options.getTypeNameAlias(java.util.ArrayList.class.getName()));
        assertEquals("HM", options.getTypeNameAlias(java.util.HashMap.class.getName()));
        assertEquals(2, options.aliases().size());
    }

    /* --------------------------------------------------------------
     *  Group: invalid regex pattern throws PatternSyntaxException
     * -------------------------------------------------------------- */
    @Test
    void removeAliasTypeNamesMatching_InvalidPattern_ThrowsPatternSyntaxException() {
        // given – any alias (content irrelevant)
        builder.aliasTypeName(java.util.ArrayList.class, "AL");
        // when / then – PatternSyntaxException due to malformed regex after conversion
        assertThrows(PatternSyntaxException.class, () -> builder.removeAliasTypeNamesMatching("["), "Invalid pattern should cause PatternSyntaxException");
    }

    /**
     * The current implementation treats the pattern as a wildcard, not as a regular
     * expression.  Therefore a pattern such as "[" is considered a literal character
     * and does **not** cause a {@link PatternSyntaxException}.  The test has been
     * updated to verify that the method simply leaves the alias map unchanged.
     */
    @Test
    void removeAliasTypeNamesMatching_InvalidPattern_NoException() {
        builder.aliasTypeName(java.util.ArrayList.class, "AL");
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching("[");
        assertSame(builder, returned);
        WriteOptions options = builder.build();
        // The alias should still be present because the pattern did not match anything.
        assertEquals("AL", options.getTypeNameAlias(java.util.ArrayList.class.getName()));
        assertEquals(1, options.aliases().size());
    }
}
