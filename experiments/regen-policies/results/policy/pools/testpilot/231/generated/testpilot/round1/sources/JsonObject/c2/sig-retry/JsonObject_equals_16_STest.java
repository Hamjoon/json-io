package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonObject#equals(Object)}.
 */
public class JsonObject_equals_16_STest {

    @Test
    public void testEquals() {
        // equal objects with same entries in different order
        JsonObject obj1 = new JsonObject();
        obj1.put("name", "Alice");
        obj1.put("age", 30);
        obj1.put("active", true);

        JsonObject obj2 = new JsonObject();
        obj2.put("active", true);
        obj2.put("age", 30);
        obj2.put("name", "Alice");

        // reflexive
        assertTrue(obj1.equals(obj1));

        // symmetric and transitive (same content)
        assertTrue(obj1.equals(obj2));
        assertTrue(obj2.equals(obj1));

        // hashCode consistency (not required by the prompt but a good sanity check)
        assertEquals(obj1.hashCode(), obj2.hashCode());

        // inequality when a value differs
        JsonObject obj3 = new JsonObject();
        obj3.putAll(obj2);
        obj3.put("age", 31); // change a value
        assertFalse(obj1.equals(obj3));
        assertFalse(obj3.equals(obj1));

        // inequality when a key is missing
        JsonObject obj4 = new JsonObject();
        obj4.putAll(obj1);
        obj4.remove("active");
        assertFalse(obj1.equals(obj4));

        // comparison with null
        assertFalse(obj1.equals(null));

        // comparison with a different type
        assertFalse(obj1.equals("not a JsonObject"));
        assertFalse(obj1.equals(new java.util.HashMap<>()));
    }
}
