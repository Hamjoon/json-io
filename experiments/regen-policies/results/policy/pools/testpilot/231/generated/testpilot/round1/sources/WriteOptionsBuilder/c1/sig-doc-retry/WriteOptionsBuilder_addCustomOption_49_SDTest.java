package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomOption_49_SDTest {

    @Test
    public void testAddCustomOption() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Add a custom option and verify it is stored
        builder.addCustomOption("myKey", "myValue");

        // Use reflection to reach the private 'customOptions' field
        Field field = WriteOptionsBuilder.class.getDeclaredField("customOptions");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) field.get(builder);

        assertNotNull("customOptions map should be created after first add", customMap);
        assertEquals("myValue", customMap.get("myKey"));

        // Adding a null value for the same key should remove the entry
        builder.addCustomOption("myKey", null);
        assertFalse("customOptions map should no longer contain the key after removal", customMap.containsKey("myKey"));

        // Verify that the method returns the same builder instance for chaining
        WriteOptionsBuilder returned = builder.addCustomOption("anotherKey", 42);
        assertSame("addCustomOption should return the same builder for chaining", builder, returned);
        assertEquals(42, customMap.get("anotherKey"));
    }
}
