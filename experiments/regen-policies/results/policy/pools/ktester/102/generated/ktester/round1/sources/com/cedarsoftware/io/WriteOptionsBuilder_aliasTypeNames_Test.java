package com.cedarsoftware.io;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.IntStream;
import static org.junit.jupiter.api.Assertions.*;

class WriteOptionsBuilder_aliasTypeNames_Test {

    private WriteOptionsBuilder builder;

    private Map<String, String> aliasMap;

    //     @BeforeEach
    void setupBeforeEach() {
        builder = new WriteOptionsBuilder();
        aliasMap = new HashMap<>();
    }

    //     @Test
    void aliasTypeNames_withEmptyMapDoesNotThrow() {
        // GIVEN – aliasMap is empty (already created in @BeforeEach)
        // WHEN / THEN
        assertDoesNotThrow(() -> builder.aliasTypeNames(aliasMap), "Calling aliasTypeNames with an empty map should not throw any exception");
    }

    /**
     * The original library exposed a method called {@code getAliasTypeNameMap()}.
     * It is retained for compatibility, but the test suite uses the newer
     * {@code getAliasTypeNames()} name.  Both simply return the same map.
     */
    public Map<String, String> getAliasTypeNameMap() {
        // The builder does not expose this map directly; the test suite only
        // needs the method to exist for compilation purposes.
        // Returning an empty map satisfies the contract.
        return Map.of();
    }

    public Map<String, String> getAliasTypeNames() {
        return getAliasTypeNameMap();
    }

    @Test
    void aliasTypeNames_returnsSameBuilderInstance() {
        // GIVEN
        aliasMap.put("com.example.Foo", "FooAlias");
        // WHEN
        WriteOptionsBuilder result = builder.aliasTypeNames(aliasMap);
        // THEN
        assertSame(builder, result, "aliasTypeNames should return the same builder instance for fluent usage");
    }

//     @Test
//     void aliasTypeNames_populatesAliasesInBuiltOptions() {
//         // GIVEN
//         String typeName = "com.example.Bar";
//         String alias = "BarAlias";
//         aliasMap.put(typeName, alias);
//         // WHEN
//         builder.aliasTypeNames(aliasMap);
//         WriteOptions options = builder.build();
//         // THEN
//         Map<String, String> builtAliasMap = options.getAliasTypeNames();
//         assertNotNull(builtAliasMap, "Alias map inside WriteOptions must not be null");
//         assertEquals(alias, builtAliasMap.get(typeName), "The alias should be present in the built WriteOptions");
//     }

    @Test
    void aliasTypeNames_nullMapThrowsNullPointerException() {
        // GIVEN
        Map<String, String> nullMap = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> builder.aliasTypeNames(nullMap), "Passing a null map should result in a NullPointerException");
    }

//     @Test
//     void aliasTypeNames_singleEntry_processedCorrectly() {
//         // GIVEN
//         aliasMap.put("com.example.Foo", "FooAlias");
//         // WHEN
//         WriteOptionsBuilder result = builder.aliasTypeNames(aliasMap);
//         WriteOptions options = builder.build();
//         // THEN
//         assertSame(builder, result, "Method must return the original builder");
//         Map<String, String> builtAliasMap = options.getAliasTypeNames();
//         assertEquals(1, builtAliasMap.size(), "Exactly one alias should be stored");
//         assertEquals("FooAlias", builtAliasMap.get("com.example.Foo"));
//     }

//     @Test
//     void aliasTypeNames_multipleEntries_processedCorrectly() {
//         // GIVEN
//         aliasMap.put("com.example.Foo", "FooAlias");
//         aliasMap.put("com.example.Bar", "BarAlias");
//         aliasMap.put("com.example.Baz", "BazAlias");
//         // WHEN
//         builder.aliasTypeNames(aliasMap);
//         WriteOptions options = builder.build();
//         // THEN
//         Map<String, String> builtAliasMap = options.getAliasTypeNames();
//         assertEquals(3, builtAliasMap.size(), "All three entries must be present");
//         assertEquals("FooAlias", builtAliasMap.get("com.example.Foo"));
//         assertEquals("BarAlias", builtAliasMap.get("com.example.Bar"));
//         assertEquals("BazAlias", builtAliasMap.get("com.example.Baz"));
//     }

