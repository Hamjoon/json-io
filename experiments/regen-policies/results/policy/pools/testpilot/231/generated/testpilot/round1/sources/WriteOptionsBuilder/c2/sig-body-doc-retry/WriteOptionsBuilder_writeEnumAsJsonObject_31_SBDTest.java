package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumAsJsonObject_31_SBDTest {

    @Test
    public void testWriteEnumAsJsonObject() throws Exception {
        // ----- test with writePublicFieldsOnly = true -----
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.writeEnumAsJsonObject(true);

        // the method must return the same builder instance (fluent API)
        assertSame("writeEnumAsJsonObject should return the same builder instance", builder, returned);

        // access the private 'options' field inside the builder
        java.lang.reflect.Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        Class<?> optionsClass = options.getClass();

        // verify that enumWriter was set to the static nullWriter defined in the options class
        java.lang.reflect.Field enumWriterField = optionsClass.getDeclaredField("enumWriter");
        enumWriterField.setAccessible(true);
        Object enumWriter = enumWriterField.get(options);

        java.lang.reflect.Field nullWriterField = optionsClass.getDeclaredField("nullWriter");
        nullWriterField.setAccessible(true);
        Object expectedWriter = nullWriterField.get(null);

        assertSame("enumWriter should be set to the options class's nullWriter",
                expectedWriter, enumWriter);

        // verify that enumPublicFieldsOnly flag is true
        java.lang.reflect.Field enumPublicOnlyField = optionsClass.getDeclaredField("enumPublicFieldsOnly");
        enumPublicOnlyField.setAccessible(true);
        boolean flagTrue = (boolean) enumPublicOnlyField.get(options);
        assertTrue("enumPublicFieldsOnly should be true when passed true", flagTrue);

        // ----- test with writePublicFieldsOnly = false -----
        builder = new WriteOptionsBuilder();
        builder.writeEnumAsJsonObject(false);
        options = optionsField.get(builder);
        boolean flagFalse = (boolean) enumPublicOnlyField.get(options);
        assertFalse("enumPublicFieldsOnly should be false when passed false", flagFalse);
    }
}
