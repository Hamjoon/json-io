package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumAsJsonObject_29_SBTest {

    @Test
    public void testWriteEnumAsJsonObject() throws Exception {
        // ----- case 1: writeEnumAsJsonObject(true) -----
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.writeEnumAsJsonObject(true);

        // Access the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsTrue = optionsField.get(builderTrue);

        // Verify enumWriter is set to the default enumWriter (the same as a fresh builder)
        Field enumWriterField = optionsTrue.getClass().getDeclaredField("enumWriter");
        enumWriterField.setAccessible(true);
        Object enumWriterTrue = enumWriterField.get(optionsTrue);

        // Obtain the default enumWriter from a fresh builder (no writeEnumAsJsonObject call)
        WriteOptionsBuilder builderDefault = new WriteOptionsBuilder();
        Object optionsDefault = optionsField.get(builderDefault);
        Object enumWriterDefault = enumWriterField.get(optionsDefault);

        assertSame("enumWriter should be the default enumWriter",
                enumWriterDefault, enumWriterTrue);

        // Verify enumPublicFieldsOnly flag is true
        Field enumPublicOnlyField = optionsTrue.getClass().getDeclaredField("enumPublicFieldsOnly");
        enumPublicOnlyField.setAccessible(true);
        boolean enumPublicOnlyTrue = (boolean) enumPublicOnlyField.get(optionsTrue);
        assertTrue("enumPublicFieldsOnly should be true", enumPublicOnlyTrue);

        // ----- case 2: writeEnumAsJsonObject(false) -----
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.writeEnumAsJsonObject(false);

        Object optionsFalse = optionsField.get(builderFalse);

        // Verify enumWriter is still the default enumWriter
        Object enumWriterFalse = enumWriterField.get(optionsFalse);
        assertSame("enumWriter should be the default enumWriter",
                enumWriterDefault, enumWriterFalse);

        // Verify enumPublicFieldsOnly flag is false
        boolean enumPublicOnlyFalse = (boolean) enumPublicOnlyField.get(optionsFalse);
        assertFalse("enumPublicFieldsOnly should be false", enumPublicOnlyFalse);
    }
}
