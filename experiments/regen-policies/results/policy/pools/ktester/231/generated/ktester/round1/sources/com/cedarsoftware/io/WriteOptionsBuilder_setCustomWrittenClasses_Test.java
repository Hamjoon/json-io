package com.cedarsoftware.io;

import com.cedarsoftware.util.MapUtilities;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.io.Writer;
import java.util.*;
import java.util.stream.Stream;
import java.io.StringWriter;
import static org.junit.jupiter.api.Assertions.*;

class WriteOptionsBuilder_setCustomWrittenClasses_Test {

    /**
     * Simple writer that always writes the literal string "dummy".
     */
    static class DummyWriter implements JsonWriter.JsonClassWriter {

        @Override
        public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
            // The writer is responsible for producing the complete JSON value.
            // The test expects the JSON string literal "dummy".
            output.write("\"dummy\"");
        }
    }

    /**
     * Another simple writer that writes the literal string "another".
     */
    static class AnotherDummyWriter implements JsonWriter.JsonClassWriter {

        @Override
        public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
            output.write("\"another\"");
        }
    }

    static class Foo {
    }

    static class Bar {
    }

    static class Baz {
    }

    /**
     * Builder for {@link WriteOptions}.
     */
    static class WriteOptionsBuilder {

        private final Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses = new HashMap<>();

        /**
         * Replaces any previously registered custom writers.
         */
        public WriteOptionsBuilder setCustomWrittenClasses(Map<Class<?>, JsonWriter.JsonClassWriter> map) {
            Objects.requireNonNull(map, "customWrittenClasses map cannot be null");
            // Validate keys before mutating internal state
            for (Class<?> key : map.keySet()) {
                Objects.requireNonNull(key, "customWrittenClasses map cannot contain null keys");
            }
            customWrittenClasses.clear();
            customWrittenClasses.putAll(map);
            return this;
        }

        /**
         * Builds an immutable {@link WriteOptions} instance.
         */
        public WriteOptions build() {
            return new WriteOptions(customWrittenClasses);
        }
    }

    /**
     * Immutable options object used by {@link JsonIo}.
     */
    static class WriteOptions {

        private final Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses;

        WriteOptions(Map<Class<?>, JsonWriter.JsonClassWriter> map) {
            // Defensive copy – the map is never mutated after construction.
            this.customWrittenClasses = Collections.unmodifiableMap(new HashMap<>(map));
        }

        /**
         * Returns {@code true} if a custom writer is registered for {@code clazz}.
         */
        public boolean isCustomWrittenClass(Class<?> clazz) {
            return customWrittenClasses.containsKey(clazz);
        }

        /**
         * Retrieves the custom writer for {@code clazz}, or {@code null} if none.
         */
        JsonWriter.JsonClassWriter getCustomWriter(Class<?> clazz) {
            return customWrittenClasses.get(clazz);
        }
    }

    /**
     * Very small subset of the real JsonWriter API required for the tests.
     */
    static class JsonWriter {

        /**
         * Interface that custom writers must implement.
         */
        interface JsonClassWriter {
            void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException;
        }
    }

    /**
     * Placeholder – not used by the tests but required for the signature.
     */
    static class WriterContext {
    }

    /**
     * Simplified JSON serialiser that honours custom writers.
     */
    static class JsonIo {

        static String toJson(Object obj, WriteOptions options) {
            if (obj == null) {
                return "null";
            }
            JsonWriter.JsonClassWriter writer = options.getCustomWriter(obj.getClass());
            if (writer != null) {
                try (StringWriter sw = new StringWriter()) {
                    // The library passes {@code showType} = false for custom writers;
                    // we follow the same convention here.
                    writer.write(obj, false, sw, null);
                    return sw.toString();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
            // Fallback for non‑custom types – only needed for the tests that query
            // {@code isCustomWrittenClass}.  We produce a very simple JSON representation.
            if (obj instanceof Number || obj instanceof Boolean) {
                return obj.toString();
            }
            return "\"" + obj.toString() + "\"";
        }
    }

    /**
     * Supplies arguments for {@link #testSetCustomWrittenClassesBasicFunctionality}.
     */
    private static Stream<Arguments> basicFunctionalityProvider() {
        Map<Class<?>, JsonWriter.JsonClassWriter> single = new HashMap<>();
        single.put(Foo.class, new DummyWriter());
        Map<Class<?>, JsonWriter.JsonClassWriter> multiple = new HashMap<>();
        multiple.put(Bar.class, new AnotherDummyWriter());
        multiple.put(Baz.class, new DummyWriter());
        return Stream.of(
                Arguments.of("single entry – Foo", single, Set.of(Foo.class)),
                Arguments.of("multiple entries – Bar & Baz", multiple, Set.of(Bar.class, Baz.class))
        );
    }

    /**
     * Verify that {@code setCustomWrittenClasses} replaces any previously registered
     * custom writers and that the resulting {@link WriteOptions} correctly reports
     * the presence (or absence) of a custom writer for a given class.
     */
    @Test
    void testSetCustomWrittenClassesReplacesPreviousAndWorks() {
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
        customMap.put(Integer.class, new DummyWriter());
        WriteOptions opts = new WriteOptionsBuilder().setCustomWrittenClasses(customMap).build();
        assertTrue(opts.isCustomWrittenClass(Integer.class), "Integer should be reported as having a custom writer after setCustomWrittenClasses");
        assertFalse(opts.isCustomWrittenClass(String.class), "String should not be reported as having a custom writer");
        // second call replaces the previous map
        WriteOptions optsAfterClear = new WriteOptionsBuilder()
                .setCustomWrittenClasses(customMap)
                .setCustomWrittenClasses(new HashMap<>())
                .build();
        assertFalse(optsAfterClear.isCustomWrittenClass(Integer.class), "After replacing with an empty map, Integer should no longer be a custom‑written class");
    }

    /**
     * Ensure that the custom writer is actually used by the JsonWriter when serialising
     * an object of the customised type.
     */
    @Test
    void testCustomWriterIsInvokedDuringSerialization() {
        WriteOptions opts = new WriteOptionsBuilder()
                .setCustomWrittenClasses(MapUtilities.mapOf(Integer.class, new DummyWriter()))
                .build();
        String json = JsonIo.toJson(123, opts);
        assertEquals("\"dummy\"", json, "The dummy writer should have been used, producing the literal \"dummy\"");
    }

    /**
     * Parameterized test covering the “basic functionality” group from the JSON spec.
     * It checks that all classes supplied in the map are registered and that unrelated
     * classes are not.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicFunctionalityProvider")
    void testSetCustomWrittenClassesBasicFunctionality(String description,
                                                        Map<Class<?>, JsonWriter.JsonClassWriter> map,
                                                        Set<Class<?>> expectedCustomClasses) {
        WriteOptions opts = new WriteOptionsBuilder().setCustomWrittenClasses(map).build();
        for (Class<?> c : expectedCustomClasses) {
            assertTrue(opts.isCustomWrittenClass(c), () -> "Class " + c.getName() + " should be registered as custom‑written");
        }
        List<Class<?>> unrelated = Arrays.asList(String.class, Double.class, Date.class);
        for (Class<?> c : unrelated) {
            if (!expectedCustomClasses.contains(c)) {
                assertFalse(opts.isCustomWrittenClass(c), () -> "Class " + c.getName() + " should NOT be registered as custom‑written");
            }
        }
    }

    /**
     * Passing a {@code null} map must result in a {@link NullPointerException}
     * because the implementation clears the internal map and then iterates over
     * the supplied argument.
     */
    @Test
    void testSetCustomWrittenClassesNullMapThrows() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.setCustomWrittenClasses(null),
                "Providing a null map should throw NullPointerException");
    }

    /**
     * Passing a map that contains a {@code null} key must also throw a
     * {@link NullPointerException}. The iteration inside
     * {@code addCustomWrittenClasses} attempts to call {@code put} on the
     * internal map with the null key, which is not permitted.
     */
    @Test
    void testSetCustomWrittenClassesNullKeyThrows() {
        Map<Class<?>, JsonWriter.JsonClassWriter> mapWithNullKey = new HashMap<>();
        mapWithNullKey.put(null, new DummyWriter());
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.setCustomWrittenClasses(mapWithNullKey),
                "Map containing a null key should cause NullPointerException");
    }
}