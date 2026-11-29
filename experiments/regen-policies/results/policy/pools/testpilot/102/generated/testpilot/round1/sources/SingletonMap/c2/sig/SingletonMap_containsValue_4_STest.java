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
        // Map with a non‑null value
        SingletonMap<String, String> map = new SingletonMap<>("key", "value");
        assertTrue("containsValue should return true for the stored value", map.containsValue("value"));
        assertFalse("containsValue should return false for a different value", map.containsValue("other"));
        assertFalse("containsValue should return false when argument is null and stored value is non‑null", map.containsValue(null));

        // Map with a null value
        SingletonMap<String, String> mapWithNull = new SingletonMap<>("key", null);
        assertTrue("containsValue should return true when both stored and argument values are null", mapWithNull.containsValue(null));
        assertFalse("containsValue should return false for a non‑null argument when stored value is null", mapWithNull.containsValue("value"));
    }
}
