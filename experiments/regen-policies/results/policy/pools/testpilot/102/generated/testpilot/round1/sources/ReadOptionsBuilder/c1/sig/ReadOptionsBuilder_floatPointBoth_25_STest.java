package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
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
        // Create a fresh builder – the internal flag should be false by default.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        assertFalse("floatPointBoth flag should be false before invocation",
                (Boolean) getPrivateField(builder, "floatPointBoth"));

        // Invoke the method under test.
        ReadOptionsBuilder returned = builder.floatPointBoth();

        // The method must return the same builder instance to support fluent chaining.
        assertSame("floatPointBoth() should return the same builder instance", builder, returned);

        // After invocation the internal flag must be true.
        assertTrue("floatPointBoth flag should be true after invocation",
                (Boolean) getPrivateField(builder, "floatPointBoth"));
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
