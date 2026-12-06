package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomOption_45_STest {

    @Test
    public void testAddCustomOption() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a custom option and capture the returned builder (should be the same instance)
        ReadOptionsBuilder returned = builder.addCustomOption("myKey", "myValue");

        // Assert: the builder returned is the same instance (fluent API)
        assertSame("addCustomOption should return the same builder instance for chaining", builder, returned);

        // Build the ReadOptions object
        ReadOptions options = builder.build();

        // Use reflection to obtain the internal custom options map (ReadOptions does not expose it publicly)
        Field customOptionsField = ReadOptions.class.getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customOptions = (Map<String, Object>) customOptionsField.get(options);

        // Verify that the map contains the key/value we added
        assertNotNull("Custom options map should not be null", customOptions);
        assertTrue("Custom options should contain the added key", customOptions.containsKey("myKey"));
        assertEquals("Custom option value should match the one supplied", "myValue", customOptions.get("myKey"));
    }
}
