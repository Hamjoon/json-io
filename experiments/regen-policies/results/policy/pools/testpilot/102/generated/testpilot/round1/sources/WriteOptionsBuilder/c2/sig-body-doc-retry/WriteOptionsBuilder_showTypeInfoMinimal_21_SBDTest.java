package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_21_SBDTest {

    @Test
    public void testShowTypeInfoMinimal() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.showTypeInfoMinimal();

        // Use reflection to obtain the private 'options' field from the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        WriteOptions options = (WriteOptions) optionsField.get(builder);
        assertNotNull("WriteOptions should not be null", options);

        // Use reflection to obtain the private 'showTypeInfo' field from WriteOptions
        Field showTypeInfoField = WriteOptions.class.getDeclaredField("showTypeInfo");
        showTypeInfoField.setAccessible(true);
        WriteOptions.ShowType actual = (WriteOptions.ShowType) showTypeInfoField.get(options);

        // Assert: the ShowType enum should be set to MINIMAL
        assertEquals("showTypeInfo should be set to MINIMAL",
                WriteOptions.ShowType.MINIMAL,
                actual);
    }
}
