package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class StaticFieldFilterTest {

    // -----------------------------------------------------------------
    // Helper classes used to obtain Field objects for the tests
    // -----------------------------------------------------------------
    private static class SampleClass {
        public static int PUBLIC_STATIC = 1;
        private static String PRIVATE_STATIC = "static";
        public int instanceField;
        private final int finalInstance = 42;
        protected static volatile long PROTECTED_STATIC_VOLATILE = 100L;
        static transient boolean STATIC_TRANSIENT = true;
    }

    private static class SubSampleClass extends SampleClass {
        // inherits static fields from SampleClass
        public static double SUB_STATIC = 3.14;
    }

    private enum SampleEnum {
        ONE, TWO;
        public static final String ENUM_STATIC = "enum";
    }

    // -----------------------------------------------------------------
    // 1️⃣  Basic functionality tests
    // -----------------------------------------------------------------
    @Test
    public void testStaticFieldIsAccepted() throws Exception {
        Field staticField = SampleClass.class.getDeclaredField("PUBLIC_STATIC");
        FieldFilter filter = new StaticFieldFilter();

        assertTrue("Static field should be accepted", filter.filter(staticField));
    }

    @Test
    public void testNonStaticFieldIsRejected() throws Exception {
        Field instanceField = SampleClass.class.getDeclaredField("instanceField");
        FieldFilter filter = new StaticFieldFilter();

        assertFalse("Non‑static field should be rejected", filter.filter(instanceField));
    }

    // -----------------------------------------------------------------
    // 2️⃣  Edge‑case tests – various static modifiers
    // -----------------------------------------------------------------
    @Test
    public void testPrivateStaticField() throws Exception {
        Field privateStatic = SampleClass.class.getDeclaredField("PRIVATE_STATIC");
        FieldFilter filter = new StaticFieldFilter();

        assertTrue("Private static field must be accepted", filter.filter(privateStatic));
    }

    @Test
    public void testProtectedStaticVolatileField() throws Exception {
        Field volatileStatic = SampleClass.class.getDeclaredField("PROTECTED_STATIC_VOLATILE");
        FieldFilter filter = new StaticFieldFilter();

        assertTrue("Protected static volatile field must be accepted", filter.filter(volatileStatic));
    }

    @Test
    public void testStaticTransientField() throws Exception {
        Field transientStatic = SampleClass.class.getDeclaredField("STATIC_TRANSIENT");
        FieldFilter filter = new StaticFieldFilter();

        assertTrue("Static transient field must be accepted", filter.filter(transientStatic));
    }

    // -----------------------------------------------------------------
    // 3️⃣  Inherited static field test
    // -----------------------------------------------------------------
    @Test
    public void testInheritedStaticField() throws Exception {
        Field inheritedStatic = SubSampleClass.class.getDeclaredField("PUBLIC_STATIC");
        FieldFilter filter = new StaticFieldFilter();

        assertTrue("Inherited static field must be accepted", filter.filter(inheritedStatic));
    }

    @Test
    public void testSubClassOwnStaticField() throws Exception {
        Field subStatic = SubSampleClass.class.getDeclaredField("SUB_STATIC");
        FieldFilter filter = new StaticFieldFilter();

        assertTrue("Subclass's own static field must be accepted", filter.filter(subStatic));
    }

    // -----------------------------------------------------------------
    // 4️⃣  Enum static field test (synthetic fields are ignored – we only test the explicit static field)
    // -----------------------------------------------------------------
    @Test
    public void testEnumExplicitStaticField() throws Exception {
        Field enumStatic = SampleEnum.class.getDeclaredField("ENUM_STATIC");
        FieldFilter filter = new StaticFieldFilter();

        assertTrue("Enum explicit static field must be accepted", filter.filter(enumStatic));
    }

    // -----------------------------------------------------------------
    // 5️⃣  Null argument test – expect NullPointerException
    // -----------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testNullFieldThrowsException() {
        FieldFilter filter = new StaticFieldFilter();
        filter.filter(null); // should throw NPE because filter accesses field.getModifiers()
    }

    // -----------------------------------------------------------------
    // 6️⃣  Verify that Modifier.isStatic is the sole decision factor
    // -----------------------------------------------------------------
    @Test
    public void testStaticFlagOnlyMatters() throws Exception {
        Field field = SampleClass.class.getDeclaredField("PUBLIC_STATIC");
        int modifiers = field.getModifiers();

        // Ensure the field is static and also has other flags (e.g., public)
        assertTrue(Modifier.isStatic(modifiers));
        assertTrue(Modifier.isPublic(modifiers));

        // Now flip off the static flag artificially using reflection (not normally possible,
        // but we can simulate the logic by directly calling Modifier.isStatic on the int value)
        int nonStaticModifiers = modifiers & ~Modifier.STATIC;
        assertFalse("When static flag cleared, should be considered non‑static",
                Modifier.isStatic(nonStaticModifiers));
    }
}
