package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_SBDTest {

    /** Simple class used only for this test */
    private static class Dummy {}

    @Test
    public void testAddPermanentNonReferenceableClass() throws Exception {
        // Ensure the static permanent list is clean before we start
        removeFromPermanentList(Dummy.class);

        // Add Dummy to the permanent non‑referenceable list
        ReadOptionsBuilder.addPermanentNonReferenceableClass(Dummy.class);

        // Build a fresh ReadOptions instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Object readOptions = builder.build();               // the concrete type is com.cedarsoftware.io.ReadOptions

        // Pull out the internal Set that holds the non‑referenceable classes
        Field nonRefField = readOptions.getClass().getDeclaredField("nonReferenceableClasses");
        nonRefField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSet = (Set<Class<?>>) nonRefField.get(readOptions);

        // Verify that our Dummy class is present
        assertTrue("Dummy class should be in the non‑referenceable set", nonRefSet.contains(Dummy.class));

        // Clean up – remove Dummy from the permanent list so other tests are not affected
        removeFromPermanentList(Dummy.class);
    }

    /**
     * Helper that removes a class from the static permanent non‑referenceable set.
     */
    private static void removeFromPermanentList(Class<?> clazz) throws Exception {
        Field baseField = ReadOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        baseField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseSet = (Set<Class<?>>) baseField.get(null);
        baseSet.remove(clazz);
    }
}
