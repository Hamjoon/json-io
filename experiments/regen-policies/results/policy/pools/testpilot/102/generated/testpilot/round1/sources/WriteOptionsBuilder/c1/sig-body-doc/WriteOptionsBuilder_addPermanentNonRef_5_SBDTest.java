package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonRef_5_SBDTest {

    /** Simple class used only for this test */
    private static final class DummyClass {}

    @Test
    public void testAddPermanentNonRef() throws Exception {
        // Obtain the private static field that holds the permanent non‑reference classes.
        Field baseNonRefsField = WriteOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        baseNonRefsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseNonRefs = (Set<Class<?>>) baseNonRefsField.get(null);

        // Ensure a clean start – the dummy class must not already be present.
        boolean alreadyPresent = baseNonRefs.contains(DummyClass.class);
        if (alreadyPresent) {
            // If it is present (perhaps from a previous test run), remove it first.
            baseNonRefs.remove(DummyClass.class);
        }
        assertFalse("DummyClass should not be present before the call", baseNonRefs.contains(DummyClass.class));

        // Call the method under test.
        WriteOptionsBuilder.addPermanentNonRef(DummyClass.class);

        // Verify that the class was added to the internal set.
        assertTrue("DummyClass should be present after addPermanentNonRef", baseNonRefs.contains(DummyClass.class));

        // Clean‑up: remove the class so that other tests are not affected.
        baseNonRefs.remove(DummyClass.class);
        assertFalse("DummyClass should be removed during clean‑up", baseNonRefs.contains(DummyClass.class));
    }
}
