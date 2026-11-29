package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentNonReferenceableClass(Class)}.
 */
public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_SBTest {

    /** Simple dummy class used for testing. */
    private static class DummyClass {}

    @Test
    public void testAddPermanentNonReferenceableClass() throws Exception {
        // Obtain the private static Set that holds the permanent non‑referenceable classes.
        Field field = ReadOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseNonRefs = (Set<Class<?>>) field.get(null);

        // Ensure a clean state for the test: remove DummyClass if it was already present.
        boolean wasPresent = baseNonRefs.remove(DummyClass.class);
        int sizeBefore = baseNonRefs.size();

        // Call the method under test.
        ReadOptionsBuilder.addPermanentNonReferenceableClass(DummyClass.class);

        // Verify that the class was added.
        assertTrue("BASE_NON_REFS should contain DummyClass after addition",
                baseNonRefs.contains(DummyClass.class));

        // Verify that the size increased by exactly one (unless it was already present before the test).
        int expectedSize = wasPresent ? sizeBefore : sizeBefore + 1;
        assertEquals("BASE_NON_REFS size should reflect the addition of DummyClass",
                expectedSize, baseNonRefs.size());
    }
}
