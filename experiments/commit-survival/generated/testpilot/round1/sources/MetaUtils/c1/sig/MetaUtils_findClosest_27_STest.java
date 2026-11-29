package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MetaUtils#findClosest(Class, Map, Object)}.
 */
public class MetaUtils_findClosest_27_STest {

    // Simple class hierarchy for testing
    static class A {}
    static class B extends A {}
    static class C extends B {}

    // Interface hierarchy for testing
    interface I {}
    static class D implements I {}

    @Test
    public void testFindClosest() {
        // Prepare a map that associates classes/interfaces with a simple String marker
        Map<Class<?>, String> workerMap = new HashMap<>();
        workerMap.put(A.class, "A");
        workerMap.put(I.class, "I");

        String defaultValue = "DEFAULT";

        // 1. Exact match – class C is not in the map, but its closest ancestor A is.
        String resultC = MetaUtils.findClosest(C.class, workerMap, defaultValue);
        assertEquals("A", resultC);

        // 2. Direct subclass – B should also resolve to A.
        String resultB = MetaUtils.findClosest(B.class, workerMap, defaultValue);
        assertEquals("A", resultB);

        // 3. Interface implementation – D implements I, so I should be returned.
        String resultD = MetaUtils.findClosest(D.class, workerMap, defaultValue);
        assertEquals("I", resultD);

        // 4. No match – Object has no entry in the map, default should be returned.
        String resultObject = MetaUtils.findClosest(Object.class, workerMap, defaultValue);
        assertEquals(defaultValue, resultObject);
    }
}
