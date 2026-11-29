package com.cedarsoftware.io;

import com.cedarsoftware.io.DefaultWriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumAsJsonObject_29_SBTest {

    @Test
    public void testWriteEnumAsJsonObject() throws Exception {
        // ----- test with true -------------------------------------------------
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.writeEnumAsJsonObject(true);

        // access the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsTrue = optionsField.get(builderTrue);

        // enumWriter should be set to DefaultWriteOptions.nullWriter
        Field enumWriterField = optionsTrue.getClass().getDeclaredField("enumWriter");
        enumWriterField.setAccessible(true);
        Object enumWriterTrue = enumWriterField.get(optionsTrue);
        assertSame("enumWriter must be DefaultWriteOptions.nullWriter when true is passed",
                DefaultWriteOptions.nullWriter, enumWriterTrue);

        // enumPublicFieldsOnly must reflect the argument (true)
        Field enumPublicOnlyField = optionsTrue.getClass().getDeclaredField("enumPublicFieldsOnly");
        enumPublicOnlyField.setAccessible(true);
        boolean enumPublicOnlyTrue = (boolean) enumPublicOnlyField.get(optionsTrue);
        assertTrue("enumPublicFieldsOnly must be true when true is passed", enumPublicOnlyTrue);

        // ----- test with false ------------------------------------------------
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.writeEnumAsJsonObject(false);

        Object optionsFalse = optionsField.get(builderFalse);

        // enumWriter should still be DefaultWriteOptions.nullWriter
        Object enumWriterFalse = enumWriterField.get(optionsFalse);
        assertSame("enumWriter must be DefaultWriteOptions.nullWriter when false is passed",
                DefaultWriteOptions.nullWriter, enumWriterFalse);

        // enumPublicFieldsOnly must reflect the argument (false)
        boolean enumPublicOnlyFalse = (boolean) enumPublicOnlyField.get(optionsFalse);
        assertFalse("enumPublicFieldsOnly must be false when false is passed", enumPublicOnlyFalse);
    }
}
