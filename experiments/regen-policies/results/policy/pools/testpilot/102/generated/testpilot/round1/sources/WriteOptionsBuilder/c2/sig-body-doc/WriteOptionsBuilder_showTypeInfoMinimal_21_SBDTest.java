package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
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

        // Assert: the ShowType enum should be set to MINIMAL
        assertNotNull("WriteOptions should not be null", options);
        assertEquals("showTypeInfo should be set to MINIMAL",
                WriteOptions.ShowType.MINIMAL,
                options.showTypeInfo);
    }
}
