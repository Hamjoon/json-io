package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_setFinished_7_STest {

    @Test
    public void testSetFinished() {
        // JsonValue is abstract, so we use a concrete subclass (JsonObject) for testing.
        JsonObject jsonValue = new JsonObject();

        // Verify the initial state.
        assertFalse("JsonValue should not be finished initially", jsonValue.isFinished());

        // Invoke the method under test.
        jsonValue.setFinished();

        // Verify that the finished flag is now true.
        assertTrue("JsonValue should be marked as finished after setFinished()", jsonValue.isFinished());

        // Calling setFinished() again must leave the state unchanged (still true) and not throw.
        jsonValue.setFinished();
        assertTrue("JsonValue should remain finished after a second call to setFinished()", jsonValue.isFinished());
    }
}
