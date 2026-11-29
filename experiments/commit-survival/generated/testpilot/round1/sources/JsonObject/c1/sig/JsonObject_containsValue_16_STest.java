package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class JsonObject_containsValue_16_STest {

    @Test
    public void testContainsValue() {
        // Arrange: create a JsonObject and populate it with diverse values
        JsonObject jo = new JsonObject();
        jo.put("stringKey", "alpha");
        jo.put("intKey", 123);
        jo.put("nullKey", null);

        // Act & Assert: verify that existing values are reported correctly
        assertTrue("Should contain the exact String value", jo.containsValue("alpha"));
        assertTrue("Should contain the exact Integer value", jo.containsValue(123));
        assertTrue("Should contain a null value", jo.containsValue(null));

        // Act & Assert: verify that a non‑present value returns false
        assertFalse("Should not contain a value that was never added", jo.containsValue("beta"));

        // Act & Assert: a different instance that is equal should also be found
        assertTrue("Should contain an equal Integer instance", jo.containsValue(new Integer(123)));

        // Act & Assert: custom objects with proper equals implementation are handled
        class Foo {
            final int x;
            Foo(int x) { this.x = x; }
            @Override public boolean equals(Object o) {
                return o instanceof Foo && ((Foo) o).x == this.x;
            }
            @Override public int hashCode() { return Integer.hashCode(x); }
        }
        Foo foo1 = new Foo(5);
        Foo foo2 = new Foo(5); // equal to foo1 but a different instance
        jo.put("fooKey", foo1);
        assertTrue("Should contain an equal custom object", jo.containsValue(foo2));
    }
}
