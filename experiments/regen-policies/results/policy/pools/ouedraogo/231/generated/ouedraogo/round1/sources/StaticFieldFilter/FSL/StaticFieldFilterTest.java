package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class StaticFieldFilterTest {

    // ----------------------------------------------------------------------
    // Helper classes containing fields with various modifier combinations
    // ----------------------------------------------------------------------
    private static class Sample {
        static int STATIC_INT;
        int instanceInt;
        static final String STATIC_FINAL_STRING = "constant";
        private static long PRIVATE_STATIC_LONG;
        protected static volatile double PROTECTED_STATIC_VOLATILE_DOUBLE;
        final boolean instanceFinalBool = true;
    }

    private static class SubSample extends Sample {
        static char STATIC_CHAR_IN_SUB;
        char instanceCharInSub;
    }

    // ----------------------------------------------------------------------
    // Basic behavior: static fields are accepted, non‑static fields are rejected
    // ----------------------------------------------------------------------
    @Test
    public void testStaticFieldIsAccepted() throws Exception {
        Field staticInt = Sample.class.getDeclaredField("STATIC_INT");
        Field staticFinalString = Sample.class.getDeclaredField("STATIC_FINAL_STRING");
        Field privateStaticLong = Sample.class.getDeclaredField("PRIVATE_STATIC_LONG");
        Field protectedStaticVolatileDouble = Sample.class.getDeclaredField("PROTECTED_STATIC_VOLATILE_DOUBLE");
        Field staticCharInSub = SubSample.class.getDeclaredField("STATIC_CHAR_IN_SUB");

        FieldFilter filter = new StaticFieldFilter();

        assertTrue("STATIC_INT should be recognised as static", filter.filter(staticInt));
        assertTrue("STATIC_FINAL_STRING should be recognised as static", filter.filter(staticFinalString));
        assertTrue("PRIVATE_STATIC_LONG should be recognised as static", filter.filter(privateStaticLong));
        assertTrue("PROTECTED_STATIC_VOLATILE_DOUBLE should be recognised as static", filter.filter(protectedStaticVolatileDouble));
        assertTrue("STATIC_CHAR_IN_SUB should be recognised as static", filter.filter(staticCharInSub));
    }

    @Test
    public void testNonStaticFieldIsRejected() throws Exception {
        Field instanceInt = Sample.class.getDeclaredField("instanceInt");
        Field instanceFinalBool = Sample.class.getDeclaredField("instanceFinalBool");
        Field instanceCharInSub = SubSample.class.getDeclaredField("instanceCharInSub");

        FieldFilter filter = new StaticFieldFilter();

        assertFalse("instanceInt should NOT be recognised as static", filter.filter(instanceInt));
        assertFalse("instanceFinalBool should NOT be recognised as static", filter.filter(instanceFinalBool));
        assertFalse("instanceCharInSub should NOT be recognised as static", filter.filter(instanceCharInSub));
    }

    // ----------------------------------------------------------------------
    // Edge cases – verify that the filter works with unusual modifier combos
    // ----------------------------------------------------------------------
    @Test
    public void testStaticAndTransientField() throws Exception {
        class TransientHolder {
            static transient int STATIC_TRANSIENT = 0;
        }
        Field staticTransient = TransientHolder.class.getDeclaredField("STATIC_TRANSIENT");
        FieldFilter filter = new StaticFieldFilter();
        assertTrue("STATIC_TRANSIENT should be recognised as static despite being transient", filter.filter(staticTransient));
        assertTrue("Modifier.isStatic should be true", Modifier.isStatic(staticTransient.getModifiers()));
    }

    @Test
    public void testStaticFieldInAnonymousClass() throws Exception {
        Object anon = new Object() {
            static final int ANON_STATIC_FINAL = 42;
        };
        // Access the generated anonymous class
        Class<?> anonClass = anon.getClass();
        Field anonStatic = anonClass.getDeclaredField("ANON_STATIC_FINAL");
        FieldFilter filter = new StaticFieldFilter();
        assertTrue("Static field in anonymous class should be recognised as static", filter.filter(anonStatic));
    }

    // ----------------------------------------------------------------------
    // Defensive test – null argument handling
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testFilterWithNullFieldThrowsNPE() {
        FieldFilter filter = new StaticFieldFilter();
        filter.filter(null); // should throw NPE because the implementation dereferences the argument
    }

    // ----------------------------------------------------------------------
    // Verify that the filter does not alter field accessibility
    // ----------------------------------------------------------------------
    @Test
    public void testFilterDoesNotChangeFieldAccessibility() throws Exception {
        Field privateStatic = Sample.class.getDeclaredField("PRIVATE_STATIC_LONG");
        boolean originalAccessible = privateStatic.isAccessible();

        FieldFilter filter = new StaticFieldFilter();
        filter.filter(privateStatic);

        assertEquals("Filter must not change the field's accessible flag", originalAccessible, privateStatic.isAccessible());
    }
}
