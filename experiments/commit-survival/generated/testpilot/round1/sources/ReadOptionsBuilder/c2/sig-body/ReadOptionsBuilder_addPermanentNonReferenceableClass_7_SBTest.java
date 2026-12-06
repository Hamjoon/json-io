package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_SBTest {

    @Test
    public void testAddPermanentNonReferenceableClass() throws Exception {
        // Obtain the private static BASE_NON_REFS set via reflection
        Field baseNonRefsField = ReadOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        baseNonRefsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseNonRefs = (Set<Class<?>>) baseNonRefsField.get(null);

        // Choose two distinct classes for testing
        Class<?> firstClass = String.class;
        Class<?> secondClass = Integer.class;

        // Ensure a clean state: remove the test classes if they are already present
        baseNonRefs.remove(firstClass);
        baseNonRefs.remove(secondClass);
        assertFalse("Pre‑condition failed: set should not contain firstClass", baseNonRefs.contains(firstClass));
        assertFalse("Pre‑condition failed: set should not contain secondClass", baseNonRefs.contains(secondClass));

        // Add the first class and verify it is stored
        ReadOptionsBuilder.addPermanentNonReferenceableClass(firstClass);
        assertTrue("BASE_NON_REFS should contain firstClass after addition", baseNonRefs.contains(firstClass));

        // Add the second class and verify both are stored
        ReadOptionsBuilder.addPermanentNonReferenceableClass(secondClass);
        assertTrue("BASE_NON_REFS should contain secondClass after addition", baseNonRefs.contains(secondClass));
        assertTrue("BASE_NON_REFS should still contain firstClass after adding secondClass", baseNonRefs.contains(firstClass));
    }
}
