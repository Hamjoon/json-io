package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_writeEnumAsJsonObject_Test {

    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh builder for each test to avoid cross‑test contamination.
        builder = new WriteOptionsBuilder();
        // Fresh builder for each test to avoid cross‑test contamination.
        builder = new WriteOptionsBuilder();
    }

    /**
     * Helper that extracts the private {@code options} field from the builder.
     */
    private WriteOptionsBuilder.DefaultWriteOptions getInternalOptions() throws ReflectiveOperationException {
        Field f = WriteOptionsBuilder.class.getDeclaredField("options");
        f.setAccessible(true);
        return (WriteOptionsBuilder.DefaultWriteOptions) f.get(builder);
    }

    /**
     * Helper that extracts the private {@code enumWriter} field from the internal options.
     */
    private JsonWriter.JsonClassWriter getEnumWriter() throws ReflectiveOperationException {
        WriteOptionsBuilder.DefaultWriteOptions opts = getInternalOptions();
        Field f = WriteOptionsBuilder.DefaultWriteOptions.class.getDeclaredField("enumWriter");
        f.setAccessible(true);
        return (JsonWriter.JsonClassWriter) f.get(opts);
    }

    @Test
    void writeEnumAsJsonObject_setsFlagToTrue_andReturnsSameBuilder() {
        // Act
        WriteOptionsBuilder returned = builder.writeEnumAsJsonObject(true);
        // Assert fluent return
        assertSame(builder, returned, "Method should return the same builder instance");
        // Build the options and verify the flag
        WriteOptions options = builder.build();
        assertTrue(options.isEnumPublicFieldsOnly(), "enumPublicFieldsOnly should be true after calling writeEnumAsJsonObject(true)");
    }

    @Test
    void writeEnumAsJsonObject_setsFlagToFalse_andReturnsSameBuilder() {
        // Act
        WriteOptionsBuilder returned = builder.writeEnumAsJsonObject(false);
        // Assert fluent return
        assertSame(builder, returned, "Method should return the same builder instance");
        // Build the options and verify the flag
        WriteOptions options = builder.build();
        assertFalse(options.isEnumPublicFieldsOnly(), "enumPublicFieldsOnly should be false after calling writeEnumAsJsonObject(false)");
    }

    /**
     * Parameterized test covering both {@code true} and {@code false} flag values.
     * It checks:
     * <ul>
     *   <li>Returned builder instance is the same (fluent API).</li>
     *   <li>{@code enumPublicFieldsOnly} flag matches the input.</li>
     *   <li>{@code enumWriter} is the internal {@code NullClass} singleton.</li>
     *   <li>All other option flags retain their default values.</li>
     * </ul>
     */
    @ParameterizedTest(name = "writeEnumAsJsonObject({0})")
    @CsvSource({ "true", "false" })
    void writeEnumAsJsonObject_setsFlagAndLeavesOtherOptionsUntouched(boolean writePublicFieldsOnly) throws Exception {
        // Act
        WriteOptionsBuilder returned = builder.writeEnumAsJsonObject(writePublicFieldsOnly);
        // Fluent API check
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        // Build the public WriteOptions to verify the public flag
        WriteOptions options = builder.build();
        assertEquals(writePublicFieldsOnly, options.isEnumPublicFieldsOnly(), "enumPublicFieldsOnly flag should reflect the argument");
        // Verify the internal enumWriter is the NullClass singleton
        JsonWriter.JsonClassWriter enumWriter = getEnumWriter();
        assertSame(WriteOptionsBuilder.DefaultWriteOptions.nullWriter, enumWriter, "enumWriter should be reset to the internal NullClass singleton");
        // Verify that every other option remains at its default value.
        // The defaults are taken from DefaultWriteOptions field initialisers.
        assertFalse(options.isShortMetaKeys(), "shortMetaKeys default should be false");
        assertFalse(options.isPrettyPrint(), "prettyPrint default should be false");
        assertFalse(options.isWriteLongsAsStrings(), "writeLongsAsStrings default should be false");
        assertFalse(options.isSkipNullFields(), "skipNullFields default should be false");
        assertFalse(options.isForceMapOutputAsTwoArrays(), "forceMapOutputAsTwoArrays default should be false");
        assertFalse(options.isAllowNanAndInfinity(), "allowNanAndInfinity default should be false");
        assertTrue(options.isEnumSetWrittenOldWay(), "enumSetWrittenOldWay default should be true");
        assertTrue(options.isCloseStream(), "closeStream default should be true");
    }

    /**
     * Simulates a corrupted {@link WriteOptionsBuilder} where the private {@code options}
     * field is {@code null}. The method under test should throw a {@link NullPointerException}
     * because it attempts to dereference {@code options}.
     */
    @Test
    void writeEnumAsJsonObject_whenInternalOptionsIsNull_throwsNullPointerException() throws Exception {
        // Corrupt the builder by setting the private 'options' field to null via reflection.
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        optionsField.set(builder, null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> builder.writeEnumAsJsonObject(true), "Calling writeEnumAsJsonObject on a builder with a null internal options should throw NPE");
    }
}