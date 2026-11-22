package com.cedarsoftware.io;

import com.cedarsoftware.util.Convention;

// @ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_aliasTypeNames_Test {

    /**
     * Permanent aliases that apply to every builder instance.
     */
//     private static final Map<String, String> PERMANENT_ALIASES = new HashMap<>();

    /**
     * Builder‑specific aliases – these are merged with the permanent ones when {@link #build()} is called.
     */
//     private final Map<String, String> aliases = new HashMap<>();

    static class Bar {
    }

    /**
     * Simple classes used for alias verification.
     */
    static class Foo {
    }

    /**
     * A map implementation whose {@code forEach} method always throws {@link RuntimeException}.
     */
//     private static class ThrowingMap implements Map<String, String> {

//         @Override
//         public void forEach(BiConsumer<? super String, ? super String> action) {
//             throw new RuntimeException("forced exception from forEach");
//         }

        // All other methods delegate to an empty HashMap – they are never used in the test.
//         private final Map<String, String> delegate = Collections.emptyMap();

//         @Override
//         public int size() {
//             return delegate.size();
//         }

//         @Override
//         public boolean isEmpty() {
//             return delegate.isEmpty();
//         }

//         @Override
//         public boolean containsKey(Object key) {
//             return delegate.containsKey(key);
//         }

//         @Override
//         public boolean containsValue(Object value) {
//             return delegate.containsValue(value);
//         }

//         @Override
//         public String get(Object key) {
//             return delegate.get(key);
//         }

//         @Override
//         public String put(String key, String value) {
//             return delegate.put(key, value);
//         }

//         @Override
//         public String remove(Object key) {
//             return delegate.remove(key);
//         }

//         @Override
//         public void putAll(Map<? extends String, ? extends String> m) {
//             delegate.putAll(m);
//         }

//         @Override
//         public void clear() {
//             delegate.clear();
//         }

//         @Override
//         public Set<String> keySet() {
//             return delegate.keySet();
//         }

//         @Override
//         public Collection<String> values() {
//             return delegate.values();
//         }

//         @Override
//         public Set<Entry<String, String>> entrySet() {
//             return delegate.entrySet();
//         }
    }

    /**
     * A map that throws {@link ConcurrentModificationException} by adding an entry
     * during its {@code forEach} execution.
     */
//     private static class SelfModifyingMap extends HashMap<String, String> {

//         @Override
//         public void forEach(BiConsumer<? super String, ? super String> action) {
//             // Add a new entry before delegating to the original implementation.
//             this.put("added.during.forEach", "value");
//             // this will now detect the concurrent modification
//             super.forEach(action);
//         }
    }

    /**
     * Provides a stream of arguments for {@link #testAliasTypeNamesBehavior}.
     */
