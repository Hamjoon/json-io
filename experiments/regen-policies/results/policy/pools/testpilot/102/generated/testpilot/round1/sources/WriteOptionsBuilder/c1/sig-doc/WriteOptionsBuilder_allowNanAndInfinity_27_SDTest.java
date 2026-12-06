package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code allowNanAndInfinity(boolean)} method of {@link WriteOptionsBuilder}.
 */
public class WriteOptionsBuilder_allowNanAndInfinity_27_SDTest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // Verify that the builder returns itself for chaining
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.allowNanAndInfinity(true);
        assertSame("allowNanAndInfinity should return the same builder instance for chaining",
                builder, returned);

        // Build options with the flag set to true
        WriteOptions optsTrue = builder.allowNanAndInfinity(true).build();

        // Build options with the flag set to false
        WriteOptions optsFalse = builder.allowNanAndInfinity(false).build();

        // Use reflection to read the private field 'allowNanAndInfinity' from WriteOptions
        Field flagField = WriteOptions.class.getDeclaredField("allowNanAndInfinity");
        flagField.setAccessible(true);

        boolean flagTrue = (Boolean) flagField.get(optsTrue);
        boolean flagFalse = (Boolean) flagField.get(optsFalse);

        assertTrue("allowNanAndInfinity should be true when set to true", flagTrue);
        assertFalse("allowNanAndInfinity should be false when set to false", flagFalse);
    }
}
