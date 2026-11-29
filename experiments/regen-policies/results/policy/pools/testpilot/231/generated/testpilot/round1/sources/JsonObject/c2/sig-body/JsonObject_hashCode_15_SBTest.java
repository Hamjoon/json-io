package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_hashCode_15_SBTest {

    @Test
    public void testHashCode() {
        // Create first JsonObject with two entries
        JsonObject obj1 = new JsonObject();
        obj1.put("alpha", 123);
        obj1.put("beta", "xyz");

        // Compute hashCode twice to verify caching / deterministic result
        int hashFirstCall = obj1.hashCode();
        int hashSecondCall = obj1.hashCode();
        assertEquals("hashCode should be stable across multiple calls", hashFirstCall, hashSecondCall);

        // Create a second JsonObject with the same content (order matters for JsonObject)
        JsonObject obj2 = new JsonObject();
        obj2.put("alpha", 123);
        obj2.put("beta", "xyz");

        // The hashCodes must be equal because the logical content is identical
        assertEquals("Identical JsonObjects must have identical hashCodes", obj1.hashCode(), obj2.hashCode());

        // Create a third JsonObject that differs by one entry
        JsonObject obj3 = new JsonObject();
        obj3.put("alpha", 123);
        obj3.put("beta", "xyz");
        obj3.put("gamma", true); // extra entry makes it different

        // The hashCode should now differ from the first two objects
        assertNotEquals("JsonObjects with different content should have different hashCodes",
                obj1.hashCode(), obj3.hashCode());

        // Verify that changing the value of an existing key also changes the hashCode
        JsonObject obj4 = new JsonObject();
        obj4.put("alpha", 123);
        obj4.put("beta", "xyz");
        obj4.put("beta", "different"); // overwrite value

        assertNotEquals("Changing a value should affect hashCode",
                obj1.hashCode(), obj4.hashCode());
    }
}
