package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonObject_getJsonArray_6_STest {

    @Test
    public void testGetJsonArray() {
        // A newly created JsonObject represents a JSON object, not an array.
        // According to the contract of JsonObject#getJsonArray(), it should return null
        // when the JsonObject does not encapsulate a JSON array.
        JsonObject jsonObject = new JsonObject();

        Object[] result = jsonObject.getJsonArray();

        assertNull("Expected getJsonArray() to return null for a non‑array JsonObject", result);
    }
}
