package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import sun.misc.Unsafe;

/**
 * Fixed test for {@link JsonValue#isFinished()}.
 * <p>
 * The original test tried to instantiate {@code JsonValue} directly, but the class is abstract.
 * This version creates an instance via {@code Unsafe.allocateInstance}, which bypasses the
 * abstract‑class restriction while still giving us a real object on which we can test the
 * {@code isFinished()} behaviour.
 */
public class JsonValue_isFinished_6_SBTest {

    @Test
    public void testIsFinished() throws Exception {
        // Obtain an instance of Unsafe (the only supported way is via reflection)
        Unsafe unsafe = getUnsafe();

        // Allocate a JsonValue instance without invoking any constructor
        JsonValue jsonValue = (JsonValue) unsafe.allocateInstance(JsonValue.class);

        // By default the internal flag should be false
        assertFalse("isFinished() should be false for a newly created JsonValue", jsonValue.isFinished());

        // Use reflection to set the private 'isFinished' field to true
        Field finishedField = JsonValue.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        finishedField.setBoolean(jsonValue, true);

        // Now isFinished() should return true
        assertTrue("isFinished() should reflect the updated internal flag", jsonValue.isFinished());

        // Reset the flag back to false and verify again
        finishedField.setBoolean(jsonValue, false);
        assertFalse("isFinished() should reflect the reset internal flag", jsonValue.isFinished());
    }

    /**
     * Retrieves the singleton instance of {@link Unsafe} via reflection.
     *
     * @return the Unsafe instance
     * @throws Exception if the field cannot be accessed
     */
    private static Unsafe getUnsafe() throws Exception {
        Field f = Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (Unsafe) f.get(null);
    }
}
