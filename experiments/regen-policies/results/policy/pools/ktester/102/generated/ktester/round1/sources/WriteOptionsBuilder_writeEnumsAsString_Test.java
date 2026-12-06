package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_writeEnumsAsString_Test {

    private WriteOptionsBuilder builder;

    /**
     * Simple dummy implementation used only for the overwrite test.
     */
    private static class DummyEnumWriter implements JsonWriter.JsonClassWriter {
    }

    @BeforeEach
    void setupBeforeEach() {
        builder = new WriteOptionsBuilder();
        builder = new WriteOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        builder = null;
        builder = null;
    }

    /**
     * Returns the private {@code options} field from the builder.
     */
    private static Object getOptions(WriteOptionsBuilder b) throws Exception {
        Field f = WriteOptionsBuilder.class.getDeclaredField("options");
        f.setAccessible(true);
        return f.get(b);
    }

    /**
     * Returns the private {@code enumWriter} field from the {@code DefaultWriteOptions} instance.
     */
    private static Object getEnumWriter(Object options) throws Exception {
        Field f = options.getClass().getDeclaredField("enumWriter");
        f.setAccessible(true);
        return f.get(options);
    }

    /**
     * Returns the private {@code enumPublicFieldsOnly} flag from the {@code DefaultWriteOptions} instance.
     */
    private static boolean getEnumPublicFieldsOnly(Object options) throws Exception {
        Field f = options.getClass().getDeclaredField("enumPublicFieldsOnly");
        f.setAccessible(true);
        return (boolean) f.get(options);
    }

    /**
     * Verify that {@code writeEnumsAsString()} returns the same builder (fluent) and that the
     * internal {@code enumWriter} is an instance of {@link Writers.EnumsAsStringWriter}.
     */
    @Test
    void writeEnumsAsString_setsEnumWriterAndReturnsBuilder() throws Exception {
        // Act
        WriteOptionsBuilder returned = builder.writeEnumsAsString();
        // Assert fluent return
        assertSame(builder, returned, "Method should return the same builder instance");
        // Use reflection to inspect the private 'options' field
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull(options, "Internal options object must not be null");
        // The concrete class is WriteOptionsBuilder.DefaultWriteOptions
        Class<?> defaultOptionsClass = options.getClass();
        // Inspect the private 'enumWriter' field inside DefaultWriteOptions
        Field enumWriterField = defaultOptionsClass.getDeclaredField("enumWriter");
        enumWriterField.setAccessible(true);
        Object enumWriter = enumWriterField.get(options);
        assertNotNull(enumWriter, "enumWriter should not be null after writeEnumsAsString()");
        assertTrue(enumWriter instanceof Writers.EnumsAsStringWriter, "enumWriter should be an instance of Writers.EnumsAsStringWriter");
    }

    @Test
    void writeEnumsAsString_returnsSameBuilder_andSetsEnumWriter() throws Exception {
        // Act
        WriteOptionsBuilder returned = builder.writeEnumsAsString();
        // Fluent API check
        assertSame(builder, returned, "Method should return the same builder instance");
        // Verify internal state
        Object options = getOptions(builder);
        assertNotNull(options, "Internal options must not be null");
        Object enumWriter = getEnumWriter(options);
        assertNotNull(enumWriter, "enumWriter should be non‑null after invocation");
        assertTrue(enumWriter instanceof Writers.EnumsAsStringWriter, "enumWriter must be an instance of Writers.EnumsAsStringWriter");
    }

    @Test
    void writeEnumsAsString_multipleInvocations_keepSameWriter() throws Exception {
        // first call
        builder.writeEnumsAsString();
        Object firstWriter = getEnumWriter(getOptions(builder));
        // second call
        builder.writeEnumsAsString();
        Object secondWriter = getEnumWriter(getOptions(builder));
        assertNotNull(firstWriter, "First enumWriter should not be null");
        assertNotNull(secondWriter, "Second enumWriter should not be null");
        assertTrue(firstWriter instanceof Writers.EnumsAsStringWriter);
        assertTrue(secondWriter instanceof Writers.EnumsAsStringWriter);
        assertSame(firstWriter.getClass(), secondWriter.getClass(), "enumWriter class must remain Writers.EnumsAsStringWriter after multiple calls");
    }

    @Test
    void build_containsEnumWriterOfCorrectType() throws Exception {
        builder.writeEnumsAsString();
        WriteOptions built = builder.build();
        // The built instance is actually the DefaultWriteOptions inner class
        Field enumWriterField = built.getClass().getDeclaredField("enumWriter");
        enumWriterField.setAccessible(true);
        Object enumWriter = enumWriterField.get(built);
        assertNotNull(enumWriter, "enumWriter in built WriteOptions must not be null");
        assertTrue(enumWriter instanceof Writers.EnumsAsStringWriter, "enumWriter in built WriteOptions must be Writers.EnumsAsStringWriter");
    }

    @Test
    void writeEnumsAsString_doesNotChange_enumPublicFieldsOnlyFlag() throws Exception {
        // default is false
        builder.writeEnumsAsString();
        Object options = getOptions(builder);
        boolean flag = getEnumPublicFieldsOnly(options);
        assertFalse(flag, "enumPublicFieldsOnly should remain false after writeEnumsAsString()");
    }

    @Test
    void writeEnumsAsString_overwritesPreviouslySetCustomEnumWriter() throws Exception {
        // Prepare a dummy custom writer and inject it via reflection
        Object options = getOptions(builder);
        Field enumWriterField = options.getClass().getDeclaredField("enumWriter");
        enumWriterField.setAccessible(true);
        JsonWriter.JsonClassWriter customWriter = new DummyEnumWriter();
        enumWriterField.set(options, customWriter);
        // Verify custom writer is set
        assertSame(customWriter, getEnumWriter(options), "Pre‑condition: custom writer should be installed");
        // Invoke the method under test
        builder.writeEnumsAsString();
        // The writer must now be the standard one, not the dummy
        Object after = getEnumWriter(getOptions(builder));
        assertNotNull(after, "enumWriter must not be null after writeEnumsAsString()");
        assertTrue(after instanceof Writers.EnumsAsStringWriter, "enumWriter should be replaced by Writers.EnumsAsStringWriter");
        assertNotSame(customWriter, after, "Custom writer should be overwritten");
    }

    @Test
    void writeEnumsAsString_thenPrettyPrint_keepsEnumWriter() throws Exception {
        builder.writeEnumsAsString().prettyPrint(// chain another option
        true);
        Object enumWriter = getEnumWriter(getOptions(builder));
        assertTrue(enumWriter instanceof Writers.EnumsAsStringWriter, "enumWriter must still be Writers.EnumsAsStringWriter after prettyPrint()");
    }

    @Test
    void writeEnumsAsString_and_writeEnumAsJsonObject_orderIndependence() throws Exception {
        // (a) writeEnumsAsString() first, then writeEnumAsJsonObject(true)
        WriteOptionsBuilder b1 = new WriteOptionsBuilder();
        b1.writeEnumsAsString().writeEnumAsJsonObject(true);
        Object opt1 = getOptions(b1);
        assertTrue(getEnumWriter(opt1) instanceof Writers.EnumsAsStringWriter, "Case (a): enumWriter must be Writers.EnumsAsStringWriter");
        assertTrue(getEnumPublicFieldsOnly(opt1), "Case (a): enumPublicFieldsOnly must reflect true from writeEnumAsJsonObject");
        // (b) writeEnumAsJsonObject(true) first, then writeEnumsAsString()
        WriteOptionsBuilder b2 = new WriteOptionsBuilder();
        b2.writeEnumAsJsonObject(true).writeEnumsAsString();
        Object opt2 = getOptions(b2);
        assertTrue(getEnumWriter(opt2) instanceof Writers.EnumsAsStringWriter, "Case (b): enumWriter must be Writers.EnumsAsStringWriter");
        assertTrue(getEnumPublicFieldsOnly(opt2), "Case (b): enumPublicFieldsOnly must reflect true from writeEnumAsJsonObject");
    }

    @ParameterizedTest
    @ValueSource(ints = { 0, 1, 2, 3 })
    void writeEnumsAsString_calledMultipleTimes_stillEnumWriterIsCorrect(int repetitions) throws Exception {
        // 0 repetitions means we never call the method – we expect the default writer to already be EnumsAsStringWriter
        for (int i = 0; i < repetitions; i++) {
            builder.writeEnumsAsString();
        }
        Object enumWriter = getEnumWriter(getOptions(builder));
        assertNotNull(enumWriter, "enumWriter must never be null");
        assertTrue(enumWriter instanceof Writers.EnumsAsStringWriter, "enumWriter must be Writers.EnumsAsStringWriter after " + repetitions + " calls");
    }
}