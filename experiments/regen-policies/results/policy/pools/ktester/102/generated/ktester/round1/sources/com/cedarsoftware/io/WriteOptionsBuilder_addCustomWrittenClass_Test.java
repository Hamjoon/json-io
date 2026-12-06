package com.cedarsoftware.io;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import java.util.ArrayList;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.util.Date;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addCustomWrittenClass_Test {

    /**
     * The builder under test.
     */
    private WriteOptionsBuilder builder;

    /**
     * A mock {@link JsonWriter.JsonClassWriter} used in the tests.
     */
//     @Mock
    private JsonWriter.JsonClassWriter mockWriter;

    /**
     * Holds the mutable state while the builder is being used.
     */
    private final DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Holds the mutable data while the builder is being configured.
     */
    static class DefaultWriteOptions {

        /**
         * Map of classes to their custom JsonClassWriter implementations.
         */
        final Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses = new HashMap<>();
    }

    /**
     * Immutable representation of the write options produced by {@link WriteOptionsBuilder}.
     * Only the methods required by the test suite are implemented here.
     */
    class WriteOptions {

        private final Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses;

        WriteOptions(Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses) {
            this.customWrittenClasses = customWrittenClasses;
        }

        /**
         * Determines whether a class has a custom writer registered.
         *
         * @param clazz the class to check
         * @return {@code true} if a custom writer is registered for {@code clazz}
         */
        public boolean isCustomWrittenClass(Class<?> clazz) {
            return customWrittenClasses.containsKey(clazz);
        }

        /**
         * Retrieves the custom writer associated with a class.
         *
         * @param clazz the class whose writer is required
         * @return the registered {@link JsonWriter.JsonClassWriter}, or {@code null} if none.
         */
        public JsonWriter.JsonClassWriter getCustomWriter(Class<?> clazz) {
            return customWrittenClasses.get(clazz);
        }
    }

    /**
     * Simple dummy writer used when a concrete instance is required.
     */
    private static class DummyWriter implements JsonWriter.JsonClassWriter {

        private final String name;

        DummyWriter(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "DummyWriter{" + name + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage.
        builder = new WriteOptionsBuilder();
    }

    /**
     * Register a custom writer for a particular class.  The writer will be used
     * whenever an instance of the supplied class (or a subclass) is encountered
     * during serialization.
     *
     * @param clazz        Class to add a custom writer for.
     * @param customWriter JsonClassWriter to use when the passed in Class is encountered during serialization.
     * @return this builder instance for chained access.
     * @throws NullPointerException if {@code clazz} or {@code customWriter} is {@code null}.
     */
//     public WriteOptionsBuilder addCustomWrittenClass(Class<?> clazz, JsonWriter.JsonClassWriter customWriter) {
//         // Defensive null‑checking – the test suite expects a NPE for any null argument.
//         Objects.requireNonNull(clazz, "Class argument cannot be null");
//         Objects.requireNonNull(customWriter, "JsonClassWriter argument cannot be null");
//         // Store (or replace) the writer for the given class.
//         options.customWrittenClasses.put(clazz, customWriter);
//         return this;
//     }

    /**
     * Build an immutable {@link WriteOptions} instance that reflects the current
     * state of the builder.
     *
     * @return a new {@link WriteOptions} reflecting the builder configuration.
     */
    public WriteOptions build() {
        // Defensive copy so that subsequent builder modifications do not affect the
        // already‑built WriteOptions instance.
        return new WriteOptions(new HashMap<>(options.customWrittenClasses));
    }

    /**
     * Verify that {@code addCustomWrittenClass} registers the supplied writer
     * and that the resulting {@link WriteOptions} reports the class as custom‑written.
     */
//     @Test
//     void addCustomWrittenClass_registersWriter_andIsRecognized() {
//         // GIVEN – a target class (java.util.Date) and a mocked writer
//         Class<?> targetClass = Date.class;
//         // WHEN – the custom writer is added
//         builder.addCustomWrittenClass(targetClass, mockWriter);
//         WriteOptions options = builder.build();
//         // THEN – the options should recognise the class as custom‑written
//         assertTrue(options.isCustomWrittenClass(targetClass), "The class should be reported as custom written after registration.");
//         // AND – the writer retrieved from the options should be the same instance we supplied
//         assertSame(mockWriter, options.getCustomWriter(targetClass), "The writer returned by getCustomWriter must be the one that was registered.");
//     }

    /**
     * Verify that adding a custom writer for a class that already has a writer
     * overwrites the previous entry.
     */
//     @Test
//     void addCustomWrittenClass_overwritesExistingWriter() {
//         // GIVEN – a class with an initial writer
//         Class<?> targetClass = Date.class;
//         JsonWriter.JsonClassWriter firstWriter = mock(JsonWriter.JsonClassWriter.class);
//         JsonWriter.JsonClassWriter secondWriter = mock(JsonWriter.JsonClassWriter.class);
//         builder.addCustomWrittenClass(targetClass, firstWriter);
//         // WHEN – we add a second writer for the same class
//         builder.addCustomWrittenClass(targetClass, secondWriter);
//         WriteOptions options = builder.build();
//         // THEN – the later writer should replace the earlier one
//         assertTrue(options.isCustomWrittenClass(targetClass));
//         assertSame(secondWriter, options.getCustomWriter(targetClass), "The second writer should replace the first one for the same class.");
//     }

    /* --------------------------------------------------------------
     *  Happy‑path and fluent‑API verification
     * -------------------------------------------------------------- */
//     @Test
//     void addCustomWrittenClass_happyPath_andFluentChaining() {
//         // GIVEN
//         DummyWriter writer = new DummyWriter("writer1");
//         Class<?> target = String.class;
//         // WHEN
//         WriteOptionsBuilder returned = builder.addCustomWrittenClass(target, writer);
//         WriteOptions options = builder.build();
//         // THEN
//         assertSame(builder, returned, "Method should return the same builder instance for chaining.");
//         assertTrue(options.isCustomWrittenClass(target), "The class should be reported as custom‑written after registration.");
//         assertSame(writer, options.getCustomWriter(target), "The writer retrieved from options must be the exact instance that was registered.");
//     }

    /* --------------------------------------------------------------
     *  Null argument handling
     * -------------------------------------------------------------- */
    @Test
    void addCustomWrittenClass_nullClass_throwsNPE() {
        DummyWriter writer = new DummyWriter("writer2");
        assertThrows(NullPointerException.class, () -> builder.addCustomWrittenClass(null, writer), "Passing a null class should result in NullPointerException.");
    }

    @Test
    void addCustomWrittenClass_nullWriter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> builder.addCustomWrittenClass(Date.class, null), "Passing a null writer should result in NullPointerException.");
    }

    @Test
    void addCustomWrittenClass_nullBoth_throwsNPE() {
        assertThrows(NullPointerException.class, () -> builder.addCustomWrittenClass(null, null), "Passing null for both parameters should result in NullPointerException.");
    }

    /* --------------------------------------------------------------
     *  Abstract class as key
     * -------------------------------------------------------------- */
//     @Test
//     void addCustomWrittenClass_abstractClass_isAccepted() {
//         // GIVEN
//         DummyWriter writer = new DummyWriter("abstractWriter");
//         // abstract class
//         Class<?> abstractClazz = Number.class;
//         // WHEN
//         builder.addCustomWrittenClass(abstractClazz, writer);
//         WriteOptions options = builder.build();
//         // THEN
//         assertTrue(options.isCustomWrittenClass(abstractClazz), "Abstract classes should be allowed as keys for custom writers.");
//         assertSame(writer, options.getCustomWriter(abstractClazz), "The writer registered for the abstract class must be retrievable.");
//     }

    /* --------------------------------------------------------------
     *  Verify builder returns itself for fluent usage (additional case)
     * -------------------------------------------------------------- */
    @Test
    void addCustomWrittenClass_returnsSameBuilderInstance() {
        DummyWriter writer = new DummyWriter("fluent");
        WriteOptionsBuilder returned = builder.addCustomWrittenClass(ArrayList.class, writer);
        assertSame(builder, returned, "addCustomWrittenClass must return the original builder to enable method chaining.");
    }
}