package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link WriteOptionsBuilder#allowNanAndInfinity(boolean)} method.
 */
public class WriteOptionsBuilder_allowNanAndInfinity_26_SBDTest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // Arrange: create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable the allowNanAndInfinity flag
        builder.allowNanAndInfinity(true);

        // Use reflection to obtain the internal WriteOptions instance
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Verify that the flag inside WriteOptions is now true
        Field flagField = options.getClass().getDeclaredField("allowNanAndInfinity");
        flagField.setAccessible(true);
        boolean flagValue = (Boolean) flagField.get(options);

        assertTrue("allowNanAndInfinity should be true after calling allowNanAndInfinity(true)", flagValue);
    }
}
