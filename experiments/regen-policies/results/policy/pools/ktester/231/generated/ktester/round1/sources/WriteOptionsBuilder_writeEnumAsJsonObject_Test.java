package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_writeEnumAsJsonObject_Test {

    /**
     * Returns the {@code DefaultWriteOptions} instance held by the builder.
     */
    private static Object getOptions(WriteOptionsBuilder builder) throws Exception {
        Field f = WriteOptionsBuilder.class.getDeclaredField("options");
        f.setAccessible(true);
        return f.get(builder);
    }

    /**
     * Returns the value of the private {@code enumPublicFieldsOnly} flag.
     */
    private static boolean getEnumPublicFieldsOnly(Object options) throws Exception {
        Field f = options.getClass().getDeclaredField("enumPublicFieldsOnly");
        f.setAccessible(true);
        return (boolean) f.get(options);
    }

    /**
     * Returns the current {@code enumWriter} reference.
     */
    private static JsonWriter.JsonClassWriter getEnumWriter(Object options) throws Exception {
        Field f = options.getClass().getDeclaredField("enumWriter");
        f.setAccessible(true);
        return (JsonWriter.JsonClassWriter) f.get(options);
    }

    /**
     * Returns the sentinel {@code nullWriter} instance used by the builder.
     */
    private static JsonWriter.JsonClassWriter getNullWriterSentinel() throws Exception {
        Field f = WriteOptionsBuilder.DefaultWriteOptions.class.getDeclaredField("nullWriter");
        f.setAccessible(true);
        return (JsonWriter.JsonClassWriter) f.get(null);
    }

    /**
     * Verify that the builder method returns the same builder instance (fluent API).
     */
    @Test
    void testWriteEnumAsJsonObjectReturnsBuilder() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.writeEnumAsJsonObject(true);
        assertSame(builder, returned, "writeEnumAsJsonObject should return the same builder for chaining");
    }

    /**
     * When {@code writePublicFieldsOnly} is {@code true}, the resulting {@link WriteOptions}
     * should report {@code true} via {@link WriteOptions#isEnumPublicFieldsOnly()}.
     */
    @Test
    void testWriteEnumAsJsonObjectTrueSetsFlag() {
        WriteOptions opts = new WriteOptionsBuilder().writeEnumAsJsonObject(true).build();
        assertTrue(opts.isEnumPublicFieldsOnly(), "enumPublicFieldsOnly flag should be true when writeEnumAsJsonObject(true) is used");
    }

    /**
     * When {@code writePublicFieldsOnly} is {@code false}, the resulting {@link WriteOptions}
     * should report {@code false} via {@link WriteOptions#isEnumPublicFieldsOnly()}.
     */
    @Test
    void testWriteEnumAsJsonObjectFalseSetsFlag() {
        WriteOptions opts = new WriteOptionsBuilder().writeEnumAsJsonObject(false).build();
        assertFalse(opts.isEnumPublicFieldsOnly(), "enumPublicFieldsOnly flag should be false when writeEnumAsJsonObject(false) is used");
    }

    /**
     * With {@code writePublicFieldsOnly = true} (the default writer for enums is disabled),
     * an enum should be serialized as a JSON object rather than a plain string.
     * This indirectly confirms that {@code enumWriter} is set to {@code nullWriter}.
     */
//     @Test
//     void testEnumSerializationUsesObjectWhenPublicFieldsOnly() {
//         // Build options that force enum to be written as a JSON object
//         WriteOptions opts = new WriteOptionsBuilder().writeEnumAsJsonObject(// disables the default string writer
//         true).build();
//         String json = JsonIo.toJson(TestEnum.A, opts);
//         // The output for an enum written as an object starts with '{' (contains type information)
//         assertTrue(json.trim().startsWith("{"), "Enum should be serialized as a JSON object when writeEnumAsJsonObject(true) is used. Got: " + json);
//     }

    /**
     * When {@code writePublicFieldsOnly = false} (but without calling {@code writeEnumsAsString}),
     * the enum is still written as an object because the default writer has been replaced by {@code nullWriter}.
     * This test ensures the behavior is consistent with the true case.
     */
