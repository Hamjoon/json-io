package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_isFinished_6_STest {

    @Test
    public void testIsFinished() {
        // Create a JsonValue instance with an arbitrary payload.
        JsonValue jsonValue = new JsonValue("sample payload");

        // By default a newly created JsonValue should not be marked as finished.
        assertFalse("New JsonValue should not be finished", jsonValue.isFinished());

        // Mark the JsonValue as finished and verify the state changes accordingly.
        jsonValue.setFinished(true);
        assertTrue("JsonValue should be finished after setFinished(true)", jsonValue.isFinished());

        // Reset the finished flag to false and verify again.
        jsonValue.setFinished(false);
        assertFalse("JsonValue should not be finished after setFinished(false)", jsonValue.isFinished());
    }
}
