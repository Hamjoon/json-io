package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_getValue_10_SBTest {

    @Test
    public void testGetValue() {
        // Create a JsonObject and put a value under the expected key "value"
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("value", "expectedResult");

        // Verify that getValue() returns the value we stored
        assertEquals("expectedResult", jsonObject.getValue());

        // Verify that a JsonObject without a "value" entry returns null
        JsonObject emptyObject = new JsonObject();
        assertNull(emptyObject.getValue());
    }
}
