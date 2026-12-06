package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_setFinished_7_STest {

    @Test
    public void testSetFinished() {
        // Arrange: create a JsonValue with an initial payload
        JsonValue jsonValue = new JsonValue("payload");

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
