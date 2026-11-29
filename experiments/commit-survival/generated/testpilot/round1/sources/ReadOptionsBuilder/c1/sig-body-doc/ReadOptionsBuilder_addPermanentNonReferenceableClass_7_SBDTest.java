package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_SBDTest {

    // Simple dummy class used for testing
    private static class DummyClass {}

    @Test
    public void testAddPermanentNonReferenceableClass() throws Exception {
        // Access the private static BASE_NON_REFS field via reflection
        Field baseField = ReadOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        baseField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseSet = (Set<Class<?>>) baseField.get(null);

        // Ensure the dummy class is not already present (test pre‑condition)
        assertFalse("DummyClass should not be present before the test runs", baseSet.contains(DummyClass.class));

        // Invoke the method under test
        ReadOptionsBuilder.addPermanentNonReferenceableClass(DummyClass.class);

        // Verify that the class was added to the permanent non‑referenceable set
        assertTrue("DummyClass should have been added to BASE_NON_REFS", baseSet.contains(DummyClass.class));
    }
}
