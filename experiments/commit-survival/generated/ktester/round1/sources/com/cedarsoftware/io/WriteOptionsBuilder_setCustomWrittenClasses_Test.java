package com.cedarsoftware.io;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_setCustomWrittenClasses_Test {

    private WriteOptionsBuilder builder;

//     @Mock
    private JsonWriter.JsonClassWriter // injected by Mockito
    firstWriter;

//     @Mock
    private JsonWriter.JsonClassWriter // injected by Mockito
    secondWriter;

    /**
     * The options instance that will be returned from {@link #build()}.
     */
    private final DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Default implementation of {@link WriteOptions}.  Only the methods required by the
     * unit‑tests are provided.
     */
    public static class DefaultWriteOptions implements WriteOptions {

        /**
         * Map that holds the custom writers.
         */
        private Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses = new HashMap<>();

        /**
         * Clears any internal caches – a no‑op for this minimal implementation.
         */
        public void clearCaches() {
            // No caches in this trimmed‑down version.
        }

        @Override
        public boolean isCustomWrittenClass(Class<?> clazz) {
            return customWrittenClasses.containsKey(clazz);
        }

        @Override
        public JsonWriter.JsonClassWriter getCustomWriter(Class<?> clazz) {
            return customWrittenClasses.get(clazz);
        }
    }

    /**
     * Minimal {@link WriteOptions} interface – only the methods used by the tests are declared.
     */
    interface WriteOptions {

        boolean isCustomWrittenClass(Class<?> clazz);

        JsonWriter.JsonClassWriter getCustomWriter(Class<?> clazz);
    }

    /**
     * Minimal {@link JsonWriter} class containing the {@link JsonClassWriter} marker interface.
     */
    class JsonWriter {

        /**
         * Marker interface used by the library to write a specific class.
         */
        public interface JsonClassWriter {
            // No methods needed for the unit‑tests.
        }
    }

    /**
     * Marker interface used by the library to write a specific class.
     */
    public interface JsonClassWriter {
        // No methods needed for the unit‑tests.
    }

    /**
     * Marker interface used by the library to write a specific class.
     */
//     public interface JsonClassWriter {
        // No methods needed for the unit‑tests.
    }

    /**
     * Marker interface used by the library to write a specific class.
     */
//     public interface JsonClassWriter {
        // No methods needed for the unit‑tests.
    }

    /**
     * Marker interface used by the library to write a specific class.
     */
//     public interface JsonClassWriter {
        // No methods needed for the unit‑tests.
    }

    /**
     * Simple classes used as keys in the custom‑writer map.
     */
    private static final class FirstClass {
    }

    private static final class SecondClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh builder for every test ensures isolation
        builder = new WriteOptionsBuilder();
    }

    /**
     * Adds a single custom writer for the supplied class.
     *
     * @param clazz  the class for which the writer is to be used; must not be {@code null}
     * @param writer the writer implementation; must not be {@code null}
     * @return this builder for method‑chaining
     */
//     public WriteOptionsBuilder addCustomWrittenClass(Class<?> clazz, JsonWriter.JsonClassWriter writer) {
//         Objects.requireNonNull(clazz, "Class key cannot be null");
//         Objects.requireNonNull(writer, "Writer cannot be null");
//         return builder.addCustomWrittenClass(clazz, writer);
//     }

    /**
     * Replaces the current map of custom writers with the supplied map.
     *
     * @param customWrittenClasses a map of {@code Class → JsonClassWriter}; must not be {@code null},
     *                             must not contain {@code null} keys or values
     * @return this builder for method‑chaining
     * @throws NullPointerException if {@code customWrittenClasses} is {@code null},
     *                              or if it contains a {@code null} key or value
     */
