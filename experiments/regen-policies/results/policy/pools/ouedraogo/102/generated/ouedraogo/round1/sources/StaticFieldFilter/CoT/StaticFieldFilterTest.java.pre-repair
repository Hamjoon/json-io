package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link StaticFieldFilter}.
 */
public class StaticFieldFilterTest {

    // -----------------------------------------------------------------------
    // Helper classes containing fields with various modifier combinations
    // -----------------------------------------------------------------------
    private static class SampleClass {
        public static int PUBLIC_STATIC = 1;
        private static String PRIVATE_STATIC = "static";
        public static final double PUBLIC_STATIC_FINAL = Math.PI;
        public int instanceField;
        private final long privateFinalInstance = 42L;
    }

    // -----------------------------------------------------------------------
    // 1. Basic functionality tests
    // -----------------------------------------------------------------------
    @Test
    public void testFilterStaticField() throws NoSuchFieldException {
        Field staticField = SampleClass.class.getField("PUBLIC_STATIC");
        FieldFilter filter = new StaticFieldFilter();

        assertTrue("PUBLIC_STATIC should be identified as static", filter.filter(staticField));
    }

    @Test
    public void testFilterInstanceField() throws NoSuchFieldException {
        Field instanceField = SampleClass.class.getField("instanceField");
        FieldFilter filter = new StaticFieldFilter();

        assertFalse("instanceField should NOT be identified as static", filter.filter(instanceField));
    }

    // -----------------------------------------------------------------------
    // 2. Edge‑case / exception tests
    // -----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testFilterNullArgument() {
        FieldFilter filter = new StaticFieldFilter();
        filter.filter(null); // should throw NPE
    }

    @Test
    public void testFilterPrivateStaticField() throws NoSuchFieldException {
        // getDeclaredField needed for private members
        Field privateStatic = SampleClass.class.getDeclaredField("PRIVATE_STATIC");
        FieldFilter filter = new StaticFieldFilter();

        assertTrue("PRIVATE_STATIC should be identified as static", filter.filter(privateStatic));
    }

    @Test
    public void testFilterPublicStaticFinalField() throws NoSuchFieldException {
        Field staticFinal = SampleClass.class.getField("PUBLIC_STATIC_FINAL");
        FieldFilter filter = new StaticFieldFilter();

        assertTrue("PUBLIC_STATIC_FINAL should be identified as static", filter.filter(staticFinal));
    }

    @Test
    public void testFilterPrivateFinalInstanceField() throws NoSuchFieldException {
        Field privateFinalInstance = SampleClass.class.getDeclaredField("privateFinalInstance");
        FieldFilter filter = new StaticFieldFilter();

        assertFalse("privateFinalInstance is not static and should be rejected", filter.filter(privateFinalInstance));
    }

    // -----------------------------------------------------------------------
    // 3. Additional sanity check – verify that the underlying Modifier logic works
    // -----------------------------------------------------------------------
    @Test
    public void testModifierIsStaticDirectly() throws NoSuchFieldException {
        Field staticField = SampleClass.class.getField("PUBLIC_STATIC");
        int mods = staticField.getModifiers();

        assertTrue("Modifier.isStatic should be true for PUBLIC_STATIC", Modifier.isStatic(mods));
        assertTrue("StaticFieldFilter should agree", new StaticFieldFilter().filter(staticField));
    }
}
