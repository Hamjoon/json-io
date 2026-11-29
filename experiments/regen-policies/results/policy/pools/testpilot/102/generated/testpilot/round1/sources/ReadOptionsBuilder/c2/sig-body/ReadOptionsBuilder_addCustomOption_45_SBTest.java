package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_addCustomOption_45_SBTest {

    @Test
    public void testAddCustomOption() throws Exception {
        // create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // 1. add a custom option and verify it is stored
        builder.addCustomOption("myKey", "firstValue");
        Map<String, Object> customMap = getCustomOptionsMap(builder);
        assertEquals("firstValue", customMap.get("myKey"));

        // 2. update the same key with a new value and verify the update
        builder.addCustomOption("myKey", "secondValue");
        assertEquals("secondValue", customMap.get("myKey"));

        // 3. pass a null value to remove the key and verify removal
        builder.addCustomOption("myKey", null);
        assertFalse(customMap.containsKey("myKey"));

        // 4. passing a null key must throw JsonIoException with the correct message
        try {
            builder.addCustomOption(null, "anyValue");
            fail("Expected JsonIoException when key is null");
        } catch (Exception e) {
            assertTrue(e instanceof JsonIoException);
            assertEquals("Custom option key must not be null.", e.getMessage());
        }
    }

    /**
     * Uses reflection to obtain the internal customOptions map from a ReadOptionsBuilder instance.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> getCustomOptionsMap(ReadOptionsBuilder builder) throws Exception {
        // ReadOptionsBuilder has a private field named 'options'
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The 'options' object (likely ReadOptions) has a private field named 'customOptions'
        Field customOptionsField = options.getClass().getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        return (Map<String, Object>) customOptionsField.get(options);
    }
}
