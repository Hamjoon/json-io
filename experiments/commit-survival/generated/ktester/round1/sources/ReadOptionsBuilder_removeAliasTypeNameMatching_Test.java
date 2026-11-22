package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.regex.PatternSyntaxException;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_removeAliasTypeNameMatching_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh builder instance
        builder = new ReadOptionsBuilder();
    }

    /**
     * Verify that alias entries whose *type name* matches the supplied wildcard
     * pattern are removed, while non‑matching entries stay intact.
     */
    @Test
    void removeAliasTypeNameMatching_RemovesMatchingAliasesOnly() {
        // arrange – add three distinct alias mappings
        builder.aliasTypeName("com.example.Foo", "FooAlias");
        builder.aliasTypeName("com.example.Bar", "BarAlias");
        builder.aliasTypeName("org.test.Baz", "BazAlias");
        // act – remove aliases whose *type name* matches the wildcard pattern
        ReadOptionsBuilder returned = builder.removeAliasTypeNameMatching("com.example.*");
        // assert – the method returns the same builder (fluent API)
        assertSame(builder, returned, "removeAliasTypeNameMatching should return the same builder instance");
        // build the final ReadOptions to inspect the remaining mappings
        ReadOptions options = builder.build();
        // aliases for matching types should have been removed (fallback to original name)
        assertEquals("com.example.Foo", options.getTypeNameAlias("com.example.Foo"), "Alias for com.example.Foo should have been removed");
        assertEquals("com.example.Bar", options.getTypeNameAlias("com.example.Bar"), "Alias for com.example.Bar should have been removed");
        // alias for a non‑matching type must still be present
        assertEquals("BazAlias", options.getTypeNameAlias("org.test.Baz"), "Alias for org.test.Baz should remain unchanged");
    }

    /**
     * Verify that a pattern which matches no type names leaves the alias map untouched.
     */
    @Test
    void removeAliasTypeNameMatching_NoMatchLeavesMapUnchanged() {
        // arrange – add a single alias mapping
        builder.aliasTypeName("my.pkg.Type", "MyAlias");
        // act – use a pattern that does not match the existing type name
        builder.removeAliasTypeNameMatching("other.pkg.*");
        // assert – the alias should still be present
        ReadOptions options = builder.build();
        assertEquals("MyAlias", options.getTypeNameAlias("my.pkg.Type"), "Alias should remain because the pattern did not match");
    }

    /**
     * Verify that the method works with a pattern that contains no wild‑card
     * (exact match) as well as with a pattern that uses the “?” wildcard.
     */
    @Test
    void removeAliasTypeNameMatching_WildcardVariations() {
        // arrange – three similar aliases
        builder.aliasTypeName("a.b.Cat", "CatAlias");
        builder.aliasTypeName("a.b.Cot", "CotAlias");
        builder.aliasTypeName("a.b.Cut", "CutAlias");
        // act – exact match (no wildcards) removes "CatAlias"
        builder.removeAliasTypeNameMatching("CatAlias");
        // act – '?' wildcard matches any single character in the middle (C?t) removes "CotAlias"
        builder.removeAliasTypeNameMatching("C?tAlias");
        // assert – only the non‑matching alias remains
        ReadOptions options = builder.build();
        assertEquals("a.b.Cat", options.getTypeNameAlias("a.b.Cat"), "Exact match should have removed CatAlias");
        assertEquals("a.b.Cot", options.getTypeNameAlias("a.b.Cot"), "'?' wildcard should have removed CotAlias");
        assertEquals("CutAlias", options.getTypeNameAlias("a.b.Cut"), "Alias not matching any pattern should remain");
    }

    /**
     * Verify that a single matching alias (by its alias value) is removed while a non‑matching
     * alias stays intact.
     */
    @Test
    void removeAliasTypeNameMatching_RemovesSingleMatchingAlias() {
        // arrange – add two alias mappings, only one matches the pattern "Foo*"
        builder.aliasTypeName("com.example.Foo", "FooAlias");
        builder.aliasTypeName("com.example.Bar", "BarAlias");
        // act – remove aliases whose *alias* matches the wildcard pattern
        ReadOptionsBuilder returned = builder.removeAliasTypeNameMatching("Foo*");
        // assert – method returns the same builder (fluent API)
        assertSame(builder, returned, "removeAliasTypeNameMatching should return the same builder instance");
        // build the final options and verify the state of the alias map
        ReadOptions options = builder.build();
        // alias matching the pattern should be gone (fallback to original type name)
        assertEquals("com.example.Foo", options.getTypeNameAlias("com.example.Foo"), "Alias for com.example.Foo should have been removed");
        // non‑matching alias must remain unchanged
        assertEquals("BarAlias", options.getTypeNameAlias("com.example.Bar"), "Alias for com.example.Bar should remain unchanged");
    }

    /**
     * Verify that a pattern matching multiple alias values removes all of them.
     */
    @Test
    void removeAliasTypeNameMatching_RemovesMultipleMatchingAliases() {
        // arrange – three aliases whose values all end with "Alias"
        builder.aliasTypeName("com.example.Alpha", "AlphaAlias");
        builder.aliasTypeName("com.example.Beta", "BetaAlias");
        builder.aliasTypeName("com.example.Gamma", "GammaAlias");
        // act – pattern "*Alias" matches all three alias values
        builder.removeAliasTypeNameMatching("*Alias");
        // assert – all aliases have been cleared, original type names are returned
        ReadOptions options = builder.build();
        assertEquals("com.example.Alpha", options.getTypeNameAlias("com.example.Alpha"), "Alias for Alpha should have been removed");
        assertEquals("com.example.Beta", options.getTypeNameAlias("com.example.Beta"), "Alias for Beta should have been removed");
        assertEquals("com.example.Gamma", options.getTypeNameAlias("com.example.Gamma"), "Alias for Gamma should have been removed");
    }

    /**
     * Verify that when the pattern matches no alias values the map stays unchanged.
     */
    @Test
    void removeAliasTypeNameMatching_NoAliasesMatchPattern() {
        // arrange – a single alias whose value does not match "Zeta*"
        builder.aliasTypeName("my.pkg.Type", "MyAlias");
        // act – pattern that matches nothing
        builder.removeAliasTypeNameMatching("Zeta*");
        // assert – alias is still present
        ReadOptions options = builder.build();
        assertEquals("MyAlias", options.getTypeNameAlias("my.pkg.Type"), "Alias should remain because the pattern did not match any alias value");
    }

    /**
     * Verify that when several type names share the same alias value, a pattern that matches
     * that alias removes **all** of them.
     */
    @Test
    void removeAliasTypeNameMatching_RemovesAliasesWithDuplicateValues() {
        // arrange – two distinct type names map to the same alias value
        builder.aliasTypeName("com.example.First", "CommonAlias");
        builder.aliasTypeName("com.example.Second", "CommonAlias");
        builder.aliasTypeName("com.example.Third", "OtherAlias");
        // act – remove the shared alias value
        builder.removeAliasTypeNameMatching("CommonAlias");
        // assert – both entries that used the shared alias are cleared
        ReadOptions options = builder.build();
        assertEquals("com.example.First", options.getTypeNameAlias("com.example.First"), "First type should have its alias removed");
        assertEquals("com.example.Second", options.getTypeNameAlias("com.example.Second"), "Second type should have its alias removed");
        // non‑matching alias stays untouched
        assertEquals("OtherAlias", options.getTypeNameAlias("com.example.Third"), "Third type's alias should remain unchanged");
    }

    /**
     * Verify that the method returns the same builder instance, enabling fluent chaining.
     */
    @Test
    void removeAliasTypeNameMatching_ReturnsSameBuilderInstance() {
        // arrange – add a single alias
        builder.aliasTypeName("any.Type", "AnyAlias");
        // act – call with a pattern that matches everything
        ReadOptionsBuilder returned = builder.removeAliasTypeNameMatching("*");
        // assert – the returned object is the original builder
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
    }

    /**
     * Verify that passing {@code null} as the pattern results in a {@link NullPointerException}
     * (the underlying {@code StringUtilities.wildcardToRegexString} does not accept null).
     */
    @Test
    void removeAliasTypeNameMatching_NullPatternThrowsException() {
        // act & assert
        assertThrows(NullPointerException.class, () -> builder.removeAliasTypeNameMatching(null), "Calling removeAliasTypeNameMatching with null should throw NullPointerException");
    }

    /**
     * Verify that an invalid wildcard pattern that translates to an illegal regular expression
     * propagates a {@link PatternSyntaxException}.
     */
    @Test
    void removeAliasTypeNameMatching_InvalidPatternThrowsPatternSyntaxException() {
        // arrange – a pattern with an unmatched '[' character
        String invalidPattern = "[invalid";
        // act & assert
        assertThrows(PatternSyntaxException.class, () -> builder.removeAliasTypeNameMatching(invalidPattern), "Invalid pattern should cause PatternSyntaxException to be thrown");
    }

    /**
     * Parameterized test covering a few simple patterns and their expected removal behaviour.
     * The data set mirrors the JSON test groups for brevity.
     */
    @ParameterizedTest(name = "[{index}] pattern=''{0}''")
    @CsvSource({ // pattern, typeName, alias, expectedAliasAfterRemoval
    // matches alias value
    "Foo*, com.example.Foo, FooAlias, com.example.Foo", // matches all ending with Alias
    "*Alias, com.example.Alpha, AlphaAlias, com.example.Alpha", // no match, alias stays
    "Zeta*, com.example.Delta, DeltaAlias, DeltaAlias" })
    void removeAliasTypeNameMatching_Parameterized(String pattern, String typeName, String alias, String expectedAliasAfterRemoval) {
        // arrange
        builder.aliasTypeName(typeName, alias);
        // act
        builder.removeAliasTypeNameMatching(pattern);
        // assert
        ReadOptions options = builder.build();
        assertEquals(expectedAliasAfterRemoval, options.getTypeNameAlias(typeName), () -> "After pattern '" + pattern + "', expected alias for " + typeName);
    }
}
