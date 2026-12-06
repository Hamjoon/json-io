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
        // Ensure the dummy class is not already present (defensive)
        clearPermanentSetIfPresent(Dummy.class);

        // Add the dummy class permanently
        ReadOptionsBuilder.addPermanentNonReferenceableClass(Dummy.class);

        // Build a fresh ReadOptions instance – it should contain the dummy class
        ReadOptions options = new ReadOptionsBuilder().build();

        Set<Class<?>> nonRef = getNonReferenceableClasses(options);
        assertNotNull("Non‑referenceable set must not be null", nonRef);
        assertTrue("Dummy class should be present in the non‑referenceable set",
                nonRef.contains(Dummy.class));

        // Clean up – remove the dummy class from the permanent set so other tests are unaffected
        clearPermanentSetIfPresent(Dummy.class);
    }

    /**
     * Helper that removes a class from the internal permanent non‑referenceable set
     * using reflection. The set is a private static field inside ReadOptionsBuilder.
     */
    @SuppressWarnings("unchecked")
    private static void clearPermanentSetIfPresent(Class<?> clazz) throws Exception {
        Field field = ReadOptionsBuilder.class.getDeclaredField("permanentNonReferenceableClasses");
        field.setAccessible(true);
        Set<Class<?>> set = (Set<Class<?>>) field.get(null);
        if (set != null) {
            set.remove(clazz);
        }
    }

    /**
     * Retrieves the non‑referenceable class set from a ReadOptions instance via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getNonReferenceableClasses(ReadOptions options) throws Exception {
        Field field = ReadOptions.class.getDeclaredField("nonReferenceableClasses");
        field.setAccessible(true);
        return (Set<Class<?>>) field.get(options);
    }
}
