package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonObject_hashCode_13_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Create two JsonObject instances with identical content
        JsonObject obj1 = new JsonObject();
        obj1.put("a", 1);
        obj1.put("b", "text");

        JsonObject obj2 = new JsonObject();
        obj2.put("a", 1);
        obj2.put("b", "text");

        // Compute hash codes – they should be equal for equal content
        int hash1 = obj1.hashCode();
        int hash2 = obj2.hashCode();
        assertEquals("Hash codes of equal JsonObjects must match", hash1, hash2);

        // Mutate obj1 after its hash code has been computed
        obj1.put("c", true);
        int hash1AfterMutation = obj1.hashCode();

        // The hash code must change because the object's state changed
        assertNotEquals("Hash code should change after mutation", hash1, hash1AfterMutation);

        // Use reflection to clear the cached hash (if JsonObject caches it) and force recomputation
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        hashField.set(obj1, null); // reset cached hash

        int hash1Recomputed = obj1.hashCode();

        // After clearing the cache, the recomputed hash must be identical to the current hash
        assertEquals("Recomputed hash should match the current hash after cache reset",
                hash1AfterMutation, hash1Recomputed);
    }
}
