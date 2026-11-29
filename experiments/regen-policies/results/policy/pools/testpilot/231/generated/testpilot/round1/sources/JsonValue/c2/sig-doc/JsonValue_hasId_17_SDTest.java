package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_hasId_17_SDTest {

    @Test
    public void testHasId() {
        // Default construction – JsonValue should start with id = -1 (invalid)
        JsonValue defaultValue = new JsonValue();
        assertFalse("Default JsonValue should not have a valid id", defaultValue.hasId());

        // Explicitly set id to 0 – still not a valid id
        defaultValue.id = 0;
        assertFalse("JsonValue with id 0 should not have a valid id", defaultValue.hasId());

        // Set id to a positive number – now it should be considered valid
        defaultValue.id = 1;
        assertTrue("JsonValue with id 1 should have a valid id", defaultValue.hasId());

        // Any positive id should be valid
        defaultValue.id = 12345;
        assertTrue("JsonValue with a large positive id should have a valid id", defaultValue.hasId());

        // Negative ids other than the initial -1 should also be invalid
        defaultValue.id = -5;
        assertFalse("JsonValue with a negative id other than -1 should not have a valid id", defaultValue.hasId());
    }
}
