package com.cedarsoftware.io;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.io.Writer;
import java.util.AbstractSet;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ConcurrentModificationException;

class WriteOptionsBuilder_addCustomWrittenClasses_Test {

    private WriteOptionsBuilder builder;

    /**
     * Holds the mutable state while the builder is being configured.
     */
    private final DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Simple holder for the mutable state of the builder.
     */
    static class DefaultWriteOptions {

        final java.util.Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses = new java.util.HashMap<>();
    }

    interface JsonWriter {

        interface JsonClassWriter {

            void write(Object o, boolean showType, java.io.Writer output, WriterContext context) throws java.io.IOException;
        }
    }

    interface JsonClassWriter {

        void write(Object o, boolean showType, java.io.Writer output, WriterContext context) throws java.io.IOException;
    }

//     interface JsonClassWriter {

        void write(Object o, boolean showType, java.io.Writer output, WriterContext context) throws java.io.IOException;
    }

//     interface JsonClassWriter {

        void write(Object o, boolean showType, java.io.Writer output, WriterContext context) throws java.io.IOException;
    }

//     interface JsonClassWriter {

        void write(Object o, boolean showType, java.io.Writer output, WriterContext context) throws java.io.IOException;
    }

    /**
     * Stub context class – the real implementation contains many details.
     */
    class WriterContext {
    }

    /**
     * Immutable options object returned by {@link WriteOptionsBuilder#build()}.
     * Only the methods required by the unit‑tests are provided.
     */
    class WriteOptions {

        private final java.util.Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses;

        WriteOptions(java.util.Map<Class<?>, JsonWriter.JsonClassWriter> map) {
            this.customWrittenClasses = java.util.Collections.unmodifiableMap(map);
        }

        /**
         * Returns {@code true} if a custom writer is registered for {@code clazz}.
         */
        public boolean isCustomWrittenClass(Class<?> clazz) {
            return customWrittenClasses.containsKey(clazz);
        }

        /**
         * Retrieves the writer associated with {@code clazz}, or {@code null}.
         */
        public JsonWriter.JsonClassWriter getCustomWriter(Class<?> clazz) {
            return customWrittenClasses.get(clazz);
        }
    }

    /**
     * Simple writer used only for test verification.
     */
//     static class DummyWriter implements JsonWriter.JsonClassWriter {

//         @Override
//         public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
//             output.write("\"dummy\"");
//         }
    }

    /**
     * Dummy classes used as keys in the custom‑writer maps.
     */
    static class ExampleClass {
    }

    static class AnotherClass {
    }

    static class FirstClass {
    }

    static class SecondClass {
    }

    static class SampleClass {
    }

    /**
     * Map implementation whose {@code entrySet().iterator()} throws
     * {@link ConcurrentModificationException} immediately. This simulates a map
     * that is structurally modified while {@code putAll} iterates over it.
     */
    static class ThrowingMap<K, V> extends HashMap<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<Entry<K, V>>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    return new Iterator<Entry<K, V>>() {

                        @Override
                        public boolean hasNext() {
                            throw new ConcurrentModificationException();
                        }

                        @Override
                        public Entry<K, V> next() {
                            throw new ConcurrentModificationException();
                        }
                    };
                }

                @Override
                public int size() {
                    return ThrowingMap.super.size();
                }
            };
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh builder for each test
        builder = new WriteOptionsBuilder();
    }

    /**
     * Adds a single custom writer for the specified class.
     *
     * @param clazz  the class for which the writer applies (must not be {@code null})
     * @param writer the writer implementation (must not be {@code null})
     * @return this builder for method‑chaining
     */