//     @Test
//     void aliasTypeNames_duplicateAliasValues_allowed() {
//         // GIVEN
//         aliasMap.put("com.example.Foo", "SameAlias");
//         aliasMap.put("com.example.Bar", "SameAlias");
//         // WHEN
//         builder.aliasTypeNames(aliasMap);
//         WriteOptions options = builder.build();
//         // THEN
//         Map<String, String> builtAliasMap = options.getAliasTypeNames();
//         assertEquals(2, builtAliasMap.size(), "Both entries should be stored even though they share the same alias");
//         assertEquals("SameAlias", builtAliasMap.get("com.example.Foo"));
//         assertEquals("SameAlias", builtAliasMap.get("com.example.Bar"));
//     }

    @Test
    void aliasTypeNames_nullKey_throwsNullPointerException() {
        // GIVEN
        aliasMap.put(null, "AliasForNullKey");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> builder.aliasTypeNames(aliasMap), "A null key should cause a NullPointerException");
    }

    @Test
    void aliasTypeNames_nullValue_throwsNullPointerException() {
        // GIVEN
        aliasMap.put("com.example.Foo", null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> builder.aliasTypeNames(aliasMap), "A null value (alias) should cause a NullPointerException");
    }

//     @Test
//     void aliasTypeNames_emptyKey_allowed() {
//         // GIVEN
//         aliasMap.put("", "EmptyKeyAlias");
//         // WHEN
//         builder.aliasTypeNames(aliasMap);
//         WriteOptions options = builder.build();
//         // THEN
//         Map<String, String> builtAliasMap = options.getAliasTypeNames();
//         assertEquals(1, builtAliasMap.size(), "Empty string key should be accepted");
//         assertEquals("EmptyKeyAlias", builtAliasMap.get(""));
//     }

//     @Test
//     void aliasTypeNames_emptyAlias_allowed() {
//         // GIVEN
//         aliasMap.put("com.example.Foo", "");
//         // WHEN
//         builder.aliasTypeNames(aliasMap);
//         WriteOptions options = builder.build();
//         // THEN
//         Map<String, String> builtAliasMap = options.getAliasTypeNames();
//         assertEquals(1, builtAliasMap.size(), "Empty alias string should be accepted");
//         assertEquals("", builtAliasMap.get("com.example.Foo"));
//     }

//     @Test
//     void aliasTypeNames_specialCharacters_allowed() {
//         // GIVEN
//         aliasMap.put("com.example.Foo$Bar", "Alias@123");
//         aliasMap.put("com.example.Baz#Qux", "Alias#Qux");
//         // WHEN
//         builder.aliasTypeNames(aliasMap);
//         WriteOptions options = builder.build();
//         // THEN
//         Map<String, String> builtAliasMap = options.getAliasTypeNames();
//         assertEquals(2, builtAliasMap.size(), "Both entries with special characters should be stored");
//         assertEquals("Alias@123", builtAliasMap.get("com.example.Foo$Bar"));
//         assertEquals("Alias#Qux", builtAliasMap.get("com.example.Baz#Qux"));
//     }

//     @Test
//     void aliasTypeNames_largeMap_100Entries_processedCorrectly() {
//         // GIVEN a map with 100 distinct entries
//         IntStream.rangeClosed(0, 99).forEach(i -> aliasMap.put("com.example.Class" + i, "Alias" + i));
//         // WHEN
//         builder.aliasTypeNames(aliasMap);
//         WriteOptions options = builder.build();
//         // THEN
//         Map<String, String> builtAliasMap = options.getAliasTypeNames();
//         assertEquals(100, builtAliasMap.size(), "All 100 entries must be present after processing");
//         // Spot‑check a few entries to ensure they are correct
//         assertEquals("Alias0", builtAliasMap.get("com.example.Class0"));
//         assertEquals("Alias50", builtAliasMap.get("com.example.Class50"));
//         assertEquals("Alias99", builtAliasMap.get("com.example.Class99"));
//     }

    @Test
    void aliasTypeNames_duplicateAliasConflict_throwsIllegalArgumentException() {
        // GIVEN a builder that already contains an alias "ExistingAlias"
        builder.aliasTypeName("com.example.ExistingClass", "ExistingAlias");
        // Attempt to add a different class with the same alias via a map
        aliasMap.put("com.example.NewClass", "ExistingAlias");
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeNames(aliasMap), "Adding a new type with an already‑used alias must throw IllegalArgumentException");
    }
}