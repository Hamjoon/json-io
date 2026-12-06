package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.DefaultWriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumAsJsonObject_31_SBDTest {

    @Test
    public void testWriteEnumAsJsonObject() throws Exception {
        // create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // invoke the method under test with true
        WriteOptionsBuilder returned = builder.writeEnumAsJsonObject(true);

        // the method should return the same builder instance (fluent API)
        assertSame("writeEnumAsJsonObject should return the same builder for chaining", builder, returned);

        // access the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("options field should not be null", options);

        // verify that enumWriter was set to DefaultWriteOptions.nullWriter
        Field enumWriterField = options.getClass().getDeclaredField("enumWriter");
        enumWriterField.setAccessible(true);
        Object enumWriter = enumWriterField.get(options);
        assertSame("enumWriter should be set to DefaultWriteOptions.nullWriter",
                DefaultWriteOptions.nullWriter, enumWriter);

        // verify that enumPublicFieldsOnly reflects the argument passed (true)
        Field enumPublicOnlyField = options.getClass().getDeclaredField("enumPublicFieldsOnly");
        enumPublicOnlyField.setAccessible(true);
        boolean enumPublicOnly = (boolean) enumPublicOnlyField.get(options);
        assertTrue("enumPublicFieldsOnly should be true when writeEnumAsJsonObject(true) is called", enumPublicOnly);

        // repeat the test with false to ensure the flag is stored correctly
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder();
        builder2.writeEnumAsJsonObject(false);
        Object options2 = optionsField.get(builder2);
        Field enumPublicOnlyField2 = options2.getClass().getDeclaredField("enumPublicFieldsOnly");
        enumPublicOnlyField2.setAccessible(true);
        boolean enumPublicOnly2 = (boolean) enumPublicOnlyField2.get(options2);
        assertFalse("enumPublicFieldsOnly should be false when writeEnumAsJsonObject(false) is called", enumPublicOnly2);
    }
}
