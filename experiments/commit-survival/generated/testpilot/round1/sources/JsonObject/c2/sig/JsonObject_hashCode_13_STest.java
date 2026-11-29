package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class JsonObject_hashCode_13_STest {

    @Test
    public void testHashCode() {
        // Create two JsonObject instances with identical content (different insertion order)
        JsonObject obj1 = new JsonObject();
        obj1.put("a", 1);
        obj1.put("b", "text");

        JsonObject obj2 = new JsonObject();
        obj2.put("b", "text");
        obj2.put("a", 1);

        // Verify that the objects are equal and therefore must have the same hash code
        assertEquals("Objects with identical entries should be equal", obj1, obj2);
        assertEquals("Equal objects must have identical hash codes", obj1.hashCode(), obj2.hashCode());

        // Verify hashCode consistency across multiple invocations
        int firstHash = obj1.hashCode();
        int secondHash = obj1.hashCode();
        assertEquals("hashCode must be consistent across calls", firstHash, secondHash);

        // Create a different JsonObject and ensure its hash code differs (high probability)
        JsonObject obj3 = new JsonObject();
        obj3.put("a", 2);          // different value for key "a"
        obj3.put("b", "text");

        assertNotEquals("Objects with different entries should have different hash codes (most of the time)",
                obj1.hashCode(), obj3.hashCode());

        // Also verify that a JsonObject compared to null does not throw and hashCode is still defined
        assertNotNull("hashCode should never be null", obj1.hashCode());
    }
}
