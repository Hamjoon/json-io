package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoAlways_21_SBTest {

    @Test
    public void testShowTypeInfoAlways() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.showTypeInfoAlways();

        // Use reflection to obtain the private WriteOptions instance held by the builder
        java.lang.reflect.Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);
        assertNotNull("WriteOptions instance should not be null", optionsObj);

        // Verify that the showTypeInfo field was set to WriteOptions.ShowType.ALWAYS
        java.lang.reflect.Field showTypeField = optionsObj.getClass().getDeclaredField("showTypeInfo");
        showTypeField.setAccessible(true);
        Object showTypeValue = showTypeField.get(optionsObj);

        assertEquals("showTypeInfo should be set to ALWAYS",
                WriteOptions.ShowType.ALWAYS, showTypeValue);
    }
}
