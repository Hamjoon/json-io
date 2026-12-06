package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumAsJsonObject_28_SBDTest {

    @Test
    public void testWriteEnumAsJsonObject() throws Exception {
        // create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // invoke the method with 'true' and verify chaining
        WriteOptionsBuilder returned = builder.writeEnumAsJsonObject(true);
        assertSame("writeEnumAsJsonObject should return the same builder for chaining", builder, returned);

        // -----------------------------------------------------------------
        // Use reflection to inspect the private 'options' field inside the builder
        // -----------------------------------------------------------------
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("The internal options object must not be null", options);

        // Verify that enumWriter was set (it should be non‑null when enabled)
        Field enumWriterField = options.getClass().getDeclaredField("enumWriter");
        enumWriterField.setAccessible(true);
        Object enumWriter = enumWriterField.get(options);
        assertNotNull("enumWriter should be set when writeEnumAsJsonObject(true) is called", enumWriter);

        // Verify that enumPublicFieldsOnly reflects the argument (true)
        Field enumPublicOnlyField = options.getClass().getDeclaredField("enumPublicFieldsOnly");
        enumPublicOnlyField.setAccessible(true);
        boolean enumPublicOnly = (boolean) enumPublicOnlyField.get(options);
        assertTrue("enumPublicFieldsOnly should be true when writeEnumAsJsonObject(true) is called",
                enumPublicOnly);

        // -----------------------------------------------------------------
        // Call the method again with 'false' and verify the flag flips
        // -----------------------------------------------------------------
        builder.writeEnumAsJsonObject(false);
        boolean enumPublicOnlyAfterFalse = (boolean) enumPublicOnlyField.get(options);
        assertFalse("enumPublicFieldsOnly should be false when writeEnumAsJsonObject(false) is called",
                enumPublicOnlyAfterFalse);

        // When disabled, enumWriter should be cleared (null) – this matches the library's behaviour
        Object enumWriterAfterFalse = enumWriterField.get(options);
        assertNull("enumWriter should be cleared (null) when writeEnumAsJsonObject(false) is called",
                enumWriterAfterFalse);
    }
}
