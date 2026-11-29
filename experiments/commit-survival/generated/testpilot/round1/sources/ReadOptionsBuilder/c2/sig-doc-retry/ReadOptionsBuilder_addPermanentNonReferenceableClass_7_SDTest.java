package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests the static {@code addPermanentNonReferenceableClass} method of {@link ReadOptionsBuilder}.
 */
public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_SDTest {

    /** Simple class used only for this test. */
    public static class Dummy {}

    @Test
    public void testAddPermanentNonReferenceableClass() throws Exception {
        // Arrange – make sure the static set does not already contain Dummy
        clearPermanentNonReferenceableClasses(Dummy.class);

        // Act – add Dummy permanently
        ReadOptionsBuilder.addPermanentNonReferenceableClass(Dummy.class);

        // Build a fresh ReadOptions instance and verify that Dummy is present
        ReadOptions options = new ReadOptionsBuilder().build();

        // The ReadOptions class does not expose the non‑referenceable set via a public API,
        // so we obtain it reflectively.
        Field field = ReadOptions.class.getDeclaredField("nonReferenceableClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRef = (Set<Class<?>>) field.get(options);

        assertTrue("Dummy class should be present in the non‑referenceable set after permanent addition",
                nonRef.contains(Dummy.class));
    }

    /**
     * Removes the supplied class from the internal permanent set.
     * This is needed to keep the test isolated and not affect other tests.
     */
    private static void clearPermanentNonReferenceableClasses(Class<?> clazz) throws Exception {
        // The field name in ReadOptionsBuilder is "PERMANENT_NON_REFERENCEABLE_CLASSES"
        Field field = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_NON_REFERENCEABLE_CLASSES");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> set = (Set<Class<?>>) field.get(null);
        set.remove(clazz);
    }
}
