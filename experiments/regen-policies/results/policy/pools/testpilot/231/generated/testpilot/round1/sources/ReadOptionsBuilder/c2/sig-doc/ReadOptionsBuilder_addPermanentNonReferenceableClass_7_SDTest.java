package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_SDTest {

    @Test
    public void testAddPermanentNonReferenceableClass() throws Exception {
        // -----------------------------------------------------------------
        // Dummy class used for the test
        // -----------------------------------------------------------------
        class Dummy {}

        // -----------------------------------------------------------------
        // Locate the static Set that holds the permanent non‑referenceable
        // classes inside ReadOptionsBuilder.  The exact field name is not
        // part of the public API, so we locate it by type and modifiers.
        // -----------------------------------------------------------------
        Field permanentSetField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())
                    && Set.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                // The field must hold Class objects – we accept the first match.
                permanentSetField = f;
                break;
            }
        }
        assertNotNull("Could not locate the permanent non‑referenceable Set field", permanentSetField);

        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) permanentSetField.get(null);
        // Ensure a clean start – remove the test class if it was left over from a previous run.
        permanentSet.remove(Dummy.class);
        assertFalse("Permanent set should not contain Dummy before the test", permanentSet.contains(Dummy.class));

        // -----------------------------------------------------------------
        // Invoke the method under test
        // -----------------------------------------------------------------
        ReadOptionsBuilder.addPermanentNonReferenceableClass(Dummy.class);

        // -----------------------------------------------------------------
        // Verify that the static permanent set now contains the class
        // -----------------------------------------------------------------
        assertTrue("Permanent set should contain Dummy after addPermanentNonReferenceableClass",
                permanentSet.contains(Dummy.class));

        // -----------------------------------------------------------------
        // Build a fresh ReadOptions instance and verify that the class is
        // present in the instance's non‑referenceable collection.
        // -----------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Object readOptions = builder.build(); // the concrete type is ReadOptions

        // The ReadOptions class does not expose the collection publicly, so we
        // reach in via reflection.
        Field instanceSetField = null;
        for (Field f : readOptions.getClass().getDeclaredFields()) {
            if (Set.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                // Heuristic: the field should contain Class objects.
                @SuppressWarnings("unchecked")
                Set<Class<?>> test = (Set<Class<?>>) f.get(readOptions);
                if (test != null && test.contains(Dummy.class)) {
                    instanceSetField = f;
                    break;
                }
            }
        }
        assertNotNull("Could not locate the instance non‑referenceable Set field", instanceSetField);

        @SuppressWarnings("unchecked")
        Set<Class<?>> instanceSet = (Set<Class<?>>) instanceSetField.get(readOptions);
        assertTrue("Newly built ReadOptions should contain Dummy in its non‑referenceable set",
                instanceSet.contains(Dummy.class));
    }
}
