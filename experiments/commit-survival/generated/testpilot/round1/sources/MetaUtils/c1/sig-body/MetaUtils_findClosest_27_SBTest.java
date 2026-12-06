package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MetaUtils#findClosest(Class, Map, Object)}.
 */
public class MetaUtils_findClosest_27_SBTest {

    // Simple class hierarchy for testing
    static class Super {}
    static class Sub extends Super {}
    static class SubSub extends Sub {}
    static class Unrelated {}

    @Test
    public void testFindClosest() {
        // Prepare a map of classes to a simple String identifier
        Map<Class<?>, String> workerMap = new HashMap<>();
        workerMap.put(Super.class, "Super");
        workerMap.put(Sub.class, "Sub");
        String defaultValue = "Default";

        // Exact match – should return the value associated with Sub
        assertEquals("Sub", MetaUtils.findClosest(Sub.class, workerMap, defaultValue));

        // Closest ancestor – SubSub is not in the map, but its nearest ancestor (Sub) is
        assertEquals("Sub", MetaUtils.findClosest(SubSub.class, workerMap, defaultValue));

        // Exact match for Super
        assertEquals("Super", MetaUtils.findClosest(Super.class, workerMap, defaultValue));

        // No related class in the map – should fall back to the default value
        assertEquals(defaultValue, MetaUtils.findClosest(Unrelated.class, workerMap, defaultValue));
    }
}
