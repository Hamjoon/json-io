package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_SBTest {

    // A simple dummy class used only for testing
    private static class Dummy {}

    @Test
    public void testAddPermanentNonReferenceableClass() throws Exception {
        // Obtain the private static field that holds the permanent non‑referenceable classes
        Field baseNonRefsField = ReadOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        baseNonRefsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseNonRefs = (Set<Class<?>>) baseNonRefsField.get(null);

        // Ensure a clean state: remove Dummy if it was already present from a previous test run
        baseNonRefs.remove(Dummy.class);
        assertFalse("Dummy should not be present before the test", baseNonRefs.contains(Dummy.class));

        // Call the method under test
        ReadOptionsBuilder.addPermanentNonReferenceableClass(Dummy.class);

        // Verify that the class was added
        assertTrue("Dummy should have been added to BASE_NON_REFS", baseNonRefs.contains(Dummy.class));

        // Adding the same class again should not create duplicates (the set size stays the same)
        int sizeAfterFirstAdd = baseNonRefs.size();
        ReadOptionsBuilder.addPermanentNonReferenceableClass(Dummy.class);
        assertEquals("Adding the same class again should not change the set size",
                sizeAfterFirstAdd, baseNonRefs.size());
    }
}
