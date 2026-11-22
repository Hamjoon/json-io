package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_writeEnumAsJsonObject_Test {

    /**
     * Retrieves the {@code DefaultWriteOptions} instance stored inside a {@link WriteOptionsBuilder}.
     */
    private WriteOptionsBuilder.DefaultWriteOptions getOptions(WriteOptionsBuilder builder) throws Exception {
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        return (WriteOptionsBuilder.DefaultWriteOptions) optionsField.get(builder);
    }

    /**
     * Retrieves the {@code enumWriter} field from {@code DefaultWriteOptions}.
     */
    private JsonWriter.JsonClassWriter getEnumWriter(WriteOptionsBuilder.DefaultWriteOptions options) throws Exception {
        Field writerField = WriteOptionsBuilder.DefaultWriteOptions.class.getDeclaredField("enumWriter");
        writerField.setAccessible(true);
        return (JsonWriter.JsonClassWriter) writerField.get(options);
    }

    /**
     * Retrieves the static sentinel {@code nullWriter} used by {@code DefaultWriteOptions}.
     */
    private JsonWriter.JsonClassWriter getNullWriterSentinel() throws Exception {
        Field nullWriterField = WriteOptionsBuilder.DefaultWriteOptions.class.getDeclaredField("nullWriter");
        nullWriterField.setAccessible(true);
        return (JsonWriter.JsonClassWriter) nullWriterField.get(null);
    }

    @Test
    void writeEnumAsJsonObject_setsFlagToTrue_andReturnsSameBuilder() {
        // GIVEN
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // WHEN
        WriteOptionsBuilder returned = builder.writeEnumAsJsonObject(true);
        WriteOptions built = builder.build();
        // THEN
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        // The WriteOptions interface (implemented by DefaultWriteOptions) exposes the flag via a getter.
        assertTrue(built.isEnumPublicFieldsOnly(), "enumPublicFieldsOnly flag should be true after calling writeEnumAsJsonObject(true)");
    }

    @Test
    void writeEnumAsJsonObject_setsFlagToFalse_andReturnsSameBuilder() {
        // GIVEN
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // WHEN
        WriteOptionsBuilder returned = builder.writeEnumAsJsonObject(false);
        WriteOptions built = builder.build();
        // THEN
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        assertFalse(built.isEnumPublicFieldsOnly(), "enumPublicFieldsOnly flag should be false after calling writeEnumAsJsonObject(false)");
    }

    @ParameterizedTest(name = "writeEnumAsJsonObject({0}) sets flag and enumWriter")
    @ValueSource(booleans = { true, false })
    void writeEnumAsJsonObject_setsFlagAndEnumWriter(boolean flag) throws Exception {
        // GIVEN a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // WHEN the method is invoked with the supplied flag
        WriteOptionsBuilder returned = builder.writeEnumAsJsonObject(flag);
        WriteOptions built = builder.build();
        // THEN the same builder instance is returned (fluent API)
        assertSame(builder, returned, "Method should return the same builder for chaining");
        // AND the public‑fields‑only flag matches the argument
        assertEquals(flag, built.isEnumPublicFieldsOnly(), "enumPublicFieldsOnly flag should reflect the argument passed");
        // AND the internal enumWriter has been replaced with the sentinel nullWriter
        WriteOptionsBuilder.DefaultWriteOptions options = getOptions(builder);
        JsonWriter.JsonClassWriter actualWriter = getEnumWriter(options);
        JsonWriter.JsonClassWriter expectedWriter = getNullWriterSentinel();
        assertSame(expectedWriter, actualWriter, "enumWriter should be replaced with DefaultWriteOptions.nullWriter");
    }

    @Test
    void writeEnumAsJsonObject_multipleInvocations_lastOneWins() throws Exception {
        // GIVEN a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // WHEN the method is called twice with different flags
        // first call
        builder.writeEnumAsJsonObject(false);
        // second call
        WriteOptionsBuilder returned = builder.writeEnumAsJsonObject(true);
        WriteOptions built = builder.build();
        // THEN the builder instance returned from the second call is still the original one
        assertSame(builder, returned, "Returned builder should be the same instance");
        // AND the flag reflects the last invocation (true)
        assertTrue(built.isEnumPublicFieldsOnly(), "After the second call with true, enumPublicFieldsOnly should be true");
        // AND the enumWriter remains the sentinel nullWriter
        WriteOptionsBuilder.DefaultWriteOptions options = getOptions(builder);
        JsonWriter.JsonClassWriter actualWriter = getEnumWriter(options);
        JsonWriter.JsonClassWriter expectedWriter = getNullWriterSentinel();
        assertSame(expectedWriter, actualWriter, "enumWriter should stay as DefaultWriteOptions.nullWriter after multiple calls");
    }
}
