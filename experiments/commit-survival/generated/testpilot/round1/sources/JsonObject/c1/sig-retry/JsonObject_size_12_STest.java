package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_size_12_STest {

    @Test
    public void testSize() {
        // Create an empty JsonObject and verify its size is zero
        JsonObject empty = new JsonObject();
        assertEquals("Empty JsonObject should have size 0", 0, empty.size());

        // Add two entries and verify the size updates correctly
        empty.put("first", 123);
        empty.put("second", "abc");
        assertEquals("JsonObject should report size 2 after two puts", 2, empty.size());

        // Add a third entry with a null value and verify size still counts the entry
        empty.put("third", null);
        assertEquals("JsonObject should count entries with null values", 3, empty.size());

        // Remove one entry and verify the size decreases appropriately
        empty.remove("second");
        // After removing "second", only "first" and "third" remain, so size should be 2
        assertEquals("JsonObject should report size 2 after removal", 2, empty.size());
    }
}
