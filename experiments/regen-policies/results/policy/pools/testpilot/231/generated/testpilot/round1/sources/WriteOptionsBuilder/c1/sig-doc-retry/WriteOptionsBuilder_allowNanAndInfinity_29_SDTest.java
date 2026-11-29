package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_allowNanAndInfinity_29_SDTest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // Create a fresh builder and enable the option
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.allowNanAndInfinity(true);

        // The flag lives inside the WriteOptions instance that the builder holds.
        // Obtain that instance via the builder's build() method.
        WriteOptions opts = builder.build();

        // Access the private field that stores the flag.
        Field flagField = WriteOptions.class.getDeclaredField("allowNanAndInfinity");
        flagField.setAccessible(true);

        // Verify the flag is true after enabling it.
        assertTrue("allowNanAndInfinity should be true after enabling it",
                (Boolean) flagField.get(opts));

        // Disable the option and verify the flag flips to false.
        builder.allowNanAndInfinity(false);
        opts = builder.build(); // re‑obtain the (updated) options instance
        assertFalse("allowNanAndInfinity should be false after disabling it",
                (Boolean) flagField.get(opts));
    }
}
