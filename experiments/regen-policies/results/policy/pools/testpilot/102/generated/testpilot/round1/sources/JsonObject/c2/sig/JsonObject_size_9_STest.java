package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_size_9_STest {

    @Test
    public void testSize() {
        // Create an empty JsonObject and verify its size is zero
        JsonObject obj = new JsonObject();
        assertEquals("Empty JsonObject should have size 0", 0, obj.size());

        // Add three distinct entries
        obj.put("first", 1);
        obj.put("second", "two");
        obj.put("third", true);
        assertEquals("JsonObject should report size 3 after three puts", 3, obj.size());

        // Remove one entry and verify the size decrements
        obj.remove("second");
        assertEquals("JsonObject should report size 2 after removing one entry", 2, obj.size());

        // Add another entry with a null value (still counts as an entry)
        obj.put("fourth", null);
        assertEquals("JsonObject should count entries with null values", 3, obj.size());

        // Clear all entries and verify size returns to zero
        obj.clear();
        assertEquals("JsonObject should have size 0 after clear()", 0, obj.size());
    }
}
