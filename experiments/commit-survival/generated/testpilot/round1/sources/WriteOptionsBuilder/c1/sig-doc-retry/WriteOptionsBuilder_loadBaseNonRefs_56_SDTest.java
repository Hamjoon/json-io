package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_loadBaseNonRefs_56_SDTest {

    /**
     * The internal field that stores the classes loaded by {@link WriteOptionsBuilder#loadBaseNonRefs()}
     * has changed its name across library versions (e.g. {@code baseNonRefs} vs {@code BASE_NON_REFS}).
     * This test uses reflection to locate the field by trying the known names, making the test robust
     * against such refactorings.
     */
    @Test
    public void testLoadBaseNonRefs() throws Exception {
        // Invoke the method – it should never throw.
        WriteOptionsBuilder.loadBaseNonRefs();

        // Try to locate the private static Set<Class<?>> field that holds the loaded classes.
        Field nonRefsField = null;
        String[] possibleNames = {"baseNonRefs", "BASE_NON_REFS", "baseNonRefsSet", "BASE_NON_REFS_SET"};
        for (String name : possibleNames) {
            try {
                nonRefsField = WriteOptionsBuilder.class.getDeclaredField(name);
                break; // found it
            } catch (NoSuchFieldException ignored) {
                // try the next name
            }
        }

        // If we still haven't found the field, fail with a clear message.
        assertNotNull("Could not locate the internal Set<Class<?>> field that stores base non‑refs. " +
                      "Tried names: baseNonRefs, BASE_NON_REFS, baseNonRefsSet, BASE_NON_REFS_SET",
                      nonRefsField);

        nonRefsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefs = (Set<Class<?>>) nonRefsField.get(null);

        // The set must be non‑null and contain at least one well‑known immutable class.
        assertNotNull("baseNonRefs set should not be null after loading", nonRefs);
        assertFalse("baseNonRefs set should contain entries", nonRefs.isEmpty());

        // java.lang.String is a canonical entry in nonRefs.txt, verify its presence.
        assertTrue("baseNonRefs should contain java.lang.String", nonRefs.contains(String.class));

        // Verify that a class that is definitely *not* in the list is absent.
        assertFalse("baseNonRefs should not contain java.util.ArrayList",
                    nonRefs.contains(java.util.ArrayList.class));
    }
}
