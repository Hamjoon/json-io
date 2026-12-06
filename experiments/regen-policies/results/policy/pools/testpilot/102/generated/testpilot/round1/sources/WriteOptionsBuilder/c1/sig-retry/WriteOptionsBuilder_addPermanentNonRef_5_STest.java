package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonRef_5_STest {

    // Simple class used for the test
    public static class Dummy {}

    @Test
    public void testAddPermanentNonRef() throws Exception {
        // -----------------------------------------------------------------
        // Locate the private static Set<Class<?>> that stores the permanent
        // non‑reference classes.  The exact field name may differ between
        // library versions, so we search for a static Set whose name contains
        // the expected keywords.
        // -----------------------------------------------------------------
        Field setField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Set.class.isAssignableFrom(f.getType())) {
                int mods = f.getModifiers();
                if (Modifier.isStatic(mods) && Modifier.isPrivate(mods)) {
                    String name = f.getName().toUpperCase();
                    if (name.contains("NON") && name.contains("REF") && name.contains("PERMANENT")) {
                        setField = f;
                        break;
                    }
                }
            }
        }
        assertNotNull("Could not locate the permanent non‑reference Set field in WriteOptionsBuilder", setField);
        setField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) setField.get(null);

        // Ensure a clean state for the test – remove any previous entries.
        permanentSet.clear();

        // Verify that the set does not contain our Dummy class initially.
        assertFalse("Set should not contain Dummy before adding", permanentSet.contains(Dummy.class));

        // -----------------------------------------------------------------
        // Call the method under test.
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNonRef(Dummy.class);

        // -----------------------------------------------------------------
        // Validate that the class was added.
        // -----------------------------------------------------------------
        assertTrue("Set should contain Dummy after addPermanentNonRef", permanentSet.contains(Dummy.class));

        // Adding the same class again must not create duplicates (Set semantics).
        int sizeAfterFirstAdd = permanentSet.size();
        WriteOptionsBuilder.addPermanentNonRef(Dummy.class);
        assertEquals("Set size should remain unchanged when adding the same class again",
                sizeAfterFirstAdd, permanentSet.size());

        // Clean up for any subsequent tests.
        permanentSet.clear();
    }
}
