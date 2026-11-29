package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Constructor;

/**
 * Tests for {@link SingletonMap#containsValue(Object)}.
 */
public class SingletonMap_containsValue_4_SBTest {

    @Test
    public void testContainsValue() throws Exception {
        // Create an instance of SingletonMap (use reflection in case the constructor is not public)
        Constructor<SingletonMap> ctor = SingletonMap.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        SingletonMap<?, ?> map = ctor.newInstance();

        // 1. When the map is empty (value == UNINITIALIZED) containsValue should return false for any argument.
        assertFalse("Empty map should not contain any value", map.containsValue("any"));

        // Use reflection to set the private 'value' field to a known value.
        Field valueField = SingletonMap.class.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(map, "hello");

        // 2. The map now contains the value "hello".
        assertTrue("Map should contain the value it was set to", map.containsValue("hello"));

        // 3. A different value should not be reported as present.
        assertFalse("Map should not contain a different value", map.containsValue("world"));

        // 4. Passing null should return false (unless the stored value is null, which it is not here).
        assertFalse("Map should not contain null when stored value is non‑null", map.containsValue(null));
    }
}
