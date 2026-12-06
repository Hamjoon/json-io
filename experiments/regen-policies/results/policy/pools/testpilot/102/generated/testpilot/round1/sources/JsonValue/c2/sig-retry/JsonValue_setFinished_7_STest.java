package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link JsonValue#setFinished()}.
 *
 * <p>The original test failed because {@code JsonValue} is abstract and cannot be instantiated
 * directly, and the {@code getValue()} method is not defined on the abstract class.  To resolve
 * this we create a minimal concrete subclass that implements the required abstract members.
 * This subclass simply stores a payload object and returns it via {@code getValue()}.
 * The test then verifies that {@code setFinished()} correctly toggles the finished flag
 * without altering the stored payload.</p>
 */
public class JsonValue_setFinished_7_STest {

    /**
     * Minimal concrete implementation of {@link JsonValue} for testing purposes.
     */
    private static class TestJsonValue extends JsonValue {
        private Object payload;

        TestJsonValue(Object payload) {
            this.payload = payload;
        }

        @Override
        public Object getValue() {
            return payload;
        }

        @Override
        public void setValue(Object value) {
            this.payload = value;
        }

        // The only abstract method in JsonValue (as of json‑io 4.x) is getType().
        // Returning {@code null} is sufficient for the behaviour we are testing.
        @Override
        public JsonType getType() {
            return null;
        }
    }

    @Test
    public void testSetFinished() {
        // Arrange: create a JsonValue with an initial payload
        JsonValue jsonValue = new TestJsonValue("payload");

        // Pre‑condition: the JsonValue should not be marked as finished
        assertFalse("Initially finished flag must be false", jsonValue.isFinished());

        // Act: invoke setFinished()
        jsonValue.setFinished();

        // Assert: the finished flag is now true
        assertTrue("Finished flag should be true after setFinished()", jsonValue.isFinished());

        // Verify that calling setFinished() again does not change the state
        jsonValue.setFinished();
        assertTrue("Finished flag should remain true after subsequent setFinished()", jsonValue.isFinished());

        // Ensure that setFinished() does not alter the stored value
        assertEquals("The stored value must remain unchanged", "payload", jsonValue.getValue());
    }
}
