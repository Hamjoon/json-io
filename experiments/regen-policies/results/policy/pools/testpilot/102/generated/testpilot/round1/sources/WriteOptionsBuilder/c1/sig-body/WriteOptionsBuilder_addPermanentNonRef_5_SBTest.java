package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonRef_5_SBTest {

    /** Simple dummy class used for testing. */
    private static class Dummy {}

    @Test
    public void testAddPermanentNonRef() throws Exception {
        // Obtain the private static BASE_NON_REFS field from WriteOptionsBuilder
        Field baseNonRefsField = WriteOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        baseNonRefsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseNonRefs = (Set<Class<?>>) baseNonRefsField.get(null);

        // Ensure a clean start – remove the test class if it is already present
        baseNonRefs.remove(Dummy.class);
        assertFalse("BASE_NON_REFS should not contain Dummy before the test", baseNonRefs.contains(Dummy.class));

        // Call the method under test
        WriteOptionsBuilder.addPermanentNonRef(Dummy.class);

        // Verify that the class was added
        assertTrue("BASE_NON_REFS should contain Dummy after addPermanentNonRef", baseNonRefs.contains(Dummy.class));

        // Verify that adding the same class again does not create duplicates (set semantics)
        int sizeAfterFirstAdd = baseNonRefs.size();
        WriteOptionsBuilder.addPermanentNonRef(Dummy.class);
        assertEquals("BASE_NON_REFS size should remain unchanged when adding the same class again",
                sizeAfterFirstAdd, baseNonRefs.size());

        // Clean up to avoid side‑effects for other tests
        baseNonRefs.remove(Dummy.class);
        assertFalse("BASE_NON_REFS should be cleaned up after the test", baseNonRefs.contains(Dummy.class));
    }
}
