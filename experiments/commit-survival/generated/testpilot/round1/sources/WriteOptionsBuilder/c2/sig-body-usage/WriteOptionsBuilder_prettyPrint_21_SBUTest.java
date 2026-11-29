package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_prettyPrint_21_SBUTest {

    @Test
    public void testPrettyPrint() throws Exception {
        // Test with prettyPrint = true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.prettyPrint(true);
        WriteOptions optionsTrue = builderTrue.build();

        Field prettyField = WriteOptions.class.getDeclaredField("prettyPrint");
        prettyField.setAccessible(true);
        Object valueTrue = prettyField.get(optionsTrue);
        assertTrue("prettyPrint should be true when set to true", (Boolean) valueTrue);

        // Test with prettyPrint = false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.prettyPrint(false);
        WriteOptions optionsFalse = builderFalse.build();

        Object valueFalse = prettyField.get(optionsFalse);
        assertFalse("prettyPrint should be false when set to false", (Boolean) valueFalse);
    }
}
