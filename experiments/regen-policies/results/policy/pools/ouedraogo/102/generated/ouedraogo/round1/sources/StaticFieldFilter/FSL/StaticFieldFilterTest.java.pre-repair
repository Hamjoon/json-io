package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class StaticFieldFilterTest {

    // Helper classes containing fields with different modifiers
    static class SampleClass {
        public static int publicStatic;
        protected static String protectedStatic;
        static final double staticFinal = 3.14;
        private static long privateStatic;
        public int publicInstance;
        private String privateInstance;
    }

    /**
     * Verify that static fields (regardless of visibility or other modifiers)
     * are accepted by the filter (i.e., filter() returns true).
     */
    @Test
    public void testStaticFieldsAreAccepted() throws Exception {
        FieldFilter filter = new StaticFieldFilter();

        Field publicStatic = SampleClass.class.getDeclaredField("publicStatic");
        Field protectedStatic = SampleClass.class.getDeclaredField("protectedStatic");
        Field staticFinal = SampleClass.class.getDeclaredField("staticFinal");
        Field privateStatic = SampleClass.class.getDeclaredField("privateStatic");

        // All should be identified as static
        assertTrue("publicStatic should be static", Modifier.isStatic(publicStatic.getModifiers()));
        assertTrue("protectedStatic should be static", Modifier.isStatic(protectedStatic.getModifiers()));
        assertTrue("staticFinal should be static", Modifier.isStatic(staticFinal.getModifiers()));
        assertTrue("privateStatic should be static", Modifier.isStatic(privateStatic.getModifiers()));

        // Filter must return true for each static field
        assertTrue(filter.filter(publicStatic));
        assertTrue(filter.filter(protectedStatic));
        assertTrue(filter.filter(staticFinal));
        assertTrue(filter.filter(privateStatic));
    }

    /**
     * Verify that non‑static (instance) fields are rejected by the filter
     * (i.e., filter() returns false).
     */
    @Test
    public void testInstanceFieldsAreRejected() throws Exception {
        FieldFilter filter = new StaticFieldFilter();

        Field publicInstance = SampleClass.class.getDeclaredField("publicInstance");
        Field privateInstance = SampleClass.class.getDeclaredField("privateInstance");

        // Ensure they are not static
        assertFalse("publicInstance should not be static", Modifier.isStatic(publicInstance.getModifiers()));
        assertFalse("privateInstance should not be static", Modifier.isStatic(privateInstance.getModifiers()));

        // Filter must return false for each instance field
        assertFalse(filter.filter(publicInstance));
        assertFalse(filter.filter(privateInstance));
    }

    /**
     * Verify that a null argument leads to a NullPointerException.
     * The implementation directly dereferences the argument,
     * so a NPE is the expected behaviour.
     */
    @Test(expected = NullPointerException.class)
    public void testNullFieldThrowsNPE() {
        FieldFilter filter = new StaticFieldFilter();
        filter.filter(null); // should throw NPE
    }

    /**
     * Additional sanity check: a field that is both static and final
     * should still be treated as static.
     */
    @Test
    public void testStaticFinalField() throws Exception {
        FieldFilter filter = new StaticFieldFilter();

        Field staticFinal = SampleClass.class.getDeclaredField("staticFinal");
        assertTrue("staticFinal should be static", Modifier.isStatic(staticFinal.getModifiers()));
        assertTrue("staticFinal should be accepted by filter", filter.filter(staticFinal));
    }

    /**
     * Ensure that the filter does not accidentally consider synthetic
     * fields (e.g., those generated for enum ordinal) as static.
     * This test creates an anonymous inner class and checks its synthetic field.
     */
    @Test
    public void testSyntheticFieldIsNotStatic() throws Exception {
        FieldFilter filter = new StaticFieldFilter();

        // Anonymous inner class generates a synthetic field referencing the outer class
        Object anon = new Object() {
            // no explicit fields
        };
        Field[] fields = anon.getClass().getDeclaredFields();
        for (Field f : fields) {
            if (f.isSynthetic()) {
                // Synthetic fields are not static; the filter must return false
                assertFalse("Synthetic field should not be considered static", filter.filter(f));
            }
        }
    }
}