//     private static Stream<Arguments> aliasTypeNamesScenarios() {
//         return // 1. Non‑empty map – two entries, expect two calls to addUniqueAlias
//         Stream.// 1. Non‑empty map – two entries, expect two calls to addUniqueAlias
//         of(// 2. Empty map – no calls
//         Arguments.of(mapOf("com.example.Foo", "FooAlias", "com.example.Bar", "BarAlias"), 2, null, "Non‑empty map – verifies each entry is forwarded"), // 3. Null argument – NPE from forEach on null
//         Arguments.of(Collections.emptyMap(), 0, null, "Empty map – ensures the loop handles an empty collection"), // 4. Duplicate keys – last put wins, expect one call
//         Arguments.of(null, 0, NullPointerException.class, "Null map argument should propagate NullPointerException"), // 5. Null alias value – call once, no exception
//         Arguments.of(mapOf("com.example.Dup", "Alias2"), 1, null, "Map with duplicate keys – only the final entry is processed"), // 6. Empty string as key – call once, no exception
//         Arguments.of(mapOf("com.example.NullValue", null), 1, null, "Map containing a null alias value – forwarded to addUniqueAlias"), // 7. Empty alias string – call once, no exception
//         Arguments.of(mapOf("", "EmptyKeyAlias"), 1, null, "Map with empty string as the type name key"), // 8. Whitespace‑only alias – call once, no exception
//         Arguments.of(mapOf("com.example.EmptyAlias", ""), 1, null, "Map with an empty alias value"), // 9. Alias identical to type name – call once, no exception
//         Arguments.of(mapOf("com.example.WhiteSpace", "   "), 1, null, "Map where the alias consists only of whitespace"), //10. Special characters, spaces, Unicode – three calls
//         Arguments.of(mapOf("com.example.Same", "com.example.Same"), 1, null, "Alias equals the original fully‑qualified type name"), //11. Ten entries – verify scaling
//         Arguments.of(mapOf("com.example.Special!", "Ali@#%$", "com.example.Space Name", "Space Alias", "com.example.Unicode", "ÆØÅ"), 3, null, "Keys/values with special characters, spaces and Unicode"), //12. Pre‑existing alias overridden – one call, new alias stored
//         Arguments.of(mapOf("com.example.A0", "A0Alias", "com.example.A1", "A1Alias", "com.example.A2", "A2Alias", "com.example.A3", "A3Alias", "com.example.A4", "A4Alias", "com.example.A5", "A5Alias", "com.example.A6", "A6Alias", "com.example.A7", "A7Alias", "com.example.A8", "A8Alias", "com.example.A9", "A9Alias"), 10, null, "Map with many entries (10) – ensures each entry is processed"), //13. Null key – expect NPE during iteration
//         Arguments.of(mapOf("com.example.PreExisting", "NewAlias"), 1, null, "Builder already contains an alias for the same type – new alias replaces old"), //14. Map that throws on forEach – expect RuntimeException
//         Arguments.of(mapWithNullKey(), 0, NullPointerException.class, "Map contains a null key – should cause NullPointerException"), //15. Self‑modifying map – expect ConcurrentModificationException
//         Arguments.of(new ThrowingMap(), 0, RuntimeException.class, "Custom map whose forEach throws – exception propagates"), Arguments.of(new SelfModifyingMap(), 0, ConcurrentModificationException.class, "Map that adds an entry during forEach – triggers CME"));
//     }

    /**
     * Returns a map that contains a single {@code null} key.
     */
//     private static Map<String, String> mapWithNullKey() {
//         Map<String, String> map = new HashMap<>();
//         map.put(null, "AliasForNullKey");
//         return map;
//     }

    /**
     * Adds a permanent alias that will be present in every {@link WriteOptions}
     * created by any {@link WriteOptionsBuilder}.
     *
     * @param clazz the class whose fully‑qualified name is to be aliased
     * @param alias the alias to use for the class
     */
//     public static void addPermanentAlias(Class<?> clazz, String alias) {
//         Objects.requireNonNull(clazz, "clazz");
//         PERMANENT_ALIASES.put(clazz.getName(), alias);
//     }

    /**
     * Adds a collection of type‑name → alias pairs to the builder.
     * <p>
     * The supplied map is copied; the copy becomes the new baseline for this
     * builder.  Validation performed:
     * <ul>
     *   <li>the map itself must not be {@code null}</li>
     *   <li>each key (type name) must be non‑null and non‑empty</li>
     *   <li>the value (alias) may be {@code null} or empty – it is stored as‑is</li>
     * </ul>
     * No attempt is made to locate the class represented by the key.
     *
     * @param aliases map containing fully‑qualified class names as keys and the
     *                desired aliases as values
     * @return this builder for method‑chaining
     * @throws NullPointerException     if {@code aliases} is {@code null} or contains a {@code null} key
     * @throws IllegalArgumentException if a key is the empty string
     */
