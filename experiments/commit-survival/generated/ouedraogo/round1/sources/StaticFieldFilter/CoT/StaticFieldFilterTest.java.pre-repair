package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class StaticFieldFilterTest {

    // -----------------------------------------------------------------
    // Helper class containing a variety of fields to be inspected.
    // -----------------------------------------------------------------
    private static class Sample {
        public static int PUBLIC_STATIC = 1;
        private static final String PRIVATE_STATIC_FINAL = "constant";
        protected static volatile long PROTECTED_STATIC_VOLATILE = 10L;
        public int instanceField = 5;
        private final double privateFinalInstance = 3.14;
    }

    // -----------------------------------------------------------------
    // 1. Basic functionality tests
    // -----------------------------------------------------------------
    @Test
    public void testFilterReturnsTrueForPublicStaticField() throws Exception {
        Field staticField = Sample.class.getField("PUBLIC_STATIC");
        FieldFilter filter = new StaticFieldFilter();
        assertTrue("Public static field should be accepted", filter.filter(staticField));
    }

    @Test
    public void testFilterReturnsTrueForPrivateStaticFinalField() throws Exception {
        Field staticFinalField = Sample.class.getDeclaredField("PRIVATE_STATIC_FINAL");
        // private field – need to make it accessible for reflection
        staticFinalField.setAccessible(true);
        FieldFilter filter = new StaticFieldFilter();
        assertTrue("Private static final field should be accepted", filter.filter(staticFinalField));
    }

    @Test
    public void testFilterReturnsTrueForProtectedStaticVolatileField() throws Exception {
        Field staticVolatile = Sample.class.getDeclaredField("PROTECTED_STATIC_VOLATILE");
        staticVolatile.setAccessible(true);
        FieldFilter filter = new StaticFieldFilter();
        assertTrue("Protected static volatile field should be accepted", filter.filter(staticVolatile));
    }

    @Test
    public void testFilterReturnsFalseForInstanceField() throws Exception {
        Field instance = Sample.class.getField("instanceField");
        FieldFilter filter = new StaticFieldFilter();
        assertFalse("Instance (non‑static) field should be rejected", filter.filter(instance));
    }

    @Test
    public void testFilterReturnsFalseForPrivateFinalInstanceField() throws Exception {
        Field privateFinal = Sample.class.getDeclaredField("privateFinalInstance");
        privateFinal.setAccessible(true);
        FieldFilter filter = new StaticFieldFilter();
        assertFalse("Private final instance field should be rejected", filter.filter(privateFinal));
    }

    // -----------------------------------------------------------------
    // 2. Edge‑case / exception tests
    // -----------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testFilterThrowsNullPointerExceptionWhenFieldIsNull() {
        FieldFilter filter = new StaticFieldFilter();
        filter.filter(null); // should throw NPE because we call field.getModifiers()
    }

    @Test
    public void testFilterConsistentlyReturnsTrueForAllStaticModifiersCombination() throws Exception {
        // Collect all static fields declared in Sample
        Field[] allFields = Sample.class.getDeclaredFields();
        FieldFilter filter = new StaticFieldFilter();

        for (Field f : allFields) {
            boolean isStatic = java.lang.reflect.Modifier.isStatic(f.getModifiers());
            if (isStatic) {
                // make private fields accessible to avoid IllegalAccessException
                f.setAccessible(true);
                assertTrue("Static field '" + f.getName() + "' should be accepted", filter.filter(f));
            } else {
                // sanity check: non‑static fields must be rejected
                assertFalse("Non‑static field '" + f.getName() + "' should be rejected", filter.filter(f));
            }
        }
    }
}
