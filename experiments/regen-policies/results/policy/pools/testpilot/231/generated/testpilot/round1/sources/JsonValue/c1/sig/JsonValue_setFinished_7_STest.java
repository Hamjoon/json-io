package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_setFinished_7_STest {

    @Test
    public void testSetFinished() {
        // Arrange: create a JsonValue with an initial value
        JsonValue jsonValue = new JsonValue("initial");

        // Pre‑condition: the JsonValue should not be finished yet
        assertFalse("JsonValue should not be finished before setFinished()", jsonValue.isFinished());

        // Act: mark the JsonValue as finished
        jsonValue.setFinished();

        // Assert: the finished flag is now true
        assertTrue("JsonValue should be finished after setFinished()", jsonValue.isFinished());

        // Act again: call setFinished a second time (should be idempotent)
        jsonValue.setFinished();

        // Assert: the flag remains true and no exception is thrown
        assertTrue("JsonValue should remain finished after a second setFinished()", jsonValue.isFinished());
    }
}
