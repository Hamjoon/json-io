package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class MetaUtils_findClosest_27_STest {

    // Simple hierarchy for testing
    static class A {}
    static class B extends A {}
    interface I {}
    static class C implements I {}
    static class D extends C {}

    @Test
    public void testFindClosest() {
        // Prepare a map of classes to a simple String identifier
        Map<Class<?>, String> workerMap = new HashMap<>();
        workerMap.put(A.class, "A");
        workerMap.put(I.class, "I");
        workerMap.put(B.class, "B"); // exact match for B
        String defaultVal = "default";

        // 1. Exact match – B is directly in the map
        assertEquals("B", MetaUtils.findClosest(B.class, workerMap, defaultVal));

        // 2. Subclass without exact entry – D extends C implements I, only I is in the map
        assertEquals("I", MetaUtils.findClosest(D.class, workerMap, defaultVal));

        // 3. Direct implementation – C implements I, I is the closest entry
        assertEquals("I", MetaUtils.findClosest(C.class, workerMap, defaultVal));

        // 4. Superclass match – a class that extends A but has no own entry
        class E extends A {}
        assertEquals("A", MetaUtils.findClosest(E.class, workerMap, defaultVal));

        // 5. No match at all – should return the default value
        assertEquals(defaultVal, MetaUtils.findClosest(String.class, workerMap, defaultVal));
    }
}
