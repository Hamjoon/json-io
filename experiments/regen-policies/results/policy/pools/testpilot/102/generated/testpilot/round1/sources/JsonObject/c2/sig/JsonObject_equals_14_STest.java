package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_equals_14_STest {

    @Test
    public void testEquals() {
        // same instance – should be true
        JsonObject obj1 = new JsonObject();
        obj1.put("name", "Alice");
        obj1.put("age", 30);
        assertTrue("Object should be equal to itself", obj1.equals(obj1));

        // equal content – should be true
        JsonObject obj2 = new JsonObject();
        obj2.put("name", "Alice");
        obj2.put("age", 30);
        assertTrue("Objects with identical key/value pairs should be equal", obj1.equals(obj2));
        assertTrue("Equality should be symmetric", obj2.equals(obj1));

        // different content – should be false
        JsonObject obj3 = new JsonObject();
        obj3.put("name", "Bob");
        obj3.put("age", 30);
        assertFalse("Objects with different values should not be equal", obj1.equals(obj3));

        // different key set – should be false
        JsonObject obj4 = new JsonObject();
        obj4.put("name", "Alice");
        obj4.put("age", 30);
        obj4.put("city", "Paris");
        assertFalse("Objects with extra keys should not be equal", obj1.equals(obj4));

        // null comparison – should be false
        assertFalse("Object should not be equal to null", obj1.equals(null));

        // comparison with unrelated type – should be false
        assertFalse("Object should not be equal to an instance of a different class", obj1.equals("some string"));
    }
}
