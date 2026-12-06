package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReadOptionsBuilder_addCustomOption_45_SBTest {

    @Test
    public void testAddCustomOption() {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // 1. Adding a non‑null custom option stores the value
        builder.addCustomOption("key1", "value1");
        assertEquals("value1", builder.build().getCustomOption("key1"));

        // 2. Adding another value for the same key overwrites the previous one
        builder.addCustomOption("key1", 123);
        assertEquals(123, builder.build().getCustomOption("key1"));

        // 3. Adding a null value removes the key from the custom options
        builder.addCustomOption("key1", null);
        assertNull(builder.build().getCustomOption("key1"));

        // 4. Supplying a null key must throw JsonIoException
        try {
            builder.addCustomOption(null, "something");
            fail("Expected JsonIoException when key is null");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), Matchers.containsString("Custom option key must not be null"));
        }
    }
}
