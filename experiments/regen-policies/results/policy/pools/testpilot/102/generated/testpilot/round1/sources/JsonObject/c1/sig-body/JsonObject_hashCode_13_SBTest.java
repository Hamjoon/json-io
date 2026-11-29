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

        // Compute hash codes – they should be equal
        int hash1 = obj1.hashCode();
        int hash2 = obj2.hashCode();
        assertEquals("Hash codes of equal JsonObjects must match", hash1, hash2);

        // Mutate obj1 after its hash code has been cached
        obj1.put("c", true);
        int hash1AfterMutation = obj1.hashCode();

        // The cached value should not change after mutation
        assertEquals("Hash code should remain cached after mutation", hash1, hash1AfterMutation);

        // Use reflection to clear the cached hash and force recomputation
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        hashField.set(obj1, null); // reset cached hash

        int hash1Recomputed = obj1.hashCode();

        // The recomputed hash must differ because the object now contains an extra entry
        assertNotEquals("Recomputed hash should differ after state change", hash1, hash1Recomputed);
    }
}
