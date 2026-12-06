package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNotCustomWrittenClass_6_SDTest {

    /**
     * Verifies that {@link WriteOptionsBuilder#addPermanentNotCustomWrittenClass(Class)} registers the
     * supplied class in the internal permanent‑not‑custom‑written set.
     *
     * The test accesses the private static field {@code permanentNotCustomWrittenClasses}
     * via reflection, checks that the test class is not present before the call,
     * invokes the method, and then asserts that the class is present afterwards.
     * Finally the test cleans up the static state to avoid side‑effects for other tests.
     */
    @Test
    public void testAddPermanentNotCustomWrittenClass() throws Exception {
        // --- arrange ---------------------------------------------------------
        // a simple class to use for the test
        final Class<?> testClass = SampleTestClass.class;

        // obtain the private static Set that holds the permanent classes
        Field setField = WriteOptionsBuilder.class.getDeclaredField("permanentNotCustomWrittenClasses");
        setField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) setField.get(null);

        // ensure a clean start – remove the test class if it was left over from a previous run
        permanentSet.remove(testClass);

        // sanity check: the set must not contain the class before we add it
        assertFalse("Pre‑condition failed: set already contains the test class", permanentSet.contains(testClass));

        // --- act -------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(testClass);

        // --- assert ----------------------------------------------------------
        assertTrue("The class should have been added to the permanent set", permanentSet.contains(testClass));

        // --- cleanup ---------------------------------------------------------
        // remove the class to keep static state pristine for other tests
        permanentSet.remove(testClass);
    }

    // a minimal class used only for testing purposes
    private static class SampleTestClass {
        // no content needed
    }
}
