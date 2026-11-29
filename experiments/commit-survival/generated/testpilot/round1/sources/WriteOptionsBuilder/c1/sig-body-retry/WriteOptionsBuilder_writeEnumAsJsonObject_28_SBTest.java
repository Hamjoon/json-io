package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.util.io.DefaultWriteOptions;   // corrected import
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class WriteOptionsBuilder_writeEnumAsJsonObject_28_SBTest {

    @Test
    public void testWriteEnumAsJsonObject() throws Exception {
        // ----- test with writePublicFieldsOnly = true -----
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.writeEnumAsJsonObject(true);
        WriteOptions optionsTrue = builderTrue.build();

        // Verify enumPublicFieldsOnly is true
        Field publicOnlyField = WriteOptions.class.getDeclaredField("enumPublicFieldsOnly");
        publicOnlyField.setAccessible(true);
        boolean publicOnlyValue = (boolean) publicOnlyField.get(optionsTrue);
        assertTrue("enumPublicFieldsOnly should be true when writeEnumAsJsonObject(true) is called", publicOnlyValue);

        // Verify enumWriter is set to DefaultWriteOptions.nullWriter
        Field writerField = WriteOptions.class.getDeclaredField("enumWriter");
        writerField.setAccessible(true);
        Object writerValue = writerField.get(optionsTrue);
        assertSame("enumWriter should be DefaultWriteOptions.nullWriter", DefaultWriteOptions.nullWriter, writerValue);

        // ----- test with writePublicFieldsOnly = false -----
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.writeEnumAsJsonObject(false);
        WriteOptions optionsFalse = builderFalse.build();

        // Verify enumPublicFieldsOnly is false
        boolean publicOnlyValueFalse = (boolean) publicOnlyField.get(optionsFalse);
        assertFalse("enumPublicFieldsOnly should be false when writeEnumAsJsonObject(false) is called", publicOnlyValueFalse);

        // Verify enumWriter is still set to DefaultWriteOptions.nullWriter
        Object writerValueFalse = writerField.get(optionsFalse);
        assertSame("enumWriter should still be DefaultWriteOptions.nullWriter", DefaultWriteOptions.nullWriter, writerValueFalse);
    }
}
