package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_isFinished_6_STest {

    @Test
    public void testIsFinished() {
        // Create a JsonValue with a simple JSON document.
        JsonValue json = new JsonValue("{}");

        // Initially the parser has not consumed any characters, so it must not be finished.
        assertFalse("JsonValue should not be finished before any characters are read", json.isFinished());

        // Consume characters one by one until the parser reports it is finished.
        // JsonValue provides a nextChar() method that advances the internal cursor.
        while (!json.isFinished()) {
            json.nextChar();   // advance the cursor
        }

        // After all characters have been consumed, isFinished() must return true.
        assertTrue("JsonValue should be finished after all characters are consumed", json.isFinished());

        // Edge case: an empty JSON string should be finished immediately.
        JsonValue empty = new JsonValue("");
        assertTrue("JsonValue constructed with an empty string should be finished", empty.isFinished());
    }
}
