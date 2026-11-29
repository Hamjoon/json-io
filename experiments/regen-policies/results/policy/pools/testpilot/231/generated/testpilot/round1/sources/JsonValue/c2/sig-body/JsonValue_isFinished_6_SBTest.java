package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_isFinished_6_SBTest {

    @Test
    public void testIsFinished() throws Exception {
        // Create a JsonValue instance using the public no‑arg constructor
        JsonValue jsonValue = new JsonValue();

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
}
