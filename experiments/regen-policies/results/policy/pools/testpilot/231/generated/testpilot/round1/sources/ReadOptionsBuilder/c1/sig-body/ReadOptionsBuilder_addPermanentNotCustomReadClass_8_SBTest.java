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

    /**
     * Verifies that a class added via {@code addPermanentNotCustomReadClass}
     * is stored in the internal {@code BASE_NOT_CUSTOM_READ} set.
     */
    @Test
    public void testAddPermanentNotCustomReadClass() throws Exception {
        // Use a distinct test class to avoid collisions with other tests.
        class Dummy {}

        // Obtain the private static field that holds the set of permanent not‑custom‑read classes.
        Field setField = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_CUSTOM_READ");
        setField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseSet = (Set<Class<?>>) setField.get(null);

        // Ensure a clean state for this test.
        baseSet.clear();
        assertFalse("Set should not contain Dummy before addition", baseSet.contains(Dummy.class));

        // Call the method under test.
        ReadOptionsBuilder.addPermanentNotCustomReadClass(Dummy.class);

        // Verify that the class was added.
        assertTrue("Set should contain Dummy after addition", baseSet.contains(Dummy.class));

        // Adding the same class again should not change the set size.
        int sizeBefore = baseSet.size();
        ReadOptionsBuilder.addPermanentNotCustomReadClass(Dummy.class);
        assertEquals("Set size should remain unchanged when adding duplicate", sizeBefore, baseSet.size());
    }
}
