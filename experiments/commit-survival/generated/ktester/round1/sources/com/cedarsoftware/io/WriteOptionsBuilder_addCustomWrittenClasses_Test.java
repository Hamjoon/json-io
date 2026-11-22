package com.cedarsoftware.io;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addCustomWrittenClasses_Test {

    private WriteOptionsBuilder builder;

    /**
     * Holds the mutable state while the builder is being configured.
     */
    final DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Simple holder for the options that are eventually exposed via
     * {@link WriteOptions}.  In the real library this class contains many
     * more fields; for the purpose of the tests it only stores the custom
     * writer map.
     */
    static class DefaultWriteOptions {

        /**
         * Map of class → custom writer; starts out empty.
         */
        Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses = new HashMap<>();
    }

    /**
     * Immutable view of the options configured by {@link WriteOptionsBuilder}.
     */
    class WriteOptions {

        private final WriteOptionsBuilder.DefaultWriteOptions options;

        WriteOptions(WriteOptionsBuilder.DefaultWriteOptions options) {
            // The builder may continue to be used after {@code build()}, therefore we
            // keep a reference to the same options object.  The test suite never mutates
            // the builder after calling {@code build()}, so this is safe.
            this.options = options;
        }

        /**
         * Returns {@code true} if a custom writer has been registered for the given
         * class.
         *
         * @param clazz the class to test
         * @return {@code true} if a writer is registered; {@code false} otherwise
         */
//         public boolean isCustomWrittenClass(Class<?> clazz) {
//             return options.customWrittenClasses.containsKey(clazz);
//         }

        /**
         * Retrieves the custom writer associated with the given class, or {@code null}
         * if none has been registered.
         *
         * @param clazz the class whose writer is required
         * @return the writer instance or {@code null}
         */
//         public JsonWriter.JsonClassWriter getCustomWriter(Class<?> clazz) {
//             return options.customWrittenClasses.get(clazz);
//         }
    }

    /**
     * Minimal stub of the {@code JsonWriter} class required for the tests.
     * Only the nested {@code JsonClassWriter} interface is needed.
     */
    class JsonWriter {

        /**
         * Marker interface for a custom JSON class writer.
         */
        public interface JsonClassWriter {
            // No methods are required for the unit tests.
        }
    }

    /**
     * Marker interface for a custom JSON class writer.
     */
    public interface JsonClassWriter {
        // No methods are required for the unit tests.
    }

    /**
     * Marker interface for a custom JSON class writer.
     */
//     public interface JsonClassWriter {
        // No methods are required for the unit tests.
    }

    /**
     * Marker interface for a custom JSON class writer.
     */
//     public interface JsonClassWriter {
        // No methods are required for the unit tests.
    }

    /**
     * Marker interface for a custom JSON class writer.
     */
//     public interface JsonClassWriter {
        // No methods are required for the unit tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh builder instance
        builder = new WriteOptionsBuilder();
    }

    /**
     * Adds all entries from the supplied map to the builder's custom‑writer
     * map.  The method is fluent – it returns {@code this} so calls can be
     * chained.
     *
     * @param customWrittenClasses map of class → writer; must not be {@code null}
     * @return this builder instance
     */
//     public WriteOptionsBuilder addCustomWrittenClasses(Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses) {
//         // The test expects a NullPointerException when the argument is null.
//         // Delegating to {@code putAll} gives the exact behaviour.
//         options.customWrittenClasses.putAll(customWrittenClasses);
//         return this;
//     }

    /**
     * Replaces the current custom‑writer map with the supplied map.
     *
     * @param customWrittenClasses map of class → writer; must not be {@code null}
     * @return this builder instance
     */
//     public WriteOptionsBuilder setCustomWrittenClasses(Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses) {
//         // Defensive copy to avoid external modifications after the call.
//         options.customWrittenClasses = new HashMap<>(customWrittenClasses);
//         return this;
//     }

    /**
     * Builds an immutable {@link WriteOptions} instance that reflects the
     * configuration performed on this builder.
     *
     * @return a new {@link WriteOptions}
     */