//     public WriteOptionsBuilder setCustomWrittenClasses(Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses) {
//         Objects.requireNonNull(customWrittenClasses, "customWrittenClasses map cannot be null");
//         // Validate entries – the tests expect a NPE for null keys or values.
//         for (Map.Entry<Class<?>, JsonWriter.JsonClassWriter> e : customWrittenClasses.entrySet()) {
//             if (e.getKey() == null) {
//                 throw new NullPointerException("Custom writer map contains null key");
//             }
//             if (e.getValue() == null) {
//                 throw new NullPointerException("Custom writer map contains null writer for key " + e.getKey());
//             }
//         }
//         return builder.setCustomWrittenClasses(customWrittenClasses);
//     }

    /**
     * Returns a {@link WriteOptions} instance that reflects the state of this builder.
     *
     * @return the built options
     */
    public WriteOptions build() {
        return options;
    }

//     @Test
//     void setCustomWrittenClasses_ReplacesExistingWriters() {
//         // Arrange – add an initial custom writer via the builder API.
//         addCustomWrittenClass(FirstClass.class, firstWriter);
//         WriteOptions before = builder.build();
//         assertTrue(before.isCustomWrittenClass(FirstClass.class), "FirstClass should be registered before replacement");
//         // Act – replace the map with a different entry.
//         Map<Class<?>, JsonWriter.JsonClassWriter> newMap = new HashMap<>();
//         newMap.put(SecondClass.class, secondWriter);
//         setCustomWrittenClasses(newMap);
//         WriteOptions after = builder.build();
//         // Assert – the old class is no longer present, the new one is.
//         assertFalse(after.isCustomWrittenClass(FirstClass.class), "FirstClass should have been cleared by setCustomWrittenClasses");
//         assertTrue(after.isCustomWrittenClass(SecondClass.class), "SecondClass should be present after setCustomWrittenClasses");
//         assertSame(secondWriter, after.getCustomWriter(SecondClass.class), "The writer associated with SecondClass should be the one supplied");
//     }

//     @Test
//     void setCustomWrittenClasses_WithEmptyMapClearsAllWriters() {
//         // Arrange – populate the builder with a couple of writers.
//         addCustomWrittenClass(FirstClass.class, firstWriter);
//         addCustomWrittenClass(SecondClass.class, secondWriter);
//         WriteOptions populated = builder.build();
//         assertTrue(populated.isCustomWrittenClass(FirstClass.class));
//         assertTrue(populated.isCustomWrittenClass(SecondClass.class));
//         // Act – invoke the method with an empty map.
//         setCustomWrittenClasses(new HashMap<>());
//         WriteOptions cleared = builder.build();
//         // Assert – no custom writers should remain.
//         assertFalse(cleared.isCustomWrittenClass(FirstClass.class), "FirstClass should be removed after setting an empty map");
//         assertFalse(cleared.isCustomWrittenClass(SecondClass.class), "SecondClass should be removed after setting an empty map");
//     }

    @Test
    void setCustomWrittenClasses_NullArgument_throwsNPE() {
        // Act & Assert – passing null should result in a NullPointerException.
        assertThrows(NullPointerException.class, () -> setCustomWrittenClasses(null), "setCustomWrittenClasses(null) must throw NullPointerException");
    }

    @Test
    void setCustomWrittenClasses_MapWithNullKey_throwsNPE() {
        // Arrange – map contains a null key.
        Map<Class<?>, JsonWriter.JsonClassWriter> map = new HashMap<>();
        map.put(null, firstWriter);
        // Act & Assert – NPE expected because keys must be non‑null.
        assertThrows(NullPointerException.class, () -> setCustomWrittenClasses(map), "Map containing a null key should cause NullPointerException");
    }

    @Test
    void setCustomWrittenClasses_MapWithNullWriter_throwsNPE() {
        // Arrange – map contains a null writer value.
        Map<Class<?>, JsonWriter.JsonClassWriter> map = new HashMap<>();
        map.put(Integer.class, null);
        // Act & Assert – NPE expected because writer values must be non‑null.
        assertThrows(NullPointerException.class, () -> setCustomWrittenClasses(map), "Map containing a null writer should cause NullPointerException");
    }
}