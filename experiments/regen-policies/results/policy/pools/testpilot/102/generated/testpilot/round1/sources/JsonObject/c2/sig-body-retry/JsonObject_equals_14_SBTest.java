package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_equals_14_SBTest {

    @Test
    public void testEquals() {
        // Same instance – should be true
        JsonObject same = new JsonObject();
        same.put("alpha", 1);
        same.put("beta", "two");
        assertTrue("Object should be equal to itself", same.equals(same));

        // Different instances, same insertion order – should be true
        JsonObject first = new JsonObject();
        first.put("alpha", 1);
        first.put("beta", "two");

        JsonObject second = new JsonObject();
        second.put("alpha", 1);
        second.put("beta", "two");

        assertTrue("Objects with identical content and order must be equal", first.equals(second));
        assertTrue("Symmetric equality must hold", second.equals(first));

        // Different instances, same keys/values but different insertion order – should be true
        // JsonObject's equality is based on map content, not insertion order.
        JsonObject reversed = new JsonObject();
        reversed.put("beta", "two");
        reversed.put("alpha", 1);

        assertTrue("Objects with same map entries but different order must be equal", first.equals(reversed));
        assertTrue("Symmetric equality must hold for different insertion order", reversed.equals(first));

        // Comparison with a non‑JsonObject – should be false
        assertFalse("JsonObject must not be equal to an unrelated type", first.equals("not a JsonObject"));
    }
}
