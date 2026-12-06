package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_19_SBDTest {

    @Test
    public void testShowTypeInfoNever() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.showTypeInfoNever();

        // Use reflection to obtain the private 'options' field from the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);
        assertNotNull("The internal WriteOptions instance should not be null", optionsObj);
        assertTrue("The internal options object should be of type WriteOptions", optionsObj instanceof WriteOptions);

        // From the WriteOptions instance, read the 'showTypeInfo' enum field
        Field showTypeInfoField = WriteOptions.class.getDeclaredField("showTypeInfo");
        showTypeInfoField.setAccessible(true);
        Object showTypeInfoValue = showTypeInfoField.get(optionsObj);

        // Assert that the enum value is WriteOptions.ShowType.NEVER
        assertEquals("showTypeInfo should be set to NEVER after calling showTypeInfoNever()",
                WriteOptions.ShowType.NEVER, showTypeInfoValue);
    }
}
