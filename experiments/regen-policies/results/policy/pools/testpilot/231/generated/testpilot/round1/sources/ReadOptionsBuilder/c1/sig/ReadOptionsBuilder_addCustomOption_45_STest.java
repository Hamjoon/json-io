package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomOption_45_STest {

    @Test
    public void testAddCustomOption() {
        // Arrange: create a builder and a test key/value
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String testKey = "customKey";
        String testValue = "customValue";

        // Act: add the custom option and build the ReadOptions instance
        builder.addCustomOption(testKey, testValue);
        ReadOptions options = builder.build();

        // Assert: the custom option is present and correctly stored
        assertNotNull("ReadOptions should not be null", options);
        Object retrieved = options.getCustomOption(testKey);
        assertEquals("The value retrieved from ReadOptions must match the one added", testValue, retrieved);
    }
}
