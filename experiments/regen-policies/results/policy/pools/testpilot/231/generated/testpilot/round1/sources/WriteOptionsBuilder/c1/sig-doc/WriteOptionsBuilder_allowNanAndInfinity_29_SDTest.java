package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_allowNanAndInfinity_29_SDTest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // Create a fresh builder and enable the option
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.allowNanAndInfinity(true);

        // Verify the internal flag was set to true
        Field flagField = WriteOptionsBuilder.class.getDeclaredField("allowNanAndInfinity");
        flagField.setAccessible(true);
        assertTrue("allowNanAndInfinity should be true after enabling it", (Boolean) flagField.get(builder));

        // Disable the option and verify the flag flips to false
        builder.allowNanAndInfinity(false);
        assertFalse("allowNanAndInfinity should be false after disabling it", (Boolean) flagField.get(builder));
    }
}
