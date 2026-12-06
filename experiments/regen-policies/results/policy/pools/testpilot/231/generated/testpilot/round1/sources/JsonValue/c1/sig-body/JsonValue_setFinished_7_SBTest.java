package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link JsonValue#setFinished()} method.
 */
public class JsonValue_setFinished_7_SBTest {

    @Test
    public void testSetFinished() throws Exception {
        // Arrange: create a JsonValue instance
        JsonValue jsonValue = new JsonValue();

        // Use reflection to access the private 'isFinished' field
        Field finishedField = JsonValue.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);

        // Pre‑condition: the flag should be false before calling setFinished()
        assertFalse("isFinished should be false before setFinished()", (boolean) finishedField.get(jsonValue));

        // Act: invoke the method under test
        jsonValue.setFinished();

        // Assert: the flag must now be true
        assertTrue("isFinished should be true after setFinished()", (boolean) finishedField.get(jsonValue));
    }
}
