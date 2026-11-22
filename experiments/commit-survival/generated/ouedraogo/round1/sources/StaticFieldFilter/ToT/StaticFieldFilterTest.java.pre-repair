package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StaticFieldFilterTest {

    /** Helper class that declares a variety of fields for reflection. */
    private static class SampleClass {
        public static int PUBLIC_STATIC = 1;
        private static final String PRIVATE_STATIC_FINAL = "constant";
        protected int nonStaticProtected;
        int packagePrivateNonStatic;
        public static volatile long PUBLIC_STATIC_VOLATILE = 0L;
    }

    /** 
     * Verify that a public static field is recognised as static.
     */
    @Test
    public void testFilterDetectsPublicStaticField() throws NoSuchFieldException {
        Field f = SampleClass.class.getField("PUBLIC_STATIC");
        FieldFilter filter = new StaticFieldFilter();

        assertTrue("Public static field should be filtered as static", filter.filter(f));
    }

    /** 
     * Verify that a private static final field is also recognised as static.
     */
    @Test
    public void testFilterDetectsPrivateStaticFinalField() throws NoSuchFieldException {
        Field f = SampleClass.class.getDeclaredField("PRIVATE_STATIC_FINAL");
        // make it accessible to avoid IllegalAccessException when retrieving modifiers
        f.setAccessible(true);
        FieldFilter filter = new StaticFieldFilter();

        assertTrue("Private static final field should be filtered as static", filter.filter(f));
    }

    /** 
     * Verify that a non‑static protected field is NOT recognised as static.
     */
    @Test
    public void testFilterRejectsNonStaticProtectedField() throws NoSuchFieldException {
        Field f = SampleClass.class.getDeclaredField("nonStaticProtected");
        f.setAccessible(true);
        FieldFilter filter = new StaticFieldFilter();

        assertFalse("Protected non‑static field must not be filtered as static", filter.filter(f));
    }

    /** 
     * Verify that a package‑private non‑static field is NOT recognised as static.
     */
    @Test
    public void testFilterRejectsPackagePrivateNonStaticField() throws NoSuchFieldException {
        Field f = SampleClass.class.getDeclaredField("packagePrivateNonStatic");
        f.setAccessible(true);
        FieldFilter filter = new StaticFieldFilter();

        assertThat("Package‑private non‑static field must not be filtered as static",
                filter.filter(f), is(false));
    }

    /** 
     * Verify that a static volatile field (still static) is recognised as static.
     */
    @Test
    public void testFilterDetectsStaticVolatileField() throws NoSuchFieldException {
        Field f = SampleClass.class.getDeclaredField("PUBLIC_STATIC_VOLATILE");
        f.setAccessible(true);
        FieldFilter filter = new StaticFieldFilter();

        assertTrue("Static volatile field should be filtered as static", filter.filter(f));
    }

    /** 
     * Edge case: passing {@code null} should result in a {@link NullPointerException}
     * because the implementation directly dereferences the argument.
     */
    @Test(expected = NullPointerException.class)
    public void testFilterThrowsNPEWhenFieldIsNull() {
        FieldFilter filter = new StaticFieldFilter();
        filter.filter(null); // should throw NPE
    }

    /** 
     * Verify that the filter logic aligns exactly with {@link Modifier#isStatic(int)}.
     * This cross‑check guards against future changes in the implementation.
     */
    @Test
    public void testFilterMatchesModifierIsStatic() throws NoSuchFieldException {
        Field[] fields = SampleClass.class.getDeclaredFields();
        FieldFilter filter = new StaticFieldFilter();

        for (Field field : fields) {
            boolean expected = Modifier.isStatic(field.getModifiers());
            boolean actual = filter.filter(field);
            assertThat("Filter result should match Modifier.isStatic for field: " + field.getName(),
                    actual, is(expected));
        }
    }
}
