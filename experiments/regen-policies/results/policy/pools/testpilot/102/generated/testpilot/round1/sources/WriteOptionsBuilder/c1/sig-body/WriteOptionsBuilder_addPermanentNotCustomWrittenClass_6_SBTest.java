package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentNotCustomWrittenClass(Class)}.
 */
public class WriteOptionsBuilder_addPermanentNotCustomWrittenClass_6_SBTest {

    /**
     * Verifies that a class added via {@code addPermanentNotCustomWrittenClass}
     * is stored in the internal {@code BASE_NOT_CUSTOM_WRITTEN} set.
     */
    @Test
    public void testAddPermanentNotCustomWrittenClass() throws Exception {
        // Use a distinct class for testing – an inner class of this test.
        class DummyClass {}

        // Access the private static field that holds the set of permanent not‑custom‑written classes.
        Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_NOT_CUSTOM_WRITTEN");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseSet = (Set<Class<?>>) field.get(null);

        // Ensure the set does not already contain our test class.
        boolean alreadyPresent = baseSet.contains(DummyClass.class);
        if (alreadyPresent) {
            // If it is already present (unlikely), remove it first to have a clean state.
            baseSet.remove(DummyClass.class);
        }

        // Call the method under test.
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(DummyClass.class);

        // Verify that the class was added.
        assertTrue("BASE_NOT_CUSTOM_WRITTEN should contain DummyClass after addition",
                baseSet.contains(DummyClass.class));

        // Clean up: remove the test class to avoid side‑effects on other tests.
        baseSet.remove(DummyClass.class);
    }
}
