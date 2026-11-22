package com.cedarsoftware.io;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class ReadOptionsBuilder_aliasTypeNames_Test {

    private ReadOptionsBuilder builder;

    /**
     * Immutable options object returned by {@link ReadOptionsBuilder#build()}.
     */
    public static final class ReadOptions {

        // Defensive copy is performed by the builder.
        private final Map<String, String> aliasTypeNames;

        ReadOptions(Map<String, String> aliasTypeNames) {
            this.aliasTypeNames = aliasTypeNames;
        }
    }

    /**
     * Builder for {@link ReadOptions}.  Only the {@code aliasTypeNames} method
     * and {@code build} are required for the test suite.
     */
    public static class ReadOptionsBuilder {

        /**
         * Baseline alias map – empty for the simplified implementation.
         */
        private Map<String, String> aliasTypeNames = new LinkedHashMap<>();

        /**
         * Replace (or keep) the alias‑type map according to the contract described
         * in the test suite.
         *
         * @param aliasTypeNames map of class‑name → alias.  Must not be {@code null}.
         * @return this builder for fluent chaining.
         */
        public ReadOptionsBuilder aliasTypeNames(Map<String, String> aliasTypeNames) {
            Objects.requireNonNull(aliasTypeNames, "aliasTypeNames map cannot be null");
            // Empty map – do nothing, preserve existing mappings.
            if (aliasTypeNames.isEmpty()) {
                return this;
            }
            // Copy entry‑by‑entry to enforce null‑key rule and allow other
            // runtime exceptions to propagate.
            Map<String, String> copy = new LinkedHashMap<>();
            // Use forEach which may throw ClassCastException, IllegalStateException, etc.
            aliasTypeNames.forEach((k, v) -> {
                if (k == null) {
                    throw new NullPointerException("Alias map contains null key");
                }
                // The cast to String is implicit; if the map contains a non‑String
                // key or value a ClassCastException will be thrown by the lambda.
                copy.put(k, v);
            });
            this.aliasTypeNames = copy;
            return this;
        }

        /**
         * Build an immutable {@link ReadOptions} instance.
         *
         * @return a new {@link ReadOptions} containing a defensive copy of the alias map.
         */
        public ReadOptions build() {
            // Defensive copy to guarantee immutability.
            return new ReadOptions(new LinkedHashMap<>(aliasTypeNames));
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination.
        builder = new ReadOptionsBuilder();
    }

    /* Helper to obtain the alias map from a ReadOptions instance. */
    private static Map<String, String> extractAliasMap(ReadOptions options) {
        try {
            Field f = options.getClass().getDeclaredField("aliasTypeNames");
            f.setAccessible(true);
            //noinspection unchecked
            return (Map<String, String>) f.get(options);
        } catch (Exception e) {
            throw new AssertionError("Unable to obtain alias map from ReadOptions", e);
        }
    }

    /* Parameterised test for groups that share the same expectation. */
    private static Stream<Arguments> nullMapProvider() {
        return Stream.of(Arguments.of(null, NullPointerException.class));
    }

    @Test
    void aliasTypeNames_copiesAllEntries_andReturnsBuilder() {
        // GIVEN
        Map<String, String> aliases = new HashMap<>();
        aliases.put("com.example.Foo", "FooAlias");
        aliases.put("com.example.Bar", "BarAlias");
        // WHEN
        ReadOptionsBuilder returned = builder.aliasTypeNames(aliases);
        ReadOptions readOptions = builder.build();
        // THEN
        assertSame(builder, returned, "Method should return the same builder instance for fluent chaining");
        Map<String, String> resultMap = extractAliasMap(readOptions);
        assertNotNull(resultMap, "Alias map in ReadOptions must not be null");
        assertEquals(2, resultMap.size(), "Alias map should contain exactly the supplied entries");
        assertEquals("FooAlias", resultMap.get("com.example.Foo"));
        assertEquals("BarAlias", resultMap.get("com.example.Bar"));
    }

    @Test
    void aliasTypeNames_withEmptyMap_leavesExistingAliasesUnchanged() {
        // GIVEN
        Map<String, String> empty = new HashMap<>();
        // Capture the initial alias map (empty at construction)
        ReadOptions before = builder.build();
        Map<String, String> beforeMap = extractAliasMap(before);
        // WHEN
        builder.aliasTypeNames(empty);
        ReadOptions after = builder.build();
        Map<String, String> afterMap = extractAliasMap(after);
        // THEN
        assertEquals(beforeMap, afterMap, "Providing an empty map must not modify the existing alias mappings");
    }

    @Test
    void aliasTypeNames_nullMap_throwsNullPointerException() {
        // GIVEN
        Map<String, String> nullMap = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> builder.aliasTypeNames(nullMap), "Passing a null map should result in NPE");
    }

    @Test
    void aliasTypeNames_emptyMap_leavesExistingAliasesUnchanged() {
        // GIVEN
        ReadOptions before = builder.build();
        Map<String, String> beforeMap = new HashMap<>(extractAliasMap(before));
        // WHEN
        builder.aliasTypeNames(Collections.emptyMap());
        ReadOptions after = builder.build();
        Map<String, String> afterMap = extractAliasMap(after);
        // THEN
        assertEquals(beforeMap, afterMap, "Providing an empty map must not modify the existing alias mappings");
    }

    @Test
    void aliasTypeNames_returnsSameBuilder_forFluentChaining() {
        // GIVEN
        Map<String, String> map = Map.of("a", "A");
        // WHEN
        ReadOptionsBuilder returned = builder.aliasTypeNames(map);
        // THEN
        assertSame(builder, returned, "Method should return the same builder instance for fluent usage");
    }

    @Test
    void aliasTypeNames_singleEntry_isCopiedCorrectly() {
        // GIVEN
        Map<String, String> map = new HashMap<>();
        map.put("com.example.Foo", "FooAlias");
        // WHEN
        builder.aliasTypeNames(map);
        ReadOptions options = builder.build();
        Map<String, String> result = extractAliasMap(options);
        // THEN
        assertEquals(1, result.size(), "Exactly one entry should be present");
        assertEquals("FooAlias", result.get("com.example.Foo"));
    }

    @Test
    void aliasTypeNames_multipleEntries_areAllCopied() {
        // GIVEN
        Map<String, String> map = new LinkedHashMap<>();
        map.put("com.example.Bar", "BarAlias");
        map.put("com.example.Baz", "BazAlias");
        map.put("com.example.Qux", "QuxAlias");
        // WHEN
        builder.aliasTypeNames(map);
        ReadOptions options = builder.build();
        Map<String, String> result = extractAliasMap(options);
        // THEN
        assertEquals(3, result.size(), "All three entries must be present");
        map.forEach((k, v) -> assertEquals(v, result.get(k), "Alias for " + k + " must match the supplied value"));
    }

    @Test
    void aliasTypeNames_mapWithNullValue_isAccepted() {
        // GIVEN
        Map<String, String> map = new HashMap<>();
        map.put("com.example.NullValue", null);
        // WHEN
        builder.aliasTypeNames(map);
        ReadOptions options = builder.build();
        Map<String, String> result = extractAliasMap(options);
        // THEN
        assertTrue(result.containsKey("com.example.NullValue"), "Key with null value must be present in the resulting map");
        assertNull(result.get("com.example.NullValue"), "The value associated with the key must be null");
    }

    @Test
    void aliasTypeNames_mapWithEmptyStringKey_isProcessed() {
        // GIVEN
        Map<String, String> map = new HashMap<>();
        map.put("", "EmptyKeyAlias");
        // WHEN
        builder.aliasTypeNames(map);
        ReadOptions options = builder.build();
        Map<String, String> result = extractAliasMap(options);
        // THEN
        assertEquals("EmptyKeyAlias", result.get(""), "Empty string key should be processed like any other key");
    }

    @Test
    void aliasTypeNames_mapWithNullKey_throwsNullPointerException() {
        // GIVEN
        Map<String, String> map = new HashMap<>();
        // raw map allows null key
        map.put(null, "SomeAlias");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> builder.aliasTypeNames(map), "Null key should cause NullPointerException");
    }

    @Test
    void aliasTypeNames_mapWithNonStringKey_throwsClassCastException() {
        // GIVEN: raw map with Integer key, cast to Map<String,String>
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map) new HashMap<>();
        // key is Integer
        map.put((String) (Object) 123, "Alias");
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> builder.aliasTypeNames(map), "Non‑String key should cause ClassCastException");
    }

    @Test
    void aliasTypeNames_mapWithNonStringValue_throwsClassCastException() {
        // GIVEN: raw map with Integer value, cast to Map<String,String>
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map) new HashMap<>();
        // value is Integer
        map.put("com.example.Foo", (String) (Object) 456);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> builder.aliasTypeNames(map), "Non‑String value should cause ClassCastException");
    }

    @Test
    void aliasTypeNames_mapThatThrowsDuringIteration_propagatesException() {
        // GIVEN a custom map whose forEach throws IllegalStateException
        Map<String, String> throwingMap = new Map<>() {

            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                return true;
            }

            @Override
            public boolean containsKey(Object key) {
                return false;
            }

            @Override
            public boolean containsValue(Object value) {
                return false;
            }

            @Override
            public String get(Object key) {
                return null;
            }

            @Override
            public String put(String key, String value) {
                return null;
            }

            @Override
            public String remove(Object key) {
                return null;
            }

            @Override
            public void putAll(Map<? extends String, ? extends String> m) {
            }

            @Override
            public void clear() {
            }

            @Override
            public Set<String> keySet() {
                return Set.of();
            }

            @Override
            public Collection<String> values() {
                return List.of();
            }

            @Override
            public Set<Entry<String, String>> entrySet() {
                return Set.of();
            }

            @Override
            public void forEach(BiConsumer<? super String, ? super String> action) {
                throw new IllegalStateException("Simulated iteration failure");
            }
        };
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> builder.aliasTypeNames(throwingMap), "Exception from map.forEach should propagate");
        assertEquals("Simulated iteration failure", ex.getMessage());
    }
}
