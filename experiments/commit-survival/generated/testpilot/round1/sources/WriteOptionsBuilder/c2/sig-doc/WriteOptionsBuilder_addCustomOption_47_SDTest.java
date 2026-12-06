package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomOption_47_SDTest {

    @Test
    public void testAddCustomOption() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Use reflection to obtain the private customOptions map
        Field customOptionsField = WriteOptionsBuilder.class.getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customOptions = (Map<String, Object>) customOptionsField.get(builder);

        // Initially the map should be empty
        assertTrue("Custom options map should start empty", customOptions.isEmpty());

        // Add a custom option and verify it is stored
        builder.addCustomOption("myKey", "myValue");
        assertEquals("Map should contain exactly one entry after addition", 1, customOptions.size());
        assertTrue("Map should contain the added key", customOptions.containsKey("myKey"));
        assertEquals("Value associated with the key should match", "myValue", customOptions.get("myKey"));

        // Add another option and verify both are present
        builder.addCustomOption("secondKey", 123);
        assertEquals("Map should contain two entries after second addition", 2, customOptions.size());
        assertEquals("Second value should be stored correctly", 123, customOptions.get("secondKey"));

        // Remove the first option by passing null as the value
        builder.addCustomOption("myKey", null);
        assertFalse("Map should no longer contain the removed key", customOptions.containsKey("myKey"));
        assertEquals("Map should now contain only one entry", 1, customOptions.size());
        assertTrue("Remaining key should be 'secondKey'", customOptions.containsKey("secondKey"));
    }
}
