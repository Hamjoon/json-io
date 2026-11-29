package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonRef_5_SBTest {

    // Simple dummy class used for testing
    private static class Dummy {}

    @Test
    public void testAddPermanentNonRef() throws Exception {
        // Obtain the private static BASE_NON_REFS field via reflection
        Field baseNonRefsField = WriteOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        baseNonRefsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseNonRefs = (Set<Class<?>>) baseNonRefsField.get(null);

        // Ensure a clean state before the test
        baseNonRefs.clear();

        // Verify that the set does not contain Dummy initially
        assertFalse("BASE_NON_REFS should not contain Dummy before adding", baseNonRefs.contains(Dummy.class));

        // Call the method under test
        WriteOptionsBuilder.addPermanentNonRef(Dummy.class);

        // The set should now contain Dummy
        assertTrue("BASE_NON_REFS should contain Dummy after adding", baseNonRefs.contains(Dummy.class));

        // Capture the size after first addition
        int sizeAfterFirstAdd = baseNonRefs.size();

        // Adding the same class again should not change the set size (idempotent)
        WriteOptionsBuilder.addPermanentNonRef(Dummy.class);
        assertEquals("BASE_NON_REFS size should remain unchanged when adding the same class again",
                sizeAfterFirstAdd, baseNonRefs.size());

        // Adding a different class should increase the size
        WriteOptionsBuilder.addPermanentNonRef(String.class);
        assertTrue("BASE_NON_REFS should contain String after adding", baseNonRefs.contains(String.class));
        assertEquals("BASE_NON_REFS size should increase after adding a new class",
                sizeAfterFirstAdd + 1, baseNonRefs.size());
    }
}
