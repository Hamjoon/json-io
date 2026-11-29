package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonRef_5_STest {

    // Simple dummy class used for testing
    public static class Dummy {}

    @Test
    public void testAddPermanentNonRef() throws Exception {
        // Locate the private static Set that holds the permanent non‑reference classes.
        // The exact field name varies between json‑io versions, so we locate it by type.
        Field setField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && Set.class.isAssignableFrom(f.getType())) {
                setField = f;
                break;
            }
        }
        assertNotNull("Could not locate the static Set field in WriteOptionsBuilder", setField);
        setField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) setField.get(null);

        // Remember the original size so we can verify that exactly one entry is added.
        int originalSize = permanentSet.size();

        // Ensure the test class is not already present (clean state for this test run).
        permanentSet.remove(Dummy.class);

        try {
            // Call the method under test.
            WriteOptionsBuilder.addPermanentNonRef(Dummy.class);

            // Verify that the class was added.
            assertTrue("Dummy class should be present in the permanent non‑ref set",
                    permanentSet.contains(Dummy.class));

            // Verify that the set grew by exactly one element.
            assertEquals("Set size should increase by one after adding a new class",
                    originalSize + 1, permanentSet.size());
        } finally {
            // Clean up: remove the test class so other tests are not affected.
            permanentSet.remove(Dummy.class);
        }
    }
}
