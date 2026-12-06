// Use this package and copy the imports your test needs.
package com.cedarsoftware.io.util;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// com.cedarsoftware.io.util.SingletonMap
// public boolean containsValue(Object value)
public class SingletonMap_containsValue_4_STest {

    @Test
    public void testContainsValue() {
        // Case 1: map stores a non‑null value
        SingletonMap map = new SingletonMap("key1", "value1");
        assertTrue("containsValue should return true for the stored value", map.containsValue("value1"));
        assertFalse("containsValue should return false for a different value", map.containsValue("value2"));
        assertFalse("containsValue should return false when searching for null and the stored value is non‑null", map.containsValue(null));

        // Case 2: map stores a null value
        SingletonMap mapWithNull = new SingletonMap("key2", null);
        assertTrue("containsValue should return true when the stored value is null and null is queried", mapWithNull.containsValue(null));
        assertFalse("containsValue should return false for any non‑null value when the stored value is null", mapWithNull.containsValue("value1"));
    }
}
