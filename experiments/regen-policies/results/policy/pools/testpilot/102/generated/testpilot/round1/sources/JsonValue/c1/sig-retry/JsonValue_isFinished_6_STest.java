package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#isFinished()}.
 */
public class JsonValue_isFinished_6_STest {

    @Test
    public void testIsFinished() throws Exception {
        // Create a concrete instance of the abstract JsonValue using an anonymous subclass.
        JsonValue jsonValue = new JsonValue(null) {
            // No additional behaviour needed for this test.
        };

        // By default the "finished" flag should be false
        assertFalse("Initially isFinished() should return false", jsonValue.isFinished());

        // Use reflection to set the private 'finished' field to true
        Field finishedField = JsonValue.class.getDeclaredField("finished");
        finishedField.setAccessible(true);
        finishedField.setBoolean(jsonValue, true);

        // Now isFinished() should return true
        assertTrue("After setting the flag, isFinished() should return true", jsonValue.isFinished());
    }
}
