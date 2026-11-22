package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

class WriteOptionsBuilder_writeEnumsAsString_Test {

    /**
     * Helper to obtain the {@code DefaultWriteOptions} instance from a builder.
     */
    private static WriteOptionsBuilder.DefaultWriteOptions getDefaultOptions(WriteOptionsBuilder builder) throws Exception {
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        return (WriteOptionsBuilder.DefaultWriteOptions) optionsField.get(builder);
    }

    /**
     * Helper to obtain the current {@code enumWriter} from the builder's options.
     */
    private static Object getEnumWriter(WriteOptionsBuilder builder) throws Exception {
        WriteOptionsBuilder.DefaultWriteOptions opts = getDefaultOptions(builder);
        Field writerField = WriteOptionsBuilder.DefaultWriteOptions.class.getDeclaredField("enumWriter");
        writerField.setAccessible(true);
        return writerField.get(opts);
    }

    /**
     * Verify that the {@code writeEnumsAsString()} builder method causes enums to be
     * serialized as their {@code name()} value (i.e. a JSON string) rather than as an
     * object. The test uses a simple enum and the public {@link JsonIo#toJson(Object, WriteOptions)}
     * API – no reflection of private fields is performed.
     */
//     @Test
//     void testWriteEnumsAsStringProducesStringOutput() {
//         // Arrange – create a builder that explicitly disables the object‑style enum writer
//         // and then enables the string writer.
//         WriteOptions opts = new WriteOptionsBuilder().writeEnumAsJsonObject(// ensure we are not using the object writer
//         false).// the method under test
//         writeEnumsAsString().build();
//         // Act – serialize an enum constant
//         String json = JsonIo.toJson(TestEnum.A, opts);
//         // Assert – the JSON should be the plain enum name surrounded by quotes.
//         assertEquals("\"A\"", json);
//     }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("writeEnumsAsString() returns same builder and sets enumWriter")
    void basicCall_setsEnumWriterAndReturnsBuilder() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Act
        WriteOptionsBuilder returned = builder.writeEnumsAsString();
        // Assert builder reference is unchanged
        assertSame(builder, returned, "Method should return the same builder instance");
        // Assert the internal writer is of the expected type
        Object writer = getEnumWriter(builder);
        assertNotNull(writer, "enumWriter should not be null");
        assertTrue(writer instanceof Writers.EnumsAsStringWriter, "enumWriter must be an instance of Writers.EnumsAsStringWriter");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("writeEnumsAsString() overwrites writer set by writeEnumAsJsonObject")
    void overwritesPreviousWriter() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // First set the writer to the object‑style enum writer
        builder.writeEnumAsJsonObject(true);
        Object before = getEnumWriter(builder);
        assertNotNull(before, "enumWriter should be set after writeEnumAsJsonObject");
        // (We don't assert the exact class – it may differ across library versions)
        // Now invoke the method under test
        WriteOptionsBuilder returned = builder.writeEnumsAsString();
        // Builder reference unchanged
        assertSame(builder, returned, "Returned builder must be the original instance");
        // enumWriter must now be the string writer
        Object after = getEnumWriter(builder);
        assertNotNull(after, "enumWriter should still be non‑null after writeEnumsAsString");
        assertTrue(after instanceof Writers.EnumsAsStringWriter, "enumWriter must be replaced with Writers.EnumsAsStringWriter");
        assertNotSame(before, after, "The writer instance should be replaced, not reused");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Multiple writeEnumsAsString() calls keep returning same builder")
    void multipleCallsReturnSameBuilder() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder first = builder.writeEnumsAsString();
        WriteOptionsBuilder second = builder.writeEnumsAsString();
        WriteOptionsBuilder third = builder.writeEnumsAsString();
        assertAll(() -> assertSame(builder, first, "First call should return original builder"), () -> assertSame(builder, second, "Second call should return original builder"), () -> assertSame(builder, third, "Third call should return original builder"));
        // After the last call the writer must still be the string writer
        Object writer = getEnumWriter(builder);
        assertTrue(writer instanceof Writers.EnumsAsStringWriter, "enumWriter must remain Writers.EnumsAsStringWriter after repeated calls");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Each writeEnumsAsString() invocation creates a new writer instance")
    void distinctWriterInstancesPerCall() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // First invocation
        builder.writeEnumsAsString();
        Object firstWriter = getEnumWriter(builder);
        assertNotNull(firstWriter, "First writer instance should not be null");
        // Second invocation – should replace with a fresh instance
        builder.writeEnumsAsString();
        Object secondWriter = getEnumWriter(builder);
        assertNotNull(secondWriter, "Second writer instance should not be null");
        assertTrue(firstWriter instanceof Writers.EnumsAsStringWriter, "First writer must be Writers.EnumsAsStringWriter");
        assertTrue(secondWriter instanceof Writers.EnumsAsStringWriter, "Second writer must be Writers.EnumsAsStringWriter");
        // Verify that the two instances are not the same object
        assertNotSame(firstWriter, secondWriter, "Successive calls must produce distinct Writers.EnumsAsStringWriter instances");
    }
}