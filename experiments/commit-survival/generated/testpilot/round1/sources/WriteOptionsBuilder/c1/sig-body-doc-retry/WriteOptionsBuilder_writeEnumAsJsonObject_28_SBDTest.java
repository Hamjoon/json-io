package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#writeEnumAsJsonObject(boolean)}.
 */
public class WriteOptionsBuilder_writeEnumAsJsonObject_28_SBDTest {

    @Test
    public void testWriteEnumAsJsonObject() throws Exception {
        // ----- case 1: writeEnumAsJsonObject(true) -----
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();

        // Access the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsTrue = optionsField.get(builderTrue);

        // Capture the default enumWriter before any configuration
        Field enumWriterField = optionsTrue.getClass().getDeclaredField("enumWriter");
        enumWriterField.setAccessible(true);
        Object defaultEnumWriter = enumWriterField.get(optionsTrue);

        // Apply the configuration
        builderTrue.writeEnumAsJsonObject(true);

        // Verify enumWriter is still the default writer (no custom writer is set)
        Object enumWriterTrue = enumWriterField.get(optionsTrue);
        assertSame("enumWriter should remain the default writer after writeEnumAsJsonObject(true)",
                defaultEnumWriter, enumWriterTrue);

        // Verify enumPublicFieldsOnly flag is true
        Field enumPublicOnlyField = optionsTrue.getClass().getDeclaredField("enumPublicFieldsOnly");
        enumPublicOnlyField.setAccessible(true);
        boolean enumPublicOnlyTrue = (boolean) enumPublicOnlyField.get(optionsTrue);
        assertTrue("enumPublicFieldsOnly should be true when writeEnumAsJsonObject(true) is called",
                enumPublicOnlyTrue);

        // ----- case 2: writeEnumAsJsonObject(false) -----
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();

        Object optionsFalse = optionsField.get(builderFalse);

        // Capture the default enumWriter for the second builder
        Field enumWriterFieldFalse = optionsFalse.getClass().getDeclaredField("enumWriter");
        enumWriterFieldFalse.setAccessible(true);
        Object defaultEnumWriterFalse = enumWriterFieldFalse.get(optionsFalse);

        // Apply the configuration
        builderFalse.writeEnumAsJsonObject(false);

        // Verify enumWriter is still the default writer
        Object enumWriterFalse = enumWriterFieldFalse.get(optionsFalse);
        assertSame("enumWriter should remain the default writer after writeEnumAsJsonObject(false)",
                defaultEnumWriterFalse, enumWriterFalse);

        // Verify enumPublicFieldsOnly flag is false
        Field enumPublicOnlyFieldFalse = optionsFalse.getClass().getDeclaredField("enumPublicFieldsOnly");
        enumPublicOnlyFieldFalse.setAccessible(true);
        boolean enumPublicOnlyFalse = (boolean) enumPublicOnlyFieldFalse.get(optionsFalse);
        assertFalse("enumPublicFieldsOnly should be false when writeEnumAsJsonObject(false) is called",
                enumPublicOnlyFalse);
    }
}
