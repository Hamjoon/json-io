package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_loadBaseNonRefs_56_SDTest {

    @Test
    public void testLoadBaseNonRefs() throws Exception {
        // Ensure the static method can be invoked without throwing.
        WriteOptionsBuilder.loadBaseNonRefs();

        // The implementation stores the loaded classes in a private static Set<Class<?>> field.
        // Use reflection to obtain that field.
        Field nonRefsField = WriteOptionsBuilder.class.getDeclaredField("baseNonRefs");
        nonRefsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefs = (Set<Class<?>>) nonRefsField.get(null);

        // The set must be non‑null and contain at least one well‑known immutable class.
        assertNotNull("baseNonRefs set should not be null after loading", nonRefs);
        assertFalse("baseNonRefs set should contain entries", nonRefs.isEmpty());

        // java.lang.String is a canonical entry in nonRefs.txt, verify its presence.
        assertTrue("baseNonRefs should contain java.lang.String", nonRefs.contains(String.class));

        // Verify that a class that is definitely *not* in the list is absent.
        assertFalse("baseNonRefs should not contain java.util.ArrayList", nonRefs.contains(java.util.ArrayList.class));
    }
}
