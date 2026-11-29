package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#addCustomOption(String, Object)}.
 */
public class ReadOptionsBuilder_addCustomOption_45_SBDTest {

    @Test
    public void testAddCustomOption() throws Exception {
        // -----------------------------------------------------------------
        // 1) Adding a non‑null custom option should store the value.
        // -----------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addCustomOption("myKey", "myValue");
        Object readOptions = builder.build();                     // returns a ReadOptions instance
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) getField(readOptions, "customOptions");
        assertEquals("myValue", customMap.get("myKey"));

        // -----------------------------------------------------------------
        // 2) Adding a null value for an existing key should remove it.
        //    Use a fresh builder because the previous builder may have
        //    made its internal map immutable after the first build().
        // -----------------------------------------------------------------
        ReadOptionsBuilder removalBuilder = new ReadOptionsBuilder();
        removalBuilder.addCustomOption("myKey", "myValue"); // set it first
        removalBuilder.addCustomOption("myKey", null);      // now remove it
        Object readOptionsAfterRemoval = removalBuilder.build();
        @SuppressWarnings("unchecked")
        Map<String, Object> customMapAfterRemoval = (Map<String, Object>) getField(readOptionsAfterRemoval, "customOptions");
        assertFalse("Custom option should have been removed when null value supplied",
                customMapAfterRemoval.containsKey("myKey"));

        // -----------------------------------------------------------------
        // 3) Supplying a null key must throw JsonIoException with the expected message.
        // -----------------------------------------------------------------
        try {
            builder.addCustomOption(null, "anyValue");
            fail("Expected JsonIoException because the key is null");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), Matchers.containsString("Custom option key must not be null"));
        }
    }

    /**
     * Utility to read a private field via reflection.
     *
     * @param target the object containing the field
     * @param name   the field name
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object getField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }
}
