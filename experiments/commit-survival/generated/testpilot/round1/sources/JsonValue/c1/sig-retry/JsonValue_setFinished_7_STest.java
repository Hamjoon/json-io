package com.cedarsoftware.io;

import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests the {@code setFinished()} method of {@link JsonValue}.
 * The test verifies that the internal {@code finished} flag is initially {@code false},
 * becomes {@code true} after invoking {@code setFinished()}, and remains {@code true}
 * on subsequent calls.
 */
public class JsonValue_setFinished_7_STest {

    @Test
    public void testSetFinished() throws Exception {
        // JsonValue does not have a public no‑arg constructor.
        // Use the (Object, JsonWriter) constructor that the library provides.
        JsonWriter writer = new JsonWriter();                     // a simple writer instance
        Constructor<JsonValue> ctor = JsonValue.class
                .getDeclaredConstructor(Object.class, JsonWriter.class);
        ctor.setAccessible(true);
        JsonValue jsonValue = ctor.newInstance(null, writer);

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
