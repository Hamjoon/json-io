package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#addCustomOption(String, Object)}.
 */
public class ReadOptionsBuilder_addCustomOption_45_STest {

    @Test
    public void testAddCustomOption() throws Exception {
        // Arrange – create a builder and add two custom options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Object returnValue = builder.addCustomOption("firstKey", 42);
        // The method should be fluent and return the same builder instance
        assertSame("addCustomOption should return the same builder for chaining", builder, returnValue);

        builder.addCustomOption("secondKey", "value");

        // Act – build the ReadOptions instance
        Object readOptions = builder.build();
        assertNotNull("ReadOptions should not be null after build()", readOptions);

        // Assert – the custom options are stored correctly inside the built object.
        // The ReadOptions class keeps the custom options in a private Map<String,Object> field.
        Field customOptionsField = readOptions.getClass().getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customOptions = (Map<String, Object>) customOptionsField.get(readOptions);

        assertNotNull("Custom options map should be present", customOptions);
        assertEquals("There should be exactly two custom options", 2, customOptions.size());
        assertEquals("First custom option value should match", 42, customOptions.get("firstKey"));
        assertEquals("Second custom option value should match", "value", customOptions.get("secondKey"));
    }
}
