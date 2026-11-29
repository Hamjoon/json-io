package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MetaUtils#findClosest(Class, Map, Object)}.
 */
public class MetaUtils_findClosest_27_SBDTest {

    // Simple class hierarchy for testing
    static class A {}
    static class B extends A {}
    static class C extends B {}
    static class D {}   // unrelated class

    @Test
    public void testFindClosest() {
        // Prepare a map of classes to a simple String value
        Map<Class<?>, String> workers = new HashMap<>();
        workers.put(A.class, "valueA");
        workers.put(B.class, "valueB");
        workers.put(Object.class, "valueObject"); // to test that Object is considered but not chosen over closer matches

        String defaultValue = "default";

        // 1. Exact match – should return the value associated with B
        String resultExact = MetaUtils.findClosest(B.class, workers, defaultValue);
        assertEquals("valueB", resultExact);

        // 2. Closest ancestor – C extends B extends A.
        // The closest entry in the map is B, not A.
        String resultClosest = MetaUtils.findClosest(C.class, workers, defaultValue);
        assertEquals("valueB", resultClosest);

        // 3. No matching ancestor – D does not extend any of the keys (except Object, which is present).
        // Since Object is a super‑type of every class, it will be the closest match.
        // To verify the default path, we remove Object from the map first.
        workers.remove(Object.class);
        String resultDefault = MetaUtils.findClosest(D.class, workers, defaultValue);
        assertEquals(defaultValue, resultDefault);
    }
}
