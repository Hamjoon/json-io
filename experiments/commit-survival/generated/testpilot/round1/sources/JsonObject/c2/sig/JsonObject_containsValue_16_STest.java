package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_containsValue_16_STest {

    @Test
    public void testContainsValue() {
        // Prepare a JsonObject with a variety of values
        JsonObject jo = new JsonObject();
        jo.put("a", "apple");
        jo.put("b", 123);
        jo.put("c", null);

        // Existing values should be found
        assertTrue("Should contain the string value \"apple\"", jo.containsValue("apple"));
        assertTrue("Should contain the integer value 123", jo.containsValue(123));
        assertTrue("Should contain a null value", jo.containsValue(null));

        // Non‑existent value should not be found
        assertFalse("Should not contain the string value \"banana\"", jo.containsValue("banana"));

        // Custom object with proper equals() implementation
        class Foo {
            final int x;
            Foo(int x) { this.x = x; }
            @Override public boolean equals(Object o) {
                return o instanceof Foo && ((Foo) o).x == this.x;
            }
            @Override public int hashCode() { return x; }
        }

        Foo foo1 = new Foo(5);
        Foo foo2 = new Foo(5); // equal to foo1 but a different instance
        Foo foo3 = new Foo(6); // not equal to foo1

        jo.put("d", foo1);

        // Equality should be based on equals(), not identity
        assertTrue("Should contain an equal Foo instance (value 5)", jo.containsValue(foo2));
        // Different value should not be found
        assertFalse("Should not contain a Foo instance with value 6", jo.containsValue(foo3));
    }
}
