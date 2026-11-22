package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class StaticFieldFilterTest {

    /**
     * Helper class that contains a variety of fields with different
     * modifier combinations to be used in the tests.
     */
    private static class SampleClass {
        public static int staticPublic;
        private static final String staticPrivateFinal = "constant";
        protected int instanceProtected;
        int instancePackage;
        private static volatile long staticVolatile;
    }

    /**
     * Verify that the filter returns {@code true} for a public static field.
     */
    @Test
    public void testStaticPublicFieldIsFiltered() throws NoSuchFieldException {
        Field field = SampleClass.class.getField("staticPublic");
        assertTrue("Field should be identified as static", Modifier.isStatic(field.getModifiers()));

        FieldFilter filter = new StaticFieldFilter();
        assertTrue("StaticFieldFilter.filter should return true for static fields", filter.filter(field));
    }

    /**
     * Verify that the filter returns {@code true} for a private static final field.
     */
    @Test
    public void testStaticPrivateFinalFieldIsFiltered() throws NoSuchFieldException {
        Field field = SampleClass.class.getDeclaredField("staticPrivateFinal");
        assertTrue("Field should be identified as static", Modifier.isStatic(field.getModifiers()));

        FieldFilter filter = new StaticFieldFilter();
        assertTrue("StaticFieldFilter.filter should return true for static final fields", filter.filter(field));
    }

    /**
     * Verify that the filter returns {@code true} for a static volatile field.
     */
    @Test
    public void testStaticVolatileFieldIsFiltered() throws NoSuchFieldException {
        Field field = SampleClass.class.getDeclaredField("staticVolatile");
        assertTrue("Field should be identified as static", Modifier.isStatic(field.getModifiers()));

        FieldFilter filter = new StaticFieldFilter();
        assertTrue("StaticFieldFilter.filter should return true for static volatile fields", filter.filter(field));
    }

    /**
     * Verify that the filter returns {@code false} for a protected instance field.
     */
    @Test
    public void testInstanceProtectedFieldIsNotFiltered() throws NoSuchFieldException {
        Field field = SampleClass.class.getDeclaredField("instanceProtected");
        assertFalse("Field should not be identified as static", Modifier.isStatic(field.getModifiers()));

        FieldFilter filter = new StaticFieldFilter();
        assertFalse("StaticFieldFilter.filter should return false for instance fields", filter.filter(field));
    }

    /**
     * Verify that the filter returns {@code false} for a package‑private instance field.
     */
    @Test
    public void testInstancePackageFieldIsNotFiltered() throws NoSuchFieldException {
        Field field = SampleClass.class.getDeclaredField("instancePackage");
        assertFalse("Field should not be identified as static", Modifier.isStatic(field.getModifiers()));

        FieldFilter filter = new StaticFieldFilter();
        assertFalse("StaticFieldFilter.filter should return false for instance fields", filter.filter(field));
    }

    /**
     * Verify that passing {@code null} to the filter results in a {@link NullPointerException}.
     * The implementation calls {@code field.getModifiers()}, which will throw NPE for a null argument.
     */
    @Test(expected = NullPointerException.class)
    public void testNullFieldThrowsNPE() {
        FieldFilter filter = new StaticFieldFilter();
        filter.filter(null);
    }
}
