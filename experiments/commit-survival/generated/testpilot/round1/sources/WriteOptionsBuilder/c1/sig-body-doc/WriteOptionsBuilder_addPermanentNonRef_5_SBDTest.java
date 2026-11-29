package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonRef_5_SBDTest {

    // Simple class used for the test
    private static class Sample {}

    @Test
    public void testAddPermanentNonRef() throws Exception {
        // Obtain the internal static set that stores permanent non‑referenceable classes
        Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseNonRefs = (Set<Class<?>>) field.get(null);

        // Ensure a clean state before the test
        baseNonRefs.remove(Sample.class);
        assertFalse("Set should not contain Sample before the call", baseNonRefs.contains(Sample.class));

        // Call the method under test
        WriteOptionsBuilder.addPermanentNonRef(Sample.class);

        // Verify that the class was added to the internal set
        assertTrue("Set should contain Sample after the call", baseNonRefs.contains(Sample.class));

        // Clean up to avoid side‑effects for other tests
        baseNonRefs.remove(Sample.class);
    }
}
