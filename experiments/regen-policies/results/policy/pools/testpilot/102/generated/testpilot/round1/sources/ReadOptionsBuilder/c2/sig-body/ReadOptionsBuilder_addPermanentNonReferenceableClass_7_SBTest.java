package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentNonReferenceableClass(Class)}.
 */
public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_SBTest {

    // A simple dummy class used for testing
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
        int sizeBefore = baseNonRefs.size();

        // Call the method under test
        ReadOptionsBuilder.addPermanentNonReferenceableClass(Dummy.class);

        // Verify that the class was added
        assertTrue("BASE_NON_REFS should contain Dummy after addition", baseNonRefs.contains(Dummy.class));

        // Verify that the size increased by exactly one
        assertEquals("BASE_NON_REFS size should increase by one", sizeBefore + 1, baseNonRefs.size());

        // Adding the same class again should not increase the size (Set semantics)
        ReadOptionsBuilder.addPermanentNonReferenceableClass(Dummy.class);
        assertEquals("Adding the same class again should not change the size", sizeBefore + 1, baseNonRefs.size());
    }
}
