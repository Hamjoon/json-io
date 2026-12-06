package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_hashCode_15_STest {

    @Test
    public void testHashCode() {
        // Create two JsonObject instances with identical content but inserted in different order
        JsonObject obj1 = new JsonObject();
        obj1.put("a", 1);
        obj1.put("b", "text");

        JsonObject obj2 = new JsonObject();
        obj2.put("b", "text");
        obj2.put("a", 1);

        // Hash code must be consistent across multiple invocations
        int hash1First = obj1.hashCode();
        int hash1Second = obj1.hashCode();
        assertEquals("Hash code should be stable across calls", hash1First, hash1Second);

        // Objects that are equal (same entries) must have the same hash code
        assertEquals("Objects with identical entries should have identical hash codes", obj1.hashCode(), obj2.hashCode());

        // Objects with different content should (very likely) have different hash codes
        JsonObject obj3 = new JsonObject();
        obj3.put("a", 2); // different value for key "a"
        obj3.put("b", "text");

        assertNotEquals("Objects with different entries should have different hash codes", obj1.hashCode(), obj3.hashCode());
    }
}
