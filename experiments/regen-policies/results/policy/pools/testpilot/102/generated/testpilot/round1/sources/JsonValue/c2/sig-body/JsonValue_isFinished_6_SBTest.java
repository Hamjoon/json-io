package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link JsonValue#isFinished()} method.
 */
public class JsonValue_isFinished_6_SBTest {

    @Test
    public void testIsFinished() throws Exception {
        // Create an instance of JsonValue using its no‑arg constructor.
        JsonValue jsonValue = new JsonValue();

        // Access the private boolean field that backs the isFinished() method.
        Field finishedField = JsonValue.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);

        // Verify that when the field is true, isFinished() returns true.
        finishedField.setBoolean(jsonValue, true);
        assertTrue("isFinished() should return true when the internal flag is true",
                jsonValue.isFinished());

        // Verify that when the field is false, isFinished() returns false.
        finishedField.setBoolean(jsonValue, false);
        assertFalse("isFinished() should return false when the internal flag is false",
                jsonValue.isFinished());
    }
}