//     public WriteOptionsBuilder addCustomWrittenClass(Class<?> clazz, JsonWriter.JsonClassWriter writer) {
//         Objects.requireNonNull(clazz, "Class argument cannot be null");
//         Objects.requireNonNull(writer, "Writer argument cannot be null");
//         options.customWrittenClasses.put(clazz, writer);
//         return this;
//     }

    /**
     * Adds all custom writers from the supplied map to the builder.
     *
     * <p>The method validates its input and copies the entries; it does **not**
     * retain a reference to the supplied map.  Null keys or values cause a
     * {@link NullPointerException} to be thrown immediately.</p>
     *
     * @param customWrittenClasses map of class → writer (must not be {@code null})
     * @return this builder for method‑chaining
     * @throws NullPointerException if {@code customWrittenClasses} is {@code null},
     *                              or if any key or value in the map is {@code null}
     */
//     public WriteOptionsBuilder addCustomWrittenClasses(Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses) {
//         Objects.requireNonNull(customWrittenClasses, "customWrittenClasses map cannot be null");
//         // Defensive copy – iterate over the supplied map and put each entry
//         // individually after checking for null keys/values.
//         for (Map.Entry<Class<?>, JsonWriter.JsonClassWriter> entry : customWrittenClasses.entrySet()) {
//             Class<?> key = Objects.requireNonNull(entry.getKey(), "customWrittenClasses contains a null key");
//             JsonWriter.JsonClassWriter value = Objects.requireNonNull(entry.getValue(), "customWrittenClasses contains a null writer for key " + key);
//             // putAll semantics – later entries overwrite earlier ones for the same key
//             options.customWrittenClasses.put(key, value);
//         }
//         return this;
//     }

    /**
     * Builds an immutable {@link WriteOptions} instance from the current builder state.
     *
     * @return a new {@link WriteOptions}
     */
//     public WriteOptions build() {
//         // Defensive copy to make the resulting WriteOptions immutable.
//         return new WriteOptions(new java.util.HashMap<>(options.customWrittenClasses));
//     }

//     @Test
//     void addCustomWrittenClassesShouldAddEntriesAndReturnSameBuilder() {
//         Map<Class<?>, JsonWriter.JsonClassWriter> custom = mapOf(ExampleClass.class, new DummyWriter(), AnotherClass.class, new DummyWriter());
//         WriteOptionsBuilder returned = builder.addCustomWrittenClasses(custom);
//         assertSame(builder, returned, "Method should return the same builder instance");
//         WriteOptions opts = builder.build();
//         assertTrue(opts.isCustomWrittenClass(ExampleClass.class));
//         assertTrue(opts.isCustomWrittenClass(AnotherClass.class));
//     }

//     @Test
//     void addCustomWrittenClassesMergesWithExistingCustomWriters() {
//         builder.addCustomWrittenClass(Double.class, new DummyWriter());
//         Map<Class<?>, JsonWriter.JsonClassWriter> extra = mapOf(Float.class, new DummyWriter());
//         builder.addCustomWrittenClasses(extra);
//         WriteOptions opts = builder.build();
//         assertTrue(opts.isCustomWrittenClass(Double.class));
//         assertTrue(opts.isCustomWrittenClass(Float.class));
//     }

//     @Test
//     void addCustomWrittenClassesDoesNotOverwriteExistingWhenKeyAlreadyPresent() {
//         // Add a writer for Long
//         DummyWriter first = new DummyWriter();
//         builder.addCustomWrittenClass(Long.class, first);
//         // Add another map with the same key but a different writer instance
//         DummyWriter second = new DummyWriter();
//         builder.addCustomWrittenClasses(mapOf(Long.class, second));
//         WriteOptions opts = builder.build();
//         JsonWriter.JsonClassWriter storedWriter = opts.getCustomWriter(Long.class);
//         assertSame(second, storedWriter, "Writer for Long should be overwritten by the later map entry");
//     }

//     @Test
//     void addCustomWrittenClassesOverwritesExistingKey() {
//         DummyWriter first = new DummyWriter();
//         builder.addCustomWrittenClass(Long.class, first);
//         DummyWriter second = new DummyWriter();
//         builder.addCustomWrittenClasses(mapOf(Long.class, second));
//         WriteOptions opts = builder.build();
//         assertSame(second, opts.getCustomWriter(Long.class));
//     }

