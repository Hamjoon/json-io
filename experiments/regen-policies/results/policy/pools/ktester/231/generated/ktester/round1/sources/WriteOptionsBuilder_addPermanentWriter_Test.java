package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.io.Writer;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentWriter_Test {

    /**
     * Simple writer that writes a constant JSON string.
     */
    static class DummyWriter implements JsonWriter.JsonClassWriter {

        @Override
        public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
            output.write("\"dummy\"");
        }
    }

    /**
     * Another writer used to verify that a later call overwrites the previous one.
     */
    static class AnotherDummyWriter implements JsonWriter.JsonClassWriter {

        @Override
        public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
            output.write("\"another\"");
        }
    }

    /**
     * A class that is only used inside this test suite – it will not be referenced elsewhere.
     */
    static class TestTarget {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the static map does not already contain an entry for TestTarget.
        // The test suite runs in isolation, but we guard against accidental reuse.
        // If an entry already exists, we replace it with a neutral writer that does nothing.
        WriteOptionsBuilder.addPermanentWriter(TestTarget.class, new JsonWriter.JsonClassWriter() {

            @Override
            public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
                // no‑op writer
            }
        });
        getBaseWritersMap().clear();
    }

    private static Stream<Arguments> successfulAddProvider() {
        return Stream.of(Arguments.of(String.class, new DummyWriter(), "java.lang.String"), Arguments.of(int.class, new DummyWriter(), "primitive int"), Arguments.of(List.class, new DummyWriter(), "java.util.List interface"));
    }

    private static Stream<Arguments> overwriteProvider() {
        return Stream.of(Arguments.of(Double.class, new DummyWriter(), new AnotherDummyWriter()));
    }

    @Test
    void testAddPermanentWriterRegistersCustomWriter() {
        // Arrange – add a permanent writer for TestTarget
        JsonWriter.JsonClassWriter writer = new DummyWriter();
        WriteOptionsBuilder.addPermanentWriter(TestTarget.class, writer);
        // Act – build a fresh WriteOptions instance
        WriteOptions opts = new WriteOptionsBuilder().build();
        // Assert – the class is now recognised as having a custom writer
        assertTrue(opts.isCustomWrittenClass(TestTarget.class), "TestTarget should be reported as a custom‑written class after adding a permanent writer");
        // A different class must not be affected
        assertFalse(opts.isCustomWrittenClass(String.class), "Unrelated classes must not be reported as custom‑written");
    }

    @Test
    void testAddPermanentWriterOverwritesPreviousWriter() {
        // First writer
        WriteOptionsBuilder.addPermanentWriter(TestTarget.class, new DummyWriter());
        // Overwrite with a different writer
        WriteOptionsBuilder.addPermanentWriter(TestTarget.class, new AnotherDummyWriter());
        WriteOptions opts = new WriteOptionsBuilder().build();
        // The class is still recognised as custom‑written
        assertTrue(opts.isCustomWrittenClass(TestTarget.class));
        // Verify that the writer that will be used is the second one.
        // We do this by serialising an instance of TestTarget and checking the JSON output.
        TestTarget instance = new TestTarget();
        String json = JsonIo.toJson(instance, opts);
        assertEquals("\"another\"", json, "The JSON output should reflect the writer that was added last (AnotherDummyWriter)");
    }

    @Test
    void testAddPermanentWriterDoesNotImpactExistingBuilders() {
        // Build a WriteOptions before any permanent writer is added
        WriteOptions before = new WriteOptionsBuilder().build();
        assertFalse(before.isCustomWrittenClass(TestTarget.class));
        // Add the permanent writer
        WriteOptionsBuilder.addPermanentWriter(TestTarget.class, new DummyWriter());
        // New builder must see the writer, old one must not (immutability of built options)
        WriteOptions after = new WriteOptionsBuilder().build();
        assertTrue(after.isCustomWrittenClass(TestTarget.class));
        // The previously built options remain unchanged
        assertFalse(before.isCustomWrittenClass(TestTarget.class));
    }

    /**
     * Helper to obtain the private static {@code BASE_WRITERS} map via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, JsonWriter.JsonClassWriter> getBaseWritersMap() {
        try {
            Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_WRITERS");
            f.setAccessible(true);
            return (Map<Class<?>, JsonWriter.JsonClassWriter>) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @ParameterizedTest(name = "addPermanentWriter stores writer for {2}")
    @MethodSource("successfulAddProvider")
    void addPermanentWriter_successfulAdd(Class<?> clazz, JsonWriter.JsonClassWriter writer, String description) {
        // Act
        WriteOptionsBuilder.addPermanentWriter(clazz, writer);
        // Assert – the internal map contains the exact writer instance we supplied
        Map<Class<?>, JsonWriter.JsonClassWriter> map = getBaseWritersMap();
        assertTrue(map.containsKey(clazz), "BASE_WRITERS should contain an entry for the target class (" + description + ")");
        assertSame(writer, map.get(clazz), "The writer stored in BASE_WRITERS must be the same instance that was added");
    }

    @Test
    void addPermanentWriter_nullClass_throwsNPE() {
        JsonWriter.JsonClassWriter writer = new DummyWriter();
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentWriter(null, writer), "Passing a null class should throw NullPointerException");
    }

    @Test
    void addPermanentWriter_nullWriter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentWriter(String.class, null), "Passing a null writer should throw NullPointerException");
    }

    @Test
    void addPermanentWriter_nullBothParameters_throwsNPE() {
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentWriter(null, null), "Both parameters null must result in NullPointerException (null key is checked first)");
    }

    @ParameterizedTest(name = "addPermanentWriter overwrites existing writer for {0}")
    @MethodSource("overwriteProvider")
    void addPermanentWriter_overwriteExisting(Class<?> clazz, JsonWriter.JsonClassWriter firstWriter, JsonWriter.JsonClassWriter secondWriter) {
        // First insertion
        WriteOptionsBuilder.addPermanentWriter(clazz, firstWriter);
        Map<Class<?>, JsonWriter.JsonClassWriter> map = getBaseWritersMap();
        assertSame(firstWriter, map.get(clazz), "First writer should be stored initially");
        // Overwrite with second writer
        WriteOptionsBuilder.addPermanentWriter(clazz, secondWriter);
        assertSame(secondWriter, map.get(clazz), "Second writer must replace the first one");
        assertNotSame(firstWriter, map.get(clazz), "The stored writer must no longer be the first instance");
    }
}
