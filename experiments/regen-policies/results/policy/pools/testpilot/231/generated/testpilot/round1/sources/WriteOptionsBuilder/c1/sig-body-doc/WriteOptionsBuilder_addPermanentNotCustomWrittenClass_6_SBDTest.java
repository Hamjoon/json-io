package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNotCustomWrittenClass_6_SBDTest {

    /**
     * Verifies that {@link WriteOptionsBuilder#addPermanentNotCustomWrittenClass(Class)} adds the supplied
     * class to the internal permanent‑not‑custom‑written set.
     *
     * The test accesses the private static {@code BASE_NOT_CUSTOM_WRITTEN} field via reflection,
     * asserts that the class is not present before the call, present afterwards, and finally cleans
     * up the static state to avoid side‑effects on other tests.
     */
    @Test
    public void testAddPermanentNotCustomWrittenClass() throws Exception {
        // Use a distinct class that is unlikely to be in the set already.
        final Class<?> testClass = DummyTestClass.class;

        // Obtain the private static Set field that holds the permanent classes.
        Field setField = WriteOptionsBuilder.class.getDeclaredField("BASE_NOT_CUSTOM_WRITTEN");
        setField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseSet = (Set<Class<?>>) setField.get(null);

        // Ensure a clean start: remove the test class if it somehow already exists.
        baseSet.remove(testClass);
        assertFalse("Pre‑condition failed: test class should not be in the set", baseSet.contains(testClass));

        // Call the method under test.
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(testClass);

        // Verify that the class was added.
        assertTrue("The class should have been added to BASE_NOT_CUSTOM_WRITTEN", baseSet.contains(testClass));

        // Clean up: remove the class so other tests are not affected.
        baseSet.remove(testClass);
        assertFalse("Cleanup failed: test class should have been removed", baseSet.contains(testClass));
    }

    // Simple dummy class used solely for testing purposes.
    private static class DummyTestClass {
    }
}
