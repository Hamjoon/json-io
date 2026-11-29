package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_hashCode_15_SBTest {

    @Test
    public void testHashCode() {
        // Create a JsonObject with two entries
        JsonObject obj1 = new JsonObject();
        obj1.put("x", 10);
        obj1.put("y", "hello");

        // Hash code must be stable across multiple invocations
        int firstHash = obj1.hashCode();
        int secondHash = obj1.hashCode();
        assertEquals("Hash code should be consistent across calls", firstHash, secondHash);

        // An identical JsonObject must produce the same hash code
        JsonObject obj2 = new JsonObject();
        obj2.put("x", 10);
        obj2.put("y", "hello");
        assertEquals("Identical JsonObjects should have the same hash code", firstHash, obj2.hashCode());

        // A JsonObject with different content should (very likely) have a different hash code
        JsonObject obj3 = new JsonObject();
        obj3.put("x", 10);
        obj3.put("y", "different");
        int differentHash = obj3.hashCode();
        assertNotEquals("Different JsonObjects should have different hash codes", firstHash, differentHash);

        // Verify that the hash code is cached: after the first call, further mutations do not change it
        JsonObject obj4 = new JsonObject();
        obj4.put("a", 1);
        int cachedHash = obj4.hashCode();   // first computation caches the value
        obj4.put("b", 2);                    // mutate after caching
        int afterMutationHash = obj4.hashCode();
        assertEquals("Hash code should remain cached after mutation", cachedHash, afterMutationHash);
    }
}
