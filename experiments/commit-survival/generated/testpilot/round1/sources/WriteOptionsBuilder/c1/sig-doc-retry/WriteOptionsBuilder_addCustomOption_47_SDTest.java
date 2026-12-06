package com.cedarsoftware.io;

import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomOption_47_SDTest {

    @Test
    public void testAddCustomOption() {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Add a custom option and verify it is stored
        WriteOptionsBuilder returned = builder.addCustomOption("myKey", "myValue");
        assertSame("addCustomOption should return the same builder for chaining", builder, returned);

        // Build the options and inspect the custom options map via the public API
        WriteOptions options = builder.build();
        Map<String, Object> customOptions = options.getCustomOptions();

        assertNotNull("customOptions map should have been created", customOptions);
        assertEquals("The value stored for 'myKey' should match the one added",
                "myValue", customOptions.get("myKey"));

        // Add the same key with a null value – this should remove the entry
        builder.addCustomOption("myKey", null);
        options = builder.build();
        customOptions = options.getCustomOptions();

        assertFalse("The entry for 'myKey' should be removed when a null value is supplied",
                customOptions.containsKey("myKey"));
    }
}
