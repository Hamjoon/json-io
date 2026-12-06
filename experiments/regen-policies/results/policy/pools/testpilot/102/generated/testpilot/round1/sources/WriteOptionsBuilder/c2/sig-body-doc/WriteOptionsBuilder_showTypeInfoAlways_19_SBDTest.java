package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#showTypeInfoAlways()}.
 */
public class WriteOptionsBuilder_showTypeInfoAlways_19_SBDTest {

    @Test
    public void testShowTypeInfoAlways() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.showTypeInfoAlways();

        // Build the WriteOptions instance
        WriteOptions options = builder.build();

        // Use reflection to read the private field that stores the setting
        Field showTypeInfoField = WriteOptions.class.getDeclaredField("showTypeInfo");
        showTypeInfoField.setAccessible(true);
        Object actual = showTypeInfoField.get(options);

        // Assert: the field should be set to WriteOptions.ShowType.ALWAYS
        assertEquals("showTypeInfo should be set to ALWAYS",
                WriteOptions.ShowType.ALWAYS, actual);
    }
}
