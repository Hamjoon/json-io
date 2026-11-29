package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_equals_14_STest {

    @Test
    public void testEquals() {
        // Empty objects are equal
        JsonObject obj1 = new JsonObject();
        JsonObject obj2 = new JsonObject();
        assertTrue(obj1.equals(obj2));
        assertTrue(obj2.equals(obj1));

        // Same simple entry makes them equal
        obj1.put("name", "Alice");
        obj2.put("name", "Alice");
        assertTrue(obj1.equals(obj2));

        // Different entry breaks equality
        obj2.put("age", 30);
        assertFalse(obj1.equals(obj2));

        // Adding the same entry restores equality
        obj1.put("age", 30);
        assertTrue(obj1.equals(obj2));

        // Nested JsonObject equality
        JsonObject nested1 = new JsonObject();
        JsonObject nested2 = new JsonObject();
        nested1.put("inner", "value");
        nested2.put("inner", "value");
        obj1.put("nested", nested1);
        obj2.put("nested", nested2);
        assertTrue(obj1.equals(obj2));

        // Changing nested value makes them unequal
        nested2.put("inner", "different");
        assertFalse(obj1.equals(obj2));

        // Equality with null and unrelated type must be false
        assertFalse(obj1.equals(null));
        assertFalse(obj1.equals("some string"));
    }
}
