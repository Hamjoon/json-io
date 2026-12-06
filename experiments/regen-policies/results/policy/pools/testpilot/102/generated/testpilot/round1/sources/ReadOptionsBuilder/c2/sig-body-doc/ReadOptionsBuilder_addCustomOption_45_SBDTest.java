package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomOption_45_SBDTest {

    @Test
    public void testAddCustomOption() throws Exception {
        // -----------------------------------------------------------------
        // 1. Adding a non‑null custom option stores the value.
        // -----------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addCustomOption("myKey", "myValue");
        ReadOptions opts = builder.build();

        // Access the private customOptions map via reflection (no public getter exists).
        Field customMapField = opts.getClass().getDeclaredField("customOptions");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) customMapField.get(opts);

        assertNotNull("customOptions map should not be null", customMap);
        assertEquals("myValue", customMap.get("myKey"));

        // -----------------------------------------------------------------
        // 2. Adding a null value removes the key from the map.
        // -----------------------------------------------------------------
        builder.addCustomOption("myKey", null);
        ReadOptions optsAfterRemoval = builder.build();

        Field customMapField2 = optsAfterRemoval.getClass().getDeclaredField("customOptions");
        customMapField2.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap2 = (Map<String, Object>) customMapField2.get(optsAfterRemoval);

        assertFalse("customOptions map should not contain the key after removal", customMap2.containsKey("myKey"));

        // -----------------------------------------------------------------
        // 3. Supplying a null key must throw JsonIoException.
        // -----------------------------------------------------------------
        try {
            builder.addCustomOption(null, "value");
            fail("Expected JsonIoException when key is null");
        } catch (JsonIoException e) {
            // expected exception – verify the message is meaningful
            assertTrue(e.getMessage().contains("Custom option key must not be null"));
        }
    }
}
