package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.util.Date;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentWriter_Test {

    /**
     * Holds a reference to the static {@code BASE_WRITERS} map so we can clear it after each test.
     */
    private static Field baseWritersField;

    /**
     * Holds a reference to the {@code options} field inside {@link WriteOptionsBuilder}.
     */
    private static Field optionsField;

    /**
     * Holds a reference to the {@code customWrittenClasses} field inside {@link WriteOptions}.
     */
    private static Field customWrittenClassesField;

    /**
     * Dummy class used as a key for the permanent‑writer map.
     */
    private static final class Dummy {
    }

    /**
     * Simple implementation of {@link JsonWriter.JsonClassWriter} used for testing.
     */
    private static final class DummyWriter implements JsonWriter.JsonClassWriter {
        // No behaviour needed – the instance identity is what matters.
    }

    /**
     * Simple stub implementation of {@link JsonWriter.JsonClassWriter}.
     */
    private static final class MockWriter implements JsonWriter.JsonClassWriter {

        private final String name;

        MockWriter(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "MockWriter(\"" + name + "\")";
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Access WriteOptionsBuilder.BASE_WRITERS (private static)
        baseWritersField = WriteOptionsBuilder.class.getDeclaredField("BASE_WRITERS");
        baseWritersField.setAccessible(true);
        // Access WriteOptionsBuilder.options (private instance field)
        optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        clearBaseWriters();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up static state so tests are isolated.
        clearBaseWriters();
    }

    private static Stream<Arguments> happyPathProvider() {
        return Stream.of(// Basic happy‑path: String writer
        Arguments.of(String.class, new MockWriter("StringWriter"), String.class, new MockWriter("StringWriter"), false), // Interface as key
        Arguments.of(java.util.List.class, new MockWriter("ListWriter"), java.util.List.class, new MockWriter("ListWriter"), false), // Abstract class as key
        Arguments.of(java.util.AbstractList.class, new MockWriter("AbstractListWriter"), java.util.AbstractList.class, new MockWriter("AbstractListWriter"), false), // Primitive type as key
        Arguments.of(int.class, new MockWriter("IntPrimitiveWriter"), int.class, new MockWriter("IntPrimitiveWriter"), false), // Concrete collection class
        Arguments.of(java.util.ArrayList.class, new MockWriter("ArrayListWriter"), java.util.ArrayList.class, new MockWriter("ArrayListWriter"), false), // Superclass (Number) registration
        Arguments.of(Number.class, new MockWriter("NumberWriter"), Number.class, new MockWriter("NumberWriter"), false));
    }

    /**
     * Helper that empties the static BASE_WRITERS map.
     */
    @SuppressWarnings("unchecked")
    private static void clearBaseWriters() {
        try {
            Map<Class<?>, JsonWriter.JsonClassWriter> map = (Map<Class<?>, JsonWriter.JsonClassWriter>) baseWritersField.get(null);
            map.clear();
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Retrieves the {@code customWrittenClasses} map from a {@link WriteOptionsBuilder} instance.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, JsonWriter.JsonClassWriter> getCustomWrittenClasses(WriteOptionsBuilder builder) {
        try {
            Object options = optionsField.get(builder);
            Field customField = options.getClass().getDeclaredField("customWrittenClasses");
            customField.setAccessible(true);
            return (Map<Class<?>, JsonWriter.JsonClassWriter>) customField.get(options);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testAddPermanentWriterAddsWriterToBaseWritersAndIsVisibleInNewBuilder() {
        DummyWriter writer = new DummyWriter();
        // Register the permanent writer
        WriteOptionsBuilder.addPermanentWriter(Dummy.class, writer);
        // Build a fresh builder – its constructor copies BASE_WRITERS into its options
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // The writer should be present in the builder's customWrittenClasses map
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = getCustomWrittenClasses(builder);
        assertNotNull(customMap, "customWrittenClasses map should not be null");
        assertTrue(customMap.containsKey(Dummy.class), "customWrittenClasses should contain the Dummy class after permanent registration");
        assertSame(writer, customMap.get(Dummy.class), "The writer instance stored should be the same instance that was registered");
    }

    @Test
    void testAddPermanentWriterOverridesExistingWriter() {
        // First registration
        DummyWriter firstWriter = new DummyWriter();
        WriteOptionsBuilder.addPermanentWriter(Dummy.class, firstWriter);
        // Second registration with a different instance
        DummyWriter secondWriter = new DummyWriter();
        WriteOptionsBuilder.addPermanentWriter(Dummy.class, secondWriter);
        // Build a new builder to capture the current static state
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = getCustomWrittenClasses(builder);
        // The map should contain the second writer (the latest registration wins)
        assertSame(secondWriter, customMap.get(Dummy.class), "The writer should be replaced by the most recent registration");
    }

    /**
     * Retrieves the current content of {@code BASE_WRITERS}.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, JsonWriter.JsonClassWriter> getBaseWriters() {
        try {
            return (Map<Class<?>, JsonWriter.JsonClassWriter>) baseWritersField.get(null);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @ParameterizedTest(name = "[{index}] addPermanentWriter({0}, {1})")
    @MethodSource("happyPathProvider")
    void testAddPermanentWriterHappyPath(Class<?> clazz, MockWriter writer, Class<?> expectedKey, MockWriter expectedWriter, boolean expectException) {
        if (expectException) {
            assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentWriter(clazz, writer));
            return;
        }
        // Act
        WriteOptionsBuilder.addPermanentWriter(clazz, writer);
        // Assert
        Map<Class<?>, JsonWriter.JsonClassWriter> map = getBaseWriters();
        assertTrue(map.containsKey(expectedKey), "BASE_WRITERS should contain the key " + expectedKey.getName());
        assertSame(writer, map.get(expectedKey), "The stored writer must be the same instance that was passed");
    }

    @Test
    void testAddPermanentWriterNullKeyThrowsNPE() {
        MockWriter writer = new MockWriter("NullKeyWriter");
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentWriter(null, writer));
    }

    @Test
    void testAddPermanentWriterNullValueThrowsNPE() {
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentWriter(Date.class, null));
    }

    @Test
    void testAddPermanentWriterOverwritesExistingWriter() {
        // First registration
        MockWriter first = new MockWriter("FirstWriter");
        WriteOptionsBuilder.addPermanentWriter(Integer.class, first);
        // Second registration with a different instance
        MockWriter second = new MockWriter("SecondWriter");
        WriteOptionsBuilder.addPermanentWriter(Integer.class, second);
        Map<Class<?>, JsonWriter.JsonClassWriter> map = getBaseWriters();
        assertSame(second, map.get(Integer.class), "The second writer should replace the first one");
    }

    @Test
    void testAddPermanentWriterSameInstanceDoesNotChangeMapSize() {
        MockWriter writer = new MockWriter("SameInstanceWriter");
        WriteOptionsBuilder.addPermanentWriter(Integer.class, writer);
        int sizeAfterFirst = getBaseWriters().size();
        // Re‑register the exact same instance
        WriteOptionsBuilder.addPermanentWriter(Integer.class, writer);
        int sizeAfterSecond = getBaseWriters().size();
        assertEquals(sizeAfterFirst, sizeAfterSecond, "Re‑adding the same writer instance should not change map size");
        assertSame(writer, getBaseWriters().get(Integer.class), "The stored writer must still be the original instance");
    }

    @Test
    void testSuperclassAndSubclassMappingsCoexist() {
        MockWriter numberWriter = new MockWriter("NumberWriter");
        MockWriter integerWriter = new MockWriter("IntegerWriter");
        // Register for Number first, then for Integer
        WriteOptionsBuilder.addPermanentWriter(Number.class, numberWriter);
        WriteOptionsBuilder.addPermanentWriter(Integer.class, integerWriter);
        Map<Class<?>, JsonWriter.JsonClassWriter> map = getBaseWriters();
        assertTrue(map.containsKey(Number.class), "Number class should be present");
        assertTrue(map.containsKey(Integer.class), "Integer class should be present");
        assertSame(numberWriter, map.get(Number.class), "Number writer must match");
        assertSame(integerWriter, map.get(Integer.class), "Integer writer must match");
    }

    @Test
    void testAddPermanentWriterIsVisibleInNewBuilder() {
        MockWriter writer = new MockWriter("BuilderVisibilityWriter");
        WriteOptionsBuilder.addPermanentWriter(String.class, writer);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = getCustomWrittenClasses(builder);
        assertNotNull(customMap, "customWrittenClasses map should not be null");
        assertTrue(customMap.containsKey(String.class), "customWrittenClasses should contain the String class after permanent registration");
        assertSame(writer, customMap.get(String.class), "The writer instance stored should be the same instance that was registered");
    }
}
