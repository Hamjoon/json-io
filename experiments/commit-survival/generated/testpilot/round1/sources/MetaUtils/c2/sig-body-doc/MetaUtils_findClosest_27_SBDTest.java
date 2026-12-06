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
    static class D {}
    static class E extends D {}

    @Test
    public void testFindClosest() {
        // -------------------------------------------------
        // 1. Map contains an exact match for the target class
        // -------------------------------------------------
        Map<Class<?>, String> mapExact = new HashMap<>();
        mapExact.put(C.class, "valueC");
        mapExact.put(A.class, "valueA");
        String resultExact = MetaUtils.findClosest(C.class, mapExact, "default");
        assertEquals("Exact match should be returned", "valueC", resultExact);

        // -------------------------------------------------
        // 2. Map does NOT contain the target class but contains ancestors.
        //    The closest ancestor (shortest inheritance distance) should be chosen.
        // -------------------------------------------------
        Map<Class<?>, String> mapAncestor = new HashMap<>();
        mapAncestor.put(A.class, "valueA");
        mapAncestor.put(D.class, "valueD"); // unrelated branch
        String resultAncestor = MetaUtils.findClosest(C.class, mapAncestor, "default");
        // C -> B -> A (distance 2) is closer than C -> D (no relationship)
        assertEquals("Closest ancestor (A) should be returned", "valueA", resultAncestor);

        // -------------------------------------------------
        // 3. Map contains no related classes; default should be returned.
        // -------------------------------------------------
        Map<Class<?>, String> mapNone = new HashMap<>();
        mapNone.put(D.class, "valueD");
        mapNone.put(E.class, "valueE");
        String resultDefault = MetaUtils.findClosest(C.class, mapNone, "default");
        assertEquals("When no related class exists, default should be returned", "default", resultDefault);
    }
}
