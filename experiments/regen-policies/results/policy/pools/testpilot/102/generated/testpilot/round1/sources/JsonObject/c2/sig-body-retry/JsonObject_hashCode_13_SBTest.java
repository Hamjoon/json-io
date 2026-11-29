package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_hashCode_13_SBTest {

    @Test
    public void testHashCode() {
        // Create two JsonObject instances with identical content
        JsonObject obj1 = new JsonObject();
        obj1.put("a", 1);
        obj1.put("b", "text");

        JsonObject obj2 = new JsonObject();
        obj2.put("a", 1);
        obj2.put("b", "text");

        // Compute hash codes
        int hash1 = obj1.hashCode();
        int hash2 = obj2.hashCode();

        // Objects with the same entries must produce the same hash code
        assertEquals("Hash codes should be equal for objects with identical entries", hash1, hash2);

        // Subsequent calls must return the same value (hash should be stable if the object is unchanged)
        assertEquals("Hash code should be stable on subsequent calls when the object is unchanged",
                     hash1, obj1.hashCode());

        // Mutate obj1 after the hash has been computed
        obj1.put("c", true);
        int hashAfterMutation = obj1.hashCode();

        // Because the hash is recomputed from the current state, it must change after mutation
        assertNotEquals("Hash code should change after the object is mutated", hash1, hashAfterMutation);

        // Ensure that the second object (which was not mutated) still has the original hash
        assertEquals("Unmodified object should retain its original hash code", hash2, obj2.hashCode());
    }
}