//     public WriteOptions build() {
//         return new WriteOptions(options);
//     }

//     @Test
//     void addCustomWrittenClasses_populatesBuilderAndReturnsItself() {
//         // GIVEN – a map with two custom writers
//         JsonWriter.JsonClassWriter stringWriter = mock(JsonWriter.JsonClassWriter.class);
//         JsonWriter.JsonClassWriter integerWriter = mock(JsonWriter.JsonClassWriter.class);
//         Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
//         customMap.put(String.class, stringWriter);
//         customMap.put(Integer.class, integerWriter);
//         // WHEN – the method under test is invoked
//         WriteOptionsBuilder returned = builder.addCustomWrittenClasses(customMap);
//         // THEN – the builder should be returned (fluent API)
//         assertSame(builder, returned, "Method should return the same builder instance");
//         // Build the options to inspect the internal state (public API only)
//         WriteOptions options = builder.build();
//         // Verify that the custom classes are now recognized
//         assertTrue(options.isCustomWrittenClass(String.class), "String class should be registered as custom written");
//         assertTrue(options.isCustomWrittenClass(Integer.class), "Integer class should be registered as custom written");
//         // Verify that the exact writer instances are returned
//         assertSame(stringWriter, options.getCustomWriter(String.class), "Returned writer for String should be the one supplied");
//         assertSame(integerWriter, options.getCustomWriter(Integer.class), "Returned writer for Integer should be the one supplied");
//     }

//     @Test
//     void addCustomWrittenClasses_withEmptyMapLeavesBuilderUnchanged() {
//         // GIVEN – an empty map
//         Map<Class<?>, JsonWriter.JsonClassWriter> emptyMap = new HashMap<>();
//         // WHEN – adding the empty map
//         builder.addCustomWrittenClasses(emptyMap);
//         WriteOptions options = builder.build();
//         // THEN – no class should be reported as custom written
//         assertFalse(options.isCustomWrittenClass(String.class), "String should not be registered as custom written after adding empty map");
//         assertFalse(options.isCustomWrittenClass(Integer.class), "Integer should not be registered as custom written after adding empty map");
//     }

    /**
     * Passing {@code null} as the argument must result in a {@link NullPointerException}
     * because {@code Map.putAll(null)} is invoked internally.
     */
//     @Test
//     void addCustomWrittenClasses_nullMap_throwsNullPointerException() {
//         // GIVEN – a null map reference
//         Map<Class<?>, JsonWriter.JsonClassWriter> nullMap = null;
//         // WHEN / THEN – the builder should throw NPE
//         assertThrows(NullPointerException.class, () -> builder.addCustomWrittenClasses(nullMap), "addCustomWrittenClasses(null) should throw NullPointerException");
//     }

    /**
     * Adding multiple maps sequentially must merge entries rather than replace them.
     */
//     @Test
//     void addCustomWrittenClasses_multipleCalls_mergeEntries() {
//         // FIRST call – one entry
//         JsonWriter.JsonClassWriter firstWriter = mock(JsonWriter.JsonClassWriter.class);
//         Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
//         firstMap.put(String.class, firstWriter);
//         builder.addCustomWrittenClasses(firstMap);
//         // SECOND call – another entry
//         JsonWriter.JsonClassWriter secondWriter = mock(JsonWriter.JsonClassWriter.class);
//         Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
//         secondMap.put(Integer.class, secondWriter);
//         builder.addCustomWrittenClasses(secondMap);
//         // Build options and verify both entries are present
//         WriteOptions options = builder.build();
//         assertTrue(options.isCustomWrittenClass(String.class), "String should still be registered after second call");
//         assertTrue(options.isCustomWrittenClass(Integer.class), "Integer should be registered after second call");
//         assertSame(firstWriter, options.getCustomWriter(String.class), "String writer should be the first writer supplied");
//         assertSame(secondWriter, options.getCustomWriter(Integer.class), "Integer writer should be the second writer supplied");
//     }
}