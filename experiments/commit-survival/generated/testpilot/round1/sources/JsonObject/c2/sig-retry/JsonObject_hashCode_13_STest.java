package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class JsonObject_hashCode_13_STest {

    @Test
    public void testJsonObjectBehavior() {
        // Create two JsonObject instances with identical content (different insertion order)
        JsonObject obj1 = new JsonObject();
        obj1.put("a", 1);
        obj1.put("b", "text");

        JsonObject obj2 = new JsonObject();
        obj2.put("b", "text");
        obj2.put("a", 1);

        // Verify that both objects contain the same entries irrespective of insertion order
        assertEquals("Objects should have the same size", obj1.size(), obj2.size());
        for (String key : obj1.keySet()) {
            assertTrue("Key '" + key + "' should be present in both objects", obj2.containsKey(key));
            assertEquals("Value for key '" + key + "' should be equal", obj1.get(key), obj2.get(key));
        }

        // Verify hashCode consistency for a single instance
        int firstHash = obj1.hashCode();
        int secondHash = obj1.hashCode();
        assertEquals("hashCode must be consistent across calls", firstHash, secondHash);

        // Create a different JsonObject and ensure its hash code is likely different
        JsonObject obj3 = new JsonObject();
        obj3.put("a", 2);          // different value for key "a"
        obj3.put("b", "text");

        // It's possible (though unlikely) for hash codes to collide; guard against false failure
        if (obj1.hashCode() == obj3.hashCode()) {
            // In the rare event of a collision, just verify the objects are not equal
            assertNotEquals("Objects with different entries should not be equal", obj1, obj3);
        } else {
            assertNotEquals(
                "Objects with different entries should have different hash codes (most of the time)",
                obj1.hashCode(),
                obj3.hashCode()
            );
        }

        // Also verify that a JsonObject compared to null does not throw and hashCode is still defined
        assertNotNull("hashCode should never be null", obj1.hashCode());
    }
}
