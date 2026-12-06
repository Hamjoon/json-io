package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonArray;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_size_12_SBTest {

    @Test
    public void testSize() {
        // 1. Empty JsonObject – size should be 0
        JsonObject empty = new JsonObject();
        assertEquals("Empty JsonObject should have size 0", 0, empty.size());

        // 2. Add a normal entry – size should reflect the number of entries in the underlying store
        empty.put("foo", "bar");
        assertEquals("JsonObject with one non‑items entry should have size 1", 1, empty.size());

        // 3. Add an 'items' key with a JsonArray of length 2 – size() should now return the array length,
        //    ignoring other keys per the implementation.
        JsonArray array = new JsonArray();
        array.add("first");
        array.add("second");
        empty.put(JsonObject.ITEMS, array);   // JsonObject defines the constant ITEMS
        assertEquals("When 'items' key is present, size() should return the array length (2)",
                     2, empty.size());

        // 4. When 'items' key is present but the associated JsonArray is null, size() should be 0
        JsonObject nullItems = new JsonObject();
        nullItems.put(JsonObject.ITEMS, null);
        assertEquals("When 'items' key maps to null, size() should be 0", 0, nullItems.size());

        // 5. Verify that after removing the 'items' key, size() falls back to the store size
        empty.remove(JsonObject.ITEMS);
        assertEquals("After removing 'items', size() should reflect the remaining store entries (1)",
                     1, empty.size());
    }
}
