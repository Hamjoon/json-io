package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_SDTest {

    // a simple dummy class used only for this test
    private static class Dummy {}

    @Test
    public void testAddPermanentNonReferenceableClass() throws Exception {
        // Ensure the static list does not already contain our Dummy class
        // (in case another test has polluted it)
        clearPermanentNonReferenceable(Dummy.class);

        // Add Dummy permanently
        ReadOptionsBuilder.addPermanentNonReferenceableClass(Dummy.class);

        // Build a fresh ReadOptions instance
        ReadOptions options = new ReadOptionsBuilder().build();

        // Verify that the Dummy class is now part of the non‑referenceable set
        Set<Class<?>> nonRef = options.getNonReferenceableClasses();
        assertNotNull("Non‑referenceable set should not be null", nonRef);
        assertTrue("Dummy class should be present in the non‑referenceable set", nonRef.contains(Dummy.class));

        // Clean up: remove Dummy from the permanent list so other tests are not affected
        clearPermanentNonReferenceable(Dummy.class);
    }

    /**
     * Removes a class from the private static PERMANENT_NON_REFERENCEABLE set inside ReadOptionsBuilder.
     * This is only used to keep the test isolated.
     */
    private static void clearPermanentNonReferenceable(Class<?> clazz) throws Exception {
        Field field = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_NON_REFERENCEABLE");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> set = (Set<Class<?>>) field.get(null);
        set.remove(clazz);
    }
}
