package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomOption_45_STest {

    @Test
    public void testAddCustomOption() {
        // Arrange: create a builder and define a custom option
        String key = "customKey";
        String value = "customValue";

        // Act: add the custom option and build the ReadOptions instance
        ReadOptions options = new ReadOptionsBuilder()
                .addCustomOption(key, value)
                .build();

        // Assert: the custom option is present and correctly stored
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("Custom option value should match the one added",
                value, options.getCustomOption(key));
    }
}
