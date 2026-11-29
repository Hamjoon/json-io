package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_21_SBTest {

    @Test
    public void testShowTypeInfoMinimal() throws Exception {
        // Arrange: create a new builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.showTypeInfoMinimal();

        // Use reflection to obtain the private 'options' field from the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);
        assertNotNull("The internal WriteOptions instance should not be null", optionsObj);
        assertTrue("The internal options object should be of type WriteOptions", optionsObj instanceof WriteOptions);

        // Use reflection to read the 'showTypeInfo' field from the WriteOptions instance
        Field showTypeInfoField = WriteOptions.class.getDeclaredField("showTypeInfo");
        showTypeInfoField.setAccessible(true);
        Object showTypeInfoValue = showTypeInfoField.get(optionsObj);

        // Assert: the showTypeInfo should be set to WriteOptions.ShowType.MINIMAL
        assertEquals("showTypeInfo should be set to MINIMAL after calling showTypeInfoMinimal()",
                WriteOptions.ShowType.MINIMAL, showTypeInfoValue);
    }
}
