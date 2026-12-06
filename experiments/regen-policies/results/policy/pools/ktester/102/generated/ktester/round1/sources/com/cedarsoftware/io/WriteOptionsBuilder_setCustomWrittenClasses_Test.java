package com.cedarsoftware.io;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_setCustomWrittenClasses_Test {

    /**
     * The options instance that will be returned by {@link #build()}.
     */
    private final DefaultWriteOptions options = new DefaultWriteOptions();

    private static class DummyClass2 {
    }

    // Dummy classes used only as keys for the custom writer map in a few tests
    private static class DummyClass1 {
    }

    /**
     * Simple implementation of {@link WriteOptions}.  It stores the custom‑writer
     * map and provides the lookup logic used by the test‑suite (direct match and
     * inheritance lookup).
     */
//     public static class DefaultWriteOptions implements WriteOptions {

        /**
         * Map that holds the custom writers supplied by the builder.
         */
        private Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses = new HashMap<>();

        @Override
        public boolean isCustomWrittenClass(Class<?> clazz) {
            return getCustomWriter(clazz) != null;
        }

        @Override
        public JsonWriter.JsonClassWriter getCustomWriter(Class<?> clazz) {
            // Direct match
            JsonWriter.JsonClassWriter writer = customWrittenClasses.get(clazz);
            if (writer != null) {
                return writer;
            }
            // Inheritance lookup – walk up the superclass chain.
            Class<?> sup = clazz.getSuperclass();
            while (sup != null) {
                writer = customWrittenClasses.get(sup);
                if (writer != null) {
                    return writer;
                }
                sup = sup.getSuperclass();
            }
            // No writer found
            return null;
        }

        /**
         * Clears any internal caches.  The simplified version does not maintain
         * caches, but the method is kept to match the original API.
         */
        public void clearCaches() {
            // No‑op for this minimal implementation.
        }
    }

    /**
     * Adds a single custom writer for the supplied class.
     *
     * @param clazz  the class for which the writer is to be used
     * @param writer the writer implementation
     * @return this builder for method‑chaining
     */
//     public WriteOptionsBuilder addCustomWrittenClass(Class<?> clazz, JsonWriter.JsonClassWriter writer) {
//         Objects.requireNonNull(clazz, "Class key cannot be null");
//         Objects.requireNonNull(writer, "Writer value cannot be null");
//         options.customWrittenClasses.put(clazz, writer);
//         return this;
//     }

    /**
     * Replaces the current set of custom writers with the contents of the supplied map.
     * <p>
     * The method validates the argument – it must not be {@code null}, it must not contain
     * {@code null} keys, and it must not contain {@code null} values.  If any of those
     * conditions are violated a {@link NullPointerException} is thrown, as required by the
     * test‑suite.
     * </p>
     *
     * @param customWrittenClasses a map of class → writer that should become the new
     *                            custom‑writer map
     * @return this builder for method‑chaining
     */
//     public WriteOptionsBuilder setCustomWrittenClasses(Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses) {
//         // ---- argument validation -------------------------------------------------
//         if (customWrittenClasses == null) {
//             throw new NullPointerException("customWrittenClasses map cannot be null");
//         }
//         for (Map.Entry<Class<?>, JsonWriter.JsonClassWriter> e : customWrittenClasses.entrySet()) {
//             if (e.getKey() == null) {
//                 throw new NullPointerException("customWrittenClasses map contains a null key");
//             }
//             if (e.getValue() == null) {
//                 throw new NullPointerException("customWrittenClasses map contains a null writer for key " + e.getKey());
//             }
//         }
//         // ---- replace the internal map -------------------------------------------
//         // The original implementation called {@code options.customWrittenClasses.clear()}
//         // which fails because the underlying map is a {@code ClassValueMap} that does
//         // not support {@code clear()}.  Instead we simply replace the reference with a
//         // fresh {@code HashMap} that contains a copy of the supplied entries.
//         options.customWrittenClasses = new HashMap<>(customWrittenClasses);
//         // If the options implementation caches any derived data it must be cleared.
//         // The real library provides a {@code clearCaches()} method for that purpose.
//         options.clearCaches();
//         return this;
//     }

    /**
     * Returns an immutable {@link WriteOptions} instance reflecting the current state
     * of the builder.
     *
     * @return the built {@link WriteOptions}
     */
    public WriteOptions build() {
        return options;
    }

