package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_setFinished_7_STest {

    @Test
    public void testSetFinished() {
        // Arrange: create a JsonValue with an arbitrary payload
        JsonValue jsonValue = new JsonValue("payload");

        // Pre‑condition: the JsonValue should not be marked as finished yet
        assertFalse("JsonValue should initially be unfinished", jsonValue.isFinished());

        // Act: invoke the method under test
        jsonValue.setFinished();

        // Assert: after calling setFinished the JsonValue must report finished
        assertTrue("JsonValue should be marked as finished after setFinished()", jsonValue.isFinished());

        // Additional sanity check: calling setFinished again must leave the state unchanged (still true)
        jsonValue.setFinished();
        assertTrue("JsonValue should remain finished after a second setFinished()", jsonValue.isFinished());
    }
}
