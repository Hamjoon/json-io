package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.DefaultWriteOptions;
import org.junit.Test;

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
        java.lang.reflect.Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("The internal options object must not be null", options);

        // Verify that enumWriter was set to DefaultWriteOptions.nullWriter
        java.lang.reflect.Field enumWriterField = options.getClass().getDeclaredField("enumWriter");
        enumWriterField.setAccessible(true);
        Object enumWriter = enumWriterField.get(options);
        assertSame("enumWriter should be set to DefaultWriteOptions.nullWriter",
                DefaultWriteOptions.nullWriter, enumWriter);

        // Verify that enumPublicFieldsOnly reflects the argument (true)
        java.lang.reflect.Field enumPublicOnlyField = options.getClass().getDeclaredField("enumPublicFieldsOnly");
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
    }
}
