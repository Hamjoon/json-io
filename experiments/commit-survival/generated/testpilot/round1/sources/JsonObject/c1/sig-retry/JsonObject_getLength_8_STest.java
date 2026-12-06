package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_getLength_8_STest {

    @Test
    public void testGetLength() {
        // Create an empty JsonObject via parsing an empty JSON object literal
        JsonObject empty = (JsonObject) JsonIo.fromJson("{}");
        assertEquals("Empty JsonObject should have length 0", 0, empty.getLength());

        // Add two distinct entries and verify the length updates correctly
        empty.put("first", 123);
        empty.put("second", "abc");
        assertEquals("JsonObject should report length 2 after adding two entries", 2, empty.getLength());

        // Adding a value for an existing key should not increase the length
        empty.put("first", 456);
        assertEquals("JsonObject length should remain 2 when updating an existing key", 2, empty.getLength());

        // Adding a third distinct entry should increase the length to 3
        empty.put("third", true);
        assertEquals("JsonObject should report length 3 after adding a third distinct entry", 3, empty.getLength());
    }
}
