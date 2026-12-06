package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentNotCustomReadClass(Class)}.
 */
public class ReadOptionsBuilder_addPermanentNotCustomReadClass_8_SBTest {

    /** Simple dummy class used for testing. */
    private static class Dummy {}

    @Test
    public void testAddPermanentNotCustomReadClass() throws Exception {
        // Obtain the private static field that holds the permanent not‑custom‑read classes.
        Field field = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_CUSTOM_READ");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> originalSet = (Set<Class<?>>) field.get(null);

        // Make a defensive copy so we can restore the original state after the test.
        Set<Class<?>> backup = java.util.Collections.unmodifiableSet(java.util.Collections.unmodifiableSet(originalSet));
        try {
            // Ensure the test class is not already present.
            originalSet.remove(Dummy.class);

            // Call the method under test.
            ReadOptionsBuilder.addPermanentNotCustomReadClass(Dummy.class);

            // Verify that the class was added.
            assertTrue("BASE_NOT_CUSTOM_READ should contain Dummy after addition",
                       originalSet.contains(Dummy.class));

            // Verify that adding the same class again does not cause an exception and the set size stays the same.
            int sizeBefore = originalSet.size();
            ReadOptionsBuilder.addPermanentNotCustomReadClass(Dummy.class);
            assertEquals("Set size should remain unchanged when adding duplicate class",
                         sizeBefore, originalSet.size());
        } finally {
            // Restore the original contents of the set to avoid side‑effects on other tests.
            originalSet.clear();
            originalSet.addAll(backup);
        }
    }
}
