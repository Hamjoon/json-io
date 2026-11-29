package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomOption_47_STest {

    @Test
    public void testAddCustomOption() {
        // Arrange: create a builder instance
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // Act: add a custom option and build the WriteOptions
        String key = "customKey";
        String value = "customValue";
        builder.addCustomOption(key, value);
        WriteOptions options = builder.build();

        // Assert: the custom option is present and correctly stored
        assertNotNull("WriteOptions should not be null", options);
        assertEquals("Custom option value should match the one added",
                     value, options.getCustomOption(key));
    }
}
