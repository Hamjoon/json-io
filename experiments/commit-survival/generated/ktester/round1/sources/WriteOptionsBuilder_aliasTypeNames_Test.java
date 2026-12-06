package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.function.BiConsumer;
import java.lang.reflect.Field;

class WriteOptionsBuilder_aliasTypeNames_Test {

    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test case.
        builder = new WriteOptionsBuilder();
    }

    /**
     * Verify that the method returns the same builder instance (fluent API) and that the
     * supplied aliases are present in the built {@link WriteOptions}.
     */
    @Test
    void aliasTypeNamesAddsAliasesAndReturnsBuilder() {
        // GIVEN
        Map<String, String> aliases = new HashMap<>();
        aliases.put("com.example.Foo", "FooAlias");
        aliases.put("com.example.Bar", "BarAlias");
        // WHEN
        WriteOptionsBuilder returned = builder.aliasTypeNames(aliases);
        WriteOptions options = builder.build();
        // THEN
        assertSame(builder, returned, "Method should return the same builder instance");
        Map<String, String> resultingAliases = getAliasMap(options);
        assertNotNull(resultingAliases, "Alias map should not be null");
        assertEquals("FooAlias", resultingAliases.get("com.example.Foo"));
        assertEquals("BarAlias", resultingAliases.get("com.example.Bar"));
        assertEquals(2, resultingAliases.size(), "Exactly two aliases should be present");
    }

    /**
     * Verify that a {@code null} argument results in a {@link NullPointerException}.
     */
    @Test
    void aliasTypeNamesRejectsNullMap() {
        // GIVEN
        Map<String, String> nullMap = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> builder.aliasTypeNames(nullMap), "Passing a null map should throw NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Normal operation – multiple unique aliases
     * -------------------------------------------------------------- */
    @Test
    void normalOperationMultipleUniqueAliases() {
        Map<String, String> aliases = new HashMap<>();
        aliases.put("com.example.Foo", "FooAlias");
        aliases.put("com.example.Bar", "BarAlias");
        WriteOptionsBuilder returned = builder.aliasTypeNames(aliases);
        WriteOptions options = builder.build();
        assertSame(builder, returned, "Method should return the same builder instance");
        Map<String, String> result = getAliasMap(options);
        assertNotNull(result);
        assertEquals("FooAlias", result.get("com.example.Foo"));
        assertEquals("BarAlias", result.get("com.example.Bar"));
        assertEquals(2, result.size());
    }

    /* --------------------------------------------------------------
     *  Empty map – nothing should change but the builder is returned
     * -------------------------------------------------------------- */
    @Test
    void emptyAliasMapReturnsBuilderAndLeavesRegistryUnchanged() {
        // pre‑populate with a known alias to verify it stays unchanged
        builder.aliasTypeName("com.example.Existing", "ExistingAlias");
        Map<String, String> empty = Collections.emptyMap();
        WriteOptionsBuilder returned = builder.aliasTypeNames(empty);
        WriteOptions options = builder.build();
        assertSame(builder, returned);
        Map<String, String> result = getAliasMap(options);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("ExistingAlias", result.get("com.example.Existing"));
    }

    /* --------------------------------------------------------------
     *  Null map argument – should throw NPE
     * -------------------------------------------------------------- */
    @Test
    void nullAliasMapThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> builder.aliasTypeNames(null), "Passing a null map should throw NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Duplicate alias for different types – IllegalArgumentException
     * -------------------------------------------------------------- */
    @Test
    void duplicateAliasForDifferentTypesThrows() {
        Map<String, String> dup = new HashMap<>();
        dup.put("com.example.Foo", "SameAlias");
        dup.put("com.example.Bar", "SameAlias");
        assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeNames(dup), "Duplicate alias values should cause IllegalArgumentException");
    }

    /* --------------------------------------------------------------
     *  Fluent interface – method returns the same builder
     * -------------------------------------------------------------- */
    @Test
    void fluentInterfaceVerification() {
        Map<String, String> aliases = Map.of("com.example.Foo", "FooAlias");
        WriteOptionsBuilder returned = builder.aliasTypeNames(aliases);
        assertSame(builder, returned, "aliasTypeNames should return the same builder for chaining");
    }

    /* --------------------------------------------------------------
     *  Null key in map – NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void nullKeyInAliasMapThrows() {
        Map<String, String> map = new HashMap<>();
        map.put(null, "SomeAlias");
        assertThrows(NullPointerException.class, () -> builder.aliasTypeNames(map), "Null key should cause NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Null value in map – NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void nullValueInAliasMapThrows() {
        Map<String, String> map = new HashMap<>();
        map.put("com.example.Foo", null);
        assertThrows(NullPointerException.class, () -> builder.aliasTypeNames(map), "Null value should cause NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Alias identical to type name – allowed
     * -------------------------------------------------------------- */
    @Test
    void aliasIdenticalToTypeNameIsAccepted() {
        Map<String, String> map = Map.of("com.example.Foo", "com.example.Foo");
        builder.aliasTypeNames(map);
        WriteOptions options = builder.build();
        Map<String, String> result = getAliasMap(options);
        assertEquals("com.example.Foo", result.get("com.example.Foo"));
    }

    /* --------------------------------------------------------------
     *  Re‑adding the same alias for the same type – idempotent
     * -------------------------------------------------------------- */
    @Test
    void reAddingSameAliasForSameTypeIsIdempotent() {
        Map<String, String> map = Map.of("com.example.Foo", "FooAlias");
        builder.aliasTypeNames(map);
        // second call with identical mapping
        builder.aliasTypeNames(map);
        WriteOptions options = builder.build();
        Map<String, String> result = getAliasMap(options);
        assertEquals(1, result.size());
        assertEquals("FooAlias", result.get("com.example.Foo"));
    }

    /* --------------------------------------------------------------
     *  Re‑adding existing alias for a different type – conflict
     * -------------------------------------------------------------- */
    @Test
    void reAddingExistingAliasForDifferentTypeThrows() {
        // first registration
        builder.aliasTypeName("com.example.Foo", "FooAlias");
        // attempt to map a different type to the already‑used alias
        Map<String, String> conflict = Map.of("com.example.Bar", "FooAlias");
        assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeNames(conflict), "Using an already‑registered alias for another type should throw");
    }

    /* --------------------------------------------------------------
     *  Unmodifiable map – should work because we only read
     * -------------------------------------------------------------- */
    @Test
    void unmodifiableMapIsHandledCorrectly() {
        Map<String, String> mutable = new HashMap<>();
        mutable.put("com.example.Foo", "FooAlias");
        mutable.put("com.example.Bar", "BarAlias");
        Map<String, String> unmodifiable = Collections.unmodifiableMap(mutable);
        builder.aliasTypeNames(unmodifiable);
        WriteOptions options = builder.build();
        Map<String, String> result = getAliasMap(options);
        assertEquals(2, result.size());
        assertEquals("FooAlias", result.get("com.example.Foo"));
        assertEquals("BarAlias", result.get("com.example.Bar"));
    }

    /* --------------------------------------------------------------
     *  Mutating the original map after the call must not affect builder
     * -------------------------------------------------------------- */
    @Test
    void aliasMapMutationAfterCallDoesNotAffectBuilder() {
        Map<String, String> mutable = new HashMap<>();
        mutable.put("com.example.Foo", "FooAlias");
        builder.aliasTypeNames(mutable);
        // mutate after the call
        mutable.put("com.example.Bar", "BarAlias");
        WriteOptions options = builder.build();
        Map<String, String> result = getAliasMap(options);
        // only the original entry should be present
        assertEquals(1, result.size());
        assertEquals("FooAlias", result.get("com.example.Foo"));
        assertNull(result.get("com.example.Bar"));
    }

    /* --------------------------------------------------------------
     *  Large number of unique aliases (stress test)
     * -------------------------------------------------------------- */
    @Test
    void largeNumberOfUniqueAliasesAreProcessed() {
        Map<String, String> many = new HashMap<>();
        for (int i = 0; i < 100; i++) {
            many.put("com.example.Type" + i, "Alias" + i);
        }
        builder.aliasTypeNames(many);
        WriteOptions options = builder.build();
        Map<String, String> result = getAliasMap(options);
        assertEquals(100, result.size());
        for (int i = 0; i < 100; i++) {
            assertEquals("Alias" + i, result.get("com.example.Type" + i));
        }
    }

    /* --------------------------------------------------------------
     *  Empty type name string – should be rejected
     * -------------------------------------------------------------- */
    @Test
    void emptyTypeNameStringThrows() {
        Map<String, String> map = new HashMap<>();
        map.put("", "SomeAlias");
        assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeNames(map), "Empty type name should cause IllegalArgumentException");
    }

    /* --------------------------------------------------------------
     *  Empty alias string – should be rejected
     * -------------------------------------------------------------- */
    @Test
    void emptyAliasStringThrows() {
        Map<String, String> map = new HashMap<>();
        map.put("com.example.Foo", "");
        assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeNames(map), "Empty alias should cause IllegalArgumentException");
    }

    /* --------------------------------------------------------------
     *  Non‑existent class name – should result in IllegalArgumentException
     * -------------------------------------------------------------- */
    @Test
    void nonExistentClassNameThrows() {
        Map<String, String> map = new HashMap<>();
        map.put("com.example.DoesNotExist", "MissingClassAlias");
        assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeNames(map), "Non‑existent class name should cause IllegalArgumentException");
    }

    /* --------------------------------------------------------------
     *  Map that throws during iteration – exception should propagate
     * -------------------------------------------------------------- */
    @Test
    void mapThrowingDuringIterationPropagatesException() {
        Map<String, String> throwingMap = new AbstractMap<>() {

            @Override
            public Set<Entry<String, String>> entrySet() {
                return Collections.emptySet();
            }

            @Override
            public void forEach(BiConsumer<? super String, ? super String> action) {
                throw new RuntimeException("iteration failure");
            }
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> builder.aliasTypeNames(throwingMap), "Exception from map.forEach should propagate");
        assertEquals("iteration failure", ex.getMessage());
    }

    /**
     * Helper that extracts the alias map from a {@link WriteOptions} instance
     * using reflection.  The field name used by the library is {@code aliasTypeNames}.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, String> getAliasMap(WriteOptions options) {
        try {
            Field f = WriteOptions.class.getDeclaredField("aliasTypeNames");
            f.setAccessible(true);
            Object val = f.get(options);
            return (Map<String, String>) val;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access alias map in WriteOptions", e);
        }
    }
}
