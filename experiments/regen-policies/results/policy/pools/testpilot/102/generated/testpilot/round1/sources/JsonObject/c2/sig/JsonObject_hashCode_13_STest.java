package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_hashCode_13_STest {

    @Test
    public void testHashCode() {
        // Create first JsonObject with two entries
        JsonObject obj1 = new JsonObject();
        obj1.put("name", "Alice");
        obj1.put("age", 30);

        // Create second JsonObject with the same entries but inserted in different order
        JsonObject obj2 = new JsonObject();
        obj2.put("age", 30);
        obj2.put("name", "Alice");

        // Hash codes must be equal because the logical content is identical
        assertEquals("Hash codes should be equal for objects with identical entries", obj1.hashCode(), obj2.hashCode());

        // Consistency: multiple invocations on the same instance must return the same value
        int firstCall = obj1.hashCode();
        int secondCall = obj1.hashCode();
        assertEquals("Hash code must be consistent across multiple calls", firstCall, secondCall);

        // Create a third JsonObject that differs by one entry
        JsonObject obj3 = new JsonObject();
        obj3.put("name", "Alice");
        obj3.put("age", 31); // different age

        // Hash codes should differ when the content differs
        assertNotEquals("Hash codes should differ when objects have different entries", obj1.hashCode(), obj3.hashCode());

        // Verify that a JsonObject containing a null value participates in the hash code calculation
        JsonObject obj4 = new JsonObject();
        obj4.put("name", null);
        obj4.put("age", 30);

        JsonObject obj5 = new JsonObject();
        obj5.put("age", 30);
        obj5.put("name", null);

        assertEquals("Hash codes should be equal when both objects contain the same null entry", obj4.hashCode(), obj5.hashCode());
    }
}