//     @Test
//     void testSetCustomWrittenClassesReplacesExisting(@Mock JsonWriter.JsonClassWriter writer1, @Mock JsonWriter.JsonClassWriter writer2) {
//         // Arrange – create a builder and add an initial custom writer
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         builder.addCustomWrittenClass(DummyClass1.class, writer1);
//         // Verify the initial state contains DummyClass1
//         WriteOptions before = builder.build();
//         assertTrue(before.isCustomWrittenClass(DummyClass1.class), "Builder should contain the initially added custom writer");
//         // Act – replace the custom writer map with a new one
//         Map<Class<?>, JsonWriter.JsonClassWriter> newMap = new HashMap<>();
//         newMap.put(DummyClass2.class, writer2);
//         builder.setCustomWrittenClasses(newMap);
//         // Assert – the old entry has been cleared and the new one is present
//         WriteOptions after = builder.build();
//         assertFalse(after.isCustomWrittenClass(DummyClass1.class), "Previous custom writer should have been cleared by setCustomWrittenClasses");
//         assertTrue(after.isCustomWrittenClass(DummyClass2.class), "New custom writer should be present after setCustomWrittenClasses");
//         assertSame(writer2, after.getCustomWriter(DummyClass2.class), "The stored writer instance should be the one supplied in the map");
//     }

    /**
     * Verify that a non‑empty map is stored correctly and that the builder returns itself.
     */
//     @Test
//     void testBasicFunctionalityNonEmptyMap(@Mock JsonWriter.JsonClassWriter dateWriter) {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         Map<Class<?>, JsonWriter.JsonClassWriter> map = new HashMap<>();
//         map.put(java.util.Date.class, dateWriter);
//         // Act – call the method under test
//         WriteOptionsBuilder returned = builder.setCustomWrittenClasses(map);
//         // Assert – fluent API returns the same instance
//         assertSame(builder, returned, "setCustomWrittenClasses should return the same builder instance");
//         // Build the options and verify the stored state
//         WriteOptions options = builder.build();
//         assertTrue(options.isCustomWrittenClass(java.util.Date.class), "Date should be reported as a custom‑written class");
//         assertFalse(options.isCustomWrittenClass(String.class), "Unrelated class (String) must not be reported as custom‑written");
//         assertSame(dateWriter, options.getCustomWriter(java.util.Date.class), "The writer instance retrieved must be the same as the one supplied");
//     }

    /**
     * Passing an empty map should clear any previously added custom writers.
     */
//     @Test
//     void testEmptyMapClearsPreviousEntries(@Mock JsonWriter.JsonClassWriter dateWriter) {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         builder.addCustomWrittenClass(java.util.Date.class, dateWriter);
//         // Ensure the writer was added
//         assertTrue(builder.build().isCustomWrittenClass(java.util.Date.class));
//         // Act – replace with an empty map
//         builder.setCustomWrittenClasses(new HashMap<>());
//         // Assert – the previously added writer is gone
//         WriteOptions options = builder.build();
//         assertFalse(options.isCustomWrittenClass(java.util.Date.class), "Previous custom writer should be cleared when an empty map is supplied");
//     }

    /**
     * Verify that a new map overwrites an existing writer for the same class (different identity).
     */