//     @Test
//     void addCustomWrittenClassesWithEmptyMapDoesNotAddAnything() {
//         Map<Class<?>, JsonWriter.JsonClassWriter> empty = Collections.emptyMap();
//         WriteOptionsBuilder returned = builder.addCustomWrittenClasses(empty);
//         assertSame(builder, returned);
//         WriteOptions opts = builder.build();
//         assertFalse(opts.isCustomWrittenClass(ExampleClass.class));
//     }

//     @Test
//     void addCustomWrittenClassesRejectsNullKey() {
//         Map<Class<?>, JsonWriter.JsonClassWriter> map = new HashMap<>();
//         map.put(null, new DummyWriter());
//         assertThrows(NullPointerException.class, () -> builder.addCustomWrittenClasses(map));
//     }

//     @Test
//     void addCustomWrittenClassesRejectsNullValue() {
//         Map<Class<?>, JsonWriter.JsonClassWriter> map = new HashMap<>();
//         map.put(ExampleClass.class, null);
//         assertThrows(NullPointerException.class, () -> builder.addCustomWrittenClasses(map));
//     }

    @Test
    void addCustomWrittenClassesRejectsNullArgument() {
        assertThrows(NullPointerException.class, () -> builder.addCustomWrittenClasses(null));
    }

//     @Test
//     void addCustomWrittenClassesDoesNotRetainReferenceToInputMap() {
//         Map<Class<?>, JsonWriter.JsonClassWriter> source = new HashMap<>();
//         DummyWriter writer = new DummyWriter();
//         source.put(SampleClass.class, writer);
//         builder.addCustomWrittenClasses(source);
//         // mutate after call
//         source.put(AnotherClass.class, new DummyWriter());
//         WriteOptions opts = builder.build();
//         assertTrue(opts.isCustomWrittenClass(SampleClass.class));
//         assertFalse(opts.isCustomWrittenClass(AnotherClass.class));
//         assertSame(writer, opts.getCustomWriter(SampleClass.class));
//     }

//     @Test
//     void addCustomWrittenClassesAccumulatesAcrossMultipleCalls() {
//         DummyWriter writerA = new DummyWriter();
//         builder.addCustomWrittenClasses(mapOf(FirstClass.class, writerA));
//         DummyWriter writerB = new DummyWriter();
//         builder.addCustomWrittenClasses(mapOf(SecondClass.class, writerB));
//         WriteOptions opts = builder.build();
//         assertTrue(opts.isCustomWrittenClass(FirstClass.class));
//         assertTrue(opts.isCustomWrittenClass(SecondClass.class));
//         assertSame(writerA, opts.getCustomWriter(FirstClass.class));
//         assertSame(writerB, opts.getCustomWriter(SecondClass.class));
//     }

//     @Test
//     void addCustomWrittenClassesPropagatesConcurrentModificationException() {
//         ThrowingMap<Class<?>, JsonWriter.JsonClassWriter> badMap = new ThrowingMap<>();
//         badMap.put(ExampleClass.class, new DummyWriter());
//         assertThrows(ConcurrentModificationException.class, () -> builder.addCustomWrittenClasses(badMap));
//     }

    /**
     * Helper that creates a mutable map from an even number of arguments (class, writer).
     */
    @SafeVarargs
    private static Map<Class<?>, JsonWriter.JsonClassWriter> mapOf(Object... pairs) {
        if (pairs.length % 2 != 0) {
            throw new IllegalArgumentException("Even number of arguments required (class, writer) pairs");
        }
        Map<Class<?>, JsonWriter.JsonClassWriter> map = new HashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            @SuppressWarnings("unchecked")
            Class<?> clazz = (Class<?>) pairs[i];
            @SuppressWarnings("unchecked")
            JsonWriter.JsonClassWriter writer = (JsonWriter.JsonClassWriter) pairs[i + 1];
            map.put(clazz, writer);
        }
        return map;
    }
}