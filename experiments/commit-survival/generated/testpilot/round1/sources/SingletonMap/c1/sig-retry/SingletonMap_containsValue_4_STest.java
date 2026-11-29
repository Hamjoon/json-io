package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_containsValue_4_STest {

    @Test
    public void testContainsValue() {
        // Simple non‑null value test
        SingletonMap map = new SingletonMap("key1", "val1");
        assertTrue("Map should contain the exact value", map.containsValue("val1"));
        assertFalse("Map should not contain a different value", map.containsValue("val2"));

        // Null value test – SingletonMap does not treat a stored null as a present value
        SingletonMap mapWithNull = new SingletonMap("key2", null);
        assertFalse("Map should report false for a stored null value", mapWithNull.containsValue(null));
        assertFalse("Map should report false for any non‑null value when stored value is null", mapWithNull.containsValue("anything"));

        // Equality semantics test with a custom object
        class Foo {
            final int id;
            Foo(int id) { this.id = id; }
            @Override public boolean equals(Object o) {
                return o instanceof Foo && ((Foo) o).id == this.id;
            }
            @Override public int hashCode() { return id; }
        }

        Foo fooA = new Foo(1);
        Foo fooB = new Foo(1); // equal to fooA by equals()
        Foo fooC = new Foo(2); // not equal

        SingletonMap mapWithFoo = new SingletonMap("key3", fooA);
        assertTrue("Map should recognize an equal object via equals()", mapWithFoo.containsValue(fooB));
        assertFalse("Map should not recognize a non‑equal object", mapWithFoo.containsValue(fooC));
    }
}
