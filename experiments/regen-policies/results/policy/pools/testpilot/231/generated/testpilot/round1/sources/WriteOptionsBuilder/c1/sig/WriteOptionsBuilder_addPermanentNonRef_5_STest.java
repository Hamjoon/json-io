package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonRef_5_STest {

    // Simple dummy class used for the test
    private static class Dummy {}

    @Test
    public void testAddPermanentNonRef() throws Exception {
        // Locate the internal Set that stores the permanent‑non‑ref classes.
        // The json‑io library uses a private static field named "permanentNonRef".
        Field permanentNonRefField;
        try {
            permanentNonRefField = WriteOptionsBuilder.class.getDeclaredField("permanentNonRef");
        } catch (NoSuchFieldException e) {
            // Fallback: scan for any static Set<Class<?>> field.
            permanentNonRefField = null;
            for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) && Set.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object val = f.get(null);
                    if (val instanceof Set) {
                        // Heuristic: empty set or set containing Class objects
                        Set<?> s = (Set<?>) val;
                        if (s.isEmpty() || (s.iterator().hasNext() && s.iterator().next() instanceof Class)) {
                            permanentNonRefField = f;
                            break;
                        }
                    }
                }
            }
            assertNotNull("Unable to locate the internal permanent‑non‑ref Set in WriteOptionsBuilder", permanentNonRefField);
        }

        permanentNonRefField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentNonRefSet = (Set<Class<?>>) permanentNonRefField.get(null);
        assertNotNull("The permanent‑non‑ref Set should not be null", permanentNonRefSet);

        // Ensure the Dummy class is not already present
        assertFalse("Dummy should not be present before the call", permanentNonRefSet.contains(Dummy.class));

        int sizeBefore = permanentNonRefSet.size();

        // Invoke the method under test
        WriteOptionsBuilder.addPermanentNonRef(Dummy.class);

        // Verify that the class was added
        assertTrue("Dummy should be present after the call", permanentNonRefSet.contains(Dummy.class));
        assertEquals("Set size should increase by exactly one", sizeBefore + 1, permanentNonRefSet.size());

        // Call the method again – the Set should not grow further (idempotent)
        WriteOptionsBuilder.addPermanentNonRef(Dummy.class);
        assertEquals("Set size should remain unchanged on duplicate addition", sizeBefore + 1, permanentNonRefSet.size());
    }
}
