package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link JsonValue#isFinished()} method.
 *
 * The {@code JsonValue} class does not expose a public mutator for the
 * {@code finished} flag, therefore the test uses reflection to inspect the
 * default state and to change the internal flag. The test verifies that:
 *
 * <ul>
 *   <li>Immediately after construction the value is not finished.</li>
 *   <li>After the internal {@code finished} field is set to {@code true},
 *       {@code isFinished()} returns {@code true}.</li>
 * </ul>
 *
 * {@code JsonValue} is abstract, so we use a concrete subclass
 * {@link JsonObject} for the instantiation.
 */
public class JsonValue_isFinished_6_STest {

    @Test
    public void testIsFinished() throws Exception {
        // JsonValue is abstract – use a concrete subclass that inherits the flag.
        JsonObject jsonValue = new JsonObject();

        // By contract the newly created JsonValue should not be finished
        assertFalse("New JsonValue should report not finished", jsonValue.isFinished());

        // Use reflection to flip the private 'finished' flag to true
        Field finishedField = JsonValue.class.getDeclaredField("finished");
        finishedField.setAccessible(true);
        finishedField.setBoolean(jsonValue, true);

        // Now isFinished() must reflect the updated state
        assertTrue("JsonValue should report finished after flag is set", jsonValue.isFinished());
    }
}
