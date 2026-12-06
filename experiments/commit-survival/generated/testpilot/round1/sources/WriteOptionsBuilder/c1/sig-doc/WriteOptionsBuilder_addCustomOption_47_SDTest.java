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

        // Add a custom option and verify it is stored
        WriteOptionsBuilder returned = builder.addCustomOption("myKey", "myValue");
        assertSame("addCustomOption should return the same builder for chaining", builder, returned);

        // Access the private customOptions map via reflection
        Field field = WriteOptionsBuilder.class.getDeclaredField("customOptions");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customOptions = (Map<String, Object>) field.get(builder);

        assertNotNull("customOptions map should have been created", customOptions);
        assertEquals("The value stored for 'myKey' should match the one added", "myValue", customOptions.get("myKey"));

        // Add the same key with a null value – this should remove the entry
        builder.addCustomOption("myKey", null);
        assertFalse("The entry for 'myKey' should be removed when a null value is supplied",
                customOptions.containsKey("myKey"));
    }
}
