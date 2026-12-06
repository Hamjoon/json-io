package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonRef_5_SBDTest {

    // Simple class used only for this test
    private static class DummyClass {}

    @Test
    public void testAddPermanentNonRef() throws Exception {
        // Obtain the private static BASE_NON_REFS set via reflection
        Field baseNonRefsField = WriteOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        baseNonRefsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseNonRefs = (Set<Class<?>>) baseNonRefsField.get(null);

        // Ensure the dummy class is not already present (test pre‑condition)
        assertFalse("DummyClass should not be present before adding", baseNonRefs.contains(DummyClass.class));

        // Call the method under test
        WriteOptionsBuilder.addPermanentNonRef(DummyClass.class);

        // Verify that the class was added to the permanent non‑reference set
        assertTrue("DummyClass should be present after addPermanentNonRef", baseNonRefs.contains(DummyClass.class));

        // Clean‑up: remove the class so other tests are not affected
        baseNonRefs.remove(DummyClass.class);
    }
}
