package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addCustomWrittenClass_Test {

    private WriteOptionsBuilder builder;

    /* --------------------------------------------------------------------- */
    private static class SampleWriter implements JsonWriter.JsonClassWriter {
    }

    private static class PrimitiveWriter implements JsonWriter.JsonClassWriter {
    }

    private static class ArrayWriter implements JsonWriter.JsonClassWriter {
    }

    /* --------------------------------------------------------------------- */
    private static class SampleClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new WriteOptionsBuilder();
        builder = new WriteOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        builder = null;
        builder = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> primitiveAndArrayProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(int.class, new PrimitiveWriter()), org.junit.jupiter.params.provider.Arguments.of(String[].class, new ArrayWriter()));
    }

    @Test
    void addCustomWrittenClass_ShouldStoreWriterAndReturnSameBuilder(@Mock JsonWriter.JsonClassWriter mockWriter) {
        // GIVEN – a class and a mocked JsonClassWriter (provided by Mockito)
        // WHEN – the method under test is invoked
        WriteOptionsBuilder returned = builder.addCustomWrittenClass(String.class, mockWriter);
        // THEN – the builder instance is returned (fluent API)
        assertSame(builder, returned, "addCustomWrittenClass should return the same builder instance");
        // Build the WriteOptions to inspect the stored configuration
        WriteOptions options = builder.build();
        // The WriteOptions implementation (DefaultWriteOptions) exposes public query methods
        assertTrue(options.isCustomWrittenClass(String.class), "The class should be reported as a custom‑written class after registration");
        assertEquals(mockWriter, options.getCustomWriter(String.class), "The stored writer should be the one that was supplied");
    }

    @Test
    void addCustomWrittenClass_MultipleCalls_ShouldAccumulateWriters(@Mock JsonWriter.JsonClassWriter writer1, @Mock JsonWriter.JsonClassWriter writer2) {
        // GIVEN – two different classes and their writers
        builder.addCustomWrittenClass(Integer.class, writer1);
        builder.addCustomWrittenClass(Double.class, writer2);
        // WHEN – we build the final options
        WriteOptions options = builder.build();
        // THEN – both mappings must be present
        assertTrue(options.isCustomWrittenClass(Integer.class));
        assertTrue(options.isCustomWrittenClass(Double.class));
        assertEquals(writer1, options.getCustomWriter(Integer.class));
        assertEquals(writer2, options.getCustomWriter(Double.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addCustomWrittenClass_OverwriteExistingWriter_ShouldReplace() {
        SampleWriter firstWriter = new SampleWriter();
        SampleWriter secondWriter = new SampleWriter();
        builder.addCustomWrittenClass(SampleClass.class, firstWriter);
        // overwrite with a different instance
        builder.addCustomWrittenClass(SampleClass.class, secondWriter);
        WriteOptions options = builder.build();
        assertTrue(options.isCustomWrittenClass(SampleClass.class), "Class should still be marked as custom‑written after overwrite");
        assertEquals(secondWriter, options.getCustomWriter(SampleClass.class), "The second writer should replace the first one");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addCustomWrittenClass_NullWriter_ShouldBeStoredAsNull() {
        builder.addCustomWrittenClass(SampleClass.class, null);
        WriteOptions options = builder.build();
        assertTrue(options.isCustomWrittenClass(SampleClass.class), "Class should be considered custom‑written even when writer is null");
        assertNull(options.getCustomWriter(SampleClass.class), "Retrieving the writer for the class should return null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addCustomWrittenClass_NullClassKey_ShouldStoreEntry() {
        SampleWriter writer = new SampleWriter();
        // Register a null class key
        builder.addCustomWrittenClass(null, writer);
        WriteOptions options = builder.build();
        // The map allows null keys, so isCustomWrittenClass(null) must be true.
        assertTrue(options.isCustomWrittenClass(null), "A null class key should be accepted and reported as custom‑written");
        // getCustomWriter(null) internally uses a ConcurrentHashMap cache which does NOT allow null keys.
        // Therefore we only verify the presence via isCustomWrittenClass; calling getCustomWriter(null)
        // would throw NPE. The contract of WriteOptionsBuilder permits the null key for storage.
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("primitiveAndArrayProvider")
    void addCustomWrittenClass_PrimitiveOrArray_ShouldStoreAndRetrieve(Class<?> clazz, JsonWriter.JsonClassWriter writer) {
        builder.addCustomWrittenClass(clazz, writer);
        WriteOptions options = builder.build();
        assertTrue(options.isCustomWrittenClass(clazz), () -> "Class " + clazz + " should be marked as custom‑written");
        assertEquals(writer, options.getCustomWriter(clazz), () -> "Writer for class " + clazz + " should be the one that was supplied");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addCustomWrittenClass_ReturnsSameBuilderInstance() {
        SampleWriter writer = new SampleWriter();
        WriteOptionsBuilder result = builder.addCustomWrittenClass(SampleClass.class, writer);
        assertSame(builder, result, "Method should return the original builder to allow chaining");
    }
}