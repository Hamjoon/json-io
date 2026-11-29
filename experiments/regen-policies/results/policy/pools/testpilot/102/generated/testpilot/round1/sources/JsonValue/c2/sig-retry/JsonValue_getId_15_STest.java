package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getId_15_STest {

    @Test
    public void testGetId() {
        // Create a JsonValue with an explicit id using an anonymous concrete subclass
        long expectedId = 123456789L;
        JsonValue jsonValueWithId = new JsonValue("sample string",
                                                  JsonValue.Type.STRING,
                                                  expectedId) { /* no additional behaviour */ };

        // Verify that getId() returns the id supplied to the constructor
        assertEquals("JsonValue#getId() should return the id passed to the constructor",
                     expectedId, jsonValueWithId.getId());

        // Create a JsonValue using the constructor that does not accept an id
        JsonValue jsonValueNoId = new JsonValue("another string",
                                                JsonValue.Type.STRING) { /* no additional behaviour */ };

        // Verify that the id is the sentinel value indicating “no id”
        assertEquals("JsonValue#getId() should return the sentinel NO_ID when no id is supplied",
                     JsonValue.NO_ID, jsonValueNoId.getId());
    }
}
