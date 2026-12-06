package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_setFinished_7_SBTest {

    @Test
    public void testSetFinished() {
        // Arrange: create a concrete JsonValue instance (JsonObject is a concrete subclass)
        JsonObject jsonValue = new JsonObject();

        // Pre‑condition: the object should not be marked as finished yet
        assertFalse("Initially, JsonValue should not be finished", jsonValue.isFinished());

        // Act: invoke the method under test
        jsonValue.setFinished();

        // Assert: the internal flag must now be true
        assertTrue("After calling setFinished(), JsonValue should be finished", jsonValue.isFinished());
    }
}
