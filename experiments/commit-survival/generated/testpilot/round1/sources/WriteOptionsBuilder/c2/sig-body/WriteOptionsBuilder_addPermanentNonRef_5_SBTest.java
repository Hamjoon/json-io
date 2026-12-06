package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonRef_5_SBTest {

    @Test
    public void testAddPermanentNonRef() throws Exception {
        // Obtain the private static BASE_NON_REFS field via reflection
        Field baseNonRefsField = WriteOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        baseNonRefsField.setAccessible(true);

        // The field is a Set<Class<?>> – capture its current contents so we can restore later
        @SuppressWarnings("unchecked")
        Set<Class<?>> originalSet = (Set<Class<?>>) baseNonRefsField.get(null);
        // Make a defensive copy of the original contents
        Set<Class<?>> backup = java.util.Collections.unmodifiableSet(java.util.Collections.unmodifiableSet(originalSet));

        try {
            // Clear the set to have a clean starting point for the test
            originalSet.clear();

            // Verify the set is initially empty
            assertTrue("BASE_NON_REFS should be empty before test", originalSet.isEmpty());

            // Add a class using the method under test
            WriteOptionsBuilder.addPermanentNonRef(String.class);

            // The set should now contain the added class
            assertTrue("BASE_NON_REFS should contain String.class after addPermanentNonRef",
                    originalSet.contains(String.class));

            // Add another class and verify both are present
            WriteOptionsBuilder.addPermanentNonRef(Integer.class);
            assertTrue("BASE_NON_REFS should contain Integer.class after second addPermanentNonRef",
                    originalSet.contains(Integer.class));
            assertEquals("BASE_NON_REFS should contain exactly two entries", 2, originalSet.size());

            // Adding the same class again should not increase the size (Set semantics)
            WriteOptionsBuilder.addPermanentNonRef(String.class);
            assertEquals("Adding duplicate class should not change set size", 2, originalSet.size());
        } finally {
            // Restore the original contents to avoid side‑effects on other tests
            originalSet.clear();
            originalSet.addAll(backup);
        }
    }
}
