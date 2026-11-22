package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class StaticFieldFilterTest {

    /**
     * Helper class that defines a mixture of static and instance fields
     * with different visibility and other modifiers.
     */
    private static class SampleClass {
        public static int PUBLIC_STATIC = 1;
        private static final String PRIVATE_STATIC_FINAL = "const";
        protected static volatile double PROTECTED_STATIC_VOLATILE = 3.14;
        static long PACKAGE_STATIC = 42L;

        public int publicInstance = 5;
        private final String privateInstanceFinal = "inst";
        protected volatile boolean protectedInstanceVolatile = true;
        boolean packageInstance = false;
    }

    private final FieldFilter filter = new StaticFieldFilter();

    @Test
    public void testStaticPublicFieldIsFiltered() throws Exception {
        Field f = SampleClass.class.getDeclaredField("PUBLIC_STATIC");
        assertTrue("PUBLIC_STATIC should be identified as static", filter.filter(f));
        assertTrue("Modifiers should contain STATIC flag", Modifier.isStatic(f.getModifiers()));
    }

    @Test
    public void testStaticPrivateFinalFieldIsFiltered() throws Exception {
        Field f = SampleClass.class.getDeclaredField("PRIVATE_STATIC_FINAL");
        assertTrue("PRIVATE_STATIC_FINAL should be identified as static", filter.filter(f));
        assertTrue("Modifiers should contain STATIC flag", Modifier.isStatic(f.getModifiers()));
        assertTrue("Modifiers should contain FINAL flag", Modifier.isFinal(f.getModifiers()));
    }

    @Test
    public void testStaticProtectedVolatileFieldIsFiltered() throws Exception {
        Field f = SampleClass.class.getDeclaredField("PROTECTED_STATIC_VOLATILE");
        assertTrue("PROTECTED_STATIC_VOLATILE should be identified as static", filter.filter(f));
        assertTrue("Modifiers should contain STATIC flag", Modifier.isStatic(f.getModifiers()));
        assertTrue("Modifiers should contain VOLATILE flag", Modifier.isVolatile(f.getModifiers()));
    }

    @Test
    public void testPackageStaticFieldIsFiltered() throws Exception {
        Field f = SampleClass.class.getDeclaredField("PACKAGE_STATIC");
        assertTrue("PACKAGE_STATIC should be identified as static", filter.filter(f));
        assertTrue("Modifiers should contain STATIC flag", Modifier.isStatic(f.getModifiers()));
    }

    @Test
    public void testInstancePublicFieldIsNotFiltered() throws Exception {
        Field f = SampleClass.class.getDeclaredField("publicInstance");
        assertFalse("publicInstance should NOT be identified as static", filter.filter(f));
        assertFalse("Modifiers should NOT contain STATIC flag", Modifier.isStatic(f.getModifiers()));
    }

    @Test
    public void testInstancePrivateFinalFieldIsNotFiltered() throws Exception {
        Field f = SampleClass.class.getDeclaredField("privateInstanceFinal");
        assertFalse("privateInstanceFinal should NOT be identified as static", filter.filter(f));
        assertFalse("Modifiers should NOT contain STATIC flag", Modifier.isStatic(f.getModifiers()));
        assertTrue("Modifiers should contain FINAL flag", Modifier.isFinal(f.getModifiers()));
    }

    @Test
    public void testInstanceProtectedVolatileFieldIsNotFiltered() throws Exception {
        Field f = SampleClass.class.getDeclaredField("protectedInstanceVolatile");
        assertFalse("protectedInstanceVolatile should NOT be identified as static", filter.filter(f));
        assertFalse("Modifiers should NOT contain STATIC flag", Modifier.isStatic(f.getModifiers()));
        assertTrue("Modifiers should contain VOLATILE flag", Modifier.isVolatile(f.getModifiers()));
    }

    @Test
    public void testPackageInstanceFieldIsNotFiltered() throws Exception {
        Field f = SampleClass.class.getDeclaredField("packageInstance");
        assertFalse("packageInstance should NOT be identified as static", filter.filter(f));
        assertFalse("Modifiers should NOT contain STATIC flag", Modifier.isStatic(f.getModifiers()));
    }

    @Test(expected = NullPointerException.class)
    public void testNullFieldThrowsException() {
        filter.filter(null);
    }

    @Test
    public void testFilterConsistencyAcrossMultipleCalls() throws Exception {
        Field staticField = SampleClass.class.getDeclaredField("PUBLIC_STATIC");
        Field instanceField = SampleClass.class.getDeclaredField("publicInstance");

        // Call filter multiple times to ensure deterministic behavior
        for (int i = 0; i < 5; i++) {
            assertTrue(filter.filter(staticField));
            assertFalse(filter.filter(instanceField));
        }
    }
}
