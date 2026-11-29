package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptions.ShowType;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoAlways_18_SBDTest {

    @Test
    public void testShowTypeInfoAlways() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.showTypeInfoAlways();

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);
        assertNotNull("The internal WriteOptions instance should not be null", optionsObj);
        assertTrue("The internal options object should be of type WriteOptions",
                optionsObj instanceof WriteOptions);

        // Use the public getter to read the show‑type‑info setting
        WriteOptions options = (WriteOptions) optionsObj;
        ShowType actual = options.getShowTypeInfo();

        // Assert: the value must be the enum constant ALWAYS
        assertEquals("showTypeInfo should be set to ALWAYS after calling showTypeInfoAlways()",
                ShowType.ALWAYS, actual);
    }
}