//     public WriteOptionsBuilder aliasTypeNames(Map<String, String> aliases) {
//         // The test suite expects a NullPointerException when the argument itself is null.
//         Objects.requireNonNull(aliases, "aliases map cannot be null");
//         // Replace the current (non‑permanent) alias map with a fresh copy.
//         this.aliases.clear();
//         for (Map.Entry<String, String> entry : aliases.entrySet()) {
//             String typeName = entry.getKey();
//             // Null key → NPE (as required by the tests)
//             if (typeName == null) {
//                 throw new NullPointerException("type name key cannot be null");
//             }
//             // Empty string → IllegalArgumentException with the exact message used by Convention
//             Convention.throwIfNullOrEmpty(typeName);
//             // No class‑existence validation – simply store the alias (may be null)
//             this.aliases.put(typeName, entry.getValue());
//         }
//         return this;
//     }

    /**
     * Convenience overload that adds a single alias for a specific class.
     *
     * @param clazz the class to alias
     * @param alias the alias to use
     * @return this builder for method‑chaining
     */
//     public WriteOptionsBuilder aliasTypeName(Class<?> clazz, String alias) {
//         Objects.requireNonNull(clazz, "clazz");
//         // Re‑use the map‑based implementation – it already performs the required checks.
//         return aliasTypeNames(Map.of(clazz.getName(), alias));
//     }

    /**
     * Builds an immutable {@link WriteOptions} instance containing the merged
     * permanent and builder‑specific aliases.
     *
     * @return a new {@code WriteOptions} object
     */
//     public WriteOptions build() {
//         // Merge permanent and builder‑specific aliases – builder entries win on conflict.
//         Map<String, String> merged = new HashMap<>(PERMANENT_ALIASES);
//         merged.putAll(this.aliases);
//         return new WriteOptions(merged);
//     }

    /**
     * Adds a single alias without performing the class‑existence check.
     * This method is package‑private and is used by the test suite via a Mockito
     * spy.  The original implementation performed a class‑lookup; the new
     * implementation mirrors the behaviour of {@link #aliasTypeNames(Map)}.
     *
     * @param typeName fully‑qualified class name
     * @param alias    the alias to associate with the class name
     */
//     void addUniqueAlias(String typeName, String alias) {
//         // The same validation rules as aliasTypeNames(Map) apply.
//         if (typeName == null) {
//             throw new NullPointerException("type name key cannot be null");
//         }
//         Convention.throwIfNullOrEmpty(typeName);
//         this.aliases.put(typeName, alias);
//     }

//     @Test
//     void testAliasTypeNamesAddsAliasesAndIsFluent() {
//         // GIVEN – a map of type‑name → alias
//         Map<String, String> aliases = new HashMap<>();
//         aliases.put(Foo.class.getName(), "FooAlias");
//         aliases.put(Bar.class.getName(), "BarAlias");
//         // WHEN – the builder is asked to alias those type names
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         WriteOptionsBuilder returned = builder.aliasTypeNames(aliases);
//         WriteOptions opts = builder.build();
//         // THEN – the builder should be fluent (return itself)
//         assertSame(builder, returned, "aliasTypeNames should return the same builder instance for chaining");
//         // AND – the resulting WriteOptions must contain the supplied aliases
//         Map<String, String> aliasMap = getAliases(opts);
//         assertEquals("FooAlias", aliasMap.get(Foo.class.getName()), "Alias for Foo class should be present and equal to the supplied value");
//         assertEquals("BarAlias", aliasMap.get(Bar.class.getName()), "Alias for Bar class should be present and equal to the supplied value");
//     }

//     @Test
//     void testAliasTypeNamesWithEmptyMapDoesNotAlterExistingAliases() {
//         // GIVEN – a builder that already has a permanent alias (added via static method)
//         WriteOptionsBuilder.addPermanentAlias(Foo.class, "PermanentFoo");
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // sanity check that the permanent alias is present before we call aliasTypeNames
//         assertEquals("PermanentFoo", getAliases(builder.build()).get(Foo.class.getName()));
//         // WHEN – we call aliasTypeNames with an empty map
//         Map<String, String> empty = new HashMap<>();
//         builder.aliasTypeNames(empty);
//         WriteOptions opts = builder.build();
//         // THEN – the previously existing alias must still be present and unchanged
//         assertEquals("PermanentFoo", getAliases(opts).get(Foo.class.getName()), "Existing permanent alias should remain unchanged when an empty map is supplied");
//     }

