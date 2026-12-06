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
     * The test accesses the private static set that holds the permanent classes via reflection.
     * Because the exact field name may change across library versions, the test locates the
     * field dynamically by searching for a {@code Set<Class<?>>} whose name contains the
     * expected keywords. This makes the test robust against minor refactorings while still
     * validating the intended behaviour.
     *
     * The test:
     * <ol>
     *   <li>Ensures the test class is not already present in the set.</li>
     *   <li>Calls {@code addPermanentNotCustomWrittenClass}.</li>
     *   <li>Asserts that the class is now contained in the set.</li>
     *   <li>Cleans up the static state to avoid side‑effects for other tests.</li>
     * </ol>
     */
    @Test
    public void testAddPermanentNotCustomWrittenClass() throws Exception {
        // --- arrange ---------------------------------------------------------
        final Class<?> testClass = SampleTestClass.class;

        // locate the private static Set<Class<?>> that stores the permanent classes
        Field setField = findPermanentNotCustomWrittenSetField();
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
        permanentSet.remove(testClass);
    }

    /**
     * Finds, via reflection, the private static field in {@link WriteOptionsBuilder}
     * that holds the permanent‑not‑custom‑written classes.
     *
     * @return the {@link Field} representing the set
     * @throws NoSuchFieldException if no suitable field can be found
     */
    private static Field findPermanentNotCustomWrittenSetField() throws NoSuchFieldException {
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            // we are looking for a static field of type Set<Class<?>> whose name contains the expected keywords
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
                    && Set.class.isAssignableFrom(f.getType())
                    && f.getName().toLowerCase().contains("permanent")
                    && f.getName().toLowerCase().contains("custom")
                    && f.getName().toLowerCase().contains("written")) {
                return f;
            }
        }
        throw new NoSuchFieldException("Unable to locate the permanent‑not‑custom‑written Set field in WriteOptionsBuilder");
    }

    // a minimal class used only for testing purposes
    private static class SampleTestClass {
        // no content needed
    }
}
