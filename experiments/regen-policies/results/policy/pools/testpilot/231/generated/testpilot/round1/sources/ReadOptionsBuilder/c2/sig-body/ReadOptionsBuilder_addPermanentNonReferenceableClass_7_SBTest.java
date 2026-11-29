package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Set;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_SBTest {

    // Simple dummy class used for testing
    private static class Dummy {}

    @Test
    public void testAddPermanentNonReferenceableClass() throws Exception {
        // Ensure the dummy class is not already present (clean state)
        Set<Class<?>> before = getBaseNonRefsSet();
        before.remove(Dummy.class);

        // Invoke the method under test
        ReadOptionsBuilder.addPermanentNonReferenceableClass(Dummy.class);

        // Retrieve the internal set after the call
        Set<Class<?>> after = getBaseNonRefsSet();

        // Verify that the dummy class has been added
        assertTrue("BASE_NON_REFS should contain Dummy class after addition",
                after.contains(Dummy.class));

        // Clean up: remove the dummy class to avoid side‑effects on other tests
        after.remove(Dummy.class);
    }

    /**
     * Uses reflection to obtain the private static {@code BASE_NON_REFS} field from {@link ReadOptionsBuilder}.
     *
     * @return the mutable Set holding permanently non‑referenceable classes
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getBaseNonRefsSet() throws Exception {
        Field field = ReadOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        field.setAccessible(true);
        return (Set<Class<?>>) field.get(null);
    }
}
