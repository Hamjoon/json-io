package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_SBDTest {

    /** Simple dummy class used only for this test. */
    public static class Dummy {}

    @Test
    public void testAddPermanentNonReferenceableClass() throws Exception {
        // Ensure the static set does not already contain Dummy (defensive)
        Set<Class<?>> baseSet = getBaseNonRefsSet();
        baseSet.remove(Dummy.class);

        // Call the method under test
        ReadOptionsBuilder.addPermanentNonReferenceableClass(Dummy.class);

        // Verify that the static BASE_NON_REFS now contains the class
        assertTrue("BASE_NON_REFS should contain Dummy after addition",
                getBaseNonRefsSet().contains(Dummy.class));

        // Build a new ReadOptions instance and verify it inherits the permanent entry
        ReadOptions options = new ReadOptionsBuilder().build();
        assertNotNull("ReadOptions should not be null", options);
        assertTrue("ReadOptions should contain Dummy in its non‑referenceable classes",
                getNonReferenceableClasses(options).contains(Dummy.class));

        // Clean‑up: remove Dummy from the static set so other tests are not affected
        getBaseNonRefsSet().remove(Dummy.class);
    }

    /** Helper to obtain the private static BASE_NON_REFS field from ReadOptionsBuilder. */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getBaseNonRefsSet() throws Exception {
        Field field = ReadOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        field.setAccessible(true);
        return (Set<Class<?>>) field.get(null);
    }

    /** Helper to obtain the private nonReferenceableClasses field from a ReadOptions instance. */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getNonReferenceableClasses(ReadOptions options) throws Exception {
        Field field = ReadOptions.class.getDeclaredField("nonReferenceableClasses");
        field.setAccessible(true);
        return (Set<Class<?>>) field.get(options);
    }
}
