package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_hashCode_13_STest {

    @Test
    public void testHashCode() {
        // Create two JsonObject instances with identical content
        JsonObject obj1 = new JsonObject();
        obj1.put("a", 1);
        obj1.put("b", "text");

        JsonObject obj2 = new JsonObject();
        obj2.put("a", 1);
        obj2.put("b", "text");

        // Verify that they are equal and therefore must have the same hash code
        assertEquals("Objects with identical content should be equal", obj1, obj2);
        assertEquals("Equal objects must have identical hash codes", obj1.hashCode(), obj2.hashCode());

        // Verify hashCode consistency (multiple invocations return the same value)
        int firstHash = obj1.hashCode();
        assertEquals("hashCode should be consistent across calls", firstHash, obj1.hashCode());
        assertEquals("hashCode should be consistent across calls", firstHash, obj1.hashCode());

        // Change obj2 and ensure its hash code changes (different content → likely different hash)
        obj2.put("c", true);
        assertNotEquals("Objects with different content should have different hash codes", obj1.hashCode(), obj2.hashCode());
    }
}
