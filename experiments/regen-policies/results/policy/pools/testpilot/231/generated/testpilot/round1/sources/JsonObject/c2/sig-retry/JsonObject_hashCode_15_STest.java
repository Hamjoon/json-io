package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class JsonObject_hashCode_15_STest {

    @Test
    public void testHashCode() {
        // Create two JsonObject instances with identical content but inserted in different order
        JsonObject obj1 = new JsonObject();
        obj1.put("alpha", 123);
        obj1.put("beta", "text");
        obj1.put("gamma", Arrays.asList(1, 2, 3));

        JsonObject obj2 = new JsonObject();
        obj2.put("gamma", Arrays.asList(1, 2, 3));
        obj2.put("beta", "text");
        obj2.put("alpha", 123);

        // Equality must hold
        assertEquals("Objects with same entries should be equal", obj1, obj2);

        // Hash codes must be identical for equal objects
        assertEquals("Equal objects must have identical hashCodes", obj1.hashCode(), obj2.hashCode());

        // Hash code must be consistent across multiple invocations
        int firstHash = obj1.hashCode();
        int secondHash = obj1.hashCode();
        assertEquals("hashCode should be consistent across calls", firstHash, secondHash);

        // Changing the content should affect equality and hashCode
        JsonObject obj3 = new JsonObject();
        obj3.putAll(obj1);               // copy the contents of obj1
        obj3.put("delta", "new");        // add a new entry

        assertNotEquals("Objects with different entries should not be equal", obj1, obj3);
        assertNotEquals("Different objects should (likely) have different hashCodes", obj1.hashCode(), obj3.hashCode());
    }
}
