package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.DefaultWriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#writeEnumAsJsonObject(boolean)}.
 */
public class WriteOptionsBuilder_writeEnumAsJsonObject_28_SBDTest {

    @Test
    public void testWriteEnumAsJsonObject() throws Exception {
        // ----- case 1: writePublicFieldsOnly = true -----
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.writeEnumAsJsonObject(true);

        // Access the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsTrue = optionsField.get(builderTrue);

        // Verify enumWriter is set to DefaultWriteOptions.nullWriter
        Field enumWriterField = optionsTrue.getClass().getDeclaredField("enumWriter");
        enumWriterField.setAccessible(true);
        Object enumWriterTrue = enumWriterField.get(optionsTrue);
        assertSame("enumWriter should be DefaultWriteOptions.nullWriter when enabled",
                DefaultWriteOptions.nullWriter, enumWriterTrue);

        // Verify enumPublicFieldsOnly flag is true
        Field enumPublicOnlyField = optionsTrue.getClass().getDeclaredField("enumPublicFieldsOnly");
        enumPublicOnlyField.setAccessible(true);
        boolean enumPublicOnlyTrue = (boolean) enumPublicOnlyField.get(optionsTrue);
        assertTrue("enumPublicFieldsOnly should be true when writeEnumAsJsonObject(true) is called",
                enumPublicOnlyTrue);

        // ----- case 2: writePublicFieldsOnly = false -----
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.writeEnumAsJsonObject(false);

        Object optionsFalse = optionsField.get(builderFalse);

        // Verify enumWriter is still DefaultWriteOptions.nullWriter
        Object enumWriterFalse = enumWriterField.get(optionsFalse);
        assertSame("enumWriter should still be DefaultWriteOptions.nullWriter when disabled",
                DefaultWriteOptions.nullWriter, enumWriterFalse);

        // Verify enumPublicFieldsOnly flag is false
        boolean enumPublicOnlyFalse = (boolean) enumPublicOnlyField.get(optionsFalse);
        assertFalse("enumPublicFieldsOnly should be false when writeEnumAsJsonObject(false) is called",
                enumPublicOnlyFalse);
    }
}
