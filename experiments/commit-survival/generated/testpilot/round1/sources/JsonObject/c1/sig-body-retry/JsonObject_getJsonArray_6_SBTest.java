package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonArray;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_getJsonArray_6_SBTest {

    @Test
    public void testGetJsonArray() {
        JsonObject jo = new JsonObject();

        // When no "items" entry exists, getJsonArray should return null.
        assertNull("Expected null when no items are present", jo.getJsonArray());

        // Create a sample JsonArray and store it under the key "items".
        JsonArray expected = new JsonArray();
        expected.add("alpha");
        expected.add(42);
        expected.add(Boolean.FALSE);
        jo.put("items", expected);

        // Retrieve the array via getJsonArray.
        JsonArray actual = jo.getJsonArray();

        // Verify that the returned array is not null, is the same instance, and has identical contents.
        assertNotNull("Returned array should not be null after setting items", actual);
        assertSame("Returned array should be the same instance stored in the JsonObject", expected, actual);
        assertEquals("Returned array should contain the same elements", expected, actual);
    }
}
