package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link MetaUtils#findClosest(Class, Map, Object)}.
 */
public class MetaUtils_findClosest_27_SBTest {

    // Simple class hierarchy for testing
    static class A {}
    static class B extends A {}
    static class C extends B {}
    static class D {} // unrelated class

    @Test
    public void testFindClosest() {
        // Prepare a map of classes to values
        Map<Class<?>, String> workerMap = new HashMap<>();
        workerMap.put(A.class, "valueA");
        workerMap.put(B.class, "valueB");

        String defaultValue = "default";

        // 1. Exact match: clazz == B -> should return valueB
        assertEquals("valueB", MetaUtils.findClosest(B.class, workerMap, defaultValue));

        // 2. Closest ancestor: clazz == C -> B is closer than A
        assertEquals("valueB", MetaUtils.findClosest(C.class, workerMap, defaultValue));

        // 3. Direct ancestor: clazz == A -> exact match returns valueA
        assertEquals("valueA", MetaUtils.findClosest(A.class, workerMap, defaultValue));

        // 4. No related class: clazz == D -> should fall back to default
        assertEquals(defaultValue, MetaUtils.findClosest(D.class, workerMap, defaultValue));
    }
}
