package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_getJsonArray_6_SBTest {

    @Test
    public void testGetJsonArray() {
        JsonObject jo = new JsonObject();

        // When no "items" entry exists, getJsonArray should return null.
        assertNull("Expected null when no items are present", jo.getJsonArray());

        // Create a sample array and store it under the key "items".
        Object[] expected = new Object[] {"alpha", 42, Boolean.FALSE};
        jo.put("items", expected);

        // Retrieve the array via getJsonArray.
        Object[] actual = jo.getJsonArray();

        // Verify that the returned array is not null, is the same instance, and has identical contents.
        assertNotNull("Returned array should not be null after setting items", actual);
        assertSame("Returned array should be the same instance stored in the JsonObject", expected, actual);
        assertArrayEquals("Returned array should contain the same elements", expected, actual);
    }
}