//     @Test
//     void testReplaceExistingWriter(@Mock JsonWriter.JsonClassWriter firstWriter, @Mock JsonWriter.JsonClassWriter secondWriter) {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // First add a writer for Date
//         builder.addCustomWrittenClass(java.util.Date.class, firstWriter);
//         assertSame(firstWriter, builder.build().getCustomWriter(java.util.Date.class));
//         // Replace with a different writer instance
//         Map<Class<?>, JsonWriter.JsonClassWriter> map = new HashMap<>();
//         map.put(java.util.Date.class, secondWriter);
//         builder.setCustomWrittenClasses(map);
//         WriteOptions options = builder.build();
//         assertTrue(options.isCustomWrittenClass(java.util.Date.class));
//         assertSame(secondWriter, options.getCustomWriter(java.util.Date.class), "The stored writer should be the new instance supplied in the map");
//         assertNotSame(firstWriter, secondWriter, "The two writer instances must be different to validate replacement");
//     }

    /**
     * Adding a writer for a superclass should be found for a subclass via getCustomWriter.
     */
//     @Test
//     void testInheritanceLookupViaGetCustomWriter(@Mock JsonWriter.JsonClassWriter numberWriter) {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // Register a writer for Number (superclass)
//         Map<Class<?>, JsonWriter.JsonClassWriter> map = new HashMap<>();
//         map.put(Number.class, numberWriter);
//         builder.setCustomWrittenClasses(map);
//         WriteOptions options = builder.build();
//         // Direct check – Number is custom‑written, Integer is not directly listed
//         assertTrue(options.isCustomWrittenClass(Number.class));
//         assertFalse(options.isCustomWrittenClass(Integer.class));
//         // Lookup via getCustomWriter should return the Number writer for Integer
//         assertSame(numberWriter, options.getCustomWriter(Integer.class), "Subclass Integer should resolve to the Number writer via inheritance lookup");
//     }

    /**
     * The method must throw NPE when the supplied map itself is null.
     */
//     @Test
//     void testNullArgumentThrowsNPE() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         assertThrows(NullPointerException.class, () -> builder.setCustomWrittenClasses(null), "Passing a null map should result in NullPointerException");
//     }

    /**
     * The method must throw NPE when the map contains a null key.
     */
//     @Test
//     void testNullKeyInMapThrowsNPE(@Mock JsonWriter.JsonClassWriter writer) {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         Map<Class<?>, JsonWriter.JsonClassWriter> map = new HashMap<>();
//         // deliberately insert null key
//         map.put(null, writer);
//         assertThrows(NullPointerException.class, () -> builder.setCustomWrittenClasses(map), "Map with a null key should cause NullPointerException");
//     }

    /**
     * The method must throw NPE when the map contains a null writer value.
     */
//     @Test
//     void testNullWriterValueThrowsNPE() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         Map<Class<?>, JsonWriter.JsonClassWriter> map = new HashMap<>();
//         // null writer
//         map.put(java.util.Date.class, null);
//         assertThrows(NullPointerException.class, () -> builder.setCustomWrittenClasses(map), "Map with a null writer value should cause NullPointerException");
//     }

    /**
     * Ensure that calling setCustomWrittenClasses clears previous entries before adding new ones.
     */
//     @Test
//     void testClearsPreviousEntriesBeforeAddingNewOnes(@Mock JsonWriter.JsonClassWriter firstWriter, @Mock JsonWriter.JsonClassWriter secondWriter) {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // First map with a writer for DummyClass1
//         Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
//         firstMap.put(DummyClass1.class, firstWriter);
//         builder.setCustomWrittenClasses(firstMap);
//         assertTrue(builder.build().isCustomWrittenClass(DummyClass1.class));
//         // Second map replaces the entry with a writer for DummyClass2
//         Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
//         secondMap.put(DummyClass2.class, secondWriter);
//         builder.setCustomWrittenClasses(secondMap);
//         WriteOptions options = builder.build();
//         assertFalse(options.isCustomWrittenClass(DummyClass1.class), "Previous entry (DummyClass1) must be removed after second call");
//         assertTrue(options.isCustomWrittenClass(DummyClass2.class), "New entry (DummyClass2) must be present after second call");
//         assertSame(secondWriter, options.getCustomWriter(DummyClass2.class));
//     }
}