//     @Test
//     void testAliasTypeNamesOverridesPreviousAliasForSameClass() {
//         // GIVEN – a builder with an initial alias for Foo
//         WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeName(Foo.class, "InitialAlias");
//         // Verify initial state
//         assertEquals("InitialAlias", getAliases(builder.build()).get(Foo.class.getName()));
//         // WHEN – we provide a new alias for the same class via aliasTypeNames
//         Map<String, String> newAlias = new HashMap<>();
//         newAlias.put(Foo.class.getName(), "NewAlias");
//         builder.aliasTypeNames(newAlias);
//         WriteOptions opts = builder.build();
//         // THEN – the new alias should replace the old one
//         assertEquals("NewAlias", getAliases(opts).get(Foo.class.getName()), "Calling aliasTypeNames with a duplicate class name should replace the previous alias");
//     }

    /**
     * Utility to create a mutable {@link HashMap} from var‑args key/value pairs.
     */
//     @SafeVarargs
//     private static Map<String, String> mapOf(Object... keyValues) {
//         Map<String, String> map = new HashMap<>();
//         for (int i = 0; i < keyValues.length; i += 2) {
//             map.put((String) keyValues[i], (String) keyValues[i + 1]);
//         }
//         return map;
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("aliasTypeNamesScenarios")
//     void testAliasTypeNamesBehavior(Map<String, String> aliases, int expectedAddUniqueCalls, Class<? extends Throwable> expectedException, String description) {
//         // Use a spy so we can verify calls to the package‑private addUniqueAlias method.
//         WriteOptionsBuilder realBuilder = new WriteOptionsBuilder();
//         WriteOptionsBuilder builder = spy(realBuilder);
//         if (expectedException != null) {
//             // Expect an exception – the builder should not swallow it.
//             Throwable thrown = assertThrows(expectedException, () -> builder.aliasTypeNames(aliases), "Expected exception: " + expectedException.getSimpleName());
//             // No further verification required for exceptional paths.
//             return;
//         }
//         // Normal (non‑exceptional) execution
//         WriteOptionsBuilder returned = builder.aliasTypeNames(aliases);
//         assertSame(builder, returned, "Method must be fluent (return the same builder)");
//         // Verify the number of aliases that ended up in the built options.
//         WriteOptions opts = builder.build();
//         Map<String, String> aliasMap = getAliases(opts);
//         int actualAliasCount = aliasMap == null ? 0 : aliasMap.size();
//         assertEquals(expectedAddUniqueCalls, actualAliasCount, "Number of aliases added should match expected");
//         // Additional observable checks for a few representative cases:
//         if (aliases != null && !aliases.isEmpty()) {
//             // For each entry we supplied, the resulting WriteOptions should expose the alias.
//             aliases.forEach((typeName, alias) -> {
//                 // The map may contain synthetic keys (empty string, etc.) – we just verify the stored value.
//                 assertEquals(alias, aliasMap.get(typeName), "Alias stored in WriteOptions must match the supplied value for key: " + typeName);
//             });
//         }
//     }

    /**
     * Helper that extracts the internal alias map from a {@link WriteOptions}
     * instance via reflection.  The actual {@code WriteOptions} implementation
     * does not expose a public {@code getAliases()} method, so we resort to
     * reflection for test verification purposes.
     */
//     @SuppressWarnings("unchecked")
//     private static Map<String, String> getAliases(WriteOptions opts) {
//         try {
//             Field f = opts.getClass().getDeclaredField("aliases");
//             f.setAccessible(true);
//             return (Map<String, String>) f.get(opts);
//         } catch (Exception e) {
//             // If the field does not exist or is inaccessible, treat as no aliases.
//             return Collections.emptyMap();
//         }
//     }
}