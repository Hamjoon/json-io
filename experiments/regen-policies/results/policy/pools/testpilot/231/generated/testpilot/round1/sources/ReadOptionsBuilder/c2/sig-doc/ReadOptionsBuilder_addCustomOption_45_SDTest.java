package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomOption_45_SDTest {

    @Test
    public void testAddCustomOption() throws Exception {
        // Arrange: create a builder and add a custom option
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String key = "customKey";
        String value = "customValue";

        // Act: add the custom option and build the ReadOptions instance
        builder.addCustomOption(key, value);
        Object readOptions = builder.build(); // the concrete type is ReadOptions

        // Assert: the custom option is stored inside the built ReadOptions
        // The ReadOptions class keeps its custom options in a private Map<String,Object> field.
        Field customOptionsField = readOptions.getClass().getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customOptions = (Map<String, Object>) customOptionsField.get(readOptions);

        assertNotNull("Custom options map should not be null", customOptions);
        assertTrue("Custom options should contain the added key", customOptions.containsKey(key));
        assertEquals("Custom option value should match the one added", value, customOptions.get(key));
    }
}
