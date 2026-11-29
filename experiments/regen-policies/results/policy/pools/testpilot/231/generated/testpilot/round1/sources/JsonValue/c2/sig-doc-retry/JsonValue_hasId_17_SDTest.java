package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the {@link JsonValue#hasId()} logic using a concrete subclass of {@link JsonValue}.
 * The library provides {@link JsonObject} as a concrete implementation, which is sufficient
 * for exercising the {@code hasId()} method.
 */
public class JsonValue_hasId_17_SDTest {

    @Test
    public void testHasId() {
        // Use a concrete subclass of JsonValue (JsonObject) for testing.
        JsonValue value = new JsonObject();

        // Default construction – JsonValue should start with id = -1 (invalid)
        assertFalse("Default JsonValue should not have a valid id", value.hasId());

        // Explicitly set id to 0 – still not a valid id
        value.id = 0;
        assertFalse("JsonValue with id 0 should not have a valid id", value.hasId());

        // Set id to a positive number – now it should be considered valid
        value.id = 1;
        assertTrue("JsonValue with id 1 should have a valid id", value.hasId());

        // Any positive id should be valid
        value.id = 12345;
        assertTrue("JsonValue with a large positive id should have a valid id", value.hasId());

        // Negative ids other than the initial -1 should also be invalid
        value.id = -5;
        assertFalse("JsonValue with a negative id other than -1 should not have a valid id", value.hasId());
    }
}
