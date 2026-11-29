package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#floatPointBoth()}.
 */
public class ReadOptionsBuilder_floatPointBoth_25_STest {

    /**
     * Verify that {@code floatPointBoth()} toggles the internal flag that controls
     * the floating‑point handling mode and that the method returns the same builder
     * instance (fluent API).
     */
    @Test
    public void testFloatPointBoth() throws Exception {
        // Create a fresh builder – the internal mode should not be BOTH by default.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // The builder stores the mode in a private field called "floatPointMode".
        // Before calling the method it must be something other than BOTH.
        Object modeBefore = getPrivateField(builder, "floatPointMode");
        assertNotNull("floatPointMode field should exist", modeBefore);
        assertNotEquals("floatPointMode should not be BOTH before invocation",
                ReadOptionsBuilder.FloatPointMode.BOTH, modeBefore);

        // Invoke the method under test.
        ReadOptionsBuilder returned = builder.floatPointBoth();

        // The method must return the same builder instance to support fluent chaining.
        assertSame("floatPointBoth() should return the same builder instance", builder, returned);

        // After invocation the internal mode must be BOTH.
        Object modeAfter = getPrivateField(builder, "floatPointMode");
        assertEquals("floatPointMode should be BOTH after invocation",
                ReadOptionsBuilder.FloatPointMode.BOTH, modeAfter);
    }

    /**
     * Utility to read a private field via reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the private field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
