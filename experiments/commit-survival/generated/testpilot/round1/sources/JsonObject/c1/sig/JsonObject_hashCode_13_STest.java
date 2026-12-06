package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_hashCode_13_STest {

    @Test
    public void testHashCode() {
        // Two objects with identical key/value pairs (order independent) must have the same hashCode
        JsonObject obj1 = new JsonObject();
        obj1.put("a", "alpha");
        obj1.put("b", 42);

        JsonObject obj2 = new JsonObject();
        obj2.put("b", 42);
        obj2.put("a", "alpha");

        assertEquals("Hash codes should be equal for objects with the same content", obj1.hashCode(), obj2.hashCode());

        // The hashCode of a given instance must be stable across multiple invocations (as long as the content does not change)
        int firstCall = obj1.hashCode();
        int secondCall = obj1.hashCode();
        assertEquals("Hash code should be consistent across calls", firstCall, secondCall);

        // Objects that differ in at least one entry must produce different hash codes (high probability)
        JsonObject obj3 = new JsonObject();
        obj3.put("a", "alpha");
        obj3.put("b", 43); // different value for key "b"

        assertNotEquals("Hash codes should differ when content differs", obj1.hashCode(), obj3.hashCode());

        // Null values should be handled correctly and produce consistent hash codes
        JsonObject obj4 = new JsonObject();
        obj4.put("a", null);

        JsonObject obj5 = new JsonObject();
        obj5.put("a", null);

        assertEquals("Hash codes should be equal when both objects contain the same null value", obj4.hashCode(), obj5.hashCode());
    }
}
