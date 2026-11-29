package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_21_SBTest {

    @Test
    public void testPrettyPrint() throws Exception {
        // Test that prettyPrint(true) sets the flag to true
        WriteOptionsBuilder builderTrue = WriteOptionsBuilder.builder();
        builderTrue.prettyPrint(true);
        WriteOptions optionsTrue = builderTrue.build();

        Field prettyFieldTrue = optionsTrue.getClass().getDeclaredField("prettyPrint");
        prettyFieldTrue.setAccessible(true);
        assertTrue("prettyPrint should be true when set to true", (Boolean) prettyFieldTrue.get(optionsTrue));

        // Test that prettyPrint(false) sets the flag to false
        WriteOptionsBuilder builderFalse = WriteOptionsBuilder.builder();
        builderFalse.prettyPrint(false);
        WriteOptions optionsFalse = builderFalse.build();

        Field prettyFieldFalse = optionsFalse.getClass().getDeclaredField("prettyPrint");
        prettyFieldFalse.setAccessible(true);
        assertFalse("prettyPrint should be false when set to false", (Boolean) prettyFieldFalse.get(optionsFalse));
    }
}
