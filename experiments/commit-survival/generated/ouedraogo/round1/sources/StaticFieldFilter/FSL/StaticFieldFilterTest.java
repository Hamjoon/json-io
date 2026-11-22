package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class StaticFieldFilterTest {

    /** The filter instance under test. */
    private final FieldFilter filter = new StaticFieldFilter();

    /** Helper class that contains a variety of fields with different modifiers. */
    private static class TestClass {
        public static int PUBLIC_STATIC = 1;
        private static String PRIVATE_STATIC = "privateStatic";
        public int PUBLIC_INSTANCE = 2;
        private String PRIVATE_INSTANCE = "privateInstance";
        static final double STATIC_FINAL = 3.14;
        final int INSTANCE_FINAL = 5;
        // A static field that is also volatile – still static, should be filtered.
        static volatile long STATIC_VOLATILE = 123L;
    }

    @Test
    public void filterReturnsTrueForPublicStaticField() throws Exception {
        Field f = TestClass.class.getDeclaredField("PUBLIC_STATIC");
        assertTrue("Public static field should be filtered (return true)", filter.filter(f));
    }

    @Test
    public void filterReturnsTrueForPrivateStaticField() throws Exception {
        Field f = TestClass.class.getDeclaredField("PRIVATE_STATIC");
        assertTrue("Private static field should be filtered (return true)", filter.filter(f));
    }

    @Test
    public void filterReturnsTrueForStaticFinalField() throws Exception {
        Field f = TestClass.class.getDeclaredField("STATIC_FINAL");
        assertTrue("Static final field should be filtered (return true)", filter.filter(f));
    }

    @Test
    public void filterReturnsTrueForStaticVolatileField() throws Exception {
        Field f = TestClass.class.getDeclaredField("STATIC_VOLATILE");
        assertTrue("Static volatile field should be filtered (return true)", filter.filter(f));
    }

    @Test
    public void filterReturnsFalseForPublicInstanceField() throws Exception {
        Field f = TestClass.class.getDeclaredField("PUBLIC_INSTANCE");
        assertFalse("Public instance field should NOT be filtered (return false)", filter.filter(f));
    }

    @Test
    public void filterReturnsFalseForPrivateInstanceField() throws Exception {
        Field f = TestClass.class.getDeclaredField("PRIVATE_INSTANCE");
        assertFalse("Private instance field should NOT be filtered (return false)", filter.filter(f));
    }

    @Test
    public void filterReturnsFalseForInstanceFinalField() throws Exception {
        Field f = TestClass.class.getDeclaredField("INSTANCE_FINAL");
        assertFalse("Instance final field should NOT be filtered (return false)", filter.filter(f));
    }

    @Test(expected = NullPointerException.class)
    public void filterThrowsNPEWhenFieldIsNull() {
        // The implementation does not guard against null, so a NPE is expected.
        filter.filter(null);
    }

    @Test
    public void filterConsistentlyHandlesAllDeclaredFields() throws Exception {
        // Verify that the filter's result matches Modifier.isStatic for every declared field.
        for (Field f : TestClass.class.getDeclaredFields()) {
            boolean expected = java.lang.reflect.Modifier.isStatic(f.getModifiers());
            boolean actual = filter.filter(f);
            assertEquals(
                    "Mismatch for field '" + f.getName() + "': expected " + expected + " but got " + actual,
                    expected,
                    actual);
        }
    }
}
