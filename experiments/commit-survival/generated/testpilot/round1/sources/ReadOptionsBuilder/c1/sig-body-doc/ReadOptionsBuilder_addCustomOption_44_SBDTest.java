package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReadOptionsBuilder_addCustomOption_44_SBDTest {

    @Test
    public void testAddCustomOption() {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // 1. Add a non‑null custom option and verify it is stored
        builder.addCustomOption("key1", "value1");
        assertEquals("value1", builder.build().customOptions.get("key1"));

        // 2. Add another option of a different type
        builder.addCustomOption("key2", 123);
        assertEquals(123, builder.build().customOptions.get("key2"));

        // 3. Replace an existing option value
        builder.addCustomOption("key1", "newValue");
        assertEquals("newValue", builder.build().customOptions.get("key1"));

        // 4. Remove an option by supplying a null value
        builder.addCustomOption("key1", null);
        assertFalse(builder.build().customOptions.containsKey("key1"));

        // 5. Verify that a null key triggers the expected exception
        try {
            builder.addCustomOption(null, "something");
            fail("Expected JsonIoException when key is null");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), Matchers.containsString("Custom option key must not be null"));
        }
    }
}
