package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests that {@link WriteOptionsBuilder#showTypeInfoAlways()} correctly
 * configures the underlying {@link WriteOptions} to always show type information.
 */
public class WriteOptionsBuilder_showTypeInfoAlways_21_SBDTest {

    @Test
    public void testShowTypeInfoAlways() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable always‑show‑type behaviour
        builder.showTypeInfoAlways();

        // Use reflection to obtain the private WriteOptions instance held by the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);
        assertNotNull("WriteOptions instance should not be null", optionsObj);
        assertTrue("WriteOptions instance should be of type WriteOptions",
                optionsObj instanceof WriteOptions);

        // Verify that the showTypeInfo field inside WriteOptions is set to ALWAYS
        Field showTypeField = optionsObj.getClass().getDeclaredField("showTypeInfo");
        showTypeField.setAccessible(true);
        Object showTypeValue = showTypeField.get(optionsObj);

        assertEquals("showTypeInfo should be set to ALWAYS",
                WriteOptions.ShowType.ALWAYS, showTypeValue);
    }
}
