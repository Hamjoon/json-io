package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_setFinished_7_STest {

    @Test
    public void testSetFinished() {
        // Create a fresh JsonValue instance – by default it should not be finished.
        JsonValue jsonValue = new JsonValue();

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
