package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonRef_5_SDTest {

    /** Simple dummy class used for testing. */
    private static class Dummy {}

    @Test
    public void testAddPermanentNonRef() throws Exception {
        // Locate the private static Set that holds the permanent non‑referenceable classes.
        // The exact field name may change between library versions, so we search
        // for a static Set field whose name contains both "non" and "ref".
        Field targetField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Set.class.isAssignableFrom(f.getType())
                && java.lang.reflect.Modifier.isStatic(f.getModifiers())
                && f.getName().toLowerCase().contains("non")
                && f.getName().toLowerCase().contains("ref")) {
                targetField = f;
                break;
            }
        }
        assertNotNull("Could not locate the permanent non‑ref classes field in WriteOptionsBuilder", targetField);
        targetField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) targetField.get(null);

        // Ensure a clean state before the test runs
        permanentSet.clear();

        // Call the method under test
        WriteOptionsBuilder.addPermanentNonRef(Dummy.class);

        // Verify that the class was added to the internal set
        assertTrue("Dummy class should be registered as permanent non‑ref",
                permanentSet.contains(Dummy.class));

        // Clean up after ourselves to avoid side‑effects on other tests
        permanentSet.clear();
    }
}
