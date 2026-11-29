package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link WriteOptionsBuilder#prettyPrint(boolean)} method.
 */
public class WriteOptionsBuilder_prettyPrint_21_SBDUTest {

    @Test
    public void testPrettyPrint() throws Exception {
        // Build options with prettyPrint = true
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();

        // Build options with prettyPrint = false
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .prettyPrint(false)
                .build();

        // Use reflection to read the private 'prettyPrint' field from WriteOptions
        Field prettyPrintField = WriteOptions.class.getDeclaredField("prettyPrint");
        prettyPrintField.setAccessible(true);

        boolean valueTrue = (boolean) prettyPrintField.get(optionsTrue);
        boolean valueFalse = (boolean) prettyPrintField.get(optionsFalse);

        assertTrue("prettyPrint should be true when set to true", valueTrue);
        assertFalse("prettyPrint should be false when set to false", valueFalse);
    }
}
