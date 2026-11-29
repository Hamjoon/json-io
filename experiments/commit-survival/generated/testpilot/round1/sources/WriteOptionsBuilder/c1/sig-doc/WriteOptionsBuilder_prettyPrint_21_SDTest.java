package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_21_SDTest {

    @Test
    public void testPrettyPrint() throws Exception {
        // Verify that prettyPrint(true) returns the same builder (fluent API)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.prettyPrint(true);
        assertSame("prettyPrint should return the same builder instance", builder, returned);

        // Build the options and inspect the prettyPrint flag via reflection
        Object optionsTrue = builder.build();
        Field prettyField = optionsTrue.getClass().getDeclaredField("prettyPrint");
        prettyField.setAccessible(true);
        assertTrue("prettyPrint flag should be true after calling prettyPrint(true)", (Boolean) prettyField.get(optionsTrue));

        // Now test the false case
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.prettyPrint(false);
        Object optionsFalse = builderFalse.build();
        Field prettyFieldFalse = optionsFalse.getClass().getDeclaredField("prettyPrint");
        prettyFieldFalse.setAccessible(true);
        assertFalse("prettyPrint flag should be false after calling prettyPrint(false)", (Boolean) prettyFieldFalse.get(optionsFalse));
    }
}
