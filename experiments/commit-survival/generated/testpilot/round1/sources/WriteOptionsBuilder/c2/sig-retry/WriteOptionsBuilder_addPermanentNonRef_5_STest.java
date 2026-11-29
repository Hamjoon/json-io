package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentNonRef(Class)}.
 *
 * The original test accessed a non‑existent field named {@code permanentNonRef}.
 * This version discovers the correct {@code Set<Class<?>>} field dynamically,
 * ensuring the test works even if the internal field name changes.
 */
public class WriteOptionsBuilder_addPermanentNonRef_5_STest {

    @Test
    public void testAddPermanentNonRef() throws Exception {
        // The class we will register as a permanent non‑reference type.
        Class<?> testClass = WriteOptionsBuilder_addPermanentNonRef_5_STest.class;

        // -----------------------------------------------------------------
        // Locate the (static) Set<Class<?>> field inside WriteOptionsBuilder.
        // The field name may differ between library versions, so we search
        // for any static Set field and use it.
        // -----------------------------------------------------------------
        Field[] fields = WriteOptionsBuilder.class.getDeclaredFields();
        Set<Class<?>> permanentSet = null;

        for (Field f : fields) {
            // We are only interested in static fields of type Set
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
                    && Set.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Set<Class<?>> candidate = (Set<Class<?>>) f.get(null);
                // The candidate should not be null; keep the first one we find.
                if (candidate != null) {
                    permanentSet = candidate;
                    break;
                }
            }
        }

        // If we could not locate the set, fail fast – the test cannot proceed.
        if (permanentSet == null) {
            throw new IllegalStateException(
                    "Unable to locate the internal Set<Class<?>> used for permanent non‑ref types in WriteOptionsBuilder.");
        }

        // Ensure a clean start for this test – remove the test class if it was already present.
        permanentSet.remove(testClass);

        // -----------------------------------------------------------------
        // Invoke the method under test.
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNonRef(testClass);

        // -----------------------------------------------------------------
        // Verify that the class was added to the internal set.
        // -----------------------------------------------------------------
        assertTrue(
                "The permanent non‑ref set should contain the test class after addPermanentNonRef",
                permanentSet.contains(testClass)
        );

        // Clean up so other tests are not affected.
        permanentSet.remove(testClass);
    }
}
