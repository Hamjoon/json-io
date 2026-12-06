package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_SDTest {

    // Simple dummy class used only for this test
    private static class Dummy {}

    @Test
    public void testAddPermanentNonReferenceableClass() throws Exception {
        // Ensure a clean state before the test runs
        clearPermanentNonReferenceableClasses();

        // Add Dummy to the permanent non‑referenceable list
        ReadOptionsBuilder.addPermanentNonReferenceableClass(Dummy.class);

        // Build a fresh ReadOptions instance and verify that Dummy is present
        ReadOptions options = new ReadOptionsBuilder().build();
        Set<Class<?>> nonRef = options.getNonReferenceableClasses();
        assertNotNull("Non‑referenceable set should not be null", nonRef);
        assertTrue("Dummy class should be registered as permanent non‑referenceable",
                nonRef.contains(Dummy.class));

        // Clean up: remove Dummy from the permanent list so other tests are not affected
        clearPermanentNonReferenceableClasses();
    }

    /**
     * Utility method that clears the static permanent non‑referenceable class set inside
     * {@link ReadOptionsBuilder}. This is required because the builder stores the set in a
     * private static field and there is no public API to remove entries.
     */
    private static void clearPermanentNonReferenceableClasses() throws Exception {
        Field field = ReadOptionsBuilder.class.getDeclaredField("permanentNonReferenceableClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> set = (Set<Class<?>>) field.get(null);
        set.clear();
    }
}