//     @Test
//     void testEnumSerializationUsesObjectWhenPublicFieldsOnlyFalse() {
//         WriteOptions opts = new WriteOptionsBuilder().writeEnumAsJsonObject(// still replaces the enum writer with nullWriter
//         false).build();
//         String json = JsonIo.toJson(TestEnum.A, opts);
//         assertTrue(json.trim().startsWith("{"), "Enum should be serialized as a JSON object when writeEnumAsJsonObject(false) is used (no string writer). Got: " + json);
//     }

    /**
     * Verify that the internal state matches the expectations for both true
     * and false values of {@code writePublicFieldsOnly}.
     */
    @ParameterizedTest(name = "writePublicFieldsOnly = {0}")
    @CsvSource({ "true", "false" })
    void testInternalStateAfterWriteEnumAsJsonObject(boolean writePublicFieldsOnly) throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().writeEnumAsJsonObject(writePublicFieldsOnly);
        Object opts = getOptions(builder);
        assertEquals(writePublicFieldsOnly, getEnumPublicFieldsOnly(opts), "enumPublicFieldsOnly should reflect the argument passed to writeEnumAsJsonObject");
        JsonWriter.JsonClassWriter writer = getEnumWriter(opts);
        JsonWriter.JsonClassWriter nullWriter = getNullWriterSentinel();
        assertSame(nullWriter, writer, "enumWriter must be reset to the sentinel nullWriter after writeEnumAsJsonObject");
    }

    /**
     * Ensure that a previous configuration of a custom enum writer (via
     * {@code writeEnumsAsString()}) is overridden by {@code writeEnumAsJsonObject}.
     */
    @Test
    void testWriteEnumAsJsonObjectOverridesPreviousEnumWriter() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().// sets enumWriter to the default string writer
        writeEnumsAsString().writeEnumAsJsonObject(// should replace it with nullWriter
        true);
        Object opts = getOptions(builder);
        JsonWriter.JsonClassWriter writer = getEnumWriter(opts);
        JsonWriter.JsonClassWriter nullWriter = getNullWriterSentinel();
        assertSame(nullWriter, writer, "After calling writeEnumAsJsonObject, enumWriter must be the sentinel nullWriter even if a custom writer was set before");
        assertTrue(getEnumPublicFieldsOnly(opts), "enumPublicFieldsOnly should be true after the call with true");
    }

    /**
     * Verify that a second invocation of {@code writeEnumAsJsonObject} overrides
     * the previous value (true → false and false → true).
     */
    @Test
    void testSecondInvocationOverridesPreviousValue() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().writeEnumAsJsonObject(// first call
        false).writeEnumAsJsonObject(// second call overrides
        true);
        Object opts = getOptions(builder);
        assertTrue(getEnumPublicFieldsOnly(opts), "The last invocation set enumPublicFieldsOnly to true, so the flag must be true");
        // now reverse the order
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder().writeEnumAsJsonObject(true).writeEnumAsJsonObject(false);
        Object opts2 = getOptions(builder2);
        assertFalse(getEnumPublicFieldsOnly(opts2), "The last invocation set enumPublicFieldsOnly to false, so the flag must be false");
    }

    /**
     * Builder isolation test – two distinct builders must not share mutable state.
     */
    @Test
    void testBuilderIsolation() throws Exception {
        // Builder 1: configure true
        WriteOptionsBuilder builder1 = new WriteOptionsBuilder().writeEnumAsJsonObject(true);
        Object opts1 = getOptions(builder1);
        assertTrue(getEnumPublicFieldsOnly(opts1), "Builder1 should have enumPublicFieldsOnly == true");
        assertSame(getNullWriterSentinel(), getEnumWriter(opts1), "Builder1's enumWriter must be the sentinel nullWriter");
        // Builder 2: untouched defaults
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder();
        Object opts2 = getOptions(builder2);
        // defaults: enumPublicFieldsOnly == false, enumWriter == Writers.EnumsAsStringWriter (not nullWriter)
        assertFalse(getEnumPublicFieldsOnly(opts2), "Builder2 should retain default enumPublicFieldsOnly == false");
        assertNotSame(getNullWriterSentinel(), getEnumWriter(opts2), "Builder2's enumWriter should NOT be the sentinel nullWriter (default writer expected)");
    }

    /**
     * After configuring builder1, configuring builder2 must not affect builder1.
     */
    @Test
    void testBuilderIsolationAfterSeparateConfigurations() throws Exception {
        WriteOptionsBuilder builder1 = new WriteOptionsBuilder().writeEnumAsJsonObject(true);
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder().writeEnumAsJsonObject(false);
        Object opts1 = getOptions(builder1);
        Object opts2 = getOptions(builder2);
        assertTrue(getEnumPublicFieldsOnly(opts1), "Builder1 should keep its true flag");
        assertFalse(getEnumPublicFieldsOnly(opts2), "Builder2 should keep its false flag");
        // Both should have nullWriter because the method always sets it
        JsonWriter.JsonClassWriter nullWriter = getNullWriterSentinel();
        assertSame(nullWriter, getEnumWriter(opts1), "Builder1 enumWriter must be nullWriter");
        assertSame(nullWriter, getEnumWriter(opts2), "Builder2 enumWriter must be nullWriter");
    }
}