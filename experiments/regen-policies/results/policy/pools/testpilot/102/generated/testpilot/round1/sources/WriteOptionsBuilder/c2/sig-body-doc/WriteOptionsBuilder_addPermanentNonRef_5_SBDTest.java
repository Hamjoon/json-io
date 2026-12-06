package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonRef_5_SBDTest {

    // A simple dummy class used only for this test
    private static final class DummyClass {}

    @Test
    public void testAddPermanentNonRef() throws Exception {
        // Obtain the private static BASE_NON_REFS field via reflection
        Field baseNonRefsField = WriteOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        baseNonRefsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseNonRefs = (Set<Class<?>>) baseNonRefsField.get(null);

        // Ensure the set does not already contain our test class
        assertFalse("BASE_NON_REFS should not contain DummyClass before the call",
                baseNonRefs.contains(DummyClass.class));

        // Call the method under test
        WriteOptionsBuilder.addPermanentNonRef(DummyClass.class);

        // Verify that the class was added to the permanent non‑reference set
        assertTrue("BASE_NON_REFS should contain DummyClass after the call",
                baseNonRefs.contains(DummyClass.class));

        // Clean‑up: remove the class so other tests are not affected
        baseNonRefs.remove(DummyClass.class);
    }
}
