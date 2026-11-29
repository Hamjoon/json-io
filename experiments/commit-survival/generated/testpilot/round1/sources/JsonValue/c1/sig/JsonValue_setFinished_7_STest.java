package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code setFinished()} method of {@link JsonValue}.
 * The test verifies that the internal {@code finished} flag is initially {@code false},
 * becomes {@code true} after invoking {@code setFinished()}, and remains {@code true}
 * on subsequent calls.
 */
public class JsonValue_setFinished_7_STest {

    @Test
    public void testSetFinished() throws Exception {
        // Create an instance of JsonValue using the no‑arg constructor (public or otherwise)
        JsonValue jsonValue = JsonValue.class.getDeclaredConstructor().newInstance();

        // Access the private 'finished' field via reflection
        Field finishedField = JsonValue.class.getDeclaredField("finished");
        finishedField.setAccessible(true);

        // Verify the initial state is false (default for a boolean field)
        assertEquals("finished flag should start as false", false, finishedField.get(jsonValue));

        // Invoke the method under test
        jsonValue.setFinished();

        // Verify the flag is now true
        assertEquals("finished flag should be true after setFinished()", true, finishedField.get(jsonValue));

        // Call setFinished() again to ensure the operation is idempotent
        jsonValue.setFinished();
        assertEquals("finished flag should remain true after a second call", true, finishedField.get(jsonValue));
    }
}
