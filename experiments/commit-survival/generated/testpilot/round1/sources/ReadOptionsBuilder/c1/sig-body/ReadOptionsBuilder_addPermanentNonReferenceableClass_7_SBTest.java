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

    @Test
    public void testAddPermanentNonReferenceableClass() throws Exception {
        // The class we will add to the permanent non‑referenceable set.
        Class<?> testClass = String.class;

        // Ensure the set does not already contain the test class (clean state).
        Set<Class<?>> baseNonRefs = getBaseNonRefsSet();
        baseNonRefs.remove(testClass);

        // Call the method under test.
        ReadOptionsBuilder.addPermanentNonReferenceableClass(testClass);

        // Verify that the class was added.
        assertTrue("BASE_NON_REFS should contain the test class after addition",
                getBaseNonRefsSet().contains(testClass));

        // Clean up: remove the test class so other tests are not affected.
        getBaseNonRefsSet().remove(testClass);
    }

    /**
     * Uses reflection to obtain the private static {@code BASE_NON_REFS} field from {@link ReadOptionsBuilder}.
     *
     * @return the mutable Set holding permanent non‑referenceable classes
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getBaseNonRefsSet() throws Exception {
        Field field = ReadOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        field.setAccessible(true);
        return (Set<Class<?>>) field.get(null);
    }
}
