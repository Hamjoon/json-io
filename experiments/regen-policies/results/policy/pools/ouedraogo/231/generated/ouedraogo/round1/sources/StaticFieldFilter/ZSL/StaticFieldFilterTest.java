package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class StaticFieldFilterTest {

    /**
     * Helper class that defines a mixture of static and instance fields
     * with various visibility and modifier combinations.
     */
    private static class SampleClass {
        public static int PUBLIC_STATIC = 10;
        private static final String PRIVATE_STATIC_FINAL = "constant";
        protected static double PROTECTED_STATIC = 3.14;
        static long PACKAGE_STATIC = 123L;

        public int publicInstance = 1;
        private String privateInstance = "instance";
    }

    @Test
    public void testStaticPublicFieldIsFiltered() throws NoSuchFieldException {
        Field f = SampleClass.class.getDeclaredField("PUBLIC_STATIC");
        assertTrue("Field should be static", Modifier.isStatic(f.getModifiers()));

        FieldFilter filter = new StaticFieldFilter();
        assertTrue("Static public field must be accepted by filter", filter.filter(f));
    }

    @Test
    public void testStaticFinalPrivateFieldIsFiltered() throws NoSuchFieldException {
        Field f = SampleClass.class.getDeclaredField("PRIVATE_STATIC_FINAL");
        assertTrue("Field should be static", Modifier.isStatic(f.getModifiers()));
        assertTrue("Field should be final", Modifier.isFinal(f.getModifiers()));

        FieldFilter filter = new StaticFieldFilter();
        assertTrue("Static final private field must be accepted by filter", filter.filter(f));
    }

    @Test
    public void testStaticProtectedFieldIsFiltered() throws NoSuchFieldException {
        Field f = SampleClass.class.getDeclaredField("PROTECTED_STATIC");
        assertTrue("Field should be static", Modifier.isStatic(f.getModifiers()));

        FieldFilter filter = new StaticFieldFilter();
        assertTrue("Static protected field must be accepted by filter", filter.filter(f));
    }

    @Test
    public void testPackageStaticFieldIsFiltered() throws NoSuchFieldException {
        Field f = SampleClass.class.getDeclaredField("PACKAGE_STATIC");
        assertTrue("Field should be static", Modifier.isStatic(f.getModifiers()));

        FieldFilter filter = new StaticFieldFilter();
        assertTrue("Package‑level static field must be accepted by filter", filter.filter(f));
    }

    @Test
    public void testInstancePublicFieldIsNotFiltered() throws NoSuchFieldException {
        Field f = SampleClass.class.getDeclaredField("publicInstance");
        assertFalse("Field should NOT be static", Modifier.isStatic(f.getModifiers()));

        FieldFilter filter = new StaticFieldFilter();
        assertFalse("Instance field must be rejected by filter", filter.filter(f));
    }

    @Test
    public void testInstancePrivateFieldIsNotFiltered() throws NoSuchFieldException {
        Field f = SampleClass.class.getDeclaredField("privateInstance");
        assertFalse("Field should NOT be static", Modifier.isStatic(f.getModifiers()));

        FieldFilter filter = new StaticFieldFilter();
        assertFalse("Instance field must be rejected by filter", filter.filter(f));
    }

    @Test(expected = NullPointerException.class)
    public void testNullFieldThrowsException() {
        FieldFilter filter = new StaticFieldFilter();
        // Passing null should cause a NullPointerException because the implementation
        // dereferences the argument without a null‑check.
        filter.filter(null);
    }
}
