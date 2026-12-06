package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoAlways_18_SBTest {

    @Test
    public void testShowTypeInfoAlways() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.showTypeInfoAlways();

        // Build the options object to inspect its state
        WriteOptions options = builder.build();

        // Use reflection to read the private 'showTypeInfo' field
        Field field = WriteOptions.class.getDeclaredField("showTypeInfo");
        field.setAccessible(true);
        WriteOptions.ShowType actual = (WriteOptions.ShowType) field.get(options);

        // Assert: the field must be set to ALWAYS
        assertEquals("showTypeInfo should be set to ALWAYS after calling showTypeInfoAlways()",
                WriteOptions.ShowType.ALWAYS, actual);
    }
}
