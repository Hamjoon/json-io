package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link JsonValue#isFinished()}.
 *
 * <p>The original test attempted to instantiate the abstract {@code JsonValue}
 * class directly and called a non‑existent {@code nextChar()} method.  The
 * concrete implementation that provides the parsing cursor functionality is
 * {@link JsonValueReader}.  This test now uses that concrete class and verifies
 * the behaviour of {@code isFinished()} for a normal JSON document and for an
 * empty input string.</p>
 */
public class JsonValue_isFinished_6_STest {

    @Test
    public void testIsFinished() {
        // Create a JsonValueReader with a simple JSON document.
        JsonValueReader json = new JsonValueReader("{}");

        // Initially the parser has not consumed any characters, so it must not be finished.
        assertFalse("JsonValue should not be finished before any characters are read",
                json.isFinished());

        // Consume characters one by one until the parser reports it is finished.
        // JsonValueReader provides a nextChar() method that advances the internal cursor.
        while (!json.isFinished()) {
            json.nextChar();   // advance the cursor
        }

        // After all characters have been consumed, isFinished() must return true.
        assertTrue("JsonValue should be finished after all characters are consumed",
                json.isFinished());

        // Edge case: an empty JSON string should be finished immediately.
        JsonValueReader empty = new JsonValueReader("");
        assertTrue("JsonValue constructed with an empty string should be finished",
                empty.isFinished());
    }
}
