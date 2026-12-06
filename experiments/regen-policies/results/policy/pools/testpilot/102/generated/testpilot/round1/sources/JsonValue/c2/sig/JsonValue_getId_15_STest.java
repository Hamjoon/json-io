package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonType;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getId_15_STest {

    @Test
    public void testGetId() {
        // Create a JsonValue with an explicit id
        long expectedId = 123456789L;
        JsonValue jsonValueWithId = new JsonValue("sample string", JsonType.STRING, expectedId);

        // Verify that getId() returns the id supplied to the constructor
        assertEquals("JsonValue#getId() should return the id passed to the constructor",
                     expectedId, jsonValueWithId.getId());

        // Create a JsonValue using the constructor that does not accept an id
        // The library defines NO_ID as the sentinel value for “no id” (usually -1)
        JsonValue jsonValueNoId = new JsonValue("another string", JsonType.STRING);

        // Verify that the id is the sentinel value indicating “no id”
        assertEquals("JsonValue#getId() should return the sentinel NO_ID when no id is supplied",
                     JsonValue.NO_ID, jsonValueNoId.getId());
    }
}
