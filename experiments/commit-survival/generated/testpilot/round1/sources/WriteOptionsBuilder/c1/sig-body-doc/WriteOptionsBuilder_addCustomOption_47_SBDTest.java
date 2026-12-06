package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomOption_47_SBDTest {

    @Test
    public void testAddCustomOption() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // add a custom option and verify it is stored
        builder.addCustomOption("key1", "value1");
        Map<String, Object> customMap = getCustomOptionsMap(builder);
        assertEquals("value1", customMap.get("key1"));

        // replace the same key with a different value
        builder.addCustomOption("key1", 123);
        assertEquals(123, customMap.get("key1"));

        // remove the option by passing null as the value
        builder.addCustomOption("key1", null);
        assertFalse(customMap.containsKey("key1"));

        // passing a null key must throw JsonIoException
        try {
            builder.addCustomOption(null, "something");
            fail("Expected JsonIoException when key is null");
        } catch (JsonIoException e) {
            // expected exception
        }
    }

    /**
     * Uses reflection to obtain the internal customOptions map from a WriteOptionsBuilder instance.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> getCustomOptionsMap(WriteOptionsBuilder builder) throws Exception {
        // Access the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'customOptions' field inside the options object
        Field customOptionsField = options.getClass().getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        return (Map<String, Object>) customOptionsField.get(options);
    }
}